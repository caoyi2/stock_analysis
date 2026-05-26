package com.example.stocks.indicator;

import com.example.stocks.model.ChipDistribution;
import com.example.stocks.model.ControlAnalysis;
import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 控盘分析计算器
 *
 * 基于筹码分布和量价数据，分析主力控盘程度：
 * 1. 控盘系数 = 集中度 × 资金强度 × (1 - 获利比例调整)
 * 2. 集中度变化 = 当前集中度 / 历史平均集中度
 * 3. 均价偏离 = (当前价 - VWAP) / VWAP
 * 4. 量价配合度 = 价格与成交量的相关性
 */
@Component
public class ControlAnalysisCalculator {

    /**
     * 计算控盘分析
     *
     * @param data            K线数据
     * @param chipDistribution 筹码分布（来自VolumeProfileAnalyzer）
     * @param fundStrength     主力资金强度（来自MoneyFlowCalculator）
     * @return 控盘分析结果
     */
    public ControlAnalysis analyze(List<StockData> data, ChipDistribution chipDistribution, double fundStrength) {
        ControlAnalysis result = new ControlAnalysis();

        if (data == null || data.size() < 20 || chipDistribution == null) {
            result.setControlLevel("数据不足");
            result.setOverallAssessment("数据不足以进行控盘分析");
            return result;
        }

        StockData last = data.get(data.size() - 1);
        double closePrice = last.getClose();

        // 1. 均价偏离率
        double avgCost = chipDistribution.getAverageCost();
        double deviationRate = avgCost > 0 ? (closePrice - avgCost) / avgCost * 100 : 0;
        result.setDeviationRate(round(deviationRate));

        // 偏离解读
        if (deviationRate > 20) {
            result.setDeviationInterpretation("价格大幅高于持仓成本，获利盘丰厚，抛压风险较大");
        } else if (deviationRate > 10) {
            result.setDeviationInterpretation("价格明显高于持仓成本，获利盘较多");
        } else if (deviationRate > 3) {
            result.setDeviationInterpretation("价格略高于持仓成本，部分获利");
        } else if (deviationRate > -3) {
            result.setDeviationInterpretation("价格在持仓成本附近，多空平衡");
        } else if (deviationRate > -10) {
            result.setDeviationInterpretation("价格略低于持仓成本，轻度套牢");
        } else if (deviationRate > -20) {
            result.setDeviationInterpretation("价格明显低于持仓成本，套牢盘较多");
        } else {
            result.setDeviationInterpretation("价格大幅低于持仓成本，深度套牢，抛压较小");
        }

        // 2. 获利抛压系数
        double profitRatio = chipDistribution.getProfitRatio();
        // 获利比例越高，抛压越大；用sigmoid-like映射
        double profitPressure = 1.0 / (1.0 + Math.exp(-10 * (profitRatio - 0.5)));
        result.setProfitPressure(round(profitPressure));

        // 3. 集中度变化率（当前vs历史）
        double concentrationTrend = calculateConcentrationTrend(data);
        result.setConcentrationTrend(round(concentrationTrend));

        // 4. 量价配合度
        double volumePriceCorrelation = calculateVolumePriceCorrelation(data);
        result.setVolumePriceCorrelation(round(volumePriceCorrelation));

        if (volumePriceCorrelation > 0.6) {
            result.setVolumePriceInterpretation("量价配合良好，上涨有量下跌缩量，走势健康");
        } else if (volumePriceCorrelation > 0.3) {
            result.setVolumePriceInterpretation("量价配合一般，量能对价格支持有限");
        } else if (volumePriceCorrelation > -0.3) {
            result.setVolumePriceInterpretation("量价关系不明显，方向性不强");
        } else if (volumePriceCorrelation > -0.6) {
            result.setVolumePriceInterpretation("量价背离，上涨缩量或下跌放量，需警惕");
        } else {
            result.setVolumePriceInterpretation("严重量价背离，走势不健康");
        }

        // 5. 控盘系数
        double concentration = chipDistribution.getConcentrationRatio();
        // 资金强度取绝对值，只看控盘力度不看方向
        double absFundStrength = Math.abs(fundStrength);
        // profitPressure反转：获利抛压小时（套牢多），控盘更容易
        double profitFactor = 1.0 - profitPressure * 0.5;

        double controlFactor = concentration * (0.3 + 0.7 * absFundStrength) * profitFactor;
        // 加上集中度趋势的增强
        if (concentrationTrend > 1.1) {
            controlFactor *= 1.2; // 集中趋势增强
        } else if (concentrationTrend < 0.9) {
            controlFactor *= 0.8; // 分散趋势削弱
        }
        controlFactor = Math.min(1.0, Math.max(0, controlFactor));
        result.setControlFactor(round(controlFactor));

        // 控盘级别
        if (controlFactor > 0.65) {
            result.setControlLevel("高度控盘");
            result.setControlInterpretation("筹码高度集中，主力控盘能力强，盘面易受主力意志影响");
        } else if (controlFactor > 0.45) {
            result.setControlLevel("中度控盘");
            result.setControlInterpretation("筹码相对集中，主力有一定控盘能力，趋势行情可能性较大");
        } else if (controlFactor > 0.25) {
            result.setControlLevel("轻度控盘");
            result.setControlInterpretation("筹码轻度集中，主力控盘能力有限，走势受市场情绪影响大");
        } else {
            result.setControlLevel("分散");
            result.setControlInterpretation("筹码分散，无明显主力控盘，适合波段操作");
        }

        // 6. 综合评估
        result.setOverallAssessment(generateOverallAssessment(
                controlFactor, deviationRate, volumePriceCorrelation, profitRatio, concentrationTrend));

        return result;
    }

