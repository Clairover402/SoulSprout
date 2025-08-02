package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    ChatMessage selectByRoomIdAndMessageId(@Param("roomId") long roomId, @Param("Id") long Id);

    List<ChatMessage> selectByRoomId(Long roomId);

    void batchUpdateIsRead(@Param("ids") List<Long> ids, @Param("isRead") Integer isRead);
    List<Long> selectUnreadMessageIds(@Param("userId") Long userId, @Param("roomId") Long roomId);


}
