package com.ape.apeadmin.controller.assignment;

import com.ape.apecommon.annotation.Log;
import com.ape.apecommon.domain.Result;
import com.ape.apecommon.enums.BusinessType;
import com.ape.apecommon.enums.ResultCode;
import com.ape.apesystem.domain.AssignmentSubmission;
import com.ape.apesystem.service.AssignmentSubmissionService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("assignment-submission")
public class AssignmentSubmissionController {

    @Autowired
    private AssignmentSubmissionService submissionService;

    /** 分页查询作业提交 */
    @Log(name = "分页查询作业提交", type = BusinessType.OTHER)
    @PostMapping("getPage")
    public Result getPage(@RequestBody AssignmentSubmission submission) {
        Page<AssignmentSubmission> page = new Page<>(submission.getPageNumber(), submission.getPageSize());
        QueryWrapper<AssignmentSubmission> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(submission.getAssignmentId() != null, AssignmentSubmission::getAssignmentId, submission.getAssignmentId())
                .eq(StringUtils.isNotBlank(submission.getStudentId()), AssignmentSubmission::getStudentId, submission.getStudentId())
                .eq(submission.getSubmissionStatus() != null, AssignmentSubmission::getSubmissionStatus, submission.getSubmissionStatus());
        Page<AssignmentSubmission> submissionPage = submissionService.page(page, queryWrapper);
        return Result.success(submissionPage);
    }

    /** 根据id查询作业提交 */
    @GetMapping("getById")
    @Log(name = "根据id查询作业提交", type = BusinessType.OTHER)
    public Result getById(@RequestParam("id") Long id) {
        AssignmentSubmission submission = submissionService.getById(id);
        return Result.success(submission);
    }

    /** 保存作业提交 */
    @PostMapping("save")
    @Log(name = "保存作业提交", type = BusinessType.INSERT)
    public Result save(@RequestBody AssignmentSubmission submission) {
        boolean save = submissionService.save(submission);
        if (save) {
            return Result.success();
        } else {
            return Result.fail(ResultCode.COMMON_DATA_OPTION_ERROR.getMessage());
        }
    }

    /** 编辑作业提交 */
    @PostMapping("edit")
    @Log(name = "编辑作业提交", type = BusinessType.UPDATE)
    public Result edit(@RequestBody AssignmentSubmission submission) {
        boolean edit = submissionService.updateById(submission);
        if (edit) {
            return Result.success();
        } else {
            return Result.fail(ResultCode.COMMON_DATA_OPTION_ERROR.getMessage());
        }
    }

    /** 删除作业提交 */
    @GetMapping("remove")
    @Log(name = "删除作业提交", type = BusinessType.DELETE)
    public Result remove(@RequestParam("ids") String ids) {
        if (StringUtils.isNotBlank(ids)) {
            String[] asList = ids.split(",");
            for (String id : asList) {
                submissionService.removeById(Long.parseLong(id));
            }
            return Result.success();
        } else {
            return Result.fail("作业提交id不能为空！");
        }
    }

    /** 教师批改作业 */
    @PostMapping("grade")
    @Log(name = "批改作业", type = BusinessType.UPDATE)
    public Result grade(@RequestBody AssignmentSubmission submission) {
        if (submission.getId() == null || submission.getScore() == null) {
            return Result.fail("作业ID和分数不能为空");
        }

        AssignmentSubmission existing = submissionService.getById(submission.getId());
        if (existing == null) {
            return Result.fail("作业提交记录不存在");
        }

        existing.setScore(submission.getScore());
        existing.setFeedback(submission.getFeedback());
        existing.setTeacherId(submission.getTeacherId());
        existing.setSubmissionStatus(3); // 设置为已完成

        boolean updated = submissionService.updateById(existing);
        if (updated) {
            return Result.success();
        } else {
            return Result.fail(ResultCode.COMMON_DATA_OPTION_ERROR.getMessage());
        }
    }
}