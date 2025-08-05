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
import com.future.service.NotificationService;
import com.future.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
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
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private PsychologicalKnowledgeMapper psychologicalKnowledgeMapper;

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

        // 类型id转名称
        TargetTypeEnum value = TargetTypeEnum.getTargetTypeById(dto.getTargetTypeId());
        if (value != null) {
            dto.setTargetType(value.getTargetTypeName());
        } else {
            return Result.fail("请选择正确的点赞对象");
        }

        // 1. 查询是否存在点赞记录（包括已删除的）
        LambdaQueryWrapper<Like> lqw = new LambdaQueryWrapper<>();
        lqw.eq(Like::getUserId, userId)
                .eq(Like::getTargetId, dto.getTargetId())
                .eq(Like::getTargetType, dto.getTargetType());

        Like existingLike = likeMapper.selectOne(lqw);

        // 2. 处理已存在的记录
        if (existingLike != null) {
            // 2.1 已存在有效点赞（未删除）
            if (existingLike.getIsDeleted() == 0) {
                System.out.println("1");
                return Result.fail("请勿重复点赞");
            }
            // 2.2 存在已删除的点赞记录，进行恢复
            else {
                existingLike.setIsDeleted(0);
                existingLike.setCreatedAt(LocalDateTime.now());
                int update = likeMapper.updateById(existingLike);
                if (update != 1) {
                    throw new RuntimeException("恢复点赞记录失败");
                }
                String targetType = existingLike.getTargetType();
                Long targetId = existingLike.getTargetId();
                if(targetType.equals("文章"))
                {
                    Article article = articleMapper.selectById(targetId);
                    Long authorId = article.getAuthorId();
                    notificationService.sendLike(authorId,targetId,"点赞了你的文章");
                }else if(targetType.equals("评论"))
                {
                    Comment comment = commentMapper.selectById(targetId);
                    Long userId1 = comment.getUserId();
                    notificationService.sendLike(userId1,targetId,"点赞了你的评论");
                }else if(targetType.equals("心理知识"))
                {
                    PsychologicalKnowledge psychologicalKnowledge = psychologicalKnowledgeMapper.selectById(targetId);
                    Long authorId = psychologicalKnowledge.getAuthorId();
                    notificationService.sendLike(authorId,targetId,"点赞了你的心理知识");
                }
            }
        }
        // 3. 完全不存在记录，新增点赞
        else {
            Like like = new Like();
            like.setTargetId(dto.getTargetId());
            like.setTargetType(dto.getTargetType());
            like.setUserId(userId);
            like.setCreatedAt(LocalDateTime.now());
            like.setIsDeleted(0); // 新增时默认未删除
            int insert = likeMapper.insert(like);
            if (insert != 1) {
                throw new RuntimeException("点赞记录插入失败");
            }
            String targetType = like.getTargetType();
            Long targetId = like.getTargetId();
            if(targetType.equals("文章"))
            {
                Article article = articleMapper.selectById(targetId);
                Long authorId = article.getAuthorId();
                notificationService.sendLike(authorId,targetId,"点赞了你的文章");
            }else if(targetType.equals("评论"))
            {
                Comment comment = commentMapper.selectById(targetId);
                Long userId1 = comment.getUserId();
                notificationService.sendLike(userId1,targetId,"点赞了你的评论");
            }else if(targetType.equals("心理知识"))
            {
                PsychologicalKnowledge psychologicalKnowledge = psychologicalKnowledgeMapper.selectById(targetId);
                Long authorId = psychologicalKnowledge.getAuthorId();
                notificationService.sendLike(authorId,targetId,"点赞了你的心理知识");
            }
        }

        // 4. 乐观锁更新目标对象的点赞数（无论新增还是恢复，都需要+1）
        try {
            if ("文章".equals(dto.getTargetType())) {
                Article article = articleMapper.selectById(dto.getTargetId());
                if (article == null) {
                    throw new RuntimeException("点赞的文章不存在");
                }

                int rows = articleMapper.updateLikeCount(
                        dto.getTargetId(),
                        article.getLikeCount(),
                        article.getLikeCount() + 1
                );
                if (rows == 0) {
                    throw new RuntimeException("点赞数更新失败，请重试");
                }
            } else if ("评论".equals(dto.getTargetType())) {
                Comment comment = commentMapper.selectById(dto.getTargetId());
                if (comment == null) {
                    throw new RuntimeException("评论不存在");
                }

                int rowC = commentMapper.updateLikeCount(
                        comment.getId(),
                        comment.getLikeCount(),
                        comment.getLikeCount() + 1
                );
                if (rowC == 0) {
                    throw new RuntimeException("点赞数更新失败，请重试");
                }
            }

            return Result.ok("点赞成功");
        } catch (DuplicateKeyException e) {
            // 并发导致的异常，返回友好提示
            System.out.println(2);
            return Result.fail("请勿重复点赞");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("点赞失败", e);
            return Result.fail("点赞失败，请稍后重试");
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
                .eq(Like::getIsDeleted, 0);

        Like existingLike = likeMapper.selectOne(lqw);
        if (existingLike == null) {
            return Result.fail("尚未点赞，无法取消点赞");
        }

        // 2. 执行取消点赞操作
        try {
            // 2.1 逻辑删除点赞记录
            Like like = new Like();
            like.setId(existingLike.getId());
            like.setIsDeleted(1);
            like.setCreatedAt(LocalDateTime.now()); // 更新时间

            int update = likeMapper.updateById(like);
            if (update != 1) {
                throw new RuntimeException("取消点赞失败，记录更新异常");
            }

            // 2.2 更新目标对象的点赞数
            if ("文章".equals(dto.getTargetType())) {
                Article article = articleMapper.selectById(dto.getTargetId());
                if (article == null) {
                    throw new RuntimeException("取消点赞的文章不存在");
                }

                if (article.getLikeCount() <= 0) {
                    throw new RuntimeException("点赞数异常，无法取消点赞");
                }

                int rows = articleMapper.updateLikeCount(
                        dto.getTargetId(),
                        article.getLikeCount(),
                        article.getLikeCount() - 1
                );
                if (rows == 0) {
                    throw new RuntimeException("点赞数更新失败，请重试");
                }
            } else if ("评论".equals(dto.getTargetType())) {
                Comment comment = commentMapper.selectById(dto.getTargetId());
                if (comment == null) {
                    throw new RuntimeException("评论不存在");
                }

                if (comment.getLikeCount() <= 0) {
                    throw new RuntimeException("点赞数异常，无法取消点赞");
                }

                int rowC = commentMapper.updateLikeCount(
                        comment.getId(),
                        comment.getLikeCount(),
                        comment.getLikeCount() - 1
                );
                if (rowC == 0) {
                    throw new RuntimeException("点赞数更新失败，请重试");
                }
            }

            return Result.ok("取消点赞成功");
        } catch (RuntimeException e) {
            // 业务逻辑异常
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            // 未知异常
            log.error("取消点赞失败", e);
            return Result.fail("取消点赞失败，请稍后重试");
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
