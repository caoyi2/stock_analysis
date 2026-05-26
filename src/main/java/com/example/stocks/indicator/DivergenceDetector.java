package com.example.stocks.indicator;

import com.example.stocks.model.DivergenceAnalysis;
import com.example.stocks.model.StockData;
import com.example.stocks.model.TechnicalIndicator;

import java.util.ArrayList;
import java.util.List;

/**
 * 背离检测器
 *
 * 检测价格与MACD/RSI之间的顶背离和底背离：
 *
 * 顶背离：价格创阶段新高，但指标（MACD DIF / RSI）未创新高 → 下跌信号
 * 底背离：价格创阶段新低，但指标（MACD DIF / RSI）未创新低 → 上涨信号
 */
public class DivergenceDetector {

    private static final int LOOKBACK = 30; // 回看K线数

    /**
     * 检测背离
     *
     * @param data       K线数据
     * @param indicators 技术指标（需包含MACD和RSI）
     * @return 背离分析结果
     */
    public DivergenceAnalysis detect(List<StockData> data, TechnicalIndicator indicators) {
        DivergenceAnalysis result = new DivergenceAnalysis();

        if (data == null || data.size() < LOOKBACK) {
            result.setSignal("数据不足，无法检测背离");
            return result;
        }

        List<String> signals = new ArrayList<>();

        // 取最近LOOKBACK根K线
        List<StockData> window = data.subList(data.size() - LOOKBACK, data.size());

        // 计算MACD序列（用于检测MACD背离）
        List<Double> macdHistory = recalculateMacdHistory(data);

        // 计算RSI序列
        List<Double> rsiHistory = recalculateRsiHistory(data);

        // 检测MACD顶背离
        if (detectMacdTopDivergence(window, macdHistory, data.size())) {
            result.setHasTopDivergence(true);
            result.setDivergenceType("MACD");
            signals.add("MACD顶背离（价格新高但MACD未创新高，看跌信号）");
        }

        // 检测MACD底背离
        if (detectMacdBottomDivergence(window, macdHistory, data.size())) {
            result.setHasBottomDivergence(true);
            result.setDivergenceType("MACD");
            signals.add("MACD底背离（价格新低但MACD未创新低，看涨信号）");
        }

        // 检测RSI顶背离
        if (detectRsiTopDivergence(window, rsiHistory, data.size())) {
            // 如果前面已经有MACD背离，叠加RSI背离更强烈
            String prefix = result.isHasTopDivergence() ? "（叠加" : "";
            String suffix = result.isHasTopDivergence() ? "信号）" : "";
            signals.add("RSI顶背离" + prefix + "价格新高但RSI未创新高，看跌信号" + suffix);
            result.setHasTopDivergence(true);
            if (result.getDivergenceType() == null) {
                result.setDivergenceType("RSI");
            } else {
                result.setDivergenceType("MACD+RSI");
            }
        }

        // 检测RSI底背离
        if (detectRsiBottomDivergence(window, rsiHistory, data.size())) {
            String prefix = result.isHasBottomDivergence() ? "（叠加" : "";
            String suffix = result.isHasBottomDivergence() ? "信号）" : "";
            signals.add("RSI底背离" + prefix + "价格新低但RSI未创新低，看涨信号" + suffix);
            result.setHasBottomDivergence(true);
            if (result.getDivergenceType() == null) {
                result.setDivergenceType("RSI");
            } else {
                result.setDivergenceType("MACD+RSI");
            }
        }

        if (!signals.isEmpty()) {
            result.setSignal(String.join("; ", signals));
        } else {
            result.setSignal("未检测到明显背离");
        }

        return result;
    }

    // ========== MACD顶背离检测 ==========

    private boolean detectMacdTopDivergence(List<StockData> window,
                                            List<Double> macdHistory, int totalSize) {
        if (macdHistory.size() < LOOKBACK) return false;

        // 找窗口内最近的两个高点
        int lastPeakIdx = -1, prevPeakIdx = -1;
        double lastPeakPrice = 0, prevPeakPrice = 0;
        double lastPeakMacd = 0, prevPeakMacd = 0;

        for (int i = 5; i < window.size() - 5; i++) {
            boolean isPeak = true;
            for (int j = 1; j <= 3; j++) {
                if (window.get(i).getHigh() <= window.get(i - j).getHigh() ||
                    window.get(i).getHigh() < window.get(i + j).getHigh()) {
                    isPeak = false;
                    break;
                }
            }
            if (isPeak) {
                int globalIdx = totalSize - LOOKBACK + i;
                prevPeakIdx = lastPeakIdx;
                prevPeakPrice = lastPeakPrice;
                prevPeakMacd = lastPeakMacd;
                lastPeakIdx = globalIdx;
                lastPeakPrice = window.get(i).getHigh();
                lastPeakMacd = macdHistory.get(globalIdx);
            }
        }

        // 有至少两个高点，且最近高点价格更高但MACD更低 → 顶背离
        if (prevPeakIdx >= 0 && lastPeakIdx >= 0) {
            return lastPeakPrice > prevPeakPrice * 1.01 // 价格创新高（至少高1%）
                    && lastPeakMacd < prevPeakMacd * 0.95; // MACD未创新高（至少低5%）
        }
        return false;
    }

    // ========== MACD底背离检测 ==========

