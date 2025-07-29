package com.future.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.AnswerSheet;
import com.future.mapper.AnswerSheetMapper;
import com.future.service.IAnswerSheetService;
import org.springframework.stereotype.Service;

@Service
public class IAnswerSheetServiceImpl extends ServiceImpl<AnswerSheetMapper, AnswerSheet> implements IAnswerSheetService {
}
