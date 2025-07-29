package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.ChatRoomMember;
import com.future.domain.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.security.core.parameters.P;

import java.util.List;

@Mapper
public interface ChatRoomMemberMapper extends BaseMapper<ChatRoomMember> {
    @Select("SELECT COUNT(user_id) FROM chat_room_member WHERE chat_room_id = #{chatRoomId}")
    int countMembersByRoomId(@Param("chatRoomId") Long chatRoomId);
    @Select("select u.* " +
            "from user u " +
            "join chat_room_member crmon"+
             "on u.id=crm.user_id"+
            "where crm.chat_room_id=#{roomId}" )
    List<User> selectUsersByRoomId(@Param("roomId")Long roomId);
    @Select("SELECT user_id from chat_room_member WHERE chat_room_id = #{roomId}")
    List<Long> selectUserIdByRoomId(@Param("roomId")Long roomId);

    @Select("select user_id from user_class where class_id=#{classId}")
    List<Long>selectUserIdByClassId(@Param("classId")Long classId);
    /**
     * 2. 批量插入聊天室成员
     */
    @Insert({
            "<script>",
            "INSERT INTO chat_room_member (chat_room_id, user_id, is_online, joined_at) VALUES ",
            "<foreach collection='list' item='item' separator=','>",
            "(#{roomId}, #{item}, 0, NOW())",
            "</foreach>",
            "</script>"
    })
    void batchInsert(@Param("roomId") Long roomId, @Param("list") List<Long> userIdList);
    @Select("select * from chat_room_member where chat_room_id=#{chatRoomId}")
    List<ChatRoomMember> selectMembersByRoomId(Long chatRoomId);
}
