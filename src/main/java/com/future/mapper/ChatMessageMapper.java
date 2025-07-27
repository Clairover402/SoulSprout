package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    @Select("select *from chat_message where chat_room_id=#{roomId} and id=#{Id}")
    ChatMessage selectByRoomIdAndMessageId(@Param("roomId")long roomId,@Param("Id") long Id);
    @Select("select * from chat_message where chat_room_id=#{roomId}")
    List<ChatMessage> selectByRoomId(Long roomId);

}
