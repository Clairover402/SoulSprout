package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.constants.CodeConstants;
import com.future.allUtils.enums.RoleEnum;
import com.future.domain.Follow;
import com.future.domain.User;
import com.future.domain.DTO.UserDTO;
import com.future.exception.BusinessException;
import com.future.mapper.FollowMapper;
import com.future.mapper.UserMapper;
import com.future.service.FollowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 关注服务实现类
 */
@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {

    private static final Logger logger = LoggerFactory.getLogger(FollowServiceImpl.class);

    @Autowired
    private FollowMapper followMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 关注用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean followUser(Long userId, Long followedUserId) {
        // 参数校验
        if (userId == null || followedUserId == null) {
            throw new BusinessException(CodeConstants.PROJECT_VALIDATE_ERROR, "用户ID不能为空");
        }

        if (userId.equals(followedUserId)) {
            throw new BusinessException(CodeConstants.PROJECT_OPERATION_CONFLICT, "不能关注自己");
        }

        // 检查用户是否存在
        User user = userMapper.selectById(followedUserId);
        if (user == null) {
            throw new BusinessException(CodeConstants.PROJECT_DATA_NOT_FOUND, "关注的用户不存在");
        }

        // 检查是否已关注
        if (isFollowing(userId, followedUserId)) {
            throw new BusinessException(CodeConstants.PROJECT_DATA_DUPLICATE, "已经关注该用户");
        }

        try {
            // 创建关注记录
            Follow follow = new Follow();
            follow.setUserId(userId);
            follow.setFollowedUserId(followedUserId);
            follow.setCreatedAt(LocalDateTime.now());

            return save(follow);
        } catch (Exception e) {
            logger.error("关注用户失败: userId={}, followedUserId={}", userId, followedUserId, e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "关注用户失败");
        }
    }

    /**
     * 取消关注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unfollowUser(Long userId, Long followedUserId) {
        // 参数校验
        if (userId == null || followedUserId == null) {
            throw new BusinessException(CodeConstants.PROJECT_VALIDATE_ERROR, "用户ID不能为空");
        }

        // 检查是否已关注
        if (!isFollowing(userId, followedUserId)) {
            throw new BusinessException(CodeConstants.PROJECT_STATE_CONFLICT, "未关注该用户");
        }

        try {
            // 删除关注记录
            return remove(
                    new QueryWrapper<Follow>()
                            .eq("user_id", userId)
                            .eq("followed_user_id", followedUserId)
            );
        } catch (Exception e) {
            logger.error("取消关注失败: userId={}, followedUserId={}", userId, followedUserId, e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "取消关注失败");
        }
    }

    /**
     * 检查是否已关注
     */
    @Override
    public boolean isFollowing(Long userId, Long followedUserId) {
        // 参数校验
        if (userId == null || followedUserId == null) {
            throw new BusinessException(CodeConstants.PROJECT_VALIDATE_ERROR, "用户ID不能为空");
        }

        try {
            Integer count = followMapper.checkFollow(userId, followedUserId);
            return count != null && count > 0;
        } catch (Exception e) {
            logger.error("检查关注状态失败: userId={}, followedUserId={}", userId, followedUserId, e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "检查关注状态失败");
        }
    }

    /**
     * 获取用户的关注列表
     */
    @Override
    public List<UserDTO> getFollowingList(Long userId) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(CodeConstants.PROJECT_VALIDATE_ERROR, "用户ID不能为空");
        }

        try {
            List<Long> followingIds = followMapper.getFollowingList(userId);
            return convertToUserDTOList(followingIds);
        } catch (Exception e) {
            logger.error("获取关注列表失败: userId={}", userId, e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "获取关注列表失败");
        }
    }

    /**
     * 获取用户的粉丝列表
     */
    @Override
    public List<UserDTO> getFollowerList(Long userId) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(CodeConstants.PROJECT_VALIDATE_ERROR, "用户ID不能为空");
        }

        try {
            List<Long> followerIds = followMapper.getFollowerList(userId);
            return convertToUserDTOList(followerIds);
        } catch (Exception e) {
            logger.error("获取粉丝列表失败: userId={}", userId, e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "获取粉丝列表失败");
        }
    }

    /**
     * 获取用户的关注数量
     */
    @Override
    public Integer getFollowingCount(Long userId) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(CodeConstants.PROJECT_VALIDATE_ERROR, "用户ID不能为空");
        }

        try {
            return followMapper.getFollowingCount(userId);
        } catch (Exception e) {
            logger.error("获取关注数量失败: userId={}", userId, e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "获取关注数量失败");
        }
    }

    /**
     * 获取用户的粉丝数量
     */
    @Override
    public Integer getFollowerCount(Long userId) {
        // 参数校验
        if (userId == null) {
            throw new BusinessException(CodeConstants.PROJECT_VALIDATE_ERROR, "用户ID不能为空");
        }

        try {
            return followMapper.getFollowerCount(userId);
        } catch (Exception e) {
            logger.error("获取粉丝数量失败: userId={}", userId, e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "获取粉丝数量失败");
        }
    }

    /**
     * 将用户ID列表转换为UserDTO列表
     */
    private List<UserDTO> convertToUserDTOList(List<Long> userIds) {
        List<UserDTO> userDTOList = new ArrayList<>();
        if (userIds == null || userIds.isEmpty()) {
            return userDTOList;
        }

        try {
            for (Long id : userIds) {
                User user = userMapper.selectById(id);
                if (user != null) {
                    UserDTO userDTO = new UserDTO();
                    BeanUtils.copyProperties(user, userDTO);

                    List<Integer> roles = userMapper.getUserRole(id);
                    List<String> roleNames=roles.stream().map(roleId -> RoleEnum.getByRoleId(roleId).getRoleName()).collect(Collectors.toList());
                    userDTO.setRoles(roleNames);
                    userDTOList.add(userDTO);
                }
            }
        } catch (Exception e) {
            logger.error("转换用户列表失败", e);
            throw new BusinessException(CodeConstants.SYSTEM_DB_ERROR, "转换用户列表失败");
        }

        return userDTOList;
    }
}