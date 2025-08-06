package com.future.service.Impl;

import cn.hutool.json.JSONUtil;

import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.ChatMessage;
import com.future.domain.DTO.MessageDTO;
import com.future.domain.DTO.MessagePageDTO;
import com.future.domain.Result;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.service.ChatMemberService;
import com.future.service.ChatMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private ChatRoomMemberMapper roomMemberMapper;
    @Autowired
    private ChatMemberService memberService;
    @Override
    public void saveChatMessage(ChatMessage chatMessage) {
        if(chatMessage==null||chatMessage.getChatRoomId()==null||chatMessage.getSenderId()==null)
        {
            return;
        }
        chatMessageMapper.insert(chatMessage);
        List<Long> receiverIds = roomMemberMapper.selectUserIdByRoomId(chatMessage.getChatRoomId()).stream()
                .filter(userId -> !userId.equals(chatMessage.getSenderId())) // 排除发送者
                .collect(Collectors.toList());
        chatMessageMapper.batchInsert(chatMessage.getId(),chatMessage.getChatRoomId(),receiverIds);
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
    @Transactional(rollbackFor = Exception.class)
    public Result getMessages(Long roomId, Long lastMessageId, Integer pageSize) {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            if (!memberService.checkUserInRoom(userId, roomId)) {
                return Result.fail("无权访问该聊天室消息");
            }
            if(pageSize==null||pageSize<0)
            {
                pageSize=20;
            }
            //最大不超过一百
            pageSize=Math.min(pageSize,100);
            List<MessageDTO> messageDTOS = chatMessageMapper.queryMessagesByCursor(roomId, lastMessageId, pageSize);
            //空值处理
            if(messageDTOS==null||messageDTOS.isEmpty())
            {
                MessagePageDTO emptyPage=new MessagePageDTO();
                emptyPage.setMessages(Collections.emptyList());
                emptyPage.setLastMessageId(null);
                emptyPage.setHasMore(false);
                return Result.ok(emptyPage);
            }
            //计算当前页的最后一条消息id
            Long currentLastId=messageDTOS.get(messageDTOS.size()-1).getId();
            //判断是否还有更多数据
            Integer remaining = chatMessageMapper.countMessagesAfterCursor(roomId, currentLastId);
            boolean hasMore=remaining>0;
            //封装数据
            MessagePageDTO emptyPage=new MessagePageDTO();
            emptyPage.setMessages(messageDTOS);
            emptyPage.setLastMessageId(currentLastId);
            emptyPage.setHasMore(hasMore);
            chatMessageMapper.updateUnread(userId,roomId);
            String unreadKey = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":" + roomId;
            stringRedisTemplate.delete(unreadKey);
            String offlineListKey = RedisCacheConstants.CHAT_OFFLINE_MESSAGE_LIST_PREFIX +userId + ":" + roomId;
            stringRedisTemplate.delete(offlineListKey);
            return Result.ok(emptyPage);
        } catch (Exception e) {
            log.error("获取历史消息失败", e);
            return Result.fail("获取历史消息失败：" + e.getMessage());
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
            // 若 Redis 缓存未命中，从数据库查询并回写缓存
            if (countStr == null) {
                // 1. 从数据库查询未读消息数（需实现对应的 Mapper 方法）
                int dbCount = chatMessageMapper.countUnreadOne(userId, roomId);
                // 2. 回写 Redis 缓存（设置合理的过期时间，如 1 小时）
                stringRedisTemplate.opsForValue().set(unreadKey, String.valueOf(dbCount), 1, TimeUnit.HOURS);
                return Result.ok(dbCount);
            }
            // 缓存命中，直接返回
            return Result.ok(Integer.parseInt(countStr));
        } catch (Exception e) {
            log.error("获取未读消息数失败", e);
            return Result.fail("获取未读消息数失败：" + e.getMessage());
        }
    }

    @Override
    public Result getAllUnreadCounts() {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId == null) {
                return Result.fail("未获取到当前用户ID");
            }
            try {
                Map<Long, Integer> unreadMap = new HashMap<>();
                List<Long> roomIds = chatMessageMapper.roomList(userId);
                for (Long roomId : roomIds) {
                    // 2. 尝试从 Redis 获取未读数
                    String key = RedisCacheConstants.CHAT_UNREAD_COUNT_PREFIX + userId + ":" + roomId;
                    String countStr = stringRedisTemplate.opsForValue().get(key);
                    if (countStr == null) {
                        // 1. 从数据库查询未读消息数（需实现对应的 Mapper 方法）
                        int dbCount = chatMessageMapper.countUnreadOne(userId, roomId);
                        unreadMap.put(roomId,dbCount);
                        // 2. 回写 Redis 缓存（设置合理的过期时间，如 1 小时）
                        stringRedisTemplate.opsForValue().set(key, String.valueOf(dbCount), 1, TimeUnit.HOURS);
                        continue;
                    }
                    unreadMap.put(roomId,Integer.parseInt(countStr));
                }
                return Result.ok(unreadMap);
            } catch (Exception e) {
                log.error("获取所有未读消息数失败", e);
                return Result.fail("获取所有未读消息数失败：" + e.getMessage());
            }
        }

    @Override
    @Transactional(rollbackFor = Exception.class)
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
            chatMessageMapper.updateUnread(userId,roomId);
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
        log.info("当前聊天室 {} 的所有成员 userIds = {}", roomId, roomMemberMapper.selectUserIdByRoomId(roomId));
        log.info("发送者 userId = {}, 排除后的接收者列表 = {}", senderId, receiverIds);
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
