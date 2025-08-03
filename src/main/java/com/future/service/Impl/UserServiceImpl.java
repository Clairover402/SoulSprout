package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.allUtils.enums.RoleEnum;
import com.future.allUtils.enums.TargetTypeEnum;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.RegexPatterns;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.*;
import com.future.domain.vo.LikeTargetVO;
import com.future.mapper.*;
import com.future.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import static com.future.allUtils.constants.RedisCacheConstants.CAPTCHA_PREFIX;
import static com.future.allUtils.constants.RedisConstants.LOGIN_USER_KEY;
import static com.future.allUtils.constants.RedisConstants.LOGIN_USER_TTL;
import static com.future.allUtils.utils.RegexPatterns.EMAIL_REGEX;



@Slf4j
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private CacheClient cacheClient;
    @Autowired
    private CertificationMapper certificationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private LikeMapper likeMapper;
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private CommentMapper commentMapper;

    //用户申请成为老师、心理医生
    public Result roleCertification(RoleCertificationDTO dto) {

        //1.表单详细身份填写
        User user = SecurityUtils.getCurrentUser().getUser();
        if(user==null){
            return Result.fail("请重新登录");
        }

        //2.校验
        if(!dto.getIdCard().matches(RegexPatterns.ID_CARD_REGEX)){
            return Result.fail("身份证号格式有误");
        }
        if(!dto.getPhone().matches(RegexPatterns.PHONE_REGEX)){
            return Result.fail("手机号格式有误");
        }

        RoleEnum role = RoleEnum.getByRoleName(dto.getRole());
        if (role==null){
            return Result.fail("请选择正确的身份");
        }

        Certification certification = new Certification();
        certification.setUserId(user.getId());
        certification.setRole(dto.getRole());
        certification.setRealName(dto.getRealName());
        certification.setIdCard(dto.getIdCard());
        certification.setPhone(dto.getPhone());
        certification.setAddress(dto.getAddress());

        LambdaQueryWrapper<Certification> lqw=new LambdaQueryWrapper<>();
        lqw.eq(Certification::getUserId,user.getId());
        lqw.eq(Certification::getRole,dto.getRole());
        if(certificationMapper.selectOne(lqw)!=null){
            return Result.fail("请勿重复申请");
        }
        try {
            //2.数据库插入申请信息
            certificationMapper.insert(certification);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }


        return Result.ok();
    }

    @Override
    public Result getUserInfo() {
        User user = SecurityUtils.getCurrentUser().getUser();
        UserDTO userDTO = new UserDTO();
        userDTO.setAccount(user.getAccount());
        userDTO.setEmail(user.getEmail());

        RoleEnum roleEnum= RoleEnum.getByRoleId(user.getRole());
        if (roleEnum != null) {
            userDTO.setRole(roleEnum.getRoleName());
        }
        userDTO.setAvatar(user.getAvatar());
        userDTO.setUsername(user.getUsername());
        userDTO.setGender(user.getGender());
        userDTO.setBio(user.getBio());
        userDTO.setStatus(user.getStatus());
        userDTO.setIsCertified(user.getIsCertified());
        userDTO.setLastLoginAt(String.valueOf(user.getLastLoginAt()));
        userDTO.setCreatedAt(String.valueOf(user.getCreatedAt()));
        userDTO.setUpdatedAt(String.valueOf(user.getUpdatedAt()));
        userDTO.setAddress(user.getAddress());
        return Result.ok(userDTO);
    }


    @Override
        public Result updatePassword(PasswordDTO  dto) {
        //1.校验邮箱格式
        if(!StringUtils.hasText(dto.getEmail())){
            return Result.fail("邮箱不能为空");
        }
        if(!StringUtils.hasText(dto.getCaptcha())){
            return Result.fail("验证码错误");
        }
        if (!dto.getEmail().matches(EMAIL_REGEX)){
            System.out.println(dto.getEmail()+"666");
            return Result.fail("邮箱格式有误");
        }


        //校验邮箱
        LoginUserDetails currentUser = SecurityUtils.getCurrentUser();
        User user = currentUser.getUser();
        if(!dto.getEmail().equals(user.getEmail())){
            System.out.println(dto.getEmail());
            System.out.println(user.getEmail());
            return Result.fail("邮箱错误");
        }

        String cacheCode = stringRedisTemplate.opsForValue().get(CAPTCHA_PREFIX+ dto.getEmail());
        //校验验证码
        if (!StringUtils.hasText(cacheCode)) {
            return Result.fail("验证码不存在或已过期");
        }
        if (!cacheCode.equals(dto.getCaptcha())) {
            return Result.fail("验证码错误");
        }


        //校验新密码格式
        if(!dto.getNewPassword().matches(RegexPatterns.PASSWORD_REGEX)){
            return Result.fail("密码格式有误,应为8-20位，包含大小写字母、数字和特殊符号（!@#$%^&*）" );
        }

        user.setPassword(bCryptPasswordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
        currentUser.setUser(user);
       cacheClient.set(LOGIN_USER_KEY+user.getId(),currentUser,cacheClient.randomObjectTimes(LOGIN_USER_TTL), TimeUnit.SECONDS);

        return Result.ok("密码修改成功");
    }


    /**
     * 点赞（这是可以不同类型点赞的，需要typeId转typeName）
     * 分两步1.处理不含表名_like_count冗余字段的表
     * 直接insert就行
     *      2.处理包含表名_like_count冗余字段的表
 *      先insert，然后要update->like_count+1, 不过要使用乐观锁考虑并发问题
     */
    @Override
    @Transactional
    public Result like(LikeDTO dto) {
        // 获取当前用户ID
        Long userId = SecurityUtils.getCurrentUser().getUser().getId();
        if (userId == null) {
            return Result.fail("请先登录");
        }

        //类型id转名称
        TargetTypeEnum value= TargetTypeEnum.getTargetTypeById(dto.getTargetTypeId());
        if (value != null) {
            dto.setTargetType(value.getTargetTypeName());
        }else{
            return Result.fail("请选择正确的点赞对象");
        }

        // 1. 判断是否已经点赞过
        LambdaQueryWrapper<Like> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Like::getUserId, userId)
                .eq(Like::getTargetType, dto.getTargetType())
                .eq(Like::getTargetId, dto.getTargetId())
                .eq(Like::getIsDeleted,0);


        if (likeMapper.selectOne(lqw) != null) {
            return Result.fail("请勿重复点赞");
        }

        // 2. 开启事务，保证点赞记录和计数更新的原子性
        try {
            // 2.1 新增或恢复点赞记录
            Like like = new Like();
            like.setTargetId(dto.getTargetId());
            like.setTargetType(dto.getTargetType());
            like.setUserId(userId);
            like.setCreatedAt(LocalDateTime.now());
            like.setIsDeleted(0); // 确保未删除状态

            LambdaQueryWrapper<Like> deletedLikeQuery = new LambdaQueryWrapper<>();
            deletedLikeQuery.eq(Like::getUserId, userId)
                    .eq(Like::getTargetType, dto.getTargetType())
                    .eq(Like::getTargetId, dto.getTargetId())
                    .eq(Like::getIsDeleted, 1);

            Like deletedLike = likeMapper.selectOne(deletedLikeQuery);

            if (deletedLike != null) {
                // 存在已删除的记录，进行恢复
                deletedLike.setIsDeleted(0);
                deletedLike.setCreatedAt(LocalDateTime.now()); // 更新时间为当前
                likeMapper.updateById(deletedLike);
            } else {
                // 不存在已删除记录，插入新记录
                int insert = likeMapper.insert(like);
                if (insert != 1) {
                    throw new RuntimeException("点赞记录插入失败");
                }
            }

// ------------------------------ 对于表含有冗余type_count字段如（article） ------------------------------
// ------------------------------ 需要乐观锁处理高并发------------------------------
            // 2.2 根据目标类型更新对应表的点赞数（目前支持文章，可扩展其他类型）
            if ("文章".equals(dto.getTargetType())) {
                // 2.2.1 验证文章是否存在
                Article article = articleMapper.selectById(dto.getTargetId());
                if (article == null) {
                    throw new RuntimeException("点赞的文章不存在");
                }

                // 2.2.2 乐观锁更新点赞数（避免并发问题）
                int rows = articleMapper.updateLikeCount(
                        dto.getTargetId(),
                        article.getLikeCount(),
                        article.getLikeCount() + 1
                );
                if (rows == 0) {
                    throw new RuntimeException("点赞数更新失败，请重试");
                }
            }
             else if ("评论".equals(dto.getTargetType())) {
                 //评论是否存在
                LambdaQueryWrapper<Comment> lqwC = new LambdaQueryWrapper<>();
                lqwC.eq(Comment::getId,dto.getTargetId());
                lqwC.eq(Comment::getArticleId,dto.getArticleId());
                lqwC.eq(Comment::getUserId,userId);
                Comment comment = commentMapper.selectOne(lqwC);
                if(comment==null){
                    return Result.fail("评论不存在");
                }
                //乐观锁更新点赞数
                int rowC= commentMapper.updateLikeCount(comment.getId(),
                        comment.getLikeCount(),
                        comment.getLikeCount() + 1);
                    if(rowC==0){
                        throw new RuntimeException("点赞数更新失败，请重试");
                    }
            }

            return Result.ok("点赞成功");
        } catch (Exception e) {
            // 事务回滚
            log.error("点赞失败", e);
            return Result.fail("点赞失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Result cancelLike(LikeDTO dto) {
        // 获取当前用户ID
        Long userId = SecurityUtils.getCurrentUser().getUser().getId();
        if (userId == null) {
            return Result.fail("请先登录");
        }

        // 类型id转名称
        TargetTypeEnum value = TargetTypeEnum.getTargetTypeById(dto.getTargetTypeId());
        if (value != null) {
            dto.setTargetType(value.getTargetTypeName());
        } else {
            return Result.fail("请选择正确的取消赞对象");
        }

        // 1. 查询当前用户的有效点赞记录
        LambdaQueryWrapper<Like> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Like::getUserId, userId)
                .eq(Like::getTargetId, dto.getTargetId())
                .eq(Like::getTargetType, dto.getTargetType())
                .eq(Like::getIsDeleted, 0); // 只查询未删除的点赞记录

        Like existingLike = likeMapper.selectOne(lqw);
        if (existingLike == null) {
            return Result.fail("尚未点赞，无法取消点赞");
        }

        // 2. 开启事务，逻辑删除和计数更新
        try {
            // 2.1 逻辑删除点赞记录（更新is_deleted字段为1）
            Like like = new Like();
            like.setId(existingLike.getId());
            like.setIsDeleted(1); // 标记为已删除

            int update = likeMapper.updateById(like);
            if (update != 1) {
                throw new RuntimeException("取消点赞失败，记录更新异常");
            }

// ------------------------------ 对于表含有冗余type_count字段如（article） ------------------------------
// ------------------------------ 需要乐观锁处理高并发------------------------------
            // 2.2 根据目标类型更新对应表的点赞数
            if ("文章".equals(dto.getTargetType())) {
                // 验证文章是否存在
                Article article = articleMapper.selectById(dto.getTargetId());
                if (article == null) {
                    throw new RuntimeException("取消点赞的文章不存在");
                }

                // 乐观锁更新点赞数（减1），防止并发问题
                if (article.getLikeCount() <= 0) {
                    throw new RuntimeException("点赞数异常，无法取消点赞");
                }

                int rows = articleMapper.updateLikeCount(
                        dto.getTargetId(),
                        article.getLikeCount(),
                        article.getLikeCount()-1
                );
                if (rows == 0) {
                    throw new RuntimeException("点赞数更新失败，请重试");
                }
            }
            // 可扩展其他类型（如评论）的取消点赞逻辑
            // else if ("评论".equals(dto.getTargetType())) {
            //     // 类似逻辑更新评论表的点赞数
            // }

            return Result.ok("取消点赞成功");
        } catch (Exception e) {
            log.error("取消点赞失败", e);
            return Result.fail("取消点赞失败：" + e.getMessage());
        }
    }


    /**
     *获取用户点赞记录
     *分类讨论targetTypeId--->targetTypeName
     * 用一个带Page<>连表查询就行了
     */
    @Override
    public Result getUserLikeList(LikeDTO dto, Integer pageNum, Integer pageSize) {
        // 1. 校验用户登录状态
        Long userId = SecurityUtils.getCurrentUser().getUser().getId();
        if (userId == null) {
            return Result.fail("请先登录");
        }

        // 2. 转换目标类型（id -> 名称）
        TargetTypeEnum target = TargetTypeEnum.getTargetTypeById(dto.getTargetTypeId());
        if (target == null) {
            return Result.fail("不存在该点赞类型");
        }
        String targetType = target.getTargetTypeName();

        // 3. 处理分页参数（默认值：第1页，每页10条）
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;
        Page<LikeTargetVO> page = new Page<>(pageNum, pageSize);

        // 4. 根据类型查询点赞列表（此处仅展示文章类型，可扩展其他类型）

        if ("文章".equals(targetType)) {
            // 调用Mapper查询分页数据
            Page<LikeTargetVO> resultPage = likeMapper.selectLikeArticleList(page, userId);
            PageDTO<LikeTargetVO> pageDTO = PageDTO.pageConvert(resultPage);
            return Result.ok(pageDTO);
        } else {
            // 其他类型（如评论、知识）的查询逻辑可在此扩展
            return Result.fail("暂不支持该类型的点赞查询");
        }


    }



}
