package com.future.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户关注表实体类
 * 对应数据库表：follow
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("follow")
public class Follow {
    /**
     * 关注记录ID
     */
    private Long id;

    /**
     * 关注者ID（主动关注的用户）
     */
    private Long userId;

    /**
     * 被关注者ID（被关注的用户）
     */
    private Long followedUserId;

    /**
     * 关注时间
     */
    private LocalDateTime createdAt;
}