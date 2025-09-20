package com.ape.python.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.core.command.ExecStartResultCallback;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;

@Service
public class PythonExecutionService {
    
    private final DockerClient dockerClient;
    
    public PythonExecutionService() {
        DockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder().build();
        this.dockerClient = DockerClientImpl.getInstance(config);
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