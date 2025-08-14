package com.future.service.Impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.AnswerSheet;
import com.future.domain.DTO.PageDTO;
import com.future.domain.HealthDetail;
import com.future.domain.QuestionnaireResponse;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;
import com.future.domain.vo.*;
import com.future.mapper.AnswerSheetMapper;
import com.future.mapper.HealthDetailMapper;
import com.future.mapper.QuestionnaireResponseMapper;
import com.future.mapper.UserMapper;
import com.future.service.AdminService;
import com.future.service.IAnswerSheetService;
import com.future.service.UserService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import lombok.extern.slf4j.Slf4j;

import org.apache.ibatis.annotations.Param;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.future.allUtils.constants.RedisCacheConstants.ANSWER_SHEET_PREFIX;
import static com.future.allUtils.constants.RedisCacheConstants.PERSONAL_HEALTH_PREFIX;
import static com.future.allUtils.constants.RedisConstants.USER_QUESTIONNAIRE_KEY;
@Slf4j
@Service
public class IAnswerSheetServiceImpl extends ServiceImpl<AnswerSheetMapper, AnswerSheet> implements IAnswerSheetService {

    @Resource
    private AnswerSheetMapper answerSheetMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private HealthDetailMapper healthDetailMapper;

    @Resource
    private QuestionnaireResponseMapper questionnaireResponseMapper;

    @Resource
    private CacheClient cacheClient;

    @Resource
    private AdminService adminService;

    @Resource
    private UserMapper userMapper;


