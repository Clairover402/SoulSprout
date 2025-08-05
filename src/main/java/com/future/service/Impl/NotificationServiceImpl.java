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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendLike(Long receiverId, Long relatedId,String content) {
        try {
            Long currentId=SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(currentId);
            //默认未读
            Notification notification=new Notification(null,receiverId,content,"点赞",relatedId,0,new Date(),currentId);
            WebSocketSession session=webSocketSessionManager.getSession(receiverId);
            //存入数据库
            notificationMapper.insert(notification);
            NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"点赞",receiverId,notification.getCreatedAt(),notification.getId());
            String s1 = objectMapper.writeValueAsString(notificationDTO);
            //在线就实时发送
            if(session!=null&&session.isOpen())
             {
                 session.sendMessage(new TextMessage(s1));
             }
            //处理离线消息
            handleOfflineMessage(notificationDTO);
        } catch (Exception e) {
            log.error("发送消息失败", e);
            throw new RuntimeException(e);
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendMark(Long receiverId, Long relatedId,String content) {
        try {
            Long currentId=SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(currentId);
            //默认未读
            Notification notification=new Notification(null,receiverId,content,"收藏",relatedId,0,new Date(),currentId);
            WebSocketSession session=webSocketSessionManager.getSession(receiverId);
            //存入数据库
            notificationMapper.insert(notification);
            NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"收藏",receiverId,notification.getCreatedAt(),notification.getId());
            String s1 = objectMapper.writeValueAsString(notificationDTO);
            //在线就实时发送
            if(session!=null&&session.isOpen())
            {
                session.sendMessage(new TextMessage(s1));
            }
            //处理离线消息
            handleOfflineMessage(notificationDTO);
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendComment(Long receiverId, Long relatedId, String content) {
            try{
                Long currentId=SecurityUtils.getCurrentUserId();
                User user = userMapper.selectById(currentId);
                //默认未读
                Notification notification=new Notification(null,receiverId,content,"评论",relatedId,0,new Date(),currentId);
                WebSocketSession session=webSocketSessionManager.getSession(receiverId);
                //存入数据库
                notificationMapper.insert(notification);
                NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"评论",receiverId,notification.getCreatedAt(),notification.getId());
                String s1 = objectMapper.writeValueAsString(notificationDTO);
                //在线就实时发送
                if(session!=null&&session.isOpen())
                {
                    session.sendMessage(new TextMessage(s1));
                }
                //处理离线消息
                handleOfflineMessage(notificationDTO);
            }catch (Exception e)
            {
                log.error("评论消息推送失败",e);
            }
    }
    //心理调查问卷通知
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendQuestionnaire(Long receiverId, Long relatedId,String content) {
        try {
            Long currentId=SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(currentId);
            //默认未读
            Notification notification=new Notification(null,receiverId,content,"问卷系统",relatedId,0,new Date(),currentId);
            WebSocketSession session=webSocketSessionManager.getSession(receiverId);
            //存入数据库
            notificationMapper.insert(notification);
            NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"问卷系统",receiverId,notification.getCreatedAt(),notification.getId());
            String s1 = objectMapper.writeValueAsString(notificationDTO);
            //在线就实时发送
            if(session!=null&&session.isOpen())
            {
                session.sendMessage(new TextMessage(s1));
            }
            //处理离线消息
            handleOfflineMessage(notificationDTO);
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendAnnouncement(Long announcementId, String content,List<Long>userIds) {
        Long currentId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(currentId);
        try {
            // 4. 遍历成员，逐个发送公告
            for (Long userId : userIds) {
                // 4.1 创建数据库记录（每个成员一条独立记录，方便标记已读）
                Notification notification = new Notification(null, userId, content, "公告", announcementId, 0, new Date(), currentId);
                notificationMapper.insert(notification);
                // 4.2 构建DTO（前端展示用）
                NotificationDTO dto = new NotificationDTO(currentId, user.getUsername(), user.getAvatar(), content, announcementId, "公告",
                        userId,notification.getCreatedAt(),notification.getId());
                String s = objectMapper.writeValueAsString(dto);
                // 4.3 在线实时推送，离线存储到Redis
                WebSocketSession session = webSocketSessionManager.getSession(userId);
                if (session != null && session.isOpen()) {
                    // 在线：实时推送
                    session.sendMessage(new TextMessage(s));
                }
                handleOfflineMessage(dto);
            }
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }
    /**
     * 获取点赞通知
     */
    public Result getLikeNotification(int offset, int limit) {
        Long receiverId = SecurityUtils.getCurrentUserId();
        String notificationType = "点赞";
        String offlineListKey = RedisCacheConstants.NOTIFICATION_OFFLINE_PREFIX + notificationType + receiverId;
        List<NotificationDTO> finalResult = new ArrayList<>();

        // 1. 先从Redis查询所有离线点赞消息（全量获取，避免分页删除导致数据丢失）
        List<String> messageJsonList = stringRedisTemplate.opsForList().range(offlineListKey, 0, -1);
        List<NotificationDTO> redisNotifications = new ArrayList<>();
        if (messageJsonList != null && !messageJsonList.isEmpty()) {
            for (String messageJson : messageJsonList) {
                NotificationDTO dto = JSONUtil.toBean(messageJson, NotificationDTO.class);
                redisNotifications.add(dto);
            }
        }

        // 2. 计算数据库查询的偏移量和数量（基于Redis消息总数调整）
        int redisSize = redisNotifications.size();
        int dbOffset = Math.max(0, offset - redisSize); // 若offset在Redis范围内，数据库从0开始查
        int dbLimit = Math.max(0, limit - Math.min(redisSize - offset, limit)); // 计算需要从数据库补充的数量

        // 3. 从数据库查询点赞通知（包括已读和历史消息）
        List<NotificationDTO> dbNotifications = new ArrayList<>();
        if (dbLimit > 0) {
            dbNotifications = notificationMapper.selectLikeNotificationDto(receiverId, dbOffset, dbLimit);
        }

        // 4. 合并消息并按时间倒序排序（确保最新消息在前）
        finalResult.addAll(redisNotifications);
        finalResult.addAll(dbNotifications);

        // 去重（按通知ID，避免Redis和数据库重复存储）
        finalResult = finalResult.stream()
                .collect(Collectors.toMap(
                        NotificationDTO::getNotificationId,
                        Function.identity(),
                        (v1, v2) -> v1 // 重复时保留先出现的（通常是Redis中的未读消息）
                ))
                .values().stream()
                .sorted((d1, d2) -> d2.getCreatedAt().compareTo(d1.getCreatedAt()))
                .collect(Collectors.toList());

        // 5. 截取当前分页的结果
        int start = Math.min(offset, finalResult.size());
        int end = Math.min(offset + limit, finalResult.size());
        if (start < end) {
            finalResult = finalResult.subList(start, end);
        } else {
            finalResult = new ArrayList<>();
        }

        // 6. 处理Redis离线消息和未读计数（全部读取后再删除，仅删除当前类型的计数）
        if (!redisNotifications.isEmpty()) {
            // 删除Redis中的离线消息（已合并到结果中，避免重复读取）
            stringRedisTemplate.delete(offlineListKey);

            // 只减少当前类型的未读计数，而非清零所有类型
            String unreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_TOTAL_PREFIX + receiverId;
            String typeUnreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_PREFIX + notificationType + receiverId;

            // 减少总未读计数
            stringRedisTemplate.opsForValue().decrement(unreadKey, redisNotifications.size());
            // 清除当前类型的未读计数
            stringRedisTemplate.delete(typeUnreadKey);
        }

        return Result.ok(finalResult);
    }
    public Result getCommentNotification(int offset, int limit) {
        Long receiverId = SecurityUtils.getCurrentUserId();
        String notificationType = "评论";
        String offlineListKey = RedisCacheConstants.NOTIFICATION_OFFLINE_PREFIX + notificationType + receiverId;
        List<NotificationDTO> finalResult = new ArrayList<>();

        // 1. 先从Redis查询所有离线点赞消息（全量获取，避免分页删除导致数据丢失）
        List<String> messageJsonList = stringRedisTemplate.opsForList().range(offlineListKey, 0, -1);
        List<NotificationDTO> redisNotifications = new ArrayList<>();
        if (messageJsonList != null && !messageJsonList.isEmpty()) {
            for (String messageJson : messageJsonList) {
                NotificationDTO dto = JSONUtil.toBean(messageJson, NotificationDTO.class);
                redisNotifications.add(dto);
            }
        }

        // 2. 计算数据库查询的偏移量和数量（基于Redis消息总数调整）
        int redisSize = redisNotifications.size();
        int dbOffset = Math.max(0, offset - redisSize); // 若offset在Redis范围内，数据库从0开始查
        int dbLimit = Math.max(0, limit - Math.min(redisSize - offset, limit)); // 计算需要从数据库补充的数量

        // 3. 从数据库查询点赞通知（包括已读和历史消息）
        List<NotificationDTO> dbNotifications = new ArrayList<>();
        if (dbLimit > 0) {
            dbNotifications = notificationMapper.selectLikeNotificationDto(receiverId, dbOffset, dbLimit);
        }

        // 4. 合并消息并按时间倒序排序（确保最新消息在前）
        finalResult.addAll(redisNotifications);
        finalResult.addAll(dbNotifications);

        // 去重（按通知ID，避免Redis和数据库重复存储）
        finalResult = finalResult.stream()
                .collect(Collectors.toMap(
                        NotificationDTO::getNotificationId,
                        Function.identity(),
                        (v1, v2) -> v1 // 重复时保留先出现的（通常是Redis中的未读消息）
                ))
                .values().stream()
                .sorted((d1, d2) -> d2.getCreatedAt().compareTo(d1.getCreatedAt()))
                .collect(Collectors.toList());

        // 5. 截取当前分页的结果
        int start = Math.min(offset, finalResult.size());
        int end = Math.min(offset + limit, finalResult.size());
        if (start < end) {
            finalResult = finalResult.subList(start, end);
        } else {
            finalResult = new ArrayList<>();
        }

        // 6. 处理Redis离线消息和未读计数（全部读取后再删除，仅删除当前类型的计数）
        if (!redisNotifications.isEmpty()) {
            // 删除Redis中的离线消息（已合并到结果中，避免重复读取）
            stringRedisTemplate.delete(offlineListKey);

            // 只减少当前类型的未读计数，而非清零所有类型
            String unreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_TOTAL_PREFIX + receiverId;
            String typeUnreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_PREFIX + notificationType + receiverId;

            // 减少总未读计数
            stringRedisTemplate.opsForValue().decrement(unreadKey, redisNotifications.size());
            // 清除当前类型的未读计数
            stringRedisTemplate.delete(typeUnreadKey);
        }

        return Result.ok(finalResult);
    }
    public Result getMarkNotification(int offset, int limit) {
        Long receiverId = SecurityUtils.getCurrentUserId();
        String notificationType = "收藏";
        String offlineListKey = RedisCacheConstants.NOTIFICATION_OFFLINE_PREFIX + notificationType + receiverId;
        List<NotificationDTO> finalResult = new ArrayList<>();

        // 1. 先从Redis查询所有离线点赞消息（全量获取，避免分页删除导致数据丢失）
        List<String> messageJsonList = stringRedisTemplate.opsForList().range(offlineListKey, 0, -1);
        List<NotificationDTO> redisNotifications = new ArrayList<>();
        if (messageJsonList != null && !messageJsonList.isEmpty()) {
            for (String messageJson : messageJsonList) {
                NotificationDTO dto = JSONUtil.toBean(messageJson, NotificationDTO.class);
                redisNotifications.add(dto);
            }
        }

        // 2. 计算数据库查询的偏移量和数量（基于Redis消息总数调整）
        int redisSize = redisNotifications.size();
        int dbOffset = Math.max(0, offset - redisSize); // 若offset在Redis范围内，数据库从0开始查
        int dbLimit = Math.max(0, limit - Math.min(redisSize - offset, limit)); // 计算需要从数据库补充的数量

        // 3. 从数据库查询点赞通知（包括已读和历史消息）
        List<NotificationDTO> dbNotifications = new ArrayList<>();
        if (dbLimit > 0) {
            dbNotifications = notificationMapper.selectLikeNotificationDto(receiverId, dbOffset, dbLimit);
        }

        // 4. 合并消息并按时间倒序排序（确保最新消息在前）
        finalResult.addAll(redisNotifications);
        finalResult.addAll(dbNotifications);

        // 去重（按通知ID，避免Redis和数据库重复存储）
        finalResult = finalResult.stream()
                .collect(Collectors.toMap(
                        NotificationDTO::getNotificationId,
                        Function.identity(),
                        (v1, v2) -> v1 // 重复时保留先出现的（通常是Redis中的未读消息）
                ))
                .values().stream()
                .sorted((d1, d2) -> d2.getCreatedAt().compareTo(d1.getCreatedAt()))
                .collect(Collectors.toList());

        // 5. 截取当前分页的结果
        int start = Math.min(offset, finalResult.size());
        int end = Math.min(offset + limit, finalResult.size());
        if (start < end) {
            finalResult = finalResult.subList(start, end);
        } else {
            finalResult = new ArrayList<>();
        }

        // 6. 处理Redis离线消息和未读计数（全部读取后再删除，仅删除当前类型的计数）
        if (!redisNotifications.isEmpty()) {
            // 删除Redis中的离线消息（已合并到结果中，避免重复读取）
            stringRedisTemplate.delete(offlineListKey);

            // 只减少当前类型的未读计数，而非清零所有类型
            String unreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_TOTAL_PREFIX + receiverId;
            String typeUnreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_PREFIX + notificationType + receiverId;

            // 减少总未读计数
            stringRedisTemplate.opsForValue().decrement(unreadKey, redisNotifications.size());
            // 清除当前类型的未读计数
            stringRedisTemplate.delete(typeUnreadKey);
        }

        return Result.ok(finalResult);
    }

    @Override
    public Result getAllNotification(int offset, int limit) {
        Long receiverId = SecurityUtils.getCurrentUserId();
        String offlineListKey = RedisCacheConstants.NOTIFICATION_OFFLINE_PREFIX + "*" + receiverId;
        List<NotificationDTO> finalResult = new ArrayList<>();

        // 1. 先从Redis查询离线消息
        List<String> messageJsonList = stringRedisTemplate.opsForList().range(offlineListKey, 0, -1); // 先全量获取Redis中的离线消息
        List<NotificationDTO> redisNotifications = new ArrayList<>();
        if (messageJsonList != null && !messageJsonList.isEmpty()) {
            for (String messageJson : messageJsonList) {
                NotificationDTO dto = JSONUtil.toBean(messageJson, NotificationDTO.class);
                redisNotifications.add(dto);
            }
        }

        // 2. 计算需要从数据库查询的实际偏移量（减去Redis中已包含的消息数量）
        int redisSize = redisNotifications.size();
        int dbOffset = Math.max(0, offset - redisSize); // 如果offset在Redis消息范围内，数据库从0开始查
        int dbLimit = Math.max(0, limit - Math.min(redisSize - offset, limit)); // 计算数据库需要补充的数量

        // 3. 从数据库查询历史消息
        List<NotificationDTO> dbNotifications = new ArrayList<>();
        if (dbLimit > 0) {
            dbNotifications = notificationMapper.selectAllNotificationDto(receiverId, dbOffset, dbLimit);
        }

        // 4. 合并Redis和数据库的消息（按时间倒序，避免重复）
        finalResult.addAll(redisNotifications);
        finalResult.addAll(dbNotifications);
        // 去重（如果有重复存储的消息，比如Redis和DB都有）
        finalResult = finalResult.stream()
                .collect(Collectors.toMap(NotificationDTO::getNotificationId, Function.identity(), (v1, v2) -> v1))
                .values().stream()
                .sorted((d1, d2) -> d2.getCreatedAt().compareTo(d1.getCreatedAt())) // 按创建时间倒序
                .collect(Collectors.toList());

        // 5. 截取当前分页需要的部分（offset到offset+limit）
        if (finalResult.size() > offset) {
            finalResult = finalResult.subList(offset, Math.min(offset + limit, finalResult.size()));
        } else {
            finalResult = new ArrayList<>();
        }

        // 6. 清理Redis中的离线消息（全部读取后再删除，避免分页丢失）
        if (!redisNotifications.isEmpty()) {
            stringRedisTemplate.delete(offlineListKey);
            stringRedisTemplate.delete(RedisCacheConstants.NOTIFICATION_UNREAD_TOTAL_PREFIX + receiverId);
        }

        return Result.ok(finalResult);
    }

    @Override
    public Result getUnreadNotification() {
        Long userId = SecurityUtils.getCurrentUserId();
        String unreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_TOTAL_PREFIX + userId;

        // 1. 先从Redis查询
        String redisUnreadCount = stringRedisTemplate.opsForValue().get(unreadKey);

        if (redisUnreadCount != null) {
            // 2. Redis中有值，直接返回（无论是否为0，都是最新计数）
            return Result.ok(Integer.parseInt(redisUnreadCount));
        } else {
            // 3. Redis中无值,，从数据库查询
            int dbUnreadCount = notificationMapper.countunreadNotification(userId); // 注意方法名驼峰规范

            stringRedisTemplate.opsForValue().set(unreadKey, String.valueOf(dbUnreadCount), 1, TimeUnit.HOURS);

            return Result.ok(dbUnreadCount);
        }
    }

    /**
     * 处理离线消息，接收者离线时存储到redis
     */
    public void handleOfflineMessage(NotificationDTO notificationDTO) {
        Long receiverId = notificationDTO.getReceiverId();
        String notificationType = notificationDTO.getType(); // 获取消息类型

        // 1. 判断用户在线状态
        String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + receiverId;
        String onlineValue = stringRedisTemplate.opsForValue().get(onlineKey);

        if (onlineValue == null) {
            // 从聊天室成员表查询在线状态
            Integer onlineStatus = roomMemberMapper.selectisOnlinebyuserId(receiverId);
            onlineValue = String.valueOf(onlineStatus != null ? onlineStatus : 0);
        }

        boolean isOnline = "1".equals(onlineValue);

        // 2. 离线用户：存储DTO到Redis
        if (!isOnline) {
            String offlineListKey = RedisCacheConstants.NOTIFICATION_OFFLINE_PREFIX + notificationType + receiverId;
            stringRedisTemplate.opsForList().leftPush(offlineListKey, JSONUtil.toJsonStr(notificationDTO));
            // 设置过期时间（7天）
            stringRedisTemplate.expire(offlineListKey, 7, TimeUnit.DAYS);
        }

        // 3. 累加未读计数
        // 3.1 总未读计数（原有逻辑）
        String totalUnreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_TOTAL_PREFIX + receiverId;
        stringRedisTemplate.opsForValue().increment(totalUnreadKey);
        stringRedisTemplate.expire(totalUnreadKey, 7, TimeUnit.DAYS);

        // 3.2 按类型的未读计数
        String typeUnreadKey = RedisCacheConstants.NOTIFICATION_UNREAD_PREFIX + notificationType + receiverId;
        stringRedisTemplate.opsForValue().increment(typeUnreadKey);
        stringRedisTemplate.expire(typeUnreadKey, 7, TimeUnit.DAYS);
    }

    }

