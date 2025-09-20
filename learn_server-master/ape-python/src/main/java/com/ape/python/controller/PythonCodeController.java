package com.ape.python.controller;

import com.ape.apecommon.annotation.Log;
import com.ape.apecommon.domain.Result;
import com.ape.apecommon.enums.BusinessType;
import com.ape.apeframework.utils.ShiroUtils;
import com.ape.python.domain.PythonCode;
import com.ape.python.service.PythonExecutionService;
import com.ape.python.service.CodeSimilarityService;
import com.ape.python.service.PythonCodeService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Date;

/**
 * @author shaozhujie
 * @version 1.0
 * @description: Python代码文件Controller
 * @date 2024/01/15
 */
@Controller
@ResponseBody
@RequestMapping("python")
public class PythonCodeController {

    @Autowired
    private PythonCodeService pythonCodeService;

    @Autowired
    private PythonExecutionService executionService;
    
    @Autowired
    private CodeSimilarityService similarityService;

    /**
     * 上传Python代码文件
     */
    @Log(name = "上传Python代码文件", type = BusinessType.INSERT)
    @PostMapping("uploadCode")
    public Result uploadCode(@RequestParam("file") MultipartFile file, @RequestParam("homeworkId") String homeworkId,@RequestParam("userId") String userId,@RequestParam("userName") String userName) {
        if (file.isEmpty()) {
            return Result.fail("上传的文件不能为空!");
        }

        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".py")) {
            return Result.fail("请上传Python文件(.py)!");
        }

        try {
            // 创建文件存储目录
            String filePath = System.getProperty("user.dir") + System.getProperty("file.separator") + "python";
            File dir = new File(filePath);
            if (!dir.exists()) {
                boolean mkdir = dir.mkdir();
                if (!mkdir) {
                    return Result.fail("创建文件存储目录失败!");
                }
            }

            // 生成文件名
            String fileName = System.currentTimeMillis() + "_" + originalFilename;
            File dest = new File(filePath + System.getProperty("file.separator") + fileName);

            // 保存文件
            try {
                file.transferTo(dest);
            } catch (IOException e) {
                return Result.fail("文件保存失败: " + e.getMessage());
            }

            // 读取文件内容
            String codeContent;
            try {
                codeContent = new String(Files.readAllBytes(dest.toPath()), StandardCharsets.UTF_8);
            } catch (IOException e) {
                return Result.fail("读取文件内容失败: " + e.getMessage());
            }

            // 创建PythonCode对象
            PythonCode pythonCode = new PythonCode();
            pythonCode.setFileName(originalFilename);
            pythonCode.setFilePath("/python/" + fileName);
            pythonCode.setCodeContent(codeContent);
            
            pythonCode.setUserId(userId);
            pythonCode.setHomeworkId(homeworkId);
            pythonCode.setStatus("待运行");
            pythonCode.setCreateBy(userName);
            pythonCode.setCreateTime(new Date());
            pythonCode.setUpdateBy(userName);
            pythonCode.setUpdateTime(new Date());
            pythonCode.setDelFlag(0);

            // 保存到数据库
            boolean save = pythonCodeService.save(pythonCode);
            if (save) {
                return Result.success(pythonCode);
            } else {
                return Result.fail("保存到数据库失败");
            }
        } catch (Exception e) {
            return Result.fail("上传失败: " + e.getMessage());
        }
    }

    /**
     * 更新Python代码文件
     */
    @Log(name = "更新Python代码文件", type = BusinessType.UPDATE)
    @PostMapping("updatePythonCode")
    public Result updatePythonCode(@RequestBody PythonCode pythonCode) {
        try {
            // 保存到数据库
            boolean updated = pythonCodeService.updateById(pythonCode);
            if (updated) {
                return Result.success(pythonCode);
            } else {
                return Result.fail("更新代码文件失败");
            }
        } catch (Exception e) {
            return Result.fail("更新失败: " + e.getMessage());
        }
    }


    /**
     * 分页获取Python代码文件
     */
    @Log(name = "分页获取Python代码文件", type = BusinessType.OTHER)
    @PostMapping("getPythonCodePage")
    public Result getPythonCodePage(@RequestBody PythonCode pythonCode) {
        // 构建查询条件，根据权限进行筛选
        QueryWrapper<PythonCode> queryWrapper = new QueryWrapper<>();
        
        // 非管理员只能查看自己的代码
        boolean isAdmin = false;
        try {
            // 用户类型为1表示管理员
            isAdmin = Integer.valueOf(1).equals(ShiroUtils.getUserInfo().getUserType());
            if (!isAdmin) {
                String userId = pythonCode.getUserId();
                queryWrapper.lambda().eq(PythonCode::getUserId, userId);
            }
        } catch (Exception e) {
            // 用户未登录，使用默认过滤
        }
        
        // 添加其他查询条件
        queryWrapper.lambda()
                .eq(StringUtils.isNotBlank(pythonCode.getHomeworkId()), PythonCode::getHomeworkId, pythonCode.getHomeworkId())
                .eq(StringUtils.isNotBlank(pythonCode.getUserId()), PythonCode::getUserId, pythonCode.getUserId())
                .like(StringUtils.isNotBlank(pythonCode.getFileName()), PythonCode::getFileName, pythonCode.getFileName())
                .orderByDesc(PythonCode::getCreateTime);
        
        // 分页查询
        Page<PythonCode> page = new Page<>(pythonCode.getPageNumber(), pythonCode.getPageSize());
        Page<PythonCode> pythonCodePage = pythonCodeService.page(page, queryWrapper);
        return Result.success(pythonCodePage);
    }

    /**
     * 根据id获取Python代码文件
     */
    @Log(name = "根据id获取Python代码文件", type = BusinessType.OTHER)
    @GetMapping("getPythonCodeById")
    public Result getPythonCodeById(@RequestParam("id") String id) {
        PythonCode pythonCode = pythonCodeService.getById(id);
        
        // 权限检查：非管理员只能查看自己的代码
        try {
            // 用户类型为1表示管理员
            boolean isAdmin = Integer.valueOf(1).equals(ShiroUtils.getUserInfo().getUserType());
            if (!isAdmin && !ShiroUtils.getUserInfo().getId().equals(pythonCode.getUserId())) {
                return Result.fail("您没有权限查看此代码文件");
            }
        } catch (Exception e) {
            // 用户未登录，只能查看anonymous用户的代码
            if (!"anonymous".equals(pythonCode.getUserId())) {

                return Result.fail("您没有权限查看此代码文件");
            }
        }
        
        return Result.success(pythonCode);
    }

    /**
     * 下载Python代码文件
     */
    @Log(name = "下载Python代码文件", type = BusinessType.EXPORT)
    @GetMapping("downloadCode/{id}")
    public void downloadCode(@PathVariable("id") String id, HttpServletResponse response) {
        try {
            PythonCode pythonCode = pythonCodeService.getById(id);
            if (pythonCode == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }
            
            // 权限检查：非管理员只能下载自己的代码
            boolean isAdmin = false;
            String currentUserId = "anonymous";
            try {
                // 用户类型为1表示管理员
                isAdmin = Integer.valueOf(1).equals(ShiroUtils.getUserInfo().getUserType());
                currentUserId = ShiroUtils.getUserInfo().getId();
            } catch (Exception e) {
                // 用户未登录，使用默认值
            }
            
            if (!isAdmin && !currentUserId.equals(pythonCode.getUserId()) && !"anonymous".equals(pythonCode.getUserId())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "您没有权限下载此文件");
                return;
            }
            
            // 获取文件完整路径
            String filePath = System.getProperty("user.dir") + pythonCode.getFilePath();
            File file = new File(filePath);
            
            if (!file.exists()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在或已被删除");
                return;
            }
            
            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + pythonCode.getFileName());
            response.setHeader("Content-Length", String.valueOf(file.length()));
            
            // 复制文件到响应输出流
            Files.copy(Paths.get(filePath), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (IOException e) {
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "下载文件时发生错误: " + e.getMessage());
            } catch (IOException ex) {
                // 忽略
            }
        }
    }

    /**
     * 执行Python代码
     */
    @Log(name = "执行Python代码", type = BusinessType.UPDATE)
    @PostMapping("/execute")
    @RequiresPermissions("python:code:execute")
    public Result executeCode(@RequestBody PythonCode pythonCode) {
        try {
            // 权限检查
            // 用户类型为1表示管理员
            boolean isAdmin = Integer.valueOf(1).equals(ShiroUtils.getUserInfo().getUserType());
            String currentUserId = ShiroUtils.getUserInfo().getId();
            
            // 从数据库获取最新代码
            PythonCode dbCode = pythonCodeService.getById(pythonCode.getId());
            if (dbCode == null) {
                return Result.fail("代码文件不存在");
            }
            
            // 非管理员只能执行自己的代码
            if (!isAdmin && !currentUserId.equals(dbCode.getUserId())) {
                return Result.fail("您没有权限执行此代码");
            }
            
            // 执行代码
            String result = executionService.executePythonCode(dbCode.getCodeContent());
            dbCode.setResult(result);
            dbCode.setStatus("已运行");
            dbCode.setUpdateBy(currentUserId);
            dbCode.setUpdateTime(new Date());
            
            // 更新到数据库
            pythonCodeService.updateById(dbCode);
            return Result.success(dbCode);
        } catch (Exception e) {
            return Result.fail("执行代码失败: " + e.getMessage());
        }
    }
    
    /**
     * 代码查重比较
     */
    @Log(name = "代码查重比较", type = BusinessType.OTHER)
    @PostMapping("/compare")
    @RequiresPermissions("python:code:compare")
    public Result compareCode(@RequestBody PythonCode[] codes) {
        if (codes.length != 2) {
            return Result.fail("需要提供两个代码进行比较");
        }
        
        try {
            // 权限检查
            // 用户类型为1表示管理员
            boolean isAdmin = Integer.valueOf(1).equals(ShiroUtils.getUserInfo().getUserType());
            String currentUserId = ShiroUtils.getUserInfo().getId();
            
            // 从数据库获取最新代码
            PythonCode code1 = pythonCodeService.getById(codes[0].getId());
            PythonCode code2 = pythonCodeService.getById(codes[1].getId());
            
            if (code1 == null || code2 == null) {
                return Result.fail("代码文件不存在");
            }
            
            // 非管理员只能比较自己的代码
            if (!isAdmin && (!currentUserId.equals(code1.getUserId()) || !currentUserId.equals(code2.getUserId()))) {
                return Result.fail("您没有权限比较这些代码");
            }
            
            // 计算相似度
            double similarity = similarityService.calculateSimilarity(
                code1.getCodeContent(),
                code2.getCodeContent()
            );
            
            // 更新相似度
            code1.setSimilarity(similarity);
            code1.setUpdateBy(currentUserId);
            code1.setUpdateTime(new Date());
            pythonCodeService.updateById(code1);
            
            return Result.success(similarity);
        } catch (Exception e) {
            return Result.fail("比较代码失败: " + e.getMessage());
        }
    }
} 