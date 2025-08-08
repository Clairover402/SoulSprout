package com.future.service.Impl;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.future.WebSocket.WebSocketSessionManager;
import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.NotificationDTO;
import com.future.domain.DTO.PageDTO;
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
           /* NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"点赞",receiverId,notification.getCreatedAt(),notification.getId());
            String s1 = objectMapper.writeValueAsString(notificationDTO);
            //在线就实时发送
            if(session!=null&&session.isOpen())
             {
                 session.sendMessage(new TextMessage(s1));
             }*/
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
            /*NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"收藏",receiverId,notification.getCreatedAt(),notification.getId());
            String s1 = objectMapper.writeValueAsString(notificationDTO);
            //在线就实时发送
            if(session!=null&&session.isOpen())
            {
                session.sendMessage(new TextMessage(s1));
            }*/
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
                /*NotificationDTO notificationDTO=new NotificationDTO(currentId,user.getUsername(),user.getAvatar(),content,relatedId,"评论",receiverId,notification.getCreatedAt(),notification.getId());
                String s1 = objectMapper.writeValueAsString(notificationDTO);
                //在线就实时发送
                if(session!=null&&session.isOpen())
                {
                    session.sendMessage(new TextMessage(s1));
                }*/
            }catch (Exception e)
            {
                log.error("评论消息推送失败",e);
            }
    }
    //心理调查问卷通知
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendQuestionnaire(List<Long> receiverIds, Long relatedId,String content) {
        try {
            Long currentId=SecurityUtils.getCurrentUserId();
            User user = userMapper.selectById(currentId);
            for(Long receiverId:receiverIds) {
                //默认未读
                Notification notification = new Notification(null, receiverId, content, "问卷系统", relatedId, 0, new Date(), currentId);
                WebSocketSession session = webSocketSessionManager.getSession(receiverId);
                //存入数据库
                notificationMapper.insert(notification);
               /* NotificationDTO notificationDTO = new NotificationDTO(currentId, user.getUsername(), user.getAvatar(), content, relatedId, "问卷系统", receiverId, notification.getCreatedAt(), notification.getId());
                String s1 = objectMapper.writeValueAsString(notificationDTO);
                //在线就实时发送
                if (session != null && session.isOpen()) {
                    session.sendMessage(new TextMessage(s1));
                }*/
            }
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
               /* NotificationDTO dto = new NotificationDTO(currentId, user.getUsername(), user.getAvatar(), content, announcementId, "公告",
                        userId,notification.getCreatedAt(),notification.getId());
                String s = objectMapper.writeValueAsString(dto);
                // 4.3 在线实时推送，离线存储到Redis
                WebSocketSession session = webSocketSessionManager.getSession(userId);
                if (session != null && session.isOpen()) {
                    // 在线：实时推送
                    session.sendMessage(new TextMessage(s));
                }*/
            }
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }
    /**
     * 获取点赞通知
     */
    @Override
    public Result getLikeNotification(Integer pageNum, Integer pageSize) {
        if(pageNum<1) pageNum=1;
        if(pageSize<1)pageSize=10;
        Long receiverId = SecurityUtils.getCurrentUserId();
        if(receiverId==null)
        {
            return Result.fail("请先登录");
        }

        int offset = (pageNum - 1) * pageSize;
        List<NotificationDTO> notificationDTOS = notificationMapper.selectLikeNotificationDto(receiverId, offset, pageSize);
        //总条数
        Long total = notificationMapper.countNotification(receiverId, "点赞");
        //总页数
        Long totalPage = (total + pageSize - 1) / pageSize;
        PageDTO<NotificationDTO> pageDTO = new PageDTO<>();
        pageDTO.setRows(notificationDTOS)    // 当前页数据
                .setTotal(total)              // 总条数
                .setTotalPage(totalPage);     // 总页数
        QueryWrapper<Notification> queryWrapper=new QueryWrapper<>();
        //把消息设置为已读
        queryWrapper.select("id")
                .eq("user_id", receiverId)
                .eq("notification_type", "点赞")
                .eq("is_read", 0);

// 查询符合条件的所有通知ID
        List<Long> ids = notificationMapper.selectList(queryWrapper)
                .stream()
                .map(Notification::getId)
                .collect(Collectors.toList());
        if(!ids.isEmpty()) {
            notificationMapper.batchUpdateIsRead(ids);
        }
        return Result.ok(pageDTO);

    }
    @Override
    public Result getCommentNotification(Integer pageNum, Integer pageSize) {
        if(pageNum<1) pageNum=1;
        if(pageSize<1)pageSize=10;
        Long receiverId = SecurityUtils.getCurrentUserId();
        if(receiverId==null)
        {
            return Result.fail("请先登录");
        }

        int offset = (pageNum - 1) * pageSize;
        List<NotificationDTO> notificationDTOS = notificationMapper.selectCommentNotificationDto(receiverId, offset, pageSize);
        //总条数
        Long total = notificationMapper.countNotification(receiverId, "评论");
        //总页数
        Long totalPage = (total + pageSize - 1) / pageSize;
        PageDTO<NotificationDTO> pageDTO = new PageDTO<>();
        pageDTO.setRows(notificationDTOS)    // 当前页数据
                .setTotal(total)              // 总条数
                .setTotalPage(totalPage);     // 总页数
        QueryWrapper<Notification> queryWrapper=new QueryWrapper<>();
        //把消息设置为已读
        queryWrapper.select("id")
                .eq("user_id", receiverId)
                .eq("notification_type", "评论")
                .eq("is_read", 0);

// 查询符合条件的所有通知ID
        List<Long> ids = notificationMapper.selectList(queryWrapper)
                .stream()
                .map(Notification::getId)
                .collect(Collectors.toList());
        if(!ids.isEmpty()) {
            notificationMapper.batchUpdateIsRead(ids);
        }
        return Result.ok(pageDTO);

    }
    @Override
    public Result getMarkNotification(Integer pageNum, Integer pageSize) {
        if(pageNum<1) pageNum=1;
        if(pageSize<1)pageSize=10;
        Long receiverId = SecurityUtils.getCurrentUserId();
        if(receiverId==null)
        {
            return Result.fail("请先登录");
        }

        int offset = (pageNum - 1) * pageSize;
        List<NotificationDTO> notificationDTOS = notificationMapper.selectMarkNotificationDto(receiverId, offset, pageSize);
        //总条数
        Long total = notificationMapper.countNotification(receiverId, "收藏");
        //总页数
        Long totalPage = (total + pageSize - 1) / pageSize;
        PageDTO<NotificationDTO> pageDTO = new PageDTO<>();
        pageDTO.setRows(notificationDTOS)    // 当前页数据
                .setTotal(total)              // 总条数
                .setTotalPage(totalPage);     // 总页数
        QueryWrapper<Notification> queryWrapper=new QueryWrapper<>();
        //把消息设置为已读
        queryWrapper.select("id")
                .eq("user_id", receiverId)
                .eq("notification_type", "收藏")
                .eq("is_read", 0);

// 查询符合条件的所有通知ID
        List<Long> ids = notificationMapper.selectList(queryWrapper)
                .stream()
                .map(Notification::getId)
                .collect(Collectors.toList());
        if(!ids.isEmpty()) {
            notificationMapper.batchUpdateIsRead(ids);
        }
        return Result.ok(pageDTO);

    }
