package com.example.stocks.vo;


import com.example.stocks.model.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用于构建发送给AI的结构化股票分析prompt
 */
public class GeminiPromptBuilder {

    /**
     * 构建完整的AI股票分析prompt（含成交量分析）
     */
    public static String buildStockAnalysisPrompt(
            String stockCode,
            String stockName,
            List<StockData> klineData,
            TechnicalIndicator indicators,
            TrendAnalysis trendAnalysis,
            ChipDistribution chipDistribution,
            VolumeAnalysis volumeAnalysis) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("你是一位专业的股票技术分析师，请根据以下数据对该股票进行全面分析。\n\n");

        // 基本信息
        prompt.append("【股票信息】\n");
        prompt.append("股票代码: ").append(stockCode).append("\n");
        prompt.append("股票名称: ").append(stockName).append("\n\n");

        // K线数据摘要
        if (klineData != null && !klineData.isEmpty()) {
            prompt.append("【K线数据】（最近").append(klineData.size()).append("个交易日）\n");
            
            StockData latest = klineData.get(klineData.size() - 1);
            StockData previous = klineData.size() > 1 ? klineData.get(klineData.size() - 2) : null;
            
            prompt.append("最新收盘价: ").append(String.format("%.2f", latest.getClose())).append("元\n");
            prompt.append("最新开盘价: ").append(String.format("%.2f", latest.getOpen())).append("元\n");
            prompt.append("最高价: ").append(String.format("%.2f", latest.getHigh())).append("元\n");
            prompt.append("最低价: ").append(String.format("%.2f", latest.getLow())).append("元\n");
            prompt.append("成交量: ").append(latest.getVolume()).append("手\n");
            prompt.append("成交额: ").append(String.format("%.2f", latest.getAmount())).append("元\n");
            
            if (previous != null) {
                double changePercent = ((latest.getClose() - previous.getClose()) / previous.getClose()) * 100;
                prompt.append("涨跌幅: ").append(String.format("%.2f", changePercent)).append("%\n");
            }
            
            prompt.append("\n近期价格走势（最近10天收盘价）:\n");
            int startIndex = Math.max(0, klineData.size() - 10);
            for (int i = startIndex; i < klineData.size(); i++) {
                StockData data = klineData.get(i);
                prompt.append(data.getDate()).append(": ")
                      .append(String.format("%.2f", data.getClose())).append("元\n");
            }
            prompt.append("\n");
        }

        // 技术指标
        if (indicators != null) {
            prompt.append("【技术指标】\n");
            if (indicators.getMa5() > 0) {
                prompt.append("MA5: ").append(String.format("%.2f", indicators.getMa5())).append("\n");
            }
            if (indicators.getMa10() > 0) {
                prompt.append("MA10: ").append(String.format("%.2f", indicators.getMa10())).append("\n");
            }
            if (indicators.getMa20() > 0) {
                prompt.append("MA20: ").append(String.format("%.2f", indicators.getMa20())).append("\n");
            }
            if (indicators.getMa60() > 0) {
                prompt.append("MA60: ").append(String.format("%.2f", indicators.getMa60())).append("\n");
            }
            if (indicators.getRsi() > 0) {
                prompt.append("RSI: ").append(String.format("%.2f", indicators.getRsi())).append("\n");
            }
            if (indicators.getMacd() != 0) {
                prompt.append("MACD: ").append(String.format("%.4f", indicators.getMacd())).append("\n");
                prompt.append("Signal: ").append(String.format("%.4f", indicators.getSignal())).append("\n");
                prompt.append("Histogram: ").append(String.format("%.4f", indicators.getHistogram())).append("\n");
            }
            if (indicators.getBollUpper() > 0) {
                prompt.append("布林带上轨: ").append(String.format("%.2f", indicators.getBollUpper())).append("\n");
                prompt.append("布林带中轨: ").append(String.format("%.2f", indicators.getBollMiddle())).append("\n");
                prompt.append("布林带下轨: ").append(String.format("%.2f", indicators.getBollLower())).append("\n");
            }
            // KDJ指标
            if (indicators.getKdjK() > 0) {
                prompt.append("KDJ-K: ").append(String.format("%.2f", indicators.getKdjK())).append("\n");
                prompt.append("KDJ-D: ").append(String.format("%.2f", indicators.getKdjD())).append("\n");
                prompt.append("KDJ-J: ").append(String.format("%.2f", indicators.getKdjJ())).append("\n");
            }
            prompt.append("\n");
        }

