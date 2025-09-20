package com.ape.apeadmin.controller.assignment;

import com.ape.apecommon.annotation.Log;
import com.ape.apecommon.domain.Result;
import com.ape.apecommon.enums.BusinessType;
import com.ape.apecommon.enums.ResultCode;
import com.ape.apesystem.domain.Assignment;
import com.ape.apesystem.domain.AssignmentVo;
import com.ape.apesystem.mapper.ApeAccountMapper;
import com.ape.apesystem.service.ApeTaskService;
import com.ape.apesystem.service.ApeUserService;
import com.ape.apesystem.service.AssignmentService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("assignment")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;
    @Autowired
    private ApeAccountMapper apeAccountMapper;

    /** 分页查询作业 */
    @PostMapping("getPage")
    @Log(name = "分页查询作业", type = BusinessType.OTHER)
    public Result getPage(@RequestBody Assignment assignment) {
        // 设置分页默认值
        int pageNum = assignment.getPageNumber() != null ? assignment.getPageNumber() : 1;
        int pageSize = assignment.getPageSize() != null ? assignment.getPageSize() : 10;

        Page<Assignment> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Assignment> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .like(StringUtils.isNotBlank(assignment.getTitle()), Assignment::getTitle, assignment.getTitle())
                .eq(assignment.getCourseId() != null, Assignment::getCourseId, assignment.getCourseId());
        Page<Assignment> assignmentPage = assignmentService.page(page, queryWrapper);
        return Result.success(assignmentPage);
    }

    @Autowired
    private ApeUserService apeUserService;

    @Autowired
    private ApeTaskService apeTaskService;

    /** 根据id查询作业 */
    @GetMapping("getById")
    @Log(name = "根据id查询作业", type = BusinessType.OTHER)
    public Result getById(@RequestParam("id") String id) {
        Assignment assignment = assignmentService.getById(id);
        AssignmentVo assignmentVo = new AssignmentVo();
        BeanUtils.copyProperties(assignment, assignmentVo);
        assignmentVo.setTeacherName(apeUserService.getById(assignmentVo.getTeacherId()).getUserName());
        assignmentVo.setCourseName(apeTaskService.getById(assignmentVo.getCourseId()).getName());
        return Result.success(assignmentVo);
    }

    /** 保存作业 */
    @PostMapping("save")
    @Log(name = "保存作业", type = BusinessType.INSERT)
    public Result save(@RequestBody Assignment assignment) {
        boolean save = assignmentService.save(assignment);
        if (save) {
            return Result.success();
        } else {
            return Result.fail(ResultCode.COMMON_DATA_OPTION_ERROR.getMessage());
        }
    }

    /** 编辑作业 */
    @PostMapping("edit")
    @Log(name = "编辑作业", type = BusinessType.UPDATE)
    public Result edit(@RequestBody Assignment assignment) {
        boolean edit = assignmentService.updateById(assignment);
        if (edit) {
            return Result.success();
        } else {
            return Result.fail(ResultCode.COMMON_DATA_OPTION_ERROR.getMessage());
        }
    }

    /** 删除作业 */
    @GetMapping("remove")
    @Log(name = "删除作业", type = BusinessType.DELETE)
    public Result remove(@RequestParam("ids") String ids) {
        if (StringUtils.isNotBlank(ids)) {
            String[] asList = ids.split(",");
            for (String id : asList) {
                assignmentService.removeById(Long.parseLong(id));
            }
            return Result.success();
        } else {
            return Result.fail("作业id不能为空！");
        }
    }
}