package com.future.service.Impl;

import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.CacheClient;
import com.future.domain.ChatMessage;
import com.future.domain.ChatRoom;
import com.future.mapper.ChatMessageMapper;
import com.future.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ChatServiceImpl implements ChatService {
    @Autowired
    private CacheClient cacheClient;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    @Override
    public void saveChatMessage(ChatMessage chatMessage) {
        if(chatMessage==null)
        {
            return;
        }
        long roomId = chatMessage.getChatRoomId();
        long messageId=chatMessage.getId();
        String messagekey=RedisCacheConstants.CHAT_MESSAGE_PREFIX+roomId+RedisCacheConstants.KEY_SEPARATOR+messageId;
        cacheClient.set(messagekey,chatMessage,RedisCacheConstants.CACHE_NORMAL_TTL,TimeUnit.SECONDS);
        // 3. 维护聊天室消息有序列表（按发送时间排序，方便拉取历史消息）
        String roomMessageListKey = RedisCacheConstants.CHAT_MESSAGE_PREFIX +roomId ;
        stringRedisTemplate.opsForZSet().add(roomMessageListKey,String.valueOf(messageId),chatMessage.getSendTime().getTime());
        stringRedisTemplate.expire(roomMessageListKey, RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
        //TODO:如果是未读消息,增加未读消息数
    }

    @Override
    public ChatMessage getChatMessage(long roomId, long messageId) {
        String keyPrefix = RedisCacheConstants.CHAT_MESSAGE_PREFIX + roomId + RedisCacheConstants.KEY_SEPARATOR;
        return cacheClient.queryWithPassThrough(
                keyPrefix,
                messageId,
                ChatMessage.class,
                id -> chatMessageMapper.selectByRoomIdAndMessageId(roomId, id),  // 数据库查询回调
                RedisCacheConstants.CACHE_NORMAL_TTL,
                TimeUnit.SECONDS
        );
    }

    @Override
    public void saveChatRoomMember(long roomId, List<Long> userIds) {

    }


    @Override
    public void saveChatRoom(ChatRoom chatroom) {
        long roomId = chatroom.getId();
         String key= RedisCacheConstants.CHAT_ROOM_PREFIX+roomId;
         cacheClient.set(key,chatroom,RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
    }

    @Override
    public void getChatRoom(long roomId) {

    }


}