    private boolean detectMacdBottomDivergence(List<StockData> window,
                                               List<Double> macdHistory, int totalSize) {
        if (macdHistory.size() < LOOKBACK) return false;

        int lastValleyIdx = -1, prevValleyIdx = -1;
        double lastValleyPrice = 0, prevValleyPrice = 0;
        double lastValleyMacd = 0, prevValleyMacd = 0;

        for (int i = 5; i < window.size() - 5; i++) {
            boolean isValley = true;
            for (int j = 1; j <= 3; j++) {
                if (window.get(i).getLow() >= window.get(i - j).getLow() ||
                    window.get(i).getLow() > window.get(i + j).getLow()) {
                    isValley = false;
                    break;
                }
            }
            if (isValley) {
                int globalIdx = totalSize - LOOKBACK + i;
                prevValleyIdx = lastValleyIdx;
                prevValleyPrice = lastValleyPrice;
                prevValleyMacd = lastValleyMacd;
                lastValleyIdx = globalIdx;
                lastValleyPrice = window.get(i).getLow();
                lastValleyMacd = macdHistory.get(globalIdx);
            }
        }

        if (prevValleyIdx >= 0 && lastValleyIdx >= 0) {
            return lastValleyPrice < prevValleyPrice * 0.99 // 价格创新低（至少低1%）
                    && lastValleyMacd > prevValleyMacd * 1.05; // MACD未创新低（至少高5%）
        }
        return false;
    }

    // ========== RSI顶背离 ==========

    private boolean detectRsiTopDivergence(List<StockData> window,
                                           List<Double> rsiHistory, int totalSize) {
        if (rsiHistory.size() < LOOKBACK) return false;

        int lastPeakIdx = -1, prevPeakIdx = -1;
        double lastPeakPrice = 0, prevPeakPrice = 0;
        double lastPeakRsi = 0, prevPeakRsi = 0;

        for (int i = 5; i < window.size() - 5; i++) {
            boolean isPeak = true;
            for (int j = 1; j <= 3; j++) {
                if (window.get(i).getHigh() <= window.get(i - j).getHigh() ||
                    window.get(i).getHigh() < window.get(i + j).getHigh()) {
                    isPeak = false;
                    break;
                }
            }
            if (isPeak) {
                int globalIdx = totalSize - LOOKBACK + i;
                prevPeakIdx = lastPeakIdx;
                prevPeakPrice = lastPeakPrice;
                prevPeakRsi = lastPeakRsi;
                lastPeakIdx = globalIdx;
                lastPeakPrice = window.get(i).getHigh();
                lastPeakRsi = rsiHistory.get(globalIdx);
            }
        }

        if (prevPeakIdx >= 0 && lastPeakIdx >= 0) {
            return lastPeakPrice > prevPeakPrice * 1.01
                    && lastPeakRsi < prevPeakRsi * 0.95;
        }
        return false;
    }

    // ========== RSI底背离 ==========

    private boolean detectRsiBottomDivergence(List<StockData> window,
                                              List<Double> rsiHistory, int totalSize) {
        if (rsiHistory.size() < LOOKBACK) return false;

        int lastValleyIdx = -1, prevValleyIdx = -1;
        double lastValleyPrice = 0, prevValleyPrice = 0;
        double lastValleyRsi = 0, prevValleyRsi = 0;

        for (int i = 5; i < window.size() - 5; i++) {
            boolean isValley = true;
            for (int j = 1; j <= 3; j++) {
                if (window.get(i).getLow() >= window.get(i - j).getLow() ||
                    window.get(i).getLow() > window.get(i + j).getLow()) {
                    isValley = false;
                    break;
                }
            }
            if (isValley) {
                int globalIdx = totalSize - LOOKBACK + i;
                prevValleyIdx = lastValleyIdx;
                prevValleyPrice = lastValleyPrice;
                prevValleyRsi = lastValleyRsi;
                lastValleyIdx = globalIdx;
                lastValleyPrice = window.get(i).getLow();
                lastValleyRsi = rsiHistory.get(globalIdx);
            }
        }

        if (prevValleyIdx >= 0 && lastValleyIdx >= 0) {
            return lastValleyPrice < prevValleyPrice * 0.99
                    && lastValleyRsi > prevValleyRsi * 1.05;
        }
        return false;
    }

    // ========== 辅助：重新计算MACD历史序列 ==========

    private List<Double> recalculateMacdHistory(List<StockData> data) {
        MACDCalculator calculator = new MACDCalculator();
        List<Double> macdValues = new ArrayList<>();

        // 滚动计算每个时间点的DIF值
        for (int i = 33; i <= data.size(); i++) {
            List<StockData> subList = data.subList(0, i);
            MACDCalculator.MacdResult macd = calculator.calculate(subList);
            macdValues.add(macd.getDif());
        }

        // 补齐前面的值
        while (macdValues.size() < data.size()) {
            macdValues.add(0, 0.0);
        }

        return macdValues;
    }

    // ========== 辅助：重新计算RSI历史序列 ==========

    private List<Double> recalculateRsiHistory(List<StockData> data) {
        RSICalculator calculator = new RSICalculator();
        List<Double> rsiValues = new ArrayList<>();

        for (int i = 15; i <= data.size(); i++) {
            List<StockData> subList = data.subList(0, i);
            rsiValues.add(calculator.calculate(subList));
        }

        while (rsiValues.size() < data.size()) {
            rsiValues.add(0, 50.0);
        }

        return rsiValues;
    }
}
