package com.example.stocks.serviceImpl;


import com.example.stocks.cache.DeepSeekCacheService;
import com.example.stocks.config.DeepSeekConfig;
import com.example.stocks.deepseekvo.DeepSeekRequest;
import com.example.stocks.deepseekvo.DeepSeekResponse;
import com.example.stocks.model.*;
import com.example.stocks.service.AIAnalysisService;
import com.example.stocks.vo.*;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

/**
 * DeepSeek模型分析器
 */
@Service("deepSeekAnalysisService")
public class DeepSeekAnalysisService implements AIAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(DeepSeekAnalysisService.class);

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    @Autowired
    private DeepSeekCacheService cacheService;

    private final WebClient webClient;
    private final Gson gson;

    public DeepSeekAnalysisService() {
        this.webClient = WebClient.builder().build();
        this.gson = new Gson();
    }

    @Override
    public GeminiAnalysisResult analyzeStock(
            String stockCode,
            String stockName,
            List<StockData> klineData,
            TechnicalIndicator indicators,
            TrendAnalysis trendAnalysis,
            ChipDistribution chipDistribution) {

        int days = klineData != null && !klineData.isEmpty() ? klineData.size() : 100;

        // 尝试从缓存获取
        GeminiAnalysisResult cachedResult = cacheService.getFromCache(stockCode, days);
        if (cachedResult != null) {
            logger.info("使用缓存的DeepSeek分析结果: {}", stockCode);
            cachedResult.setSuccess(true);
            cachedResult.setFromCache(true);
            return cachedResult;
        }

        GeminiAnalysisResult result = new GeminiAnalysisResult();

        try {
            logger.info("开始调用 DeepSeek API 分析股票: {}", stockCode);

            // 构建 Prompt
            String prompt = GeminiPromptBuilder.buildStockAnalysisPrompt(
                    stockCode, stockName, klineData, indicators, trendAnalysis, chipDistribution);

            logger.debug("Prompt 长度: {}", prompt.length());

            // 构建请求
            DeepSeekRequest request = new DeepSeekRequest(prompt);
            request.setModel(deepSeekConfig.getModel());
            String requestBody = gson.toJson(request);

            // 调用 DeepSeek API
            String response = callDeepSeekAPI(requestBody);

            if (response == null || response.isEmpty()) {
                result.setSuccess(false);
                result.setAnalysis("AI 分析服务无响应");
                return result;
            }

            // 解析响应
            GeminiAnalysisResult aiResult = parseDeepSeekResponse(response);
            
            if (aiResult != null) {
                aiResult.setSuccess(true);
                aiResult.setFromCache(false);

                // 保存到缓存
                cacheService.saveToCache(stockCode, days, aiResult);
                return aiResult;
            } else {
                result.setSuccess(false);
                result.setAnalysis("AI 分析结果解析失败");
                return result;
            }

        } catch (Exception e) {
            logger.error("DeepSeek 分析失败: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setAnalysis("AI 分析失败: " + e.getMessage());
            return result;
        }
    }

    private String callDeepSeekAPI(String requestBody) {
        try {
            String url = deepSeekConfig.getApiUrl();
            
            logger.info("调用 DeepSeek API: {}", url);

            String response = webClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + deepSeekConfig.getApiKey())
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            logger.info("DeepSeek API 调用成功");
            return response;

        } catch (Exception e) {
            logger.error("调用 DeepSeek API 失败: {}", e.getMessage(), e);
            throw new RuntimeException("DeepSeek API 调用失败: " + e.getMessage(), e);
        }
    }

    private GeminiAnalysisResult parseDeepSeekResponse(String response) {
        try {
            // 首先解析 DeepSeek 的响应结构
            DeepSeekResponse deepSeekResponse = gson.fromJson(response, DeepSeekResponse.class);
            
            String generatedText = deepSeekResponse.getGeneratedText();
            
            if (generatedText == null || generatedText.isEmpty()) {
                logger.warn("DeepSeek 返回内容为空");
                return null;
            }

            logger.debug("DeepSeek 原始响应: {}", generatedText);

            // 尝试从文本中提取 JSON
            String jsonContent = extractJsonFromText(generatedText);
            
            if (jsonContent == null) {
                logger.warn("无法从响应中提取 JSON");
                GeminiAnalysisResult fallback = new GeminiAnalysisResult();
                fallback.setAnalysis(generatedText);
                fallback.setRecommendation("请参考详细分析");
                fallback.setSentiment("未知");
                return fallback;
            }

            // 解析 JSON 为结果对象
            JsonObject jsonObject = JsonParser.parseString(jsonContent).getAsJsonObject();
            
            GeminiAnalysisResult result = new GeminiAnalysisResult();
            result.setAnalysis(jsonObject.has("analysis") ? jsonObject.get("analysis").getAsString() : "");
            result.setRecommendation(jsonObject.has("recommendation") ? jsonObject.get("recommendation").getAsString() : "");
            result.setSentiment(jsonObject.has("sentiment") ? jsonObject.get("sentiment").getAsString() : "");
            result.setTargetPrice(jsonObject.has("targetPrice") ? jsonObject.get("targetPrice").getAsString() : "");
            result.setStopLoss(jsonObject.has("stopLoss") ? jsonObject.get("stopLoss").getAsString() : "");
            result.setRiskWarning(jsonObject.has("riskWarning") ? jsonObject.get("riskWarning").getAsString() : "");

            return result;

        } catch (Exception e) {
            logger.error("解析 DeepSeek 响应失败: {}", e.getMessage(), e);
            return null;
        }
    }

    private String extractJsonFromText(String text) {
        try {
            // 尝试直接解析
            JsonParser.parseString(text);
            return text;
        } catch (Exception e) {
            // 如果不是纯 JSON，尝试提取 JSON 部分
            int jsonStart = text.indexOf("{");
            int jsonEnd = text.lastIndexOf("}");
            
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                String jsonStr = text.substring(jsonStart, jsonEnd + 1);
                try {
                    JsonParser.parseString(jsonStr);
                    return jsonStr;
                } catch (Exception ex) {
                    logger.warn("提取的 JSON 仍然无效: {}", ex.getMessage());
                }
            }
            return null;
        }
    }
}
