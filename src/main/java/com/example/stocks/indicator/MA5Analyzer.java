package com.example.stocks.indicator;

import com.example.stocks.model.MA5Analysis;
import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 五日均线(MA5)增强分析器
 *
 * 在基础MA5值的基础上，提供：
 * 1. MA5斜率（线性回归）
 * 2. 价格偏离MA5程度
 * 3. MA5与MA10乖离率
 * 4. 金叉/死叉检测
 * 5. 支撑/压力测试判断
 * 6. 综合信号评分
 */
@Component
public class MA5Analyzer {

    private final MACalculator maCalculator;

    public MA5Analyzer(MACalculator maCalculator) {
        this.maCalculator = maCalculator;
    }

    /**
     * 执行MA5增强分析
     *
     * @param data K线数据列表（至少需要10条以上）
     * @return MA5增强分析结果
     */
    public MA5Analysis analyze(List<StockData> data) {
        MA5Analysis result = new MA5Analysis();

        if (data == null || data.size() < 10) {
            result.setSignalInterpretation("数据不足");
            return result;
        }

        // 计算MA5和MA10序列
        double[] ma5Array = maCalculator.calculateSeries(data, 5);
        double[] ma10Array = maCalculator.calculateSeries(data, 10);

        List<Double> ma5List = new ArrayList<>();
        for (double v : ma5Array) ma5List.add(v);
        result.setMa5Series(ma5List);

        if (ma5Array.length == 0) {
            result.setSignalInterpretation("数据不足");
            return result;
        }

        double currentMa5 = ma5Array[ma5Array.length - 1];
        double currentMa10 = ma10Array.length == 0 ? 0 : ma10Array[ma10Array.length - 1];
        StockData lastData = data.get(data.size() - 1);
        double closePrice = lastData.getClose();

        // 1. MA5斜率（用最近5个MA5值做线性回归）
        double slope = calculateSlope(ma5Array, 5);
        result.setMa5Slope(round(slope));

        // 2. 价格偏离率
        double priceDeviation = currentMa5 > 0 ? (closePrice - currentMa5) / currentMa5 * 100 : 0;
        result.setPriceDeviationRate(round(priceDeviation));

        // 3. MA5与MA10乖离率
        double maGapRate = currentMa10 > 0 ? (currentMa5 - currentMa10) / currentMa10 * 100 : 0;
        result.setMaGapRate(round(maGapRate));

        // 4. 金叉/死叉检测
        detectCross(ma5Array, ma10Array, result);

        // 5. 支撑/压力测试
        detectSupportResistance(data, currentMa5, result);

        // 6. MA5趋势强度
        double trendStrength = calculateTrendStrength(slope, priceDeviation, maGapRate);
        result.setTrendStrength(round(trendStrength));

        // 7. 综合信号评分
        int signalScore = calculateSignalScore(slope, priceDeviation, maGapRate,
                result.isGoldenCross(), result.isDeathCross(), trendStrength);
        result.setSignalScore(signalScore);
        result.setSignalInterpretation(generateSignalInterpretation(signalScore));

        return result;
    }

    /**
     * 计算线性回归斜率
     */
    private double calculateSlope(double[] series, int window) {
        int n = Math.min(window, series.length);
        if (n < 2) return 0;

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            double x = i;
            double y = series[series.length - n + i];
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double denominator = n * sumX2 - sumX * sumX;
        if (Math.abs(denominator) < 0.0001) return 0;

        double slope = (n * sumXY - sumX * sumY) / denominator;
        // 归一化到相对于MA5值
        double avgY = sumY / n;
        return avgY > 0 ? slope / avgY * 100 : 0;
    }

    /**
     * 检测金叉/死叉
     */
    private void detectCross(double[] ma5Series, double[] ma10Series, MA5Analysis result) {
        int checkDays = Math.min(5, Math.min(ma5Series.length, ma10Series.length));
        if (checkDays < 2) return;

        for (int i = 0; i < checkDays - 1; i++) {
            int idx = ma5Series.length - checkDays + i;
            int prevIdx = idx - 1;

            double prevMa5 = ma5Series[prevIdx];
            double prevMa10 = ma10Series[prevIdx];
            double currMa5 = ma5Series[idx];
            double currMa10 = ma10Series[idx];

            // 金叉：MA5从下方上穿MA10
            if (prevMa5 <= prevMa10 && currMa5 > currMa10) {
                result.setGoldenCross(true);
                result.setCrossDays(checkDays - 1 - i);
                // 置信度：穿过的幅度越大越可靠
                double gap = (currMa5 - currMa10) / currMa10 * 100;
                result.setCrossConfidence(round(Math.min(1.0, Math.abs(gap) / 3.0)));
                return;
            }

            // 死叉：MA5从上方下穿MA10
            if (prevMa5 >= prevMa10 && currMa5 < currMa10) {
                result.setDeathCross(true);
                result.setCrossDays(checkDays - 1 - i);
                double gap = (currMa10 - currMa5) / currMa10 * 100;
                result.setCrossConfidence(round(Math.min(1.0, Math.abs(gap) / 3.0)));
                return;
            }
        }
    }

