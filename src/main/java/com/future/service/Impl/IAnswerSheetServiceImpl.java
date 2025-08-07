package com.future.service.Impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.AnswerSheet;
import com.future.domain.DTO.PageDTO;
import com.future.domain.HealthDetail;
import com.future.domain.QuestionnaireResponse;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;
import com.future.domain.query.PageQuery;
import com.future.domain.vo.AnswerSheetVO;
import com.future.domain.vo.HealthDetailVO;
import com.future.domain.vo.QuestionnaireResponseVO;
import com.future.domain.vo.SAnswerSheetVo;
import com.future.mapper.AnswerSheetMapper;
import com.future.mapper.HealthDetailMapper;
import com.future.mapper.QuestionnaireResponseMapper;
import com.future.service.IAnswerSheetService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.future.allUtils.constants.RedisCacheConstants.ANSWER_SHEET_PREFIX;
import static com.future.allUtils.constants.RedisConstants.ANSWER_SHEET_KEY;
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

    @Override
    public Result getByConditionAndPage(AnswerSheetQuery query) {
        List<AnswerSheetVO> byCondition = answerSheetMapper.getByCondition(query);
        Long totalCount = answerSheetMapper.countByCondition(query);
        if(totalCount == 0){
            return Result.ok(PageDTO.empty(new Page<AnswerSheetVO>()));
        }
        Long totalPage = totalCount / query.getPageSize();
        return Result.ok(new PageDTO<AnswerSheetVO>()
               .setTotalPage(totalPage)
               .setRows(byCondition)
               .setTotal(totalCount) );
    }

    @Override
    public Result getEveryAverage(Integer pageNum, Integer pageSize) {
        if(!accessPage(pageNum,pageSize)){
            return Result.fail("页码传递错误");
        }
         Integer startIndex = (pageNum - 1) * pageSize;
        List<QuestionnaireResponse> questionnaireResponses = questionnaireResponseMapper.selectByPage(startIndex, pageSize);
        Long total = questionnaireResponseMapper.selectCount(null);
        double pages = Math.ceil((double) total / pageSize);

        List<QuestionnaireResponseVO> collect = questionnaireResponses.stream().map(questionnaireResponse -> {
            QuestionnaireResponseVO questionnaireResponseVO = BeanUtil.copyProperties(questionnaireResponse, QuestionnaireResponseVO.class);
            if(questionnaireResponse.getAnsweredNum()  ==0){
                questionnaireResponseVO.setAverageScore(0);
            }else{
                questionnaireResponseVO.setAverageScore(questionnaireResponse.getScore() / questionnaireResponse.getAnsweredNum());
            }
            return questionnaireResponseVO;
        }).collect(Collectors.toList());
        PageDTO<QuestionnaireResponseVO> pageDTO = new PageDTO<>();
        pageDTO.setTotal(total);
        pageDTO.setRows(collect);
        pageDTO.setTotalPage(Math.round(pages));
        return Result.ok(pageDTO);

    }
    /**
     *  获取历史问卷得分
     */
    @Override
    public Result getMyHistoryScore(Integer pageNum, Integer pageSize) {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if(pageNum <1  || pageSize < 1 ){
                return Result.fail("参数传递错误");
            }
            //  分页查询(计算起始索引)
            int startIndex = (pageNum - 1) * pageSize;
            Map<String ,Object> mp =new HashMap<>();
            mp.put("start_index",startIndex);
            mp.put("page_size",pageSize);
            mp.put("user_id",currentUserId);
            List<SAnswerSheetVo> healthDetailList = answerSheetMapper.getHistory(mp);
            //总次数
            Set<String> members = stringRedisTemplate.opsForSet().members(USER_QUESTIONNAIRE_KEY + currentUserId);
            int totalCount = 0;
            if (members != null) {
               totalCount = members.size();
            }
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);


            Map<String,Object> map = new HashMap<>();
            map.put("healthDetailList",healthDetailList);
            map.put("totalCount",totalCount);
            map.put("totalPages",totalPages);
        return Result.ok(map);
    }

    @Override
    public Result getHealthTable(Integer pageNum, Integer pageSize,String realName) {
        // 启动分页查询
        if(!accessPage(pageNum,pageSize)){
            return Result.fail("页码或者每页大小传递错误");
        }
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询获取结果集（需替换为实际的Mapper查询方法）
        QueryWrapper<HealthDetail> queryWrapper = new QueryWrapper<>();
        if(realName != null){
            queryWrapper.like("real_name",realName);
        }
        List<HealthDetail> healthDetails = healthDetailMapper.selectList(queryWrapper);
        // 封装分页结果
        List<HealthDetailVO> collect = healthDetails.stream().map(healthDetail -> {
            Long size = stringRedisTemplate.opsForSet().size(USER_QUESTIONNAIRE_KEY + healthDetail.getUserId());
            HealthDetailVO healthDetailVO = BeanUtil.copyProperties(healthDetail, HealthDetailVO.class);
            if(size == null){
                log.info("缓存出错了");
                throw new RuntimeException();
            }
            if (size > 0) {
                healthDetailVO.setAverageScore((int) (healthDetail.getScore() / size));
            } else {
                healthDetailVO.setAverageScore(healthDetailVO.getAverageScore());
            }
            return healthDetailVO;
        }).collect(Collectors.toList());
        PageInfo<HealthDetailVO> pageInfo = new PageInfo<>(collect);
        log.info(JSONUtil.toJsonStr(pageInfo));
        return Result.ok(pageInfo);
    }

    @Override
    public Result getSingle(Integer pageNum,Integer pageSize,Long id) {
        if(!accessPage(pageNum,pageSize)){
            return Result.fail("参数传递错误");
        }
        int startIndex = (pageNum - 1) * pageSize;
        Map<String ,Object> mp =new HashMap<>();
        mp.put("start_index",startIndex);
        mp.put("page_size",pageSize);
        mp.put("questionnaire_id",id);
        List<AnswerSheetVO> healthDetailByPage = answerSheetMapper.getHealthDetailByPage(mp);
        Long l = answerSheetMapper.selectCount(new QueryWrapper<AnswerSheet>().eq("questionnaire_id", id));
        Long num = answerSheetMapper.selectCount(new QueryWrapper<AnswerSheet>().lt("total_score", 45));
        PageDTO<AnswerSheetVO> pageDTO = new PageDTO<>();
        pageDTO.setRows(healthDetailByPage);
        pageDTO.setTotal(l);
        pageDTO.setTotalPage((long) Math.ceil((double) l /healthDetailByPage.size()));
        mp.clear();
        mp.put("pageDTO",pageDTO);
        mp.put("warning",num);
        return Result.ok(mp);
    }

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

    @Override
    public Result getSuggestion(Long pageNum, Long pageSize) {
        if(!accessPage(pageNum.intValue(),pageSize.intValue())){
            return Result.fail("参数传递错误");
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Long startIndex = (pageNum - 1) * pageSize;
       Map<String ,Object> mp =new HashMap<>();
       mp.put("user_id",currentUserId);
       mp.put("start_index",startIndex);
       mp.put("page_size",pageSize);
       List<SAnswerSheetVo> history = answerSheetMapper.getHistory(mp);
       Long l = answerSheetMapper.selectCount(new QueryWrapper<AnswerSheet>().eq("user_id", currentUserId));

        PageDTO<String> pageDTO = new PageDTO<>();
        List<String> collect = history.stream().map(SAnswerSheetVo::getSuggestion).collect(Collectors.toList());
        pageDTO.setRows(collect);
        pageDTO.setTotal(l);
        pageDTO.setTotalPage((long) Math.ceil((double) l / pageSize));
        return Result.ok(pageDTO);
    }

    @Override
    public Result getNoted(Integer pageNum, Integer pageSize) {
        //检查问卷参数
        if(!accessPage(pageNum, pageSize)){
            return Result .fail("参数传递错误");
        }
        //  分页查询(计算起始索引)
        int startIndex = (pageNum - 1) * pageSize;
        List<AnswerSheetVO> healthDetailByPage = answerSheetMapper.getHealthDetailByPage(new HashMap<String, Object>() {
            {
                put("page_size", pageSize);
                put("start_index", startIndex);
            }
        });
        //  封装分页结果
        PageDTO<AnswerSheetVO> pageDTO = new PageDTO<>();
        pageDTO.setRows(healthDetailByPage);
        pageDTO.setTotal((long) healthDetailByPage.size());
        pageDTO.setTotalPage((long) Math.ceil((double) healthDetailByPage.size() / pageSize));
        return Result.ok(pageDTO);


    }

    private boolean accessPage(Integer pageNum, Integer pageSize) {
        return pageNum >= 1 && pageSize >= 1;
    }
}