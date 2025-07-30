package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.ChatMessage;
import com.future.domain.DTO.MembersDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    @Select("select *from chat_message where chat_room_id=#{roomId} and id=#{Id}")
    ChatMessage selectByRoomIdAndMessageId(@Param("roomId") long roomId, @Param("Id") long Id);

    @Select("select * from chat_message where chat_room_id=#{roomId}")
    List<ChatMessage> selectByRoomId(Long roomId);

    @Update("<script>" +
            "update chat_message " +
            "set is_read = #{isRead} " +
            "where id in " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    void batchUpdateIsRead(@Param("ids") List<Long> ids, @Param("isRead") Integer isRead);
    @Select("SELECT id FROM chat_message " +
            "WHERE chat_room_id = #{roomId} " +
            "AND receiver_id = #{userId} " +
            "AND is_read = 0")
    List<Long> selectUnreadMessageIds(@Param("userId") Long userId, @Param("roomId") Long roomId);


}
