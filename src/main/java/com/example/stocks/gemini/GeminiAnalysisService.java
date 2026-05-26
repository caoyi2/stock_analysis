package com.example.stocks.gemini;

import com.example.stocks.config.GeminiConfig;
import com.example.stocks.model.*;
import com.example.stocks.vo.GeminiAnalysisResult;
import com.example.stocks.vo.GeminiPromptBuilder;
import com.example.stocks.vo.GeminiRequest;
import com.example.stocks.vo.GeminiResponse;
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
 * Gemini模型生成器
 */
@Service
public class GeminiAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiAnalysisService.class);

    @Autowired
    private GeminiConfig geminiConfig;

    private final WebClient webClient;
    private final Gson gson;

    public GeminiAnalysisService() {
        this.webClient = WebClient.builder().build();
        this.gson = new Gson();
    }

    public GeminiAnalysisResult analyzeStock(
            String stockCode,
            String stockName,
            List<StockData> klineData,
            TechnicalIndicator indicators,
            TrendAnalysis trendAnalysis,
            ChipDistribution chipDistribution) {

        GeminiAnalysisResult result = new GeminiAnalysisResult();

        try {
            logger.info("开始调用 Gemini API 分析股票: {}", stockCode);

            // 构建 Prompt
            String prompt = GeminiPromptBuilder.buildStockAnalysisPrompt(
                    stockCode, stockName, klineData, indicators, trendAnalysis, chipDistribution);

            logger.debug("Prompt 长度: {}", prompt.length());

            // 构建请求
            GeminiRequest request = new GeminiRequest(prompt);
            String requestBody = gson.toJson(request);

            // 调用 Gemini API
            String response = callGeminiAPI(requestBody);

            if (response == null || response.isEmpty()) {
                result.setSuccess(false);
                result.setAnalysis("AI 分析服务无响应");
                return result;
            }

            // 解析响应
            GeminiAnalysisResult aiResult = parseGeminiResponse(response);
            
            if (aiResult != null) {
                aiResult.setSuccess(true);
                return aiResult;
            } else {
                result.setSuccess(false);
                result.setAnalysis("AI 分析结果解析失败");
                return result;
            }

        } catch (Exception e) {
            logger.error("Gemini 分析失败: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setAnalysis("AI 分析失败: " + e.getMessage());
            return result;
        }
    }

    private String callGeminiAPI(String requestBody) {
        try {
            String url = geminiConfig.getGenerateContentUrl();
            
            logger.info("调用 Gemini API: {}", url);

            String response = webClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            logger.info("Gemini API 调用成功");
            return response;

        } catch (Exception e) {
            logger.error("调用 Gemini API 失败: {}", e.getMessage(), e);
            throw new RuntimeException("Gemini API 调用失败: " + e.getMessage(), e);
        }
    }

    private GeminiAnalysisResult parseGeminiResponse(String response) {
        try {
            // 首先解析 Gemini 的响应结构
            GeminiResponse geminiResponse = gson.fromJson(response, GeminiResponse.class);
            
            String generatedText = geminiResponse.getGeneratedText();
            
            if (generatedText == null || generatedText.isEmpty()) {
                logger.warn("Gemini 返回内容为空");
                return null;
            }

            logger.debug("Gemini 原始响应: {}", generatedText);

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
            logger.error("解析 Gemini 响应失败: {}", e.getMessage(), e);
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
