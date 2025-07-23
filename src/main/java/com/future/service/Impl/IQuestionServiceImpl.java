package com.future.service.Impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.Question;
import com.future.mapper.QuestionMapper;
import com.future.service.IQuestionService;
import org.springframework.stereotype.Service;


@Service
public class IQuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements IQuestionService {
}
