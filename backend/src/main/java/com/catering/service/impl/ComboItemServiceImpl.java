package com.catering.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.catering.entity.ComboItem;
import com.catering.mapper.ComboItemMapper;
import com.catering.service.ComboItemService;
import org.springframework.stereotype.Service;

@Service
public class ComboItemServiceImpl extends ServiceImpl<ComboItemMapper, ComboItem> implements ComboItemService {
}
