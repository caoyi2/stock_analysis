package com.example.stocks.indicator;

import com.example.stocks.model.StockData;

import java.util.List;

/**
 * 成交量指标计算器
 *
 * 1. OBV（On-Balance Volume，能量潮）：
 *    当日收盘价 > 前日收盘价 → 加成交量
 *    当日收盘价 < 前日收盘价 → 减成交量
 *    当日收盘价 = 前日收盘价 → 不变
 *
 * 2. 量比（Volume Ratio）：
 *    当前成交量 / 5日均量
 *    > 1.5 放量，< 0.5 缩量
 */
public class VolumeCalculator {

    /**
     * OBV计算结果
     */
    public static class ObvResult {
        private final double obv;           // OBV绝对值
        private final double obvMa5;        // OBV的5日均线
        private final boolean obvRising;    // OBV是否上升（比5日前高）

        public ObvResult(double obv, double obvMa5, boolean obvRising) {
            this.obv = obv;
            this.obvMa5 = obvMa5;
            this.obvRising = obvRising;
        }

        public double getObv() { return obv; }
        public double getObvMa5() { return obvMa5; }
        public boolean isObvRising() { return obvRising; }
    }

    /**
     * 量比计算结果
     */
    public static class VolumeRatioResult {
        private final double volumeRatio;        // 量比
        private final double avgVolume5;         // 5日均量
        private final String interpretation;     // 文字解读

        public VolumeRatioResult(double volumeRatio, double avgVolume5, String interpretation) {
            this.volumeRatio = volumeRatio;
            this.avgVolume5 = avgVolume5;
            this.interpretation = interpretation;
        }

        public double getVolumeRatio() { return volumeRatio; }
        public double getAvgVolume5() { return avgVolume5; }
        public String getInterpretation() { return interpretation; }
    }

    /**
     * 计算OBV
     */
    public ObvResult calculateObv(List<StockData> data) {
        if (data == null || data.size() < 2) {
            return new ObvResult(0, 0, false);
        }

        double obv = 0;
        // 收集所有OBV值用于计算均线
        double[] obvValues = new double[data.size()];
        obvValues[0] = data.get(0).getVolume(); // 第一天以成交量为初始值

        for (int i = 1; i < data.size(); i++) {
            StockData current = data.get(i);
            StockData previous = data.get(i - 1);

            if (current.getClose() > previous.getClose()) {
                obv = obvValues[i - 1] + current.getVolume();
            } else if (current.getClose() < previous.getClose()) {
                obv = obvValues[i - 1] - current.getVolume();
            } else {
                obv = obvValues[i - 1];
            }
            obvValues[i] = obv;
        }

        // 计算OBV的5日均线
        double obvMa5 = 0;
        int count = Math.min(5, data.size());
        for (int i = data.size() - count; i < data.size(); i++) {
            obvMa5 += obvValues[i];
        }
        obvMa5 /= count;

        // OBV是否处于上升趋势（比5天前高）
        boolean obvRising = data.size() > 5 && obvValues[data.size() - 1] > obvValues[data.size() - 6];

        return new ObvResult(obv, obvMa5, obvRising);
    }

    /**
     * 计算量比（当前成交量 / 5日均量）
     */
    public VolumeRatioResult calculateVolumeRatio(List<StockData> data) {
        if (data == null || data.size() < 6) {
            return new VolumeRatioResult(1.0, 0, "数据不足");
        }

        // 计算5日均量（最近5个交易日平均成交量）
        double avgVolume5 = 0;
        for (int i = data.size() - 6; i < data.size() - 1; i++) {
            avgVolume5 += data.get(i).getVolume();
        }
        avgVolume5 /= 5;

        if (avgVolume5 == 0) {
            return new VolumeRatioResult(1.0, 0, "均量为零");
        }

        // 当日成交量
        long currentVolume = data.get(data.size() - 1).getVolume();
        double volumeRatio = currentVolume / avgVolume5;

        String interpretation;
        if (volumeRatio >= 2.0) {
            interpretation = "大幅放量";
        } else if (volumeRatio >= 1.5) {
            interpretation = "明显放量";
        } else if (volumeRatio >= 1.0) {
            interpretation = "量能正常";
        } else if (volumeRatio >= 0.5) {
            interpretation = "缩量";
        } else {
            interpretation = "严重缩量";
        }

        return new VolumeRatioResult(volumeRatio, avgVolume5, interpretation);
    }
}
