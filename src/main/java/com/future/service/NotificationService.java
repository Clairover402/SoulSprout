package com.future.service;

import com.future.domain.Result;

import java.util.List;

public interface NotificationService {
    /**
     * 通知点赞或收藏
     */
    void sendLike(Long receiverId, Long relatedId,String content);
    /**
     * 通知评论点赞
     */
    void sendMark(Long receiverId, Long relatedId, String type);
    /**
     * 通知用户评论
     * @param receiverId
     * @param relatedId
     * @param content
     */
    void sendComment(Long receiverId,Long relatedId,String content);
    /**
     * 通知心理调查问卷
     */
    void sendQuestionnaire(Long receiverId,Long relatedId,String content);

    /**
     * 公告
     */
    void sendAnnouncement(Long announcementId, String content, List<Long> userIds);
    /**
     * 获取点赞通知
     */
     Result getLikeNotification(int offset, int limit);
     Result getCommentNotification(int offset, int limit);
     Result getMarkNotification(int offset, int limit);
     Result getAllNotification(int offset,int limit);
    /**
     * 获取系统未读通知总数
     */
    Result getUnreadNotification();
}
