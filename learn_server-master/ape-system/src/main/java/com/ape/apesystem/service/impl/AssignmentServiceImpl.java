package com.ape.apesystem.service.impl;

import com.ape.apesystem.domain.Assignment;
import com.ape.apesystem.mapper.AssignmentMapper;
import com.ape.apesystem.service.AssignmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class AssignmentServiceImpl extends ServiceImpl<AssignmentMapper, Assignment> implements AssignmentService {
}