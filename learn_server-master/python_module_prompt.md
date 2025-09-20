# Python代码执行与查重模块实现说明

## 1. 项目架构设计

### 1.1 模块划分
- 创建新模块 `ape-python`，用于处理Python代码相关的功能
- 模块结构：
```
ape-python/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/ape/python/
│   │   │       ├── controller/    # 控制器层
│   │   │       ├── service/       # 服务层
│   │   │       ├── domain/        # 实体类
│   │   │       ├── util/          # 工具类
│   │   │       └── config/        # 配置类
│   │   └── resources/
│   │       └── application.yml    # 配置文件
│   └── test/                      # 测试代码
```

### 1.2 核心功能
1. Python代码执行环境
2. 代码查重功能
3. 结果展示接口

## 2. 代码实现

### 2.1 修改根pom.xml
```xml
<modules>
    <module>ape-admin</module>
    <module>ape-common</module>
    <module>ape-framework</module>
    <module>ape-generator</module>
    <module>ape-quartz</module>
    <module>ape-system</module>
    <module>ape-python</module>
</modules>
```

### 2.2 创建ape-python模块的pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <artifactId>ape-python</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>ape-python</name>
    <description>Python代码执行和查重模块</description>

    <parent>
        <artifactId>BACK_STAGE_SERVER</artifactId>
        <groupId>com.ape</groupId>
        <version>0.0.1-SNAPSHOT</version>
    </parent>

    <dependencies>
        <!-- 框架依赖 -->
        <dependency>
            <groupId>com.ape</groupId>
            <artifactId>ape-framework</artifactId>
            <version>0.0.1-SNAPSHOT</version>
        </dependency>
        
        <!-- Docker Java API -->
        <dependency>
            <groupId>com.github.docker-java</groupId>
            <artifactId>docker-java-core</artifactId>
            <version>3.2.13</version>
        </dependency>
        
        <!-- 工具类 -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
        </dependency>
        
        <!-- 测试依赖 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring-boot.version}</version>
            </plugin>
        </plugins>
    </build>
</project>
```

### 2.3 实体类：PythonCode.java
```java
package com.ape.python.domain;

import lombok.Data;
import java.util.Date;

@Data
public class PythonCode {
    private Long id;
    private String studentId;      // 学生ID
    private String studentName;    // 学生姓名
    private String codeContent;    // 代码内容
    private String result;         // 运行结果
    private Double similarity;     // 相似度
    private Date submitTime;       // 提交时间
    private String status;         // 状态：待运行/已运行/运行失败
    private String errorMessage;   // 错误信息
}
```

### 2.4 代码执行服务：PythonExecutionService.java
```java
package com.ape.python.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.core.command.ExecStartResultCallback;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;

@Service
public class PythonExecutionService {
    
    private final DockerClient dockerClient;
    
    public PythonExecutionService() {
        DefaultDockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder().build();
        this.dockerClient = DockerClientBuilder.getInstance(config).build();
    }
    
    public String executePythonCode(String code) {
        try {
            // 创建临时容器
            CreateContainerResponse container = dockerClient.createContainerCmd("python:3.9")
                    .withCmd("python", "-c", code)
                    .exec();
            
            // 启动容器
            dockerClient.startContainerCmd(container.getId()).exec();
            
            // 等待执行完成
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ByteArrayOutputStream errorStream = new ByteArrayOutputStream();
            
            ExecCreateCmdResponse execCreateCmdResponse = dockerClient.execCreateCmd(container.getId())
                    .withAttachStdout(true)
                    .withAttachStderr(true)
                    .withCmd("python", "-c", code)
                    .exec();
            
            dockerClient.execStartCmd(execCreateCmdResponse.getId())
                    .exec(new ExecStartResultCallback(outputStream, errorStream))
                    .awaitCompletion(30, TimeUnit.SECONDS);
            
            // 清理容器
            dockerClient.removeContainerCmd(container.getId()).withForce(true).exec();
            
            String error = errorStream.toString();
            if (!error.isEmpty()) {
                return "Error: " + error;
            }
            
            return outputStream.toString();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}
```

### 2.5 代码查重服务：CodeSimilarityService.java
```java
package com.ape.python.service;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

@Service
public class CodeSimilarityService {
    
    public double calculateSimilarity(String code1, String code2) {
        // 预处理代码
        String processedCode1 = preprocessCode(code1);
        String processedCode2 = preprocessCode(code2);
        
        // 计算最长公共子序列
        int lcsLength = calculateLCS(processedCode1, processedCode2);
        
        // 计算相似度
        int maxLength = Math.max(processedCode1.length(), processedCode2.length());
        return (double) lcsLength / maxLength;
    }
    
    private String preprocessCode(String code) {
        // 移除注释
        code = removeComments(code);
        // 移除空白字符
        code = code.replaceAll("\\s+", "");
        return code;
    }
    
    private String removeComments(String code) {
        // 移除单行注释
        code = code.replaceAll("#.*$", "");
        // 移除多行注释
        code = code.replaceAll("\"\"\".*?\"\"\"", "");
        code = code.replaceAll("'''.*?'''", "");
        return code;
    }
    
    private int calculateLCS(String str1, String str2) {
        int m = str1.length();
        int n = str2.length();
        int[][] dp = new int[m + 1][n + 1];
        
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (str1.charAt(i - 1) == str2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        
        return dp[m][n];
    }
}
```

### 2.6 控制器：PythonCodeController.java
```java
package com.ape.python.controller;

import com.ape.python.domain.PythonCode;
import com.ape.python.service.PythonExecutionService;
import com.ape.python.service.CodeSimilarityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/python")
public class PythonCodeController {
    
    @Autowired
    private PythonExecutionService executionService;
    
    @Autowired
    private CodeSimilarityService similarityService;
    
    @PostMapping("/execute")
    public PythonCode executeCode(@RequestBody PythonCode pythonCode) {
        // 执行代码
        String result = executionService.executePythonCode(pythonCode.getCodeContent());
        pythonCode.setResult(result);
        pythonCode.setStatus("已运行");
        return pythonCode;
    }
    
    @PostMapping("/compare")
    public double compareCode(@RequestBody PythonCode[] codes) {
        if (codes.length != 2) {
            throw new IllegalArgumentException("需要提供两个代码进行比较");
        }
        return similarityService.calculateSimilarity(
            codes[0].getCodeContent(),
            codes[1].getCodeContent()
        );
    }
}
```

## 3. 实现说明

### 3.1 代码运行环境
- 使用 Docker 容器运行 Python 代码，确保环境隔离
- 通过 Docker Java API 控制容器的创建、执行和清理
- 设置超时机制，防止代码无限执行

### 3.2 代码查重功能
- 使用最长公共子序列（LCS）算法计算代码相似度
- 代码预处理：移除注释和空白字符
- 相似度计算：基于处理后的代码计算

### 3.3 API 接口
- `/api/python/execute`：执行 Python 代码
- `/api/python/compare`：比较两段代码的相似度

## 4. 后续工作
1. 前端界面开发
2. Docker 环境配置
3. 代码安全性检查
4. 查重算法优化
5. 代码执行历史记录

## 5. 注意事项
1. 需要安装 Docker 并配置好环境
2. 建议添加代码执行时间限制
3. 可以添加代码格式化和美化功能
4. 考虑添加代码执行历史记录 