    /**
     *  分页查询所有问卷的平均得分
     *  @param pageNum  页码
     *  @param pageSize 每页条数
     *  @return
     */
    @Override
    public Result getEveryAverage(Integer pageNum, Integer pageSize) {
        if(!accessPage(pageNum,pageSize)){
            return Result.fail("页码传递错误");
        }
        Integer startIndex = (pageNum - 1) * pageSize;
        List<QuestionnaireResponse> questionnaireResponses = questionnaireResponseMapper.selectByPage(startIndex, pageSize);
        Long total = questionnaireResponseMapper.selectCount(null);
        double pages = Math.ceil((double) total / pageSize);

        /*List<QuestionnaireResponseVO> collect = questionnaireResponses.stream().map(questionnaireResponse -> {
            QuestionnaireResponseVO questionnaireResponseVO = BeanUtil.copyProperties(questionnaireResponse, QuestionnaireResponseVO.class);
            if(questionnaireResponse.getAnsweredNum()  ==0){
                questionnaireResponseVO.setAverageScore(0);
            }else{
                questionnaireResponseVO.setAverageScore(questionnaireResponse.getScore() / questionnaireResponse.getAnsweredNum());
            }
            return questionnaireResponseVO;
        }).collect(Collectors.toList());*/
        PageDTO<QuestionnaireResponse> pageDTO = new PageDTO<>();
        pageDTO.setTotal(total);
        pageDTO.setRows(questionnaireResponses);
        pageDTO.setTotalPage(Math.round(pages));
        return Result.ok(pageDTO);

    }
    /**
     *  获取个人的历史问卷得分
     * @param pageNum
     * @param pageSize
     * @return
     */
/*    @Override
    public Result getMyHistoryScore(Integer pageNum, Integer pageSize) {
             //获取当前用户的id
            Long currentUserId = SecurityUtils.getCurrentUserId();
            //处理参数
            if(!accessPage(pageNum,pageSize) ){
                return Result.fail("参数传递错误");
            }
            //  分页查询(计算起始索引)
            int startIndex = (pageNum - 1) * pageSize;
            //查询缓存
            List<String> range = stringRedisTemplate.opsForList().range(ANSWER_SHEET_PREFIX + currentUserId, startIndex, pageSize);
            if(range != null && !range.isEmpty()){
                List<SAnswerSheetVo> collect = range.stream().map(s -> JSONUtil.toBean(s, SAnswerSheetVo.class)).collect(Collectors.toList());
            }else{
                //未命中，查询数据库

            }

            List<SAnswerSheetVo> healthDetailList = answerSheetMapper.getHistory(new HashMap<String,Object>(){
                {
                    put("start_index",startIndex);
                    put("page_size",pageSize);
                    put("user_id",currentUserId);
                }
            });

            log.info("healthDetailList:{}",healthDetailList);
            //总次数
            Set<String> members = stringRedisTemplate.opsForSet().members(USER_QUESTIONNAIRE_KEY + currentUserId);
            Long totalCount;
            if (members != null && !members.isEmpty()) {
               totalCount = (long) members.size();
            }else{
                List<AnswerSheet> answerSheets = answerSheetMapper.selectList(new QueryWrapper<AnswerSheet>().eq("user_id", currentUserId));
                if(answerSheets != null && !answerSheets.isEmpty()){
                    totalCount = (long) answerSheets.size();
                    //重建缓存
                    stringRedisTemplate.opsForSet().add(USER_QUESTIONNAIRE_KEY + currentUserId, answerSheets.stream().map(AnswerSheet::getQuestionnaireId).map(String::valueOf).distinct().toArray(String[]::new));
                }else{
                    return Result.ok(new PageDTO<>().setRows(Collections.emptyList()).setTotalPage(0L).setTotal(0L));
                }

            }
            //获取个人的健康详情
            HealthDetail healthDetail = cacheClient.queryWithPassThrough(PERSONAL_HEALTH_PREFIX, currentUserId, HealthDetail.class, id -> healthDetailMapper.selectOne(new LambdaQueryWrapper<HealthDetail>().eq(HealthDetail::getUserId,currentUserId)), 7L, TimeUnit.DAYS);


            if(healthDetail == null) {
                return Result.fail("这人的健康数据不存在");
            }


            //计算总页数
            Long totalPages = Math.round(Math.ceil((double) totalCount / pageSize));

            PageDTO<SAnswerSheetVo> pageDTO = new PageDTO<>();
            pageDTO.setTotalPage(totalPages).setTotal(totalCount).setRows(healthDetailList);
            Map<String ,Object> map = new HashMap<>();
            map.put("pageDTO",pageDTO);
            map.put("healthDetail",healthDetail);
            return Result.ok(map);
    }*/
    @Override
    public Result getMyHistoryScore(Integer pageNum, Integer pageSize) {
        //获取当前用户的id
        Long currentUserId = SecurityUtils.getCurrentUserId();
        //获取个人的健康详情
        HealthDetailVO healthDetail = cacheClient.queryWithPassThrough(PERSONAL_HEALTH_PREFIX, currentUserId, HealthDetailVO.class, id -> healthDetailMapper.getHealthDetail(currentUserId), 7L, TimeUnit.DAYS);
        if(healthDetail == null) {
            //没有健康详情，返回空数据
            PageDTO<HealthDetailVO> pageDTO = new PageDTO<>();
            pageDTO.setRows(Collections.emptyList());
            pageDTO.setTotalPage(0L);
            pageDTO.setTotal(0L);
            HealthDetailVO healthDetailVO = new HealthDetailVO();

            return Result.ok(
                    new HashMap<String,Object>(){{
                        put("pageDTO",pageDTO);
                        put("healthDetail",healthDetailVO);
                    }}
            );
        }
        //处理参数
        if(!accessPage(pageNum,pageSize) ){
            return Result.fail("参数传递错误");
        }
        //  分页查询(计算起始索引)
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex =  startIndex+pageSize-1;
        List<SAnswerSheetVo> healthDetailList = new ArrayList<>();
        //查询缓存
        List<String> range = stringRedisTemplate.opsForList().range(ANSWER_SHEET_PREFIX + currentUserId, startIndex, endIndex);
        if(range != null && !range.isEmpty()){
            healthDetailList = range.stream().map(s -> JSONUtil.toBean(s, SAnswerSheetVo.class)).collect(Collectors.toList());
        }else{
            //未命中，查询数据库
            healthDetailList = answerSheetMapper.getHistory(new HashMap<String,Object>(){
                {
                    put("start_index",startIndex);
                    put("page_size",pageSize);
                    put("user_id",currentUserId);
                }
            });
            log.info("healthDetail:{}",healthDetailList);
            //重建缓存
            stringRedisTemplate.opsForList().rightPushAll(ANSWER_SHEET_PREFIX + currentUserId,healthDetailList.stream().map(JSONUtil::toJsonStr).collect(Collectors.toList()));
            //设置过期时间
            stringRedisTemplate.expire(ANSWER_SHEET_PREFIX + currentUserId,7, TimeUnit.DAYS);
        }
        //总次数
        Set<String> members = stringRedisTemplate.opsForSet().members(USER_QUESTIONNAIRE_KEY + currentUserId);
        Long totalCount;
        if (members != null && !members.isEmpty()) {
            totalCount = (long) members.size();
        }else{
            List<AnswerSheet> answerSheets = answerSheetMapper.selectList(new QueryWrapper<AnswerSheet>().eq("user_id", currentUserId));
            if(answerSheets != null && !answerSheets.isEmpty()){
                totalCount = (long) answerSheets.size();
                //重建缓存
                stringRedisTemplate.opsForSet().add(USER_QUESTIONNAIRE_KEY + currentUserId, answerSheets.stream().map(AnswerSheet::getQuestionnaireId).map(String::valueOf).distinct().toArray(String[]::new));
                stringRedisTemplate.expire(USER_QUESTIONNAIRE_KEY+currentUserId,7, TimeUnit.DAYS);
            }else{
                HashMap<String,Object> map = new HashMap<>();
                map.put("page_size", new PageDTO<>().setRows(Collections.emptyList()).setTotalPage(0L).setTotal(0L));
                map.put("healthDetail",healthDetail);
                return Result.ok(map);
            }
        }
        //计算总页数
        Long totalPages = Math.round(Math.ceil((double) totalCount / pageSize));

        PageDTO<SAnswerSheetVo> pageDTO = new PageDTO<>();
        pageDTO.setTotalPage(totalPages).setTotal(totalCount).setRows(healthDetailList);
        Map<String ,Object> map = new HashMap<>();
        map.put("pageDTO",pageDTO);
        map.put("healthDetail",healthDetail);
        return Result.ok(map);
    }

