package com.future.service;

import com.future.domain.Result;

public interface NotificationService {
    /**
     * 通知点赞或收藏
     */
    Result sendLikeorMark(Long receiverId, Long relatedId, String type);
    /**
     * 通知评论点赞
     */
    Result sendcommentLike(Long receiverId, Long relatedId, String type);
    /**
     * 通知用户评论
     * @param receiverId
     * @param relatedId
     * @param content
     */
    Result sendComment(Long receiverId,Long relatedId,String content);

    /**
     * 群公告
     * @param roomId
     * @param content
     */
    Result sendgroupAnnouncement(Long roomId,String content);
    /**
     * 获取点赞通知
     */
    public Result getLikeNotification();
    public Result getCommentNotification();
    public Result getMarkNotification();
}
