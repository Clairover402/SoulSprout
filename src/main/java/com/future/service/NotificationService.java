package com.future.service;

import com.future.domain.Result;

public interface NotificationService {
    /**
     * 通知点赞或收藏
     */
    void sendLikeorMark(Long receiverId, Long relatedId, String type);
    /**
     * 通知评论点赞
     */
    void sendcommentLike(Long receiverId, Long relatedId, String type);
    /**
     * 通知用户评论
     * @param receiverId
     * @param relatedId
     * @param content
     */
    void sendComment(Long receiverId,Long relatedId,String content);

    /**
     * 群公告
     * @param roomId
     * @param content
     */
    Result sendgroupAnnouncement(Long roomId,String content);
    /**
     * 获取点赞通知
     */
    public Result getLikeNotification(int offset, int limit);
    public Result getCommentNotification(int offset, int limit);
    public Result getMarkNotification(int offset, int limit);
}
