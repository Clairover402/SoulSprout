package com.future.service.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.AnswerSheet;
import com.future.domain.DTO.PageDTO;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;
import com.future.domain.vo.AnswerSheetVO;
import com.future.mapper.AnswerSheetMapper;
import com.future.service.IAnswerSheetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.future.allUtils.constants.RedisConstants.ANSWER_SHEET_KEY;
import static com.future.allUtils.constants.RedisConstants.USER_QUESTIONNAIRE_KEY;
@Slf4j
@Service
public class IAnswerSheetServiceImpl extends ServiceImpl<AnswerSheetMapper, AnswerSheet> implements IAnswerSheetService {

    @Resource
    private AnswerSheetMapper answerSheetMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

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
    return Result.ok();
    }
    /**
     *  学会健康情况表
     * @Param pageNum pageSize
     */
    @Override
    public Result getHealthDetail(Integer pageNum, Integer pageSize,String real_name) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if(pageNum <1 ||  pageSize < 1 ){
            return Result.fail("参数传递错误");
        }
        //  分页查询(计算起始索引)
        int startIndex = (pageNum - 1) * pageSize;
        Map<String,Object> mp =new HashMap<>();
        mp.put("start_index",startIndex);
        mp.put("page_size",pageSize);
        mp.put("user_id",currentUserId);
        List<AnswerSheetVO> healthDetailList = answerSheetMapper.getHealthDetailByPage(mp);
        log.info(healthDetailList.toString());
        //总次数
        Set<String> members = stringRedisTemplate.opsForSet().members(USER_QUESTIONNAIRE_KEY + currentUserId);
        log.info(members.toString());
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
}
