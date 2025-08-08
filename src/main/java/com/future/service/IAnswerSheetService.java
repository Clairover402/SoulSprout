package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.AnswerSheet;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;

public interface IAnswerSheetService extends IService<AnswerSheet> {
    Result getByConditionAndPage(AnswerSheetQuery query);

    Result getEveryAverage(Integer pageNum, Integer pageSize);

    Result getMyHistoryScore(Integer pageNum ,Integer pageSize);

    Result getHealthTable(Integer pageNum, Integer pageSize,String realName);

    Result getSingle(Integer pageNum ,Integer pageSize,Long id);

    Result updateByT(Long id,String suggestion);

    Result getSuggestion(Long pageNum, Long pageSize);

    Result getNoted(Integer pageNum, Integer pageSize);

}
