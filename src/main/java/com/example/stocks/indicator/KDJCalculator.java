package com.example.stocks.indicator;

import com.example.stocks.model.StockData;

import java.util.List;

/**
 * KDJ随机指标计算器
 *
 * 公式：
 *   RSV = (收盘价 - 周期内最低价) / (周期内最高价 - 周期内最低价) × 100
 *   K值 = 2/3 × 前一日K + 1/3 × RSV
 *   D值 = 2/3 × 前一日D + 1/3 × K
 *   J值 = 3K - 2D
 *
 * 默认周期N=9天
 */
public class KDJCalculator {

    private final int period;

    public KDJCalculator() {
        this.period = 9;
    }

    public KDJCalculator(int period) {
        this.period = period;
    }

    /**
     * KDJ计算结果
     */
    public static class KdjResult {
        private final double k;
        private final double d;
        private final double j;

        public KdjResult(double k, double d, double j) {
            this.k = k;
            this.d = d;
            this.j = j;
        }

        public double getK() { return k; }
        public double getD() { return d; }
        public double getJ() { return j; }

        /**
         * K线是否上穿D线（金叉）
         */
        public boolean isGoldenCross(KdjResult previous) {
            return previous != null && previous.k <= previous.d && this.k > this.d;
        }

        /**
         * K线是否下穿D线（死叉）
         */
        public boolean isDeadCross(KdjResult previous) {
            return previous != null && previous.k >= previous.d && this.k < this.d;
        }

        /**
         * 是否超买区（K>80 或 D>80）
         */
        public boolean isOverbought() {
            return k > 80 || d > 80;
        }

        /**
         * 是否超卖区（K<20 或 D<20）
         */
        public boolean isOversold() {
            return k < 20 || d < 20;
        }
    }

    /**
     * 计算最近一天的KDJ值
     */
    public KdjResult calculate(List<StockData> data) {
        if (data == null || data.size() < period + 1) {
            return new KdjResult(50, 50, 50);
        }

        // 取最近period天的数据计算RSV
        List<StockData> recent = data.subList(data.size() - period, data.size());

        double highestHigh = recent.stream().mapToDouble(StockData::getHigh).max().orElse(0);
        double lowestLow = recent.stream().mapToDouble(StockData::getLow).min().orElse(0);

        StockData latest = data.get(data.size() - 1);
        double rsv;
        if (highestHigh == lowestLow) {
            rsv = 50;
        } else {
            rsv = (latest.getClose() - lowestLow) / (highestHigh - lowestLow) * 100;
        }

        // 从更早的数据计算前一天的K/D值用于平滑
        double prevK = 50;
        double prevD = 50;

        int startIdx = Math.max(0, data.size() - period - 9); // 取额外数据用于平滑
        for (int i = startIdx; i < data.size() - 1; i++) {
            int from = Math.max(0, i - period + 1);
            int to = i + 1;
            List<StockData> window = data.subList(from, to);

            double hh = window.stream().mapToDouble(StockData::getHigh).max().orElse(0);
            double ll = window.stream().mapToDouble(StockData::getLow).min().orElse(0);
            double rsvPrev = (hh == ll) ? 50 : (data.get(i).getClose() - ll) / (hh - ll) * 100;

            prevK = (2.0 / 3.0) * prevK + (1.0 / 3.0) * rsvPrev;
            prevD = (2.0 / 3.0) * prevD + (1.0 / 3.0) * prevK;
        }

        double k = (2.0 / 3.0) * prevK + (1.0 / 3.0) * rsv;
        double d = (2.0 / 3.0) * prevD + (1.0 / 3.0) * k;
        double j = 3 * k - 2 * d;

        return new KdjResult(k, d, j);
    }
}
