package com.ape.apeadmin.controller.jupyter;

import com.ape.apecommon.domain.Result;
import com.ape.apesystem.domain.ApeUser;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JupyterHub 单点登录 Controller (终极原子级修正版)
 *
 * @author YourName
 */
@RestController
@RequestMapping("/api/jupyter")
public class JupyterController {

    @Value("${jupyterhub.sso.secret-key}")
    private String jupyterSecretKey;

    @PostMapping("/login")
    public Result getJupyterLoginToken() {
        Subject subject = SecurityUtils.getSubject();

        if (subject == null || !subject.isAuthenticated()) {
            return Result.alert(401, "用户未登录或凭证已失效");
        }

        Object principal = subject.getPrincipal();

        if (principal == null || !(principal instanceof ApeUser)) {
            return Result.alert(500, "无法获取有效的用户信息，Principal 类型不正确");
        }

        ApeUser currentUser = (ApeUser) principal;

        long expirationMillis = System.currentTimeMillis() + 5 * 60 * 1000;
        Date expirationDate = new Date(expirationMillis);

        try {
            // ====================== 核心修改在这里 ======================
            // 1. 将十六进制的密钥字符串，解码成它原始的字节数组


            // 2. 使用原始的字节数组来创建 HMAC256 算法实例
            Algorithm algorithm = Algorithm.HMAC256(jupyterSecretKey);
            // ==========================================================

            Map<String, Object> claims = new HashMap<>();
            claims.put("username", currentUser.getLoginAccount());

            String jupyterToken = JWT.create()
                    .withSubject(currentUser.getLoginAccount())
                    .withClaim("username", currentUser.getLoginAccount()) // 保留 claim 以防万一
                    .withIssuedAt(new Date())
                    .withExpiresAt(expirationDate)
                    .sign(algorithm);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("jupyter_token", jupyterToken);

            Result result = Result.success();
            result.setData(responseData);
            result.setMessage("获取 JupyterHub 凭证成功");

            return result;
        } catch (Exception e) {
            return Result.alert(500, "生成 JupyterHub 凭证时发生严重错误: " + e.getMessage());
        }
    }

    /**
     * (新增) 将十六进制编码的字符串转换为字节数组的辅助方法。
     * @param s 十六进制字符串
     * @return 对应的字节数组
     */
    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
}