    /**
     * 检测支撑/压力
     */
    private void detectSupportResistance(List<StockData> data, double currentMa5, MA5Analysis result) {
        if (data.size() < 3) return;

        StockData last = data.get(data.size() - 1);
        StockData prev = data.get(data.size() - 2);

        double close = last.getClose();
        double low = last.getLow();
        double high = last.getHigh();

        // 支撑测试：价格回踩MA5附近（MA5 ± 0.5%）且当天收阳
        double lowerBound = currentMa5 * 0.995;
        double upperBound = currentMa5 * 1.005;
        boolean touchedMa5 = low <= upperBound && high >= lowerBound;

        if (touchedMa5) {
            if (close >= currentMa5 && close > prev.getClose()) {
                result.setSupportTest(true);
                result.setSupportResistanceInterpretation(
                        "价格回踩MA5获得支撑，短期均线支撑有效");
            } else if (close < currentMa5) {
                result.setResistanceTest(true);
                result.setSupportResistanceInterpretation(
                        "MA5形成压力，价格反弹受阻");
            }
        } else {
            // 价格远离MA5
            if (close > currentMa5 * 1.03) {
                result.setSupportResistanceInterpretation(
                        "价格远离MA5运行，偏离较大需注意回归风险");
            } else if (close < currentMa5 * 0.97) {
                result.setSupportResistanceInterpretation(
                        "价格在MA5下方运行，短期走势偏弱");
            } else {
                result.setSupportResistanceInterpretation(
                        "价格在MA5附近整理，方向待选择");
            }
        }
    }

    /**
     * 计算MA5趋势强度
     */
    private double calculateTrendStrength(double slope, double priceDeviation, double maGapRate) {
        double strength = 0;

        // 斜率贡献
        if (slope > 0.5) strength += 0.4;
        else if (slope > 0.2) strength += 0.2;
        else if (slope < -0.5) strength -= 0.4;
        else if (slope < -0.2) strength -= 0.2;

        // 偏离率贡献
        if (priceDeviation > 0) strength += 0.1;
        else strength -= 0.1;

        // 乖离率贡献
        if (maGapRate > 2) strength += 0.3;
        else if (maGapRate > 1) strength += 0.15;
        else if (maGapRate < -2) strength -= 0.3;
        else if (maGapRate < -1) strength -= 0.15;

        return Math.max(-1, Math.min(1, strength));
    }

    /**
     * 计算综合信号评分 (-3 ~ +3)
     */
    private int calculateSignalScore(double slope, double priceDeviation, double maGapRate,
                                     boolean goldenCross, boolean deathCross, double trendStrength) {
        int score = 0;

        // 斜率
        if (slope > 0.5) score += 2;
        else if (slope > 0.1) score += 1;
        else if (slope < -0.5) score -= 2;
        else if (slope < -0.1) score -= 1;

        // 金叉死叉
        if (goldenCross) score += 2;
        if (deathCross) score -= 2;

        // 趋势强度
        if (trendStrength > 0.3) score += 1;
        else if (trendStrength < -0.3) score -= 1;

        // 偏离率修正：过大偏离时反向扣分（超买/超卖回归）
        if (priceDeviation > 5) score -= 1;
        else if (priceDeviation < -5) score += 1;

        return Math.max(-3, Math.min(3, score));
    }

    /**
     * 生成信号解读
     */
    private String generateSignalInterpretation(int score) {
        if (score >= 3) return "强烈买入信号：MA5强势上攻，量价配合良好";
        if (score == 2) return "买入信号：MA5趋势向上，短线看多";
        if (score == 1) return "偏多信号：MA5走势偏强，可关注";
        if (score == 0) return "中性信号：MA5方向不明，观望为宜";
        if (score == -1) return "偏空信号：MA5走势偏弱，注意风险";
        if (score == -2) return "卖出信号：MA5趋势向下，短线看空";
        return "强烈卖出信号：MA5持续下行，建议回避";
    }

    private double round(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
