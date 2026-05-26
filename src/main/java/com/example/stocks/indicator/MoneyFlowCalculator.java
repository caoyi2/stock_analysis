package com.example.stocks.indicator;

import com.example.stocks.model.MoneyFlowAnalysis;
import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 资金流向分析计算器
 *
 * 基于K线数据估算主力资金流向：
 * 1. 每日资金流向 = (收盘价-开盘价)/(最高价-最低价) × 成交额
 *    正值表示资金净流入，负值表示资金净流出
 * 2. 大单估算：当价格变动+成交量同时放大时，认为有大单活动
 * 3. N日累积：用于判断中期资金趋势
 */
@Component
public class MoneyFlowCalculator {

    /**
     * 计算资金流向分析
     *
     * @param data K线数据列表（需包含足够的天数，建议至少20天）
     * @return 资金流向分析结果
     */
    public MoneyFlowAnalysis analyze(List<StockData> data) {
        MoneyFlowAnalysis result = new MoneyFlowAnalysis();

        if (data == null || data.size() < 5) {
            result.setMainForceInterpretation("数据不足");
            result.setFundTrendInterpretation("数据不足");
            result.setLargeOrderInterpretation("数据不足");
            return result;
        }

        // 1. 计算每日资金流向
        List<Double> dailyNetFlow = new ArrayList<>();
        List<Double> dailyMainForceFlow = new ArrayList<>();
        List<Double> dailyLargeOrderRatio = new ArrayList<>();

        double totalAmount = 0;
        double totalNetFlow = 0;
        double mainForceTotal = 0;
        double largeOrderAmount = 0;
        int largeOrderDays = 0;

        for (int i = 0; i < data.size(); i++) {
            StockData d = data.get(i);
            double priceRange = d.getHigh() - d.getLow();
            double netFlow = 0;

            if (priceRange > 0.001) {
                // 资金流向 = 价格位置 × 成交额
                // 收盘在最高位 → +0.5×成交额，收盘在最低位 → -0.5×成交额
                double position = (d.getClose() - d.getOpen()) / priceRange;
                // clamp to [-0.5, 0.5]
                position = Math.max(-0.5, Math.min(0.5, position));
                netFlow = position * d.getAmount();
            }

            dailyNetFlow.add(netFlow);
            totalNetFlow += netFlow;
            totalAmount += d.getAmount();

            // 2. 估算主力资金（大单）
            // 判断条件：涨幅>1.5%且量比>1.2 或 跌幅>1.5%且量比>1.2
            double changePercent = (d.getClose() - d.getOpen()) / d.getOpen() * 100;
            double volumeRatio = calculateVolumeRatioAt(data, i);

            double mainForceFlow = 0;
            if (changePercent > 1.5 && volumeRatio > 1.2) {
                // 主动买入型大单：资金流向的70%算主力
                mainForceFlow = netFlow * 0.7;
            } else if (changePercent < -1.5 && volumeRatio > 1.2) {
                // 主动卖出型大单
                mainForceFlow = netFlow * 0.7;
            } else if (Math.abs(changePercent) > 1.0 && volumeRatio > 1.5) {
                // 剧烈放量：资金流向的50%算主力
                mainForceFlow = netFlow * 0.5;
            } else {
                // 日常交易：资金流向的20%算主力
                mainForceFlow = netFlow * 0.2;
            }

            dailyMainForceFlow.add(mainForceFlow);
            mainForceTotal += mainForceFlow;

            // 大单占比估算
            double dayLargeRatio = 0;
            if (d.getAmount() > 0 && Math.abs(changePercent) > 1.0 && volumeRatio > 1.2) {
                dayLargeRatio = Math.min(1.0, Math.abs(mainForceFlow) / d.getAmount());
                largeOrderAmount += Math.abs(mainForceFlow);
                largeOrderDays++;
            }
            dailyLargeOrderRatio.add(dayLargeRatio);
        }

        // 3. 主力资金净流入
        result.setMainForceNetFlow(round(mainForceTotal));
        result.setMainForceStrength(totalAmount > 0 ? round(mainForceTotal / totalAmount) : 0);
        result.setMainForceInterpretation(generateMainForceInterpretation(mainForceTotal, totalAmount));

        // 4. N日累积
        result.setCumulativeNetFlow5(round(sumLast(dailyNetFlow, 5)));
        result.setCumulativeNetFlow10(round(sumLast(dailyNetFlow, 10)));
        result.setCumulativeNetFlow20(round(sumLast(dailyNetFlow, 20)));

        // 5. 资金趋势
        result.setDailyNetFlow(dailyNetFlow);
        result.setDailyMainForceFlow(dailyMainForceFlow);
        result.setFundTrendInterpretation(generateFundTrendInterpretation(dailyMainForceFlow));

        // 6. 大单占比
        double avgLargeRatio = largeOrderDays > 0 ? largeOrderAmount / (totalAmount * 0.01) : 0;
        result.setLargeOrderRatio(round(Math.min(1.0, avgLargeRatio)));
        result.setLargeOrderInterpretation(generateLargeOrderInterpretation(avgLargeRatio));

        return result;
    }

