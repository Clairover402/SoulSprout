package com.future.WebSocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.allUtils.constants.RedisCacheConstants;
import com.future.domain.ChatMessage;
import com.future.domain.DTO.NotificationDTO;
import com.future.domain.vo.NotificationType;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.service.ChatMemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@Slf4j
/**
 * 消息处理器
 */
public class ChatWebSocketHandler extends TextWebSocketHandler {
    /**
     * 成功建立连接后触发
     * 初始化用户会话、记录日志、加入在线列表
     *
     * @param session
     * @throws Exception
     */

    @Autowired
    private ChatRoomMemberMapper chatRoomMemberMapper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PravateChatstrategy pravateChatstrategy;
    @Autowired
    private GroupChatstrategy groupChatstrategy;
    @Autowired
    private WebSocketSessionManager sessionManager;
    @Autowired
    private ChatMemberService chatService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 获取用户id
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("未认证用户"));
            log.info("连接失败，连接用户未认证");
            return;
        }
        sessionManager.addSession(userId, session);
        log.info("连接成功，userId:{}", userId);
        // 用户上线，更新在线状态
        chatService.updateUserOnlineStatus(userId,1);
        String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + userId;
        stringRedisTemplate.opsForValue().set(onlineKey, "1", 30,TimeUnit.MINUTES);
        //发送离线消息
        offNotification(NotificationType.Like.getDescription(),userId,session);
        offNotification(NotificationType.Comment.getDescription(),userId,session);
        offNotification(NotificationType.Mark.getDescription(),userId,session);
        offNotification(NotificationType.Question.getDescription(),userId,session);
    }
    //处理离线消息，推送离线消息
        public void offNotification(String notificationType,Long userId,WebSocketSession session)
        {
            //从redis中获取离线消息并解析
            String offCommentNotification= RedisCacheConstants.NOTIFICATION_OFFLINE_PREFIX +notificationType+ ":" +userId;
            Set<ZSetOperations.TypedTuple<String>> typedTuples = stringRedisTemplate.opsForZSet().reverseRangeWithScores(offCommentNotification, 0, -1);
            List<NotificationDTO> notificationDtos = Optional.ofNullable(typedTuples)
                    .orElse(Collections.emptySet())
                    .stream()
                    .map(typedTuple -> {
                        try {
                            return objectMapper.readValue(typedTuple.getValue(), NotificationDTO.class);
                        } catch (JsonProcessingException e) {
                            log.error("解析zset失败" + e);
                            throw new RuntimeException("解析消息失败");
                        }
                    }).collect(Collectors.toList());
            //发送消息
            try {
                if(notificationDtos!=null&&!notificationDtos.isEmpty()) {
                    for(NotificationDTO notificationDTO:notificationDtos) {
                        String s = objectMapper.writeValueAsString(notificationDTO);
                        session.sendMessage(new TextMessage(s));
                        Thread.sleep(10);
                    }
                    //清除redis中的离线消息
                    stringRedisTemplate.delete(offCommentNotification);
                }
            } catch (Exception e) {
                log.error("发送失败"+e);
                throw new RuntimeException("发送失败");
            }

        }
    /**
     *处理消息
     * @param session
     * @param message
     * @throws Exception
     */
    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        //发送人的id
       Long userId= (Long) session.getAttributes().get("userId");
        if(message instanceof TextMessage) {
            String text = ((TextMessage) message).getPayload();
            ChatMessage chatMessage = objectMapper.readValue(text, ChatMessage.class);
            chatMessage.setSendTime(new Date());
            chatMessage.setSenderId(userId);
            int count= chatRoomMemberMapper.countMembersByRoomId(chatMessage.getChatRoomId());
            if(count==2)
            {
                pravateChatstrategy.handleMessage(session,chatMessage);
                log.info("发送私信");
            }else if(count>=3)
            {
                groupChatstrategy.handleMessage(session,chatMessage);
            }
        }

    }

    /**
     * 传输层发生错误时触发
     * @param session
     * @param exception
     * @throws Exception
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        super.handleTransportError(session, exception);
        // 1. 获取用户ID（从Session属性中）
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            log.error("WebSocket传输错误：无法获取用户ID，Session: {}", session.getId());
            return;
        }

        // 2. 记录错误日志（包含用户ID和异常信息）
        log.error("WebSocket传输错误 - 用户ID: {}, Session: {}, 异常: {}", userId, session.getId(), exception.getMessage(), exception);

    }

    /**
     * 连接关闭后触发
     * @param session
     * @param status
     * @throws Exception
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            log.warn("连接关闭，无法获取用户ID，Session:{}", session.getId());
            return;
        }
        // 1. 移除会话
        sessionManager.removeSession(userId);
        // 2. 同步更新在线状态为离线（0）
        chatService.updateUserOnlineStatus(userId,0);
        String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + userId;
        stringRedisTemplate.opsForValue().set(onlineKey, "0", 30,TimeUnit.MINUTES);
        log.info("连接关闭，用户离线，userId:{}，status:{}", userId, status);
    }
    }