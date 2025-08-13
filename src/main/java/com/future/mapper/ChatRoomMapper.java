package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.ChatRoom;
import com.future.domain.Class;
import com.future.domain.DTO.ChatListDTO;
import com.future.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatRoomMapper extends BaseMapper<ChatRoom> {
    @Select("<script>" +
            "SELECT cr.id FROM chat_room cr " +
            "JOIN chat_room_member crm ON cr.id = crm.chat_room_id " +
            "WHERE cr.room_type = '1' " +
            "AND crm.user_id IN (#{userIdA}, #{userIdB}) " +
            "GROUP BY cr.id " +
            "HAVING COUNT(DISTINCT crm.user_id) = 2" +
            "</script>")
    Long getPrivateChatRoomBymember(@Param("userIdA")Long userIdA, @Param("userIdB")Long userIdB);
    List<ChatListDTO> selectAllChatList(@Param("currentUserId") Long currentUserId);
    ChatListDTO selectChatDTO(@Param("chatRoomId")Long chatRoomId,
                                    @Param("currentUserId")Long currentUserId);
    List<Class> classListByteacherId(@Param("teacherId")Long teacherId);
    String selectClassName(@Param("classId")Long classId);
    List<Integer> selectUserRole(@Param("userId")Long userId);
    List<User> selectpsychologistUsers();
}
