package com.ape.python.service;

import org.springframework.stereotype.Service;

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