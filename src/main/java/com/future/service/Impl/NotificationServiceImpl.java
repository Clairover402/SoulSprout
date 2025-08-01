package com.future.service.Impl;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.WebSocket.WebSocketSessionManager;
import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.ChatRoom;
import com.future.domain.DTO.NotificationDTO;
import com.future.domain.Notification;
import com.future.domain.Result;
import com.future.domain.User;
import com.future.mapper.ChatRoomMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.NotificationMapper;
import com.future.mapper.UserMapper;
import com.future.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {
    @Autowired
    private WebSocketSessionManager webSocketSessionManager;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private ChatRoomMemberMapper roomMemberMapper;
    @Autowired
    private ChatRoomMapper chatRoomMapper;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result sendLikeorMark(Long receiverId, Long relatedId, String type) {
        try {
            Long currentId=SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(currentId);
            //默认未读
            Notification notification=new Notification(null,receiverId,type+"了你的文章",type,relatedId,0,new Date());
            WebSocketSession session=webSocketSessionManager.getSession(receiverId);
            //存入数据库
            notificationMapper.insert(notification);
            NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),type+"了你的文章",relatedId,type,receiverId);
            String s1 = objectMapper.writeValueAsString(notificationDTO);
            //在线就实时发送
            if(session!=null&&session.isOpen())
             {
                 session.sendMessage(new TextMessage(s1));
                 return Result.ok();
            }
            //处理离线消息
            handleOfflineMessage(notificationDTO);
            return Result.ok();
        } catch (Exception e) {
            log.error("发送消息失败", e);
            return Result.fail("发送错误");
        }
    }

    @Override
    public Result sendcommentLike(Long receiverId, Long relatedId, String type) {
        try {
            Long currentId=SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(currentId);
            //默认未读
            Notification notification=new Notification(null,receiverId,type+"了你的评论",type,relatedId,0,new Date());
            WebSocketSession session=webSocketSessionManager.getSession(receiverId);
            //存入数据库
            notificationMapper.insert(notification);
            NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),type+"了你的文章",relatedId,type,receiverId);
            String s1 = objectMapper.writeValueAsString(notificationDTO);
            //在线就实时发送
            if(session!=null&&session.isOpen())
            {
                session.sendMessage(new TextMessage(s1));
                return Result.ok();
            }
            //处理离线消息
            handleOfflineMessage(notificationDTO);
            return Result.ok();
        } catch (Exception e) {
            log.error("发送消息失败", e);
            return Result.fail("发送错误");
        }
    }
    @Override
    public Result sendComment(Long receiverId, Long relatedId, String content) {
            try{
                Long currentId=SecurityUtils.getCurrentUserId();
                User user = userMapper.selectById(currentId);
                //默认未读
                Notification notification=new Notification(null,receiverId,content,"评论",relatedId,0,new Date());
                WebSocketSession session=webSocketSessionManager.getSession(receiverId);
                //存入数据库
                notificationMapper.insert(notification);
                NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"评论",receiverId);
                String s1 = objectMapper.writeValueAsString(notificationDTO);
                //在线就实时发送
                if(session!=null&&session.isOpen())
                {
                    session.sendMessage(new TextMessage(s1));
                    return Result.ok();
                }
                //处理离线消息
                handleOfflineMessage(notificationDTO);
                return Result.ok();
            }catch (Exception e)
            {
                log.error("评论消息推送失败",e);
                return Result.fail("系统通知失败");
            }
    }

    @Override
    public Result sendgroupAnnouncement(Long roomId, String content) {
        Long currentId = SecurityUtils.getCurrentUserId();
        ChatRoom chatRoom = chatRoomMapper.selectById(roomId);
        User user = userMapper.selectById(currentId);
        Long creatId = chatRoom.getCreatedBy();
        if (!(currentId != null && currentId.equals(creatId))) {
            return Result.fail("只有群主有发送群公告的权限");
        }
        List<Long> memberIds = roomMemberMapper.selectUserIdByRoomId(roomId);
        // 2. 获取群内所有成员ID
        if (memberIds.isEmpty()) {
            return Result.fail("群内无成员");
        }
        // 3. 获取发送者信息（用于公告显示）
        User sender = userMapper.selectById(currentId);
        if (sender == null) {
            return Result.fail("发送者信息不存在");
        }
        try {
            // 4. 遍历成员，逐个发送公告
            for (Long receiverId : memberIds) {
                // 4.1 创建数据库记录（每个成员一条独立记录，方便标记已读）
                Notification notification = new Notification(null, receiverId, content, "群公告", roomId, 0, new Date());
                notificationMapper.insert(notification);
                // 4.2 构建DTO（前端展示用）
                NotificationDTO dto = new NotificationDTO(currentId, user.getUsername(), user.getAvatar(), content, roomId, "评论",receiverId);
                String s = objectMapper.writeValueAsString(dto);
                // 4.3 在线实时推送，离线存储到Redis
                WebSocketSession session = webSocketSessionManager.getSession(receiverId);
                if (session != null && session.isOpen()) {
                    // 在线：实时推送
                    session.sendMessage(new TextMessage(s));
                }
                handleOfflineMessage(dto);
                return Result.ok("群公告发送成功，共通知" + memberIds.size() + "人");
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Result.fail("群公告发布失败");
    }
    /**
     * 获取点赞通知
     */
    public Result getLikeNotification()
    {
        Long receiverId=SecurityUtils.getCurrentUserId();
        List<NotificationDTO> notificationDTOs = notificationMapper.selectLikeNotificationDto(receiverId);
        return Result.ok(notificationDTOs);
    }
    public Result getCommentNotification()
    {
        Long receiverId=SecurityUtils.getCurrentUserId();
        List<NotificationDTO> notificationDTOs = notificationMapper.selectCommentNotificationDto(receiverId);
        return Result.ok(notificationDTOs);
    }
    public Result getMarkNotification()
    {
        Long receiverId=SecurityUtils.getCurrentUserId();
        List<NotificationDTO> notificationDTOs = notificationMapper.selectMarkNotificationDto(receiverId);
        return Result.ok(notificationDTOs);
    }
    /**
     * 处理离线消息，接收者离线时存储到redis
     */
    public void handleOfflineMessage(NotificationDTO notificationDTO) {
        Long receiverId = notificationDTO.getReceiverId();
        // 1. 判断用户在线状态
        String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + receiverId;
        String onlineValue = stringRedisTemplate.opsForValue().get(onlineKey);
        if (onlineValue == null) {
            // 从聊天室成员表查询在线状态
            Integer c = roomMemberMapper.selectisOnlinebyuserId(receiverId);
            onlineValue = String.valueOf(c);
        }
        boolean isOnline = "1".equals(onlineValue);
        // 2. 离线用户：存储DTO到Redis
        if (!isOnline) {
            String offlineListKey = RedisCacheConstants.NOTIFICATION_OFFLINE_PREFIX + notificationDTO.getType() + receiverId;
            stringRedisTemplate.opsForList().leftPush(offlineListKey, JSONUtil.toJsonStr(notificationDTO));
            // 设置过期时间（7天）
            stringRedisTemplate.expire(offlineListKey, 7, TimeUnit.DAYS);
        }
        // 3. 累加未读计数（保持现有逻辑）
        String unreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_TOTAL_PREFIX + receiverId;
        stringRedisTemplate.opsForValue().increment(unreadKey);
        stringRedisTemplate.expire(unreadKey, 7, TimeUnit.DAYS);
    }

    }

