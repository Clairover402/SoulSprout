package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.allUtils.constants.RedisCacheConstants;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.MembersDTO;
import com.future.domain.DTO.PageDTO;
import com.future.domain.DTO.PeopleDTO;
import com.future.mapper.ChatRoomMapper;
import com.future.mapper.ChatRoomMemberMapper;
import com.future.mapper.UserMapper;
import com.future.service.ChatMemberService;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ChatMemberServiceImpl implements ChatMemberService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ChatRoomMapper chatRoomMapper;
    @Autowired
    private ChatRoomMemberMapper roomMemberMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public void saveChatRoomMember(Long roomId, List<Long> userIds) {
            try {
                // 1. 批量插入数据库（默认离线状态）
                roomMemberMapper.batchInsert(roomId,userIds);
                // 2. 更新Redis缓存（聊天室成员列表）
                String memberKey = RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX + roomId;
                stringRedisTemplate.delete(memberKey); // 先删除旧缓存
                userIds.forEach(userId -> stringRedisTemplate.opsForSet().add(memberKey, userId.toString()));
                stringRedisTemplate.expire(memberKey, RedisCacheConstants.CACHE_NORMAL_TTL, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.error("保存聊天室成员失败", e);
            }
        }

    @Override
    public Result getRoomMembers(Long roomId) {
        try {
            // 1. 校验当前用户是否在该房间
            Long userId = SecurityUtils.getCurrentUserId();
            if (!checkUserInRoom(userId, roomId)) {
                return Result.fail("无权查看该聊天室成员");
            }

            // 2. 从数据库查询成员
            List<MembersDTO> memberDTOs = roomMemberMapper.selectRoomMemberDTOs(roomId);
            if (memberDTOs.isEmpty()) {
                return Result.ok(Collections.emptyList());
            }
            // 补充在线状态（从Redis获取最新状态）
            memberDTOs.forEach(dto -> {
                String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + dto.getUserId();
                String redisStatus = stringRedisTemplate.opsForValue().get(onlineKey);
                // 如果Redis中有最新状态，则更新DTO中的isOnline
                if (redisStatus != null) {
                    dto.setIsOnline(Integer.parseInt(redisStatus));
                }
            });
            return Result.ok(memberDTOs);
        } catch (Exception e) {
            log.error("获取聊天室成员失败", e);
            return Result.fail("获取聊天室成员失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result addRoomMember(Long roomId, List<Long> userIds) {
        try {
            ChatRoom chatRoom = chatRoomMapper.selectById(roomId);
            if (chatRoom == null) {
                return Result.fail("聊天室不存在");
            }
            // 2. 过滤已存在的成员
            List<Long> existingUserIds = roomMemberMapper.selectUserIdByRoomId(roomId);
            List<Long> newUserIds = userIds.stream()
                    .filter(userId -> !existingUserIds.contains(userId))
                    .collect(Collectors.toList());
            if (newUserIds.isEmpty()) {
                return Result.fail("用户已在聊天室中");
            }
            // 3. 批量添加成员（默认离线状态）
            roomMemberMapper.batchInsert(roomId,userIds);
            // 4. 更新缓存
            String memberKey = RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX + roomId;
            newUserIds.forEach(userId -> stringRedisTemplate.opsForSet().add(memberKey, userId.toString()));
            return Result.ok("成功添加" + newUserIds.size() + "名成员");
        } catch (Exception e) {
            log.error("添加聊天室成员失败", e);
            return Result.fail("添加聊天室成员失败：" + e.getMessage());
        }
    }

    @Override
    public Result removeRoomMember(Long userId,Long roomId) {
        try {
            // 1. 校验权限（仅创建者可移除成员）
            ChatRoom chatRoom = chatRoomMapper.selectById(roomId);
            if (chatRoom == null) {
                return Result.fail("聊天室不存在");
            }
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if (!currentUserId.equals(chatRoom.getCreatedBy())) {
                return Result.fail("无权限移除成员（仅群主可操作）");
            }
            // 2. 校验成员是否在房间中
            LambdaQueryWrapper<ChatRoomMember> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ChatRoomMember::getChatRoomId, roomId)
                    .eq(ChatRoomMember::getUserId, userId);
            ChatRoomMember member = roomMemberMapper.selectOne(queryWrapper);
            if (member == null) {
                return Result.fail("该用户不在聊天室中");
            }
            // 3. 移除成员
            roomMemberMapper.delete(queryWrapper);
            // 4. 更新缓存
            String memberKey = RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX + roomId;
            stringRedisTemplate.opsForSet().remove(memberKey, userId.toString());
            return Result.ok("成员移除成功");
        } catch (Exception e) {
            log.error("移除聊天室成员失败", e);
            return Result.fail("移除聊天室成员失败：" + e.getMessage());
        }
    }
    @Override
    public Result updateUserOnlineStatus(Long userId,Integer isOnline) {
        try {
            if (userId == null || (isOnline != 0 && isOnline != 1)) {
                return Result.fail("参数错误（isOnline必须为0或1）");
            }
            // 1. 更新Redis在线状态（实时查询用）
            String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + userId;
            stringRedisTemplate.opsForValue().set(onlineKey, isOnline.toString(), RedisCacheConstants.CACHE_LONG_TTL, TimeUnit.SECONDS);
            // 2. 同步更新数据库中所有聊天室的成员状态（持久化）
            LambdaQueryWrapper<ChatRoomMember> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ChatRoomMember::getUserId, userId);
            List<ChatRoomMember> members = roomMemberMapper.selectList(queryWrapper);
            if (!members.isEmpty()) {
                members.forEach(member -> member.setIsOnline(isOnline));
                roomMemberMapper.batchUpdateIsOnline(members);
            }
            return Result.ok("在线状态更新成功");
        } catch (Exception e) {
            log.error("更新在线状态失败", e);
            return Result.fail("更新在线状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result getUserOnlineStatus() {
        Long userId=SecurityUtils.getCurrentUserId();
        try {
            // 1. 校验用户是否存在
            User user = userMapper.selectById(userId);
            if (user == null) {
                return Result.ok(-1); // -1表示用户不存在
            }

            // 2. 优先从Redis获取在线状态（实时性高）
            String onlineKey = RedisCacheConstants.USER_ONLINE_PREFIX + userId;
            String statusStr = stringRedisTemplate.opsForValue().get(onlineKey);
            if (statusStr != null) {
                return Result.ok(Integer.parseInt(statusStr));
            }

            // 3. Redis无数据时，从数据库取最近状态（默认离线）
            List<ChatRoomMember> members = roomMemberMapper.selectList(
                    new LambdaQueryWrapper<ChatRoomMember>().eq(ChatRoomMember::getUserId, userId)
            );
            Integer status = members.isEmpty() ? 0 : members.get(0).getIsOnline();
            return Result.ok(status);
        } catch (Exception e) {
            log.error("获取在线状态失败", e);
            return Result.fail("获取在线状态失败：" + e.getMessage());
        }
    }

    @Override
    public Result selectByusername(String username) {
        List<PeopleDTO> membersDTOS = roomMemberMapper.selectUserByuserName(username);
        if(membersDTOS.isEmpty())
        {
            return Result.ok("未查询到相关用户");
        }
        return Result.ok(membersDTOS);
    }
    /**
     * 校验用户是否为聊天室成员
     */
    @Override
    public boolean checkUserInRoom(Long userId,Long roomId)
    {
        if(userId==null||roomId==null)
        {
            return false;
        }
        //先查redis缓存
        String memberkey=RedisCacheConstants.CHAT_ROOM_MEMBERS_PREFIX+roomId;
        Boolean isMember=stringRedisTemplate.opsForSet().isMember(memberkey,userId.toString());
        if(Boolean.TRUE.equals(isMember))
        {
            return true;
        }
        //缓存中没查到查数据库
        LambdaQueryWrapper<ChatRoomMember> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatRoomMember::getUserId,userId)
                .eq(ChatRoomMember::getChatRoomId,roomId);
        ChatRoomMember member=roomMemberMapper.selectOne(queryWrapper);
        return member!=null;
    }
    /**
     * 未加入聊天室用户列表
     */
    public Result unJoinChatRoom(Long roomId, Integer pageNum, Integer pageSize) {
        pageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        pageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        //加入聊天室的列表
        QueryWrapper<ChatRoomMember> memberQueryWrapper = new QueryWrapper<>();
        memberQueryWrapper.eq("chat_room_id", roomId)
                .select("user_id");
        List<Long> joinUserIds = roomMemberMapper.selectList(memberQueryWrapper)
                .stream()
                .map(ChatRoomMember::getUserId)
                .collect(Collectors.toList());
        //未加入聊天室的列表
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.eq("role", 1);
        Page<User> userPage = new Page<>(pageNum, pageSize);
        //排除已加入的
        if (!joinUserIds.isEmpty()) {
            userQueryWrapper.notIn("id", joinUserIds);
        }
        userQueryWrapper.select("id", "username", "avatar", "bio");
        Page<User> resultPage = userMapper.selectPage(userPage,userQueryWrapper);
        PageDTO<PeopleDTO> pageDTO = PageDTO.of(resultPage, user -> new PeopleDTO(
                user.getAvatar(),   // PeopleDTO.avatar
                user.getId(),       // PeopleDTO.userId
                user.getUsername(), // PeopleDTO.username
                user.getBio()       // PeopleDTO.bio
        ));
        return Result.ok(pageDTO);
    }
    /**
     * 获取聊天室成员数
     */
    public Result memberCount(Long roomId)
    {
        ChatRoom chatRoom = chatRoomMapper.selectById(roomId);
        if(chatRoom==null)
        {
            return Result.fail("聊天室不存在");
        }
        Integer i = roomMemberMapper.countMembersByRoomId(roomId);
        Integer count=i==null?0:i;
        return Result.ok(count);
    }

    }