    /**
     *  获得所有用户的健康详情
     */
    @Override
    public Result getHealthTable(Integer pageNum, Integer pageSize,String studentName) {

        Long currentUserId = SecurityUtils.getCurrentUserId();
        //判断当前用户角色

        List<Integer> userRole = userMapper.getUserRole(currentUserId);
        if(userRole == null||userRole.isEmpty() ){
            return Result.fail("用户角色错误");
        }
        Long classIdByUserId = 0L;
        if(!userRole.contains(3)){
            classIdByUserId = adminService.getClassIdByUserId(currentUserId);
        }

        if(!accessPage(pageNum,pageSize)){
            return Result.fail("参数传递错误");
        }
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex =  startIndex+pageSize-1;
        //从redis中查


        //从数剧库中查
        Long finalClassIdByUserId = classIdByUserId;
        List<HealthDetailVO> healthList = healthDetailMapper.getHealthList(new HashMap<String,Object>(){
            {
                put("start_index",startIndex);
                put("page_size",pageSize);
                put("real_name",studentName);
                put("class_id", finalClassIdByUserId);
            }
        });

        //总次数
        Long healthCount = healthDetailMapper.getHealthCount(studentName,finalClassIdByUserId);
        log.info("healthCount:{}",healthCount);
        //总页数
        Long totalPage = Math.round(Math.ceil((double) healthCount / pageSize));
        log.info("totalPage:{}",totalPage);
        if(healthList.isEmpty()){
            return Result.ok(PageDTO.empty(new Page<>()));
        }
        //分页
        PageDTO<HealthDetailVO> pageDTO = new PageDTO<>();
        pageDTO.setTotalPage(totalPage).setTotal(healthCount).setRows(healthList);


        return Result.ok(pageDTO);
    }
    /**
     *  获得单个问卷的学生作答详情
     *  @param pageNum  页码
     *  @param pageSize 每页条数
     *  @param id 问卷id
     *  @return
     */
    @Override
    public Result getSingle(Integer pageNum,Integer pageSize,Long id) {
        if(!accessPage(pageNum,pageSize)){
            return Result.fail("参数传递错误");
        }
        int startIndex = (pageNum - 1) * pageSize;

        List<AnswerSheetVO> healthDetailByPage = answerSheetMapper.getHealthDetailByPage(new HashMap<String,Object>(){
            {
                put("start_index",startIndex);
                put("page_size",pageSize);
                put("questionnaire_id",id);
            }
        });

        Long num = answerSheetMapper.selectCount(new QueryWrapper<AnswerSheet>().lt("total_score", 45).eq("questionnaire_id", id));
        PageDTO<AnswerSheetVO> pageDTO = new PageDTO<>();
        pageDTO.setRows(healthDetailByPage)
                .setTotalPage(Math.round(Math.ceil((double) num /healthDetailByPage.size())))
                .setTotal(num);
        return Result.ok(new HashMap<String,Object>(){
            {
                put("pageDTO",pageDTO);
                put("warning",num);
            }
        });
    }
    /**
     *  更新建议
     *  @param id
     *  @param suggestion
     *  @return
     */
    @Override
    public Result updateByT(Long id,String suggestion) {
        if(suggestion != null && !suggestion.isEmpty()){
            UpdateWrapper<AnswerSheet> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id",id);
            log.info(suggestion);
            updateWrapper.set("suggestion",suggestion);
            boolean update = update(updateWrapper);
            if(update){
                return Result.ok("更新成功");
            }return Result.fail("更新失败");
        }
        return Result.fail("建议不能为空");
    }
    /**
     *  获取建议
     *  @param pageNum  页码
     *  @param pageSize 每页条数
     *  @return
     */
    @Override
    public Result getSuggestion(Long pageNum, Long pageSize) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if(!accessPage(pageNum.intValue(),pageSize.intValue())){
            return Result.fail("参数传递错误");
        }
        Page<AnswerSheet> answerSheetPage = answerSheetMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<AnswerSheet>()
                        .eq(AnswerSheet::getUserId, currentUserId)
                        .select(AnswerSheet::getSuggestion)
                        .orderByDesc(AnswerSheet::getCreatedAt)
        );
        List<String> collect = answerSheetPage.getRecords().stream().map(AnswerSheet::getSuggestion).collect(Collectors.toList());


        PageDTO<String> pageDTO = new PageDTO<>();

        pageDTO.setRows(collect);
        pageDTO.setTotal(answerSheetPage.getTotal());
        pageDTO.setTotalPage(answerSheetPage.getPages());
        return Result.ok(pageDTO);
    }

    @Override
    public Result getNoted(Integer pageNum, Integer pageSize) {
        //检查问卷参数
        if(!accessPage(pageNum, pageSize)){
            return Result .fail("参数传递错误");
        }

        // 分页查询
        Page<HealthDetail> healthDetailPage = null;
        try {
            healthDetailPage = healthDetailMapper.selectPage(
                    new Page<>(pageNum, pageSize),
                    new QueryWrapper<HealthDetail>()
                            .orderByAsc("score")
                            .lt( "score /total_size", 60)
            );
        } catch (Exception e) {
            log.error("分页查询重点关注学生失败", e);
            return Result.fail("分页查询重点关注学生失败");
        }

        //  封装分页结果
        PageDTO<HealthDetail> pageDTO = new PageDTO<>();
        pageDTO.setRows(healthDetailPage.getRecords());
        pageDTO.setTotal(healthDetailPage.getTotal());
        pageDTO.setTotalPage(healthDetailPage.getPages());


        return Result.ok(pageDTO);


    }

    @Override
    public Result selectOne(Long id) {
        QuestionnaireResponseVO questionnaireResponseVO = questionnaireResponseMapper.selectOne(id);
        if(questionnaireResponseVO == null){
            return Result.fail("未找到");
        }
        return Result.ok(questionnaireResponseVO);
    }

    private boolean accessPage(Integer pageNum, Integer pageSize) {
        return pageNum >= 1 && pageSize >= 1;
    }
}