package com.example.stocks.service;

import com.example.stocks.gemini.GeminiAnalysisService;
import com.example.stocks.serviceImpl.DeepSeekAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AIAnalysisServiceFactory {

    private final GeminiAnalysisService geminiAnalysisService;
    private final DeepSeekAnalysisService deepSeekAnalysisService;

    @Autowired
    public AIAnalysisServiceFactory(
            GeminiAnalysisService geminiAnalysisService,
            DeepSeekAnalysisService deepSeekAnalysisService) {
        this.geminiAnalysisService = geminiAnalysisService;
        this.deepSeekAnalysisService = deepSeekAnalysisService;
    }

    /**
     * 获取指定类型的AI分析服务
     *
     * @param aiType AI类型 ("gemini" 或 "deepseek")
     * @return AI分析服务实例
     */
    public Object getService(String aiType) {
        if ("deepseek".equalsIgnoreCase(aiType)) {
            return deepSeekAnalysisService;
        } else {
            // 默认使用Gemini
            return geminiAnalysisService;
        }
    }
}
