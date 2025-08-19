package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.AnswerSheet;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;
import org.springframework.stereotype.Service;


public interface IAnswerSheetService extends IService<AnswerSheet> {

    Result getEveryAverage(Integer pageNum, Integer pageSize);

    Result getMyHistoryScore(Integer pageNum ,Integer pageSize);

    Result getHealthTable(Integer pageNum, Integer pageSize,String realName);

    Result getSingle(Integer pageNum ,Integer pageSize,Long id);

    Result updateByT(Long id,String suggestion);

    Result getSuggestion(Long pageNum, Long pageSize);

    Result getNoted(Integer pageNum, Integer pageSize);

    Result selectOne(Long id);

    Result getClassStudents();

    Result getSingleById(Long aLong);
}
