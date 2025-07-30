package com.future.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.AnswerDetail;
import com.future.mapper.AnswerDetailMapper;
import com.future.service.IAnswerDetailService;
import org.springframework.stereotype.Service;

@Service
public class IAnswerDetailServiceImpl extends ServiceImpl<AnswerDetailMapper, AnswerDetail> implements IAnswerDetailService {
}
