package com.future.service.Impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.ChatMessage;
import com.future.domain.Result;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.UserMapper;
import com.future.service.ChatMemberService;
import com.future.service.ChatMessageService;
import com.future.service.ChatRoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
@Service
@Slf4j
public class ChatMessageImpl implements ChatMessageService {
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
    private ChatMemberService memberService;
    @Autowired
    private ChatRoomService roomService;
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
        String messagekey= RedisCacheConstants.CHAT_MESSAGE_PREFIX+roomId+RedisCacheConstants.KEY_SEPARATOR+messageId;
        cacheClient.set(messagekey,chatMessage,RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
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
            boolean hasPermission = memberService.checkUserInRoom(userId, roomId);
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
            if (!memberService.checkUserInRoom(userId, roomId)) {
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
    public Result getUnrendCountByRoom(Long roomId) {
        Long userId=SecurityUtils.getCurrentUserId();
        try {
            if (!memberService.checkUserInRoom(userId, roomId)) {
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
            if (!memberService.checkUserInRoom(userId, roomId)) {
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
