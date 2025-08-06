package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.DTO.NotificationDTO;
import com.future.domain.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
    List<NotificationDTO> selectLikeNotificationDto( @Param("receiverId") Long receiverId,
                                                     @Param("offset") int offset,
                                                     @Param("limit") int limit);
    List<NotificationDTO> selectCommentNotificationDto( @Param("receiverId") Long receiverId,
                                                        @Param("offset") int offset,
                                                        @Param("limit") int limit);

    List<NotificationDTO> selectMarkNotificationDto( @Param("receiverId") Long receiverId,
                                                     @Param("offset") int offset,
                                                     @Param("limit") int limit);
    List<NotificationDTO> selectAllNotificationDto( @Param("receiverId") Long receiverId,
                                                     @Param("offset") int offset,
                                                     @Param("limit") int limit);
    Integer countunreadNotification(Long receiverId);
    void batchUpdateIsRead(@Param("ids") List<Long> notificationIds);
    Integer selectCounts(@Param("type")String type,@Param("receiverId")Long receiverId);
}
