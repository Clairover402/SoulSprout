package com.future.service.Impl;

import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.mapper.ChatMessageMapper;
import com.future.mapper.ChatRoomMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.UserMapper;
import com.future.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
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

    /**
     * 判断私聊是聊天室是否存在，不存在就创建
     */
    @Override
    public Result getOrCreatePrivateChatRoom(Long userIdB) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userIdB);
        if(user==null)
        {
            return Result.fail("用户不存在");
        }
        Long  existingRoomId=chatRoomMapper.getPrivateChatRoomBymember(currentUserId,userIdB);
       if(existingRoomId!=null)
       {
           List<ChatMessage> chatMessages = chatMessageMapper.selectByRoomId(existingRoomId);
           Map<String,Object> resultmap=new HashMap<>();
           ChatRoom chatRoom = chatRoomMapper.selectById(existingRoomId);
           resultmap.put("chatRoom",chatRoom);
           resultmap.put("chatMessage",chatMessages);
           return Result.ok(resultmap);
       }
       //不存在创建聊天室
        ChatRoom chatRoom=new ChatRoom();
       chatRoom.setRoomType(1);
       chatRoom.setRoomName("私信");
       chatRoom.setCreatedBy(currentUserId);
       chatRoom.setCreatedAt(new Date());
       chatRoomMapper.insert(chatRoom);
       Long roomId=chatRoom.getId();
       roomMemberMapper.insert(new ChatRoomMember(null,roomId,currentUserId,0,new Date()));
       roomMemberMapper.insert(new ChatRoomMember(null,roomId,userIdB,0,new Date()));
       Map<String,Object> resultmap=new HashMap<>();
        ChatRoom chatRoom1 = chatRoomMapper.selectById(roomId);
        resultmap.put("chatRoom",chatRoom1);
       return Result.ok(resultmap);
    }

    @Override
    public Result creatChatRoom(Long userId, Long classId) {
        User user = userMapper.selectById(userId);
        if(user==null)
        {
            return Result.fail("用户不存在");
        }
        ChatRoom chatRoom=new ChatRoom(null,"聊天室",0,1L,userId,new Date());
        chatRoomMapper.insert(chatRoom);
        Long roomId = chatRoom.getId();
        List<Long> usersId = roomMemberMapper.selectUserIdByClassId(classId);
        roomMemberMapper.batchInsert(roomId,usersId);

        Map<String,Long> resultMap=new ConcurrentHashMap<>();
        resultMap.put("roomId",roomId);
        return Result.ok(resultMap);

    }
}