    /**
     * 计算某一天的量比（相对于前5日均量）
     */
    private double calculateVolumeRatioAt(List<StockData> data, int index) {
        if (index < 5) return 1.0;
        double avgVolume = 0;
        for (int i = index - 5; i < index; i++) {
            avgVolume += data.get(i).getVolume();
        }
        avgVolume /= 5;
        return avgVolume > 0 ? data.get(index).getVolume() / avgVolume : 1.0;
    }

    /**
     * 生成主力资金解读
     */
    private String generateMainForceInterpretation(double mainForceTotal, double totalAmount) {
        double ratio = totalAmount > 0 ? mainForceTotal / totalAmount : 0;
        if (ratio > 0.3) return "主力大幅净流入，资金做多意愿强烈";
        if (ratio > 0.15) return "主力明显净流入，资金面偏多";
        if (ratio > 0.05) return "主力小幅净流入，资金面中性偏多";
        if (ratio > -0.05) return "主力资金进出平衡，观望为主";
        if (ratio > -0.15) return "主力小幅净流出，资金面偏空";
        if (ratio > -0.3) return "主力明显净流出，资金面偏空";
        return "主力大幅净流出，资金出逃明显";
    }

    /**
     * 生成资金趋势解读
     */
    private String generateFundTrendInterpretation(List<Double> mainForceFlow) {
        if (mainForceFlow.size() < 5) return "数据不足";

        // 最近5日主力资金趋势
        double recent5 = sumLast(mainForceFlow, 5);
        double recent3 = sumLast(mainForceFlow, 3);

        if (recent3 > 0 && recent5 > 0) return "短期资金持续流入，趋势向好";
        if (recent3 < 0 && recent5 < 0) return "短期资金持续流出，趋势向淡";
        if (recent3 > 0 && recent5 < 0) return "资金流出放缓，有企稳迹象";
        if (recent3 < 0 && recent5 > 0) return "资金流入放缓，有转弱迹象";
        return "资金趋势不明显，方向待确认";
    }

    /**
     * 生成大单占比解读
     */
    private String generateLargeOrderInterpretation(double ratio) {
        if (ratio > 0.4) return "大单成交活跃，主力参与度高";
        if (ratio > 0.25) return "大单成交较活跃，有一定主力参与";
        if (ratio > 0.1) return "大单成交一般，主力参与度有限";
        return "大单成交稀少，以散户交易为主";
    }

    private double sumLast(List<Double> values, int n) {
        double sum = 0;
        int count = Math.min(n, values.size());
        for (int i = values.size() - count; i < values.size(); i++) {
            sum += values.get(i);
        }
        return sum;
    }

    private double round(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
