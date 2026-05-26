package com.example.stocks.indicator;

import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 布林带 (Bollinger Bands) 计算器
 */
@Component
public class BollingerCalculator {

    /**
     * 布林带计算结果
     */
    public static class BollingerResult {
        private final double upper;
        private final double middle;
        private final double lower;

        public BollingerResult(double upper, double middle, double lower) {
            this.upper = upper;
            this.middle = middle;
            this.lower = lower;
        }

        public double getUpper() { return upper; }
        public double getMiddle() { return middle; }
        public double getLower() { return lower; }
    }

    private static final int PERIOD = 20;
    private static final double MULTIPLIER = 2.0;

    /**
     * 计算布林带
     * @param stockData K线数据（至少20个交易日）
     * @return 布林带结果，数据不足时返回全0
     */
    public BollingerResult calculate(List<StockData> stockData) {
        return calculate(stockData, PERIOD, MULTIPLIER);
    }

    /**
     * 计算布林带
     * @param stockData K线数据
     * @param period 周期
     * @param multiplier 标准差倍数
     * @return 布林带结果
     */
    public BollingerResult calculate(List<StockData> stockData, int period, double multiplier) {
        if (stockData == null || stockData.size() < period) {
            return new BollingerResult(0, 0, 0);
        }

        double[] closes = stockData.stream().mapToDouble(StockData::getClose).toArray();
        int size = closes.length;

        // 计算中轨 (SMA)
        double sum = 0;
        for (int i = size - period; i < size; i++) {
            sum += closes[i];
        }
        double middle = sum / period;

        // 计算标准差
        double variance = 0;
        for (int i = size - period; i < size; i++) {
            variance += Math.pow(closes[i] - middle, 2);
        }
        variance /= period;
        double stdDev = Math.sqrt(variance);

        return new BollingerResult(
                middle + multiplier * stdDev,
                middle,
                middle - multiplier * stdDev
        );
    }
}
