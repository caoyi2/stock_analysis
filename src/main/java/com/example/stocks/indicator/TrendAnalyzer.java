package com.example.stocks.indicator;

import com.example.stocks.enums.TrendType;
import com.example.stocks.model.OverallTrend;
import com.example.stocks.model.TechnicalIndicator;
import com.example.stocks.model.TrendAnalysis;
import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 趋势分析器：判断趋势类型、计算强度、支撑位/阻力位
 */
@Component
public class TrendAnalyzer {

    /**
     * 分析单周期趋势
     * @param stockData K线数据
     * @param indicators 技术指标
     * @return 趋势分析结果
     */
    public TrendAnalysis analyze(List<StockData> stockData, TechnicalIndicator indicators) {
        TrendAnalysis analysis = new TrendAnalysis();

        if (stockData == null || stockData.isEmpty()) {
            return analysis;
        }

        StockData latest = stockData.get(stockData.size() - 1);
        double currentPrice = latest.getClose();

        int upwardSignals = 0;
        int totalSignals = 0;

        // 1. 均线排列信号
        if (indicators.getMa5() > 0 && indicators.getMa10() > 0) {
            if (indicators.getMa5() > indicators.getMa10()) {
                upwardSignals++;
            }
            totalSignals++;
        }
        if (indicators.getMa10() > 0 && indicators.getMa20() > 0) {
            if (indicators.getMa10() > indicators.getMa20()) {
                upwardSignals++;
            }
            totalSignals++;
        }
        if (indicators.getMa20() > 0 && indicators.getMa60() > 0) {
            if (indicators.getMa20() > indicators.getMa60()) {
                upwardSignals++;
            }
            totalSignals++;
        }

        // 2. MACD信号
        if (indicators.getMacd() > indicators.getSignal()) {
            upwardSignals++;
        }
        totalSignals++;

        // 3. 价格与均线关系
        if (currentPrice > indicators.getMa20()) {
            upwardSignals++;
        }
        totalSignals++;

        // 4. RSI信号
        if (indicators.getRsi() > 0) {
            if (indicators.getRsi() > 50 && indicators.getRsi() < 80) {
                upwardSignals++;
            } else if (indicators.getRsi() >= 80) {
                // 超买区，不视为上涨信号
            } else if (indicators.getRsi() <= 30) {
                // 超卖区，可能反弹
                upwardSignals++;
            }
            totalSignals++;
        }

        // 5. 布林带位置信号
        if (indicators.getBollUpper() > 0) {
            if (currentPrice > indicators.getBollMiddle()) {
                upwardSignals++;
            }
            totalSignals++;
        }

        // 确定趋势类型
        double ratio = (double) upwardSignals / totalSignals;
        if (ratio >= 0.6) {
            analysis.setTrendType(TrendType.UPWARD);
        } else if (ratio <= 0.4) {
            analysis.setTrendType(TrendType.DOWNWARD);
        } else {
            analysis.setTrendType(TrendType.SIDEWAYS);
        }

        // 趋势强度 (0-1)
        analysis.setStrength(Math.abs(ratio - 0.5) * 2);

        // 支撑位和阻力位
        double[] levels = calculateSupportResistance(stockData);
        analysis.setSupportLevel(levels[0]);
        analysis.setResistanceLevel(levels[1]);

        // 分析结论
        analysis.setAnalysis(buildAnalysisText(analysis, currentPrice));

        return analysis;
    }

