package com.example.stocks.indicator;

import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * MACD (指数平滑异同移动平均线) 计算器
 */
@Component
public class MACDCalculator {

    /**
     * MACD计算结果
     */
    public static class MacdResult {
        private final double dif;    // DIF线 (快线)
        private final double dea;    // DEA线 (慢线/信号线)
        private final double histogram; // 柱状图 (MACD柱)

        public MacdResult(double dif, double dea, double histogram) {
            this.dif = dif;
            this.dea = dea;
            this.histogram = histogram;
        }

        public double getDif() { return dif; }
        public double getDea() { return dea; }
        public double getHistogram() { return histogram; }
    }

    /**
     * 计算MACD
     * @param stockData K线数据（至少26个交易日）
     * @return MACD结果，数据不足时返回全0
     */
    public MacdResult calculate(List<StockData> stockData) {
        if (stockData == null || stockData.size() < 26) {
            return new MacdResult(0, 0, 0);
        }

        double[] closes = stockData.stream().mapToDouble(StockData::getClose).toArray();

        double[] ema12 = calculateEMA(closes, 12);
        double[] ema26 = calculateEMA(closes, 26);

        double dif = ema12[ema12.length - 1] - ema26[ema26.length - 1];

        // 计算DEA (对DIF做9日EMA)
        int deaPeriod = 9;
        int startIdx = 26 + deaPeriod - 1;
        if (closes.length <= startIdx) {
            return new MacdResult(dif, dif, 0);
        }

        // 构建DIF序列
        double[] difSeries = new double[closes.length];
        for (int i = 26; i < closes.length; i++) {
            difSeries[i] = ema12[i] - ema26[i];
        }

        double dea = calculateEMALast(difSeries, deaPeriod);
        double histogram = dif - dea;

        return new MacdResult(dif, dea, histogram);
    }

    private double[] calculateEMA(double[] prices, int period) {
        double multiplier = 2.0 / (period + 1);
        double[] ema = new double[prices.length];
        ema[0] = prices[0];

        for (int i = 1; i < prices.length; i++) {
            ema[i] = (prices[i] - ema[i - 1]) * multiplier + ema[i - 1];
        }
        return ema;
    }

    private double calculateEMALast(double[] series, int period) {
        double multiplier = 2.0 / (period + 1);
        double ema = series[0];
        for (int i = 1; i < series.length; i++) {
            ema = (series[i] - ema) * multiplier + ema;
        }
        return ema;
    }
}
