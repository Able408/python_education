package com.ape.python.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * Python代码文件实体类
 */
@Data
@TableName("ape_python_code")
public class PythonCode {
    
    /**
     * 主键ID
     */
    @TableId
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
     * 创建者
     */
    private String createBy;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 更新者
     */
    private String updateBy;
    
    /**
     * 更新时间
     */
    private Date updateTime;
    
    /**
     * 删除标志
     */
    private Integer delFlag;
    
    /**
     * 页码（非数据库字段）
     */
    @TableField(exist = false)
    private Integer pageNumber;
    
    /**
     * 每页条数（非数据库字段）
     */
    @TableField(exist = false)
    private Integer pageSize;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("fileName", getFileName())
                .append("filePath", getFilePath())
                .append("codeContent", getCodeContent())
                .append("userId", getUserId())
                .append("homeworkId", getHomeworkId())
                .append("result", getResult())
                .append("status", getStatus())
                .append("similarity", getSimilarity())
                .append("score", getScore())
                .append("comment", getComment())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("delFlag", getDelFlag())
                .toString();
    }
} 