    /**
     * 综合多周期趋势，生成最终判断
     * @param daily 日线趋势
     * @param weekly 周线趋势
     * @param monthly 月线趋势
     * @return 综合趋势
     */
    public OverallTrend determineOverall(TrendAnalysis daily, TrendAnalysis weekly, TrendAnalysis monthly) {
        OverallTrend overall = new OverallTrend();

        // 加权投票：月K权重3，周K权重2，日K权重1
        double upwardWeight = 0;
        double downwardWeight = 0;
        double sidewaysWeight = 0;

        // 月线趋势 (权重3)
        upwardWeight += weightForTrend(monthly.getTrendType(), monthly.getStrength()) * 3;
        downwardWeight += weightForTrendDown(monthly.getTrendType(), monthly.getStrength()) * 3;
        sidewaysWeight += (monthly.getTrendType() == TrendType.SIDEWAYS ? 1 : 0) * 3;

        // 周线趋势 (权重2)
        upwardWeight += weightForTrend(weekly.getTrendType(), weekly.getStrength()) * 2;
        downwardWeight += weightForTrendDown(weekly.getTrendType(), weekly.getStrength()) * 2;
        sidewaysWeight += (weekly.getTrendType() == TrendType.SIDEWAYS ? 1 : 0) * 2;

        // 日线趋势 (权重1)
        upwardWeight += weightForTrend(daily.getTrendType(), daily.getStrength()) * 1;
        downwardWeight += weightForTrendDown(daily.getTrendType(), daily.getStrength()) * 1;
        sidewaysWeight += (daily.getTrendType() == TrendType.SIDEWAYS ? 1 : 0) * 1;

        double total = upwardWeight + downwardWeight + sidewaysWeight;
        if (total == 0) {
            overall.setOverallDirection(TrendType.SIDEWAYS);
            overall.setConfidence(0);
        } else {
            if (upwardWeight > downwardWeight && upwardWeight > sidewaysWeight) {
                overall.setOverallDirection(TrendType.UPWARD);
                overall.setConfidence(upwardWeight / total);
            } else if (downwardWeight > upwardWeight && downwardWeight > sidewaysWeight) {
                overall.setOverallDirection(TrendType.DOWNWARD);
                overall.setConfidence(downwardWeight / total);
            } else {
                overall.setOverallDirection(TrendType.SIDEWAYS);
                overall.setConfidence(sidewaysWeight / total);
            }
        }

        overall.setRecommendation(generateRecommendation(overall.getOverallDirection(), overall.getConfidence()));
        overall.setReasoning(buildReasoning(daily, weekly, monthly, overall.getOverallDirection()));

        return overall;
    }

    private double weightForTrend(TrendType type, double strength) {
        return type == TrendType.UPWARD ? (0.5 + strength * 0.5) : 0;
    }

    private double weightForTrendDown(TrendType type, double strength) {
        return type == TrendType.DOWNWARD ? (0.5 + strength * 0.5) : 0;
    }

    private double[] calculateSupportResistance(List<StockData> stockData) {
        if (stockData == null || stockData.isEmpty()) {
            return new double[]{0, 0};
        }

        // 使用最近20个交易日的数据
        int lookback = Math.min(20, stockData.size());
        int start = stockData.size() - lookback;

        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (int i = start; i < stockData.size(); i++) {
            StockData d = stockData.get(i);
            if (d.getLow() < min) min = d.getLow();
            if (d.getHigh() > max) max = d.getHigh();
        }

        return new double[]{min, max};
    }

    private String buildAnalysisText(TrendAnalysis analysis, double currentPrice) {
        return String.format(
                "趋势: %s | 强度: %.2f | 价格: %.2f | 支撑: %.2f | 阻力: %.2f",
                analysis.getTrendType(),
                analysis.getStrength(),
                currentPrice,
                analysis.getSupportLevel(),
                analysis.getResistanceLevel()
        );
    }

    private String generateRecommendation(TrendType type, double confidence) {
        switch (type) {
            case UPWARD:
                return confidence > 0.7 ? "强烈建议买入" : "建议买入";
            case DOWNWARD:
                return confidence > 0.7 ? "强烈建议卖出" : "建议卖出";
            default:
                return "观望为主";
        }
    }

    private String buildReasoning(TrendAnalysis daily, TrendAnalysis weekly,
                                  TrendAnalysis monthly, TrendType overallDirection) {
        return String.format(
                "日线: %s(强度%.2f) | 周线: %s(强度%.2f) | 月线: %s(强度%.2f) | 综合: %s",
                daily.getTrendType(), daily.getStrength(),
                weekly.getTrendType(), weekly.getStrength(),
                monthly.getTrendType(), monthly.getStrength(),
                overallDirection
        );
    }
}
