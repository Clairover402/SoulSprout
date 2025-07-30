package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.ChatRoomMember;
import com.future.domain.DTO.MembersDTO;
import com.future.domain.User;
import org.apache.ibatis.annotations.*;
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
    @Select("SELECT " +
            "u.avatar AS avatar, " +
            "u.username AS username, " +
            "crm.user_id AS userId, " +
            "crm.is_online AS isOnline, " +  // 补充逗号
            "crm.chat_room_id AS chatRoomId, " +  // 补充逗号
            "crm.joined_at AS joinedAt " +  // 补充逗号和空格
            "FROM chat_room_member crm " +
            "INNER JOIN user u ON u.id = crm.user_id " +  // 建议添加空格增强可读性
            "WHERE crm.chat_room_id = #{roomId}")
    List<MembersDTO> selectRoomMemberDTOs(Long roomId);
    @Update({"<script>",
            "UPDATE chat_room_member",
            "SET is_online = CASE",
            "<foreach collection='list' item='item' index='index'>",
            "WHEN id = #{item.id} THEN #{item.isOnline}",
            "</foreach>",
            "END",
            "WHERE id IN",
            "<foreach collection='list' item='item' index='index' open='(' separator=',' close=')'>",
            "#{item.id}",
            "</foreach>",
            "</script>"})
    int batchUpdateIsOnline(@Param("list") List<ChatRoomMember> members);
}
