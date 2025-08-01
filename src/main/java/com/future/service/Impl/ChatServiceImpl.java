package com.future.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.MembersDTO;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.UserMapper;
import com.future.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChatServiceImpl implements ChatService {
    @Autowired
    private CacheClient cacheClient;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    @Autowired
    private ChatRoomMapper chatRoomMapper;
    @Autowired
    private ChatRoomMemberMapper roomMemberMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ChatService chatService;
    @Override
    public void saveChatMessage(ChatMessage chatMessage) {
        if(chatMessage==null||chatMessage.getChatRoomId()==null||chatMessage.getSenderId()==null)
        {
            return;
        }
        chatMessage.setSendTime(new Date());
        chatMessage.setIsRead(0);
        chatMessage.setMessageType(1);
        chatMessageMapper.insert(chatMessage);
        long roomId = chatMessage.getChatRoomId();
        long messageId=chatMessage.getId();
        String messagekey=RedisCacheConstants.CHAT_MESSAGE_PREFIX+roomId+RedisCacheConstants.KEY_SEPARATOR+messageId;
        cacheClient.set(messagekey,chatMessage,RedisCacheConstants.CACHE_NORMAL_TTL,TimeUnit.SECONDS);
        // 3. 维护聊天室消息有序列表（按发送时间排序，方便拉取历史消息）
        String roomMessageListKey = RedisCacheConstants.CHAT_MESSAGE_PREFIX +roomId ;
        stringRedisTemplate.opsForZSet().add(roomMessageListKey,String.valueOf(messageId),chatMessage.getSendTime().getTime());
        stringRedisTemplate.expire(roomMessageListKey, RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
        // 4. 处理离线消息（判断接收者是否在线）
       handleOfflineMessage(chatMessage);
    }

    @Override
    public Result getChatMessage(Long roomId, Long messageId) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            boolean hasPermission = checkUserInRoom(userId, roomId);
            if (!hasPermission) {
                return Result.fail("无权访问该信息");
            }
            String keyPrefix = RedisCacheConstants.CHAT_MESSAGE_PREFIX + roomId + RedisCacheConstants.KEY_SEPARATOR;
            ChatMessage chatMessage = cacheClient.queryWithPassThrough(
                    keyPrefix,
                    messageId,
                    ChatMessage.class,
                    id -> chatMessageMapper.selectByRoomIdAndMessageId(roomId, id),
                    RedisCacheConstants.CACHE_NORMAL_TTL,
                    TimeUnit.SECONDS
            );
            if (chatMessage == null) {
                return Result.fail("消息不存在");
            }
            // 如果是未读消息，标记为已读并减少计数
            if (chatMessage.getIsRead() == 0) {
                chatMessage.setIsRead(1);
                chatMessageMapper.updateById(chatMessage);
                stringRedisTemplate.opsForValue().set(keyPrefix + messageId, JSONUtil.toJsonStr(chatMessage),
                        RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
                // 减少未读计数（关键）
                String unreadKey = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":" + roomId;
                stringRedisTemplate.opsForValue().decrement(unreadKey);
                log.info("用户[{}]标记消息[{}]为已读，未读计数-1", userId, messageId);
            }
            return Result.ok(chatMessage);
        } catch (Exception e) {
            log.error("获取消息失败", e);
            return Result.fail("获取消息失败：" + e.getMessage());
        }
    }

    @Override
    public Result getHistoryMessages(Long roomId, Integer pageNum, Integer pageSize) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            if (!checkUserInRoom(userId, roomId)) {
                return Result.fail("无权访问该聊天室消息");
            }

            // 分页查询消息
            Page<ChatMessage> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ChatMessage::getChatRoomId, roomId)
                    .orderByDesc(ChatMessage::getSendTime);
            Page<ChatMessage> resultPage = chatMessageMapper.selectPage(page, queryWrapper);
            List<ChatMessage> messages = resultPage.getRecords();

            // 批量标记已读并减少计数
            List<Long> unreadIds = messages.stream()
                    .filter(msg -> msg.getIsRead() == 0)
                    .map(ChatMessage::getId)
                    .collect(Collectors.toList());
            if (!unreadIds.isEmpty()) {
                chatMessageMapper.batchUpdateIsRead(unreadIds, 1);
                // 减少未读计数（批量减少，数量为未读消息数）
                String unreadKey = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":" + roomId;
                stringRedisTemplate.opsForValue().decrement(unreadKey, unreadIds.size());
                log.info("用户[{}]批量标记{}条消息为已读，未读计数减少{}", userId, unreadIds.size(), unreadIds.size());
            }

            return Result.ok(messages);
        } catch (Exception e) {
            log.error("获取历史消息失败", e);
            return Result.fail("获取历史消息失败：" + e.getMessage());
        }
    }

    @Override
    public Result syncOffLineMessages() {
        Long userId = SecurityUtils.getCurrentUserId();
        try {
            Map<Long, List<ChatMessage>> offlineMessages = new HashMap<>();
            String offlineHashKey = RedisCacheConstants.CHAT_OFFLINE_MESSAGE_LIST_PREFIX + userId;
            Set<Object> roomIdObjects = stringRedisTemplate.opsForHash().keys(offlineHashKey);
            if (roomIdObjects == null || roomIdObjects.isEmpty()) {
                return Result.ok(offlineMessages);
            }
            Set<String> roomIdStrs = roomIdObjects.stream()
                    .map(obj -> (String) obj)
                    .collect(Collectors.toSet());

            List<Long> messageIdsToUpdate = new ArrayList<>();
            for (String roomIdStr : roomIdStrs) {
                Long roomId = Long.parseLong(roomIdStr);
                String offlineListKey = RedisCacheConstants.CHAT_OFFLINE_MESSAGE_LIST_PREFIX + userId + ":" + roomId;
                List<String> messageJsonList = stringRedisTemplate.opsForList().range(offlineListKey, 0, -1);
                if (messageJsonList == null || messageJsonList.isEmpty()) {
                    continue;
                }

                List<ChatMessage> messages = messageJsonList.stream()
                        .map(json -> {
                            ChatMessage msg = JSONUtil.toBean(json, ChatMessage.class);
                            messageIdsToUpdate.add(msg.getId());
                            return msg;
                        })
                        .collect(Collectors.toList());
                offlineMessages.put(roomId, messages);

                // 清除离线消息并重置未读计数（因为用户已查看）
                stringRedisTemplate.delete(offlineListKey);
                String unreadKey = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":" + roomId;
                stringRedisTemplate.delete(unreadKey); // 直接删除而非减1，因为批量同步后全部已读
                stringRedisTemplate.opsForHash().delete(offlineHashKey, roomIdStr);
                log.info("用户[{}]同步房间[{}]的离线消息，共{}条，未读计数清零", userId, roomId, messages.size());
            }

            if (!messageIdsToUpdate.isEmpty()) {
                chatMessageMapper.batchUpdateIsRead(messageIdsToUpdate, 1);
            }

            return Result.ok(offlineMessages);
        } catch (Exception e) {
            log.error("同步离线消息失败", e);
            return Result.fail("同步离线消息失败：" + e.getMessage());
        }
    }


    @Override
    @Transactional
    public void saveChatRoomMember(Long roomId, List<Long> userIds) {
            try {
                // 1. 批量插入数据库（默认离线状态）
                roomMemberMapper.batchInsert(roomId,userIds);
                // 2. 更新Redis缓存（聊天室成员列表）
                String memberKey = RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX + roomId;
                stringRedisTemplate.delete(memberKey); // 先删除旧缓存
                userIds.forEach(userId -> stringRedisTemplate.opsForSet().add(memberKey, userId.toString()));
                stringRedisTemplate.expire(memberKey, RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.error("保存聊天室成员失败", e);
            }
        }

    @Override
    public Result getRoomMembers(Long roomId) {
        try {
            // 1. 校验当前用户是否在该房间
            Long userId = SecurityUtils.getCurrentUserId();
            if (!checkUserInRoom(userId, roomId)) {
                return Result.fail("无权查看该聊天室成员");
            }

            // 2. 从数据库查询成员
            List<MembersDTO> memberDTOs = roomMemberMapper.selectRoomMemberDTOs(roomId);
            if (memberDTOs.isEmpty()) {
                return Result.ok(Collections.emptyList());
            }
            // 补充在线状态（从Redis获取最新状态）
            memberDTOs.forEach(dto -> {
                String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + dto.getUserId();
                String redisStatus = stringRedisTemplate.opsForValue().get(onlineKey);
                // 如果Redis中有最新状态，则更新DTO中的isOnline
                if (redisStatus != null) {
                    dto.setIsOnline(Integer.parseInt(redisStatus));
                }
            });
            return Result.ok(memberDTOs);
        } catch (Exception e) {
            log.error("获取聊天室成员失败", e);
            return Result.fail("获取聊天室成员失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result addRoomMember(Long roomId, List<Long> userIds) {
        try {
            ChatRoom chatRoom = chatRoomMapper.selectById(roomId);
            if (chatRoom == null) {
                return Result.fail("聊天室不存在");
            }
            // 2. 过滤已存在的成员
            List<Long> existingUserIds = roomMemberMapper.selectUserIdByRoomId(roomId);
            List<Long> newUserIds = userIds.stream()
                    .filter(userId -> !existingUserIds.contains(userId))
                    .collect(Collectors.toList());
            if (newUserIds.isEmpty()) {
                return Result.fail("用户已在聊天室中");
            }
            // 3. 批量添加成员（默认离线状态）
            roomMemberMapper.batchInsert(roomId,userIds);
            // 4. 更新缓存
            String memberKey = RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX + roomId;
            newUserIds.forEach(userId -> stringRedisTemplate.opsForSet().add(memberKey, userId.toString()));
            return Result.ok("成功添加" + newUserIds.size() + "名成员");
        } catch (Exception e) {
            log.error("添加聊天室成员失败", e);
            return Result.fail("添加聊天室成员失败：" + e.getMessage());
        }
    }

    @Override
    public Result removeRoomMember(Long userId,Long roomId) {
        try {
            // 1. 校验权限（仅创建者可移除成员）
            ChatRoom chatRoom = chatRoomMapper.selectById(roomId);
            if (chatRoom == null) {
                return Result.fail("聊天室不存在");
            }
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if (!currentUserId.equals(chatRoom.getCreatedBy())) {
                return Result.fail("无权限移除成员（仅群主可操作）");
            }
            // 2. 校验成员是否在房间中
            LambdaQueryWrapper<ChatRoomMember> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ChatRoomMember::getChatRoomId, roomId)
                    .eq(ChatRoomMember::getUserId, userId);
            ChatRoomMember member = roomMemberMapper.selectOne(queryWrapper);
            if (member == null) {
                return Result.fail("该用户不在聊天室中");
            }
            // 3. 移除成员
            roomMemberMapper.delete(queryWrapper);
            // 4. 更新缓存
            String memberKey = RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX + roomId;
            stringRedisTemplate.opsForSet().remove(memberKey, userId.toString());
            return Result.ok("成员移除成功");
        } catch (Exception e) {
            log.error("移除聊天室成员失败", e);
            return Result.fail("移除聊天室成员失败：" + e.getMessage());
        }
    }


    @Override
    public Result getUnrendCountByRoom(Long roomId) {
        Long userId=SecurityUtils.getCurrentUserId();
        try {
            if (!checkUserInRoom(userId, roomId)) {
                return Result.fail("无权访问该聊天室");
            }
            String unreadKey = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":" + roomId;
            String countStr = stringRedisTemplate.opsForValue().get(unreadKey);
            return Result.ok(countStr == null ? 0 : Integer.parseInt(countStr));
        } catch (Exception e) {
            log.error("获取未读消息数失败", e);
            return Result.fail("获取未读消息数失败：" + e.getMessage());
        }
    }

    @Override
    public Result getAllUnreadCounts() {
        Long userId=SecurityUtils.getCurrentUserId();
        try {
            Map<Long, Integer> unreadMap = new HashMap<>();
            // 匹配该用户的所有未读计数Key
            String pattern = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":*";
            Set<String> keys = stringRedisTemplate.keys(pattern);

            if (keys != null) {
                for (String key : keys) {
                    // 解析roomId（格式：chat:unread:userId:roomId → 索引3为roomId）
                    String[] parts = key.split(RedisCacheConstants.KEY_SEPARATOR);
                    if (parts.length < 4) {
                        continue;
                    }
                    Long roomId = Long.parseLong(parts[3]);
                    String countStr = stringRedisTemplate.opsForValue().get(key);
                    unreadMap.put(roomId, countStr == null ? 0 : Integer.parseInt(countStr));
                }
            }
            return Result.ok(unreadMap);
        } catch (Exception e) {
            log.error("获取所有未读消息数失败", e);
            return Result.fail("获取所有未读消息数失败：" + e.getMessage());
        }
    }

    @Override
    public Result clearUnReadCount(Long roomId) {
        Long userId=SecurityUtils.getCurrentUserId();
        try {
            if (!checkUserInRoom(userId, roomId)) {
                return Result.fail("无权操作该聊天室");
            }

            // 1. 清除Redis未读计数
            String unreadKey = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":" + roomId;
            stringRedisTemplate.delete(unreadKey);

            // 2. 标记该房间所有未读消息为已读
            List<Long> unreadMessageIds = chatMessageMapper.selectUnreadMessageIds(userId, roomId);
            if (!unreadMessageIds.isEmpty()) {
                chatMessageMapper.batchUpdateIsRead(unreadMessageIds, 1);
            }

            return Result.ok("未读消息已清零");
        } catch (Exception e) {
            log.error("清零未读消息失败", e);
            return Result.fail("清零未读消息失败：" + e.getMessage());
        }
    }


    @Override
    public void saveChatRoom(ChatRoom chatroom) {
        try {
            // 1. 保存到数据库
            if (chatroom.getId() == null) {
                chatroom.setCreatedAt(new Date());
                chatroom.setCreatedBy(SecurityUtils.getCurrentUserId());
                chatRoomMapper.insert(chatroom);
            } else {
                chatRoomMapper.updateById(chatroom);
            }
            // 2. 更新缓存
            String roomKey = RedisCacheConstants.CHAT_ROOM_PREFIX + chatroom.getId();
            cacheClient.set(roomKey, chatroom, RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("保存聊天室失败", e);
        }
    }

    @Override
    public Result getChatRoom(Long roomId) {
        try {
            // 1. 校验权限
            Long userId = SecurityUtils.getCurrentUserId();
            if (!checkUserInRoom(userId, roomId)) {
                return Result.fail("无权访问该聊天室");
            }
            // 2. 从缓存/数据库获取
            String roomKey = RedisCacheConstants.CHAT_ROOM_PREFIX + roomId;
            ChatRoom chatRoom = cacheClient.queryWithPassThrough(
                    roomKey,
                    roomId,
                    ChatRoom.class,
                    chatRoomMapper::selectById,
                    RedisCacheConstants.CACHE_NORMAL_TTL,
                    TimeUnit.SECONDS
            );
            if (chatRoom == null) {
                return Result.fail("聊天室不存在");
            }
            return Result.ok(chatRoom);
        } catch (Exception e) {
            log.error("获取聊天室信息失败", e);
            return Result.fail("获取聊天室信息失败：" + e.getMessage());
        }
    }

    @Override
    public Result getUserChatRoom() {
        Long userId=SecurityUtils.getCurrentUserId();
        try {
            // 1. 查询用户加入的所有聊天室ID
            List<Long> roomIds = roomMemberMapper.selectList(
                            new LambdaQueryWrapper<ChatRoomMember>()
                                    .eq(ChatRoomMember::getUserId, userId)
                    )
                    .stream()
                    .map(ChatRoomMember::getChatRoomId)
                    .collect(Collectors.toList());
            if (roomIds.isEmpty()) {
                return Result.ok(Collections.emptyList());
            }
            // 2. 查询聊天室详情
            List<ChatRoom> chatRooms = chatRoomMapper.selectBatchIds(roomIds);
            return Result.ok(chatRooms);
        } catch (Exception e) {
            log.error("获取用户聊天室列表失败", e);
            return Result.fail("获取用户聊天室列表失败：" + e.getMessage());
        }
    }



    /**
     * 判断私聊是聊天室是否存在，不存在就创建
     */
    @Override
    @Transactional
    public Result getOrCreatePrivateChatRoom(Long userIdB) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(userIdB);
            if (user == null) {
                return Result.fail("用户不存在");
            }
            if (currentUserId.equals(userIdB)) {
                return Result.fail("不能向自己发送私聊消息");
            }
            Long existingRoomId = chatRoomMapper.getPrivateChatRoomBymember(currentUserId, userIdB);
            if (existingRoomId != null) {
                Result historyMessages = chatService.getHistoryMessages(existingRoomId, 1, 20);
               /* List<ChatMessage> chatMessages = chatMessageMapper.selectByRoomId(existingRoomId);*/
                ChatRoom chatRoom = chatRoomMapper.selectById(existingRoomId);
                Map<String, Object> resultmap = new HashMap<>();
                List<ChatMessage> chatMessages = (List<ChatMessage>) historyMessages.getData();
                resultmap.put("chatRoom", chatRoom);
                resultmap.put("chatMessage", chatMessages);
                return Result.ok(resultmap);
            }
            //不存在创建聊天室
            ChatRoom chatRoom = new ChatRoom();
            chatRoom.setRoomType(1);
            chatRoom.setRoomName("与" + user.getUsername() + "的对话");
            chatRoom.setCreatedBy(currentUserId);
            chatRoom.setCreatedAt(new Date());
            chatRoomMapper.insert(chatRoom);
            Long roomId = chatRoom.getId();
            //更新缓存
            saveChatRoom(chatRoom);
            saveChatRoomMember(roomId, Arrays.asList(currentUserId, userIdB));
            Map<String, Object> resultmap = new HashMap<>();
            ChatRoom chatRoom1 = chatRoomMapper.selectById(roomId);
            resultmap.put("chatRoom", chatRoom1);
            resultmap.put("chatMessage", Collections.emptyList());
            return Result.ok(resultmap);
        } catch (Exception e) {
            log.error("创建/获取私聊房间失败", e);
            return Result.fail("操作失败");
        }
    }

    @Override
    @Transactional
    public Result creatChatRoom( Long classId) {
        Long userId=SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        if(user==null)
        {
            return Result.fail("用户不存在");
        }
        List<Long> usersId = roomMemberMapper.selectUserIdByClassId(classId);
        if(usersId==null||usersId.isEmpty()){
        return Result.fail("班级无成员，无法创建群聊");
        }
        if(!usersId.contains(userId))
        {
            usersId.add(userId);
        }
        ChatRoom chatRoom=new ChatRoom(null,"班级群聊",0,classId,userId,new Date());
        chatRoomMapper.insert(chatRoom);
        Long roomId = chatRoom.getId();
        //更新缓存
        saveChatRoom(chatRoom);
        saveChatRoomMember(roomId,usersId);
        Map<String,Long> resultMap=new ConcurrentHashMap<>();
        resultMap.put("roomId",roomId);
        return Result.ok(resultMap);

    }

    @Override
    public Result updateUserOnlineStatus(Long userId,Integer isOnline) {
        try {
            if (userId == null || (isOnline != 0 && isOnline != 1)) {
                return Result.fail("参数错误（isOnline必须为0或1）");
            }
            // 1. 更新Redis在线状态（实时查询用）
            String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + userId;
            stringRedisTemplate.opsForValue().set(onlineKey, isOnline.toString(), RedisCacheConstants.CACHE_LONG_TTL, TimeUnit.SECONDS);
            // 2. 同步更新数据库中所有聊天室的成员状态（持久化）
            LambdaQueryWrapper<ChatRoomMember> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ChatRoomMember::getUserId, userId);
            List<ChatRoomMember> members = roomMemberMapper.selectList(queryWrapper);
            if (!members.isEmpty()) {
                members.forEach(member -> member.setIsOnline(isOnline));
                roomMemberMapper.batchUpdateIsOnline(members);
            }
            return Result.ok("在线状态更新成功");
        } catch (Exception e) {
            log.error("更新在线状态失败", e);
            return Result.fail("更新在线状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result getUserOnlineStatus() {
        Long userId=SecurityUtils.getCurrentUserId();
        try {
            // 1. 校验用户是否存在
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.ok(-1); // -1表示用户不存在
            }

            // 2. 优先从Redis获取在线状态（实时性高）
            String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + userId;
            String statusStr = stringRedisTemplate.opsForValue().get(onlineKey);
            if (statusStr != null) {
                return Result.ok(Integer.parseInt(statusStr));
            }

            // 3. Redis无数据时，从数据库取最近状态（默认离线）
            List<ChatRoomMember> members = roomMemberMapper.selectList(
                    new LambdaQueryWrapper<ChatRoomMember>().eq(ChatRoomMember::getUserId, userId)
            );
            Integer status = members.isEmpty() ? 0 : members.get(0).getIsOnline();
            return Result.ok(status);
        } catch (Exception e) {
            log.error("获取在线状态失败", e);
            return Result.fail("获取在线状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result selectByusername(String username) {
        List<MembersDTO> membersDTOS = roomMemberMapper.selectUserByuserName(username);
        if(membersDTOS.isEmpty())
        {
            return Result.ok("未查询到相关用户");
        }
        return Result.ok(membersDTOS);
    }

    /**
     * 校验用户是否为聊天室成员
     */
    private boolean checkUserInRoom(Long userId,Long roomId)
    {
        if(userId==null||roomId==null)
        {
            return false;
        }
        //先查redis缓存
        String memberkey=RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX+roomId;
        Boolean isMember=stringRedisTemplate.opsForSet().isMember(memberkey,userId.toString());
        if(Boolean.TRUE.equals(isMember))
        {
            return true;
        }
        //缓存中没查到查数据库
        LambdaQueryWrapper<ChatRoomMember> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatRoomMember::getUserId,userId)
                .eq(ChatRoomMember::getChatRoomId,roomId);
                ChatRoomMember member=roomMemberMapper.selectOne(queryWrapper);
                return member!=null;
    }
    /**
     * 处理离线消息，接收者离线时存储到redis
     */
    public void handleOfflineMessage(ChatMessage message) {
        Long roomId = message.getChatRoomId();
        Long senderId = message.getSenderId();
        // 获取聊天室成员（除发送者自己）
        List<Long> receiverIds = roomMemberMapper.selectUserIdByRoomId(roomId).stream()
                .filter(userId -> !userId.equals(senderId)) // 排除发送者
                .collect(Collectors.toList());

        for (Long receiverId : receiverIds) {
            // 1. 存储离线消息（仅对离线用户，在线用户走实时推送）
            String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + receiverId;
            String onlineValue = stringRedisTemplate.opsForValue().get(onlineKey);
            if(onlineValue==null)
            {
                Integer c=roomMemberMapper.selectisOnlinebyuserId(receiverId);
                onlineValue=String.valueOf(c);
            }
            boolean isOnline = "1".equals(onlineValue); // 只有值为"1"时才视为在线
            if (!isOnline) { // 离线（值为0）
                // 离线用户：存储消息到离线列表
                String offlineListKey = RedisCacheConstants.CHAT_OFFLINE_MESSAGE_LIST_PREFIX + receiverId + ":" + roomId;
                stringRedisTemplate.opsForList().leftPush(offlineListKey, JSONUtil.toJsonStr(message));
                String offlineHashKey = RedisCacheConstants.CHAT_OFFLINE_MESSAGE_LIST_PREFIX + receiverId;
                stringRedisTemplate.opsForHash().put(offlineHashKey, roomId.toString(), "1");
                stringRedisTemplate.expire(offlineListKey, 7, TimeUnit.DAYS);
                stringRedisTemplate.expire(offlineHashKey, 7, TimeUnit.DAYS);
            }

            // 2. 累加未读计数（关键：无论在线/离线，只要未读就计数）
            String unreadKey = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + receiverId + ":" + roomId;
            Long newCount = stringRedisTemplate.opsForValue().increment(unreadKey);
            stringRedisTemplate.expire(unreadKey, 7, TimeUnit.DAYS);
            log.info("用户[{}]在房间[{}]的未读计数+1，当前值：{}（消息ID：{}）",
                    receiverId, roomId, newCount, message.getId());
        }
    }
    }