//获取调查问卷通知
    @Override
public Result getQuestionNotification(Integer pageNum, Integer pageSize) {
    if(pageNum<1) pageNum=1;
    if(pageSize<1)pageSize=10;
    Long receiverId = SecurityUtils.getCurrentUserId();
    if(receiverId==null)
    {
        return Result.fail("请先登录");
    }

    int offset = (pageNum - 1) * pageSize;
    List<NotificationDTO> notificationDTOS = notificationMapper.selectQuestionNotificationDto(receiverId, offset, pageSize);
    //总条数
    Long total = notificationMapper.countNotification(receiverId, "问卷系统");
    //总页数
    Long totalPage = (total + pageSize - 1) / pageSize;
    PageDTO<NotificationDTO> pageDTO = new PageDTO<>();
    pageDTO.setRows(notificationDTOS)    // 当前页数据
            .setTotal(total)              // 总条数
            .setTotalPage(totalPage);     // 总页数
    QueryWrapper<Notification> queryWrapper=new QueryWrapper<>();
    //把消息设置为已读
    queryWrapper.select("id")
            .eq("user_id", receiverId)
            .eq("notification_type", "问卷系统")
            .eq("is_read", 0);

// 查询符合条件的所有通知ID
    List<Long> ids = notificationMapper.selectList(queryWrapper)
            .stream()
            .map(Notification::getId)
            .collect(Collectors.toList());
    if(!ids.isEmpty()) {
        notificationMapper.batchUpdateIsRead(ids);
    }
    return Result.ok(pageDTO);

}
    @Override
    public Result getUnreadLike() {
        Long userId = SecurityUtils.getCurrentUserId();
        String notificationType = "点赞";
        Integer unreadCount = notificationMapper.selectCounts(notificationType, userId);
        return Result.ok(unreadCount != null ? unreadCount : 0);
    }

    @Override
    public Result getUnreadComment() {
        Long userId = SecurityUtils.getCurrentUserId();
        String notificationType = "评论";
        Integer unreadCount = notificationMapper.selectCounts(notificationType, userId);
        return Result.ok(unreadCount != null ? unreadCount : 0);
    }

    @Override
    public Result getUnreadMark() {
        Long userId = SecurityUtils.getCurrentUserId();
        String notificationType = "收藏";
        Integer unreadCount = notificationMapper.selectCounts(notificationType, userId);
        return Result.ok(unreadCount != null ? unreadCount : 0);
    }

    @Override
    public Result getUnreadQuestion()
    {
        Long userId = SecurityUtils.getCurrentUserId();
        String notificationType = "问卷系统";
        Integer unreadCount = notificationMapper.selectCounts(notificationType, userId);
        return Result.ok(unreadCount != null ? unreadCount : 0);
    }
    }