    /**
     * 计算集中度变化趋势
     * 比较最近N日与之前N日的价格波动幅度比
     * > 1 表示近期更集中，< 1 表示近期更分散
     */
    private double calculateConcentrationTrend(List<StockData> data) {
        if (data.size() < 40) return 1.0;

        // 用价格波动幅度变化来估算集中度趋势
        int half = data.size() / 2;
        double recentVolatility = calculateAvgVolatility(data, half, data.size());
        double historicalVolatility = calculateAvgVolatility(data, 0, half);

        return historicalVolatility > 0 ? recentVolatility / historicalVolatility : 1.0;
    }

    /**
     * 计算区间内的平均波动幅度
     */
    private double calculateAvgVolatility(List<StockData> data, int start, int end) {
        double totalRange = 0;
        int count = 0;
        for (int i = start; i < end && i < data.size(); i++) {
            StockData d = data.get(i);
            double avgPrice = (d.getHigh() + d.getLow() + d.getClose()) / 3;
            if (avgPrice > 0) {
                totalRange += (d.getHigh() - d.getLow()) / avgPrice;
                count++;
            }
        }
        return count > 0 ? totalRange / count : 0;
    }

    /**
     * 计算量价配合度（Spearman秩相关简化版）
     */
    private double calculateVolumePriceCorrelation(List<StockData> data) {
        int n = data.size();
        if (n < 10) return 0;

        // 计算价格变动和成交量变动的方向一致性
        int consistent = 0;
        int total = 0;
        for (int i = 1; i < n; i++) {
            double priceChange = data.get(i).getClose() - data.get(i - 1).getClose();
            long volChange = data.get(i).getVolume() - data.get(i - 1).getVolume();

            if (Math.abs(priceChange) < 0.001) continue;
            if (Math.abs(volChange) < data.get(i - 1).getVolume() * 0.05) continue;

            // 价涨量增 或 价跌量缩 → 正相关
            if ((priceChange > 0 && volChange > 0) || (priceChange < 0 && volChange < 0)) {
                consistent++;
            }
            total++;
        }
        return total > 0 ? (double) consistent / total * 2 - 1 : 0;
    }

    /**
     * 生成综合评估
     */
    private String generateOverallAssessment(double controlFactor, double deviationRate,
                                             double volumePriceCorrelation, double profitRatio,
                                             double concentrationTrend) {
        StringBuilder sb = new StringBuilder();

        if (controlFactor > 0.6) {
            sb.append("该股呈现主力控盘特征。");
            if (deviationRate > 10 && profitRatio > 0.7) {
                sb.append("当前偏离成本区较远，获利盘较多，需关注高位派发风险。");
            } else if (deviationRate < -10) {
                sb.append("当前处于成本区下方，套牢盘较重，但主力可能借机吸筹。");
            } else {
                sb.append("价格在成本区附近运行，控盘状态稳定。");
            }
        } else if (controlFactor > 0.3) {
            sb.append("该股有轻度主力运作迹象。");
            if (concentrationTrend > 1.1) {
                sb.append("近期筹码趋于集中，关注主力增仓信号。");
            } else {
                sb.append("筹码分布相对均匀，趋势性行情需等待。");
            }
        } else {
            sb.append("该股无明显主力控盘特征，以散户博弈为主。");
            if (volumePriceCorrelation > 0.5) {
                sb.append("但量价关系健康，适合顺势操作。");
            } else {
                sb.append("操作上建议以短线技术信号为主。");
            }
        }

        if (volumePriceCorrelation < -0.5) {
            sb.append("注意量价背离风险。");
        }

        return sb.toString();
    }

    private double round(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