        // 趋势分析
        if (trendAnalysis != null) {
            prompt.append("【趋势分析】\n");
            prompt.append("趋势类型: ").append(trendAnalysis.getTrendType()).append("\n");
            prompt.append("趋势强度: ").append(String.format("%.2f", trendAnalysis.getStrength())).append("\n");
            prompt.append("支撑位: ").append(String.format("%.2f", trendAnalysis.getSupportLevel())).append("元\n");
            prompt.append("阻力位: ").append(String.format("%.2f", trendAnalysis.getResistanceLevel())).append("元\n");
            prompt.append("\n");
        }

        // 筹码分布
        if (chipDistribution != null) {
            prompt.append("【筹码分布】\n");
            prompt.append("平均成本: ").append(String.format("%.2f", chipDistribution.getAverageCost())).append("元\n");
            prompt.append("获利盘比例: ").append(String.format("%.2f", chipDistribution.getProfitRatio() * 100)).append("%\n");
            prompt.append("筹码集中度: ").append(String.format("%.2f", chipDistribution.getConcentrationRatio() * 100)).append("%\n");
            prompt.append("筹码峰值价格: ").append(String.format("%.2f", chipDistribution.getChipPeakPrice())).append("元\n");
            prompt.append("\n");
        }

        // 成交量分析
        if (volumeAnalysis != null) {
            prompt.append("【成交量分析】\n");
            prompt.append("OBV: ").append(String.format("%.0f", volumeAnalysis.getObv())).append("\n");
            prompt.append("OBV 5日均线: ").append(String.format("%.0f", volumeAnalysis.getObvMa5())).append("\n");
            prompt.append("OBV趋势: ").append(volumeAnalysis.isObvRising() ? "上升" : "下降").append("\n");
            prompt.append("量比: ").append(String.format("%.2f", volumeAnalysis.getVolumeRatio())).append("\n");
            prompt.append("5日均量: ").append(String.format("%.0f", volumeAnalysis.getAvgVolume5())).append("手\n");
            prompt.append("量能解读: ").append(volumeAnalysis.getVolumeInterpretation()).append("\n");
            prompt.append("\n");
        }

        // 分析要求
        prompt.append("【分析要求】\n");
        prompt.append("请从以下几个方面进行分析：\n");
        prompt.append("1. 趋势判断：当前处于什么趋势（上涨/下跌/震荡），理由是什么\n");
        prompt.append("2. 技术分析：主要技术指标的信号和含义\n");
        prompt.append("3. 支撑阻力：关键支撑位和阻力位在哪里\n");
        prompt.append("4. 筹码分析：筹码分布情况及其意义\n");
        prompt.append("5. 风险评估：主要风险因素有哪些\n");
        prompt.append("6. 操作建议：短线和中线的操作建议\n\n");

        // 输出格式
        prompt.append("【输出格式】\n");
        prompt.append("请严格按照以下JSON格式返回分析结果：\n");
        prompt.append("{\n");
        prompt.append("  \"analysis\": \"详细的分析报告文本\",\n");
        prompt.append("  \"recommendation\": \"操作建议（买入/卖出/观望）\",\n");
        prompt.append("  \"sentiment\": \"市场情绪（看涨/看跌/中性）\",\n");
        prompt.append("  \"targetPrice\": \"目标价位（例如：'XX元'）\",\n");
        prompt.append("  \"stopLoss\": \"止损位（例如：'XX元'）\",\n");
        prompt.append("  \"riskWarning\": \"风险提示文本\"\n");
        prompt.append("}\n\n");

        prompt.append("请开始分析：");

        return prompt.toString();
    }

    /**
     * 兼容旧签名（无成交量分析）
     */
    public static String buildStockAnalysisPrompt(
            String stockCode,
            String stockName,
            List<StockData> klineData,
            TechnicalIndicator indicators,
            TrendAnalysis trendAnalysis,
            ChipDistribution chipDistribution) {
        return buildStockAnalysisPrompt(stockCode, stockName, klineData, indicators,
                trendAnalysis, chipDistribution, null);
    }
}
