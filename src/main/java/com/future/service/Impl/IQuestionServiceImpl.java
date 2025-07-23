package com.future.service.Impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.entity.Question;
import com.future.mapper.QuestionMapper;
import com.future.service.IQuestionService;

public class IQuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements IQuestionService {
}
