package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.AnswerSheet;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;

public interface IAnswerSheetService extends IService<AnswerSheet> {
    Result getByConditionAndPage(AnswerSheetQuery query);

    Result getEveryQuestionnaireAverageScore(Integer pageNum ,Integer pageSize);
}
