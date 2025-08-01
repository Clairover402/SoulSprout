package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.DTO.MembersDTO;
import com.future.domain.DTO.NotificationDTO;
import com.future.domain.Notification;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
    List<NotificationDTO> selectLikeNotificationDto(Long receiverId);
    List<NotificationDTO> selectCommentNotificationDto(Long receiverId);

    List<NotificationDTO> selectMarkNotificationDto(Long receiverId);
}
