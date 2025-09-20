package com.ape.apesystem.service.impl;

import com.ape.apesystem.domain.AssignmentSubmission;
import com.ape.apesystem.mapper.AssignmentSubmissionMapper;
import com.ape.apesystem.service.AssignmentSubmissionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class AssignmentSubmissionServiceImpl extends ServiceImpl<AssignmentSubmissionMapper, AssignmentSubmission> implements AssignmentSubmissionService {
}