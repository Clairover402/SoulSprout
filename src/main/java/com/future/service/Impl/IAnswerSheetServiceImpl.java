package com.future.service.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.AnswerSheet;
import com.future.domain.DTO.CacheAnswerSheetDTO;
import com.future.domain.DTO.PageDTO;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;
import com.future.domain.vo.AnswerSheetVO;
import com.future.mapper.AnswerSheetMapper;
import com.future.service.IAnswerSheetService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class IAnswerSheetServiceImpl extends ServiceImpl<AnswerSheetMapper, AnswerSheet> implements IAnswerSheetService {

    @Resource
    private AnswerSheetMapper answerSheetMapper;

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
        Page<CacheAnswerSheetDTO> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<AnswerSheet> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(AnswerSheet::getQuestionnaireId,AnswerSheet::getTotalScore);
        return Result.ok(page);
    }
}
