package com.future.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.Option;
import com.future.mapper.OptionMapper;
import com.future.service.IOptionService;
import org.springframework.stereotype.Service;

@Service
public class IOptionServiceImpl extends ServiceImpl<OptionMapper, Option>implements IOptionService {
}
