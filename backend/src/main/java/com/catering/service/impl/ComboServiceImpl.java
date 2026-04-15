package com.catering.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catering.entity.Combo;
import com.catering.mapper.ComboMapper;
import com.catering.service.ComboService;
import org.springframework.stereotype.Service;

@Service
public class ComboServiceImpl extends ServiceImpl<ComboMapper, Combo> implements ComboService {
}
