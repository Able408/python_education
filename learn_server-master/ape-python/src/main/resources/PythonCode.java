// src/main/java/com/ape/python/domain/PythonCode.java
package com.ape.python.domain;

import com.ape.apecommon.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author shaozhujie
 * @version 1.0
 * @description: Python代码文件实体
 * @date 2024/01/15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("ape_python_code")
public class PythonCode extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private String id;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 代码内容
     */
    private String codeContent;

    /**
     * 提交用户ID
     */
    private String userId;

    /**
     * 作业ID
     */
    private String homeworkId;

    /**
     * 运行结果
     */
    private String result;

    /**
     * 运行状态
     */
    private String status;

    /**
     * 查重结果
     */
    private Double similarity;

    /**
     * 评分
     */
    private Double score;

    /**
     * 评语
     */
    private String comment;

    /**
     * 删除标志
     */
    @TableLogic
    private Integer delFlag;
}

// src/main/java/com/ape/python/domain/CodeSimilarity.java
package com.ape.python.domain;

import com.ape.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 代码相似度实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CodeSimilarity extends BaseEntity {

    /** 主键ID */
    private Long id;

    /** 代码1的ID */
    private Long codeId1;

    /** 代码2的ID */
    private Long codeId2;

    /** 相似度 */
    private Double similarity;

    /** 相似部分详情 */
    private String similarityDetail;

    /** 检测时间 */
    private Date checkTime;
}

// src/main/java/com/ape/python/domain/Assignment.java
package com.ape.python.domain;

import com.ape.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 作业实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Assignment extends BaseEntity {

    /** 主键ID */
    private Long id;

    /** 作业标题 */
    private String title;

    /** 作业描述 */
    private String description;

    /** 截止时间 */
    private Date deadline;

    /** 班级ID */
    private Long classId;

    /** 班级名称 */
    private String className;

    /** 创建者ID */
    private Long creatorId;

    /** 创建者姓名 */
    private String creatorName;

    /** 状态：1-进行中，2-已结束 */
    private Integer status;
}

// src/main/java/com/ape/python/domain/vo/ExecuteCodeVO.java
package com.ape.python.domain.vo;

import lombok.Data;

/**
 * 代码执行请求VO
 */
@Data
public class ExecuteCodeVO {

    /** 代码内容 */
    private String code;

    /** 执行超时时间（秒） */
    private Integer timeout;

    /** 是否保存执行结果 */
    private Boolean saveResult;

    /** 学生ID */
    private String studentId;

    /** 学生姓名 */
    private String studentName;

    /** 作业ID */
    private Long assignmentId;
}

// src/main/java/com/ape/python/domain/vo/ExecuteResultVO.java
package com.ape.python.domain.vo;

import lombok.Data;

/**
 * 代码执行结果VO
 */
@Data
public class ExecuteResultVO {

    /** 执行状态：success, error, timeout */
    private String status;

    /** 标准输出 */
    private String stdout;

    /** 标准错误 */
    private String stderr;

    /** 执行耗时（毫秒） */
    private Long executionTime;

    /** 错误信息 */
    private String errorMessage;

    public static ExecuteResultVO success(String stdout, Long executionTime) {
        ExecuteResultVO result = new ExecuteResultVO();
        result.setStatus("success");
        result.setStdout(stdout);
        result.setExecutionTime(executionTime);
        return result;
    }

    public static ExecuteResultVO error(String stderr, String errorMessage) {
        ExecuteResultVO result = new ExecuteResultVO();
        result.setStatus("error");
        result.setStderr(stderr);
        result.setErrorMessage(errorMessage);
        return result;
    }

    public static ExecuteResultVO timeout(Long executionTime) {
        ExecuteResultVO result = new ExecuteResultVO();
        result.setStatus("timeout");
        result.setExecutionTime(executionTime);
        result.setErrorMessage("执行超时");
        return result;
    }
}

// src/main/java/com/ape/python/domain/vo/SimilarityCheckVO.java
package com.ape.python.domain.vo;

import lombok.Data;

/**
 * 代码相似度检查请求VO
 */
@Data
public class SimilarityCheckVO {

    /** 作业ID */
    private Long assignmentId;

    /** 检查阈值 */
    private Double threshold;
}

// src/main/java/com/ape/python/domain/vo/SimilarityResultVO.java
package com.ape.python.domain.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 代码相似度检查结果VO
 */
@Data
public class SimilarityResultVO {

    /** 相似度 */
    private Double similarity;

    /** 代码1信息 */
    private Map<String, Object> code1Info;

    /** 代码2信息 */
    private Map<String, Object> code2Info;

    /** 相似部分 */
    private List<Map<String, Object>> similarParts;
}