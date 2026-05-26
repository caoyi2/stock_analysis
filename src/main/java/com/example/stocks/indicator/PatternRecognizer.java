package com.example.stocks.indicator;

import com.example.stocks.model.PatternAnalysis;
import com.example.stocks.model.StockData;

import java.util.ArrayList;
import java.util.List;

/**
 * K线形态识别器
 *
 * 识别：头肩顶/底、双顶/底、三角形、旗形
 */
public class PatternRecognizer {

    /**
     * 识别价格形态
     *
     * @param data K线数据（时间升序）
     * @return 形态分析结果
     */
    public PatternAnalysis recognize(List<StockData> data) {
        PatternAnalysis result = new PatternAnalysis();
        result.setDetectedPatterns(new ArrayList<>());

        if (data == null || data.size() < 30) {
            result.setSignal("数据不足，无法识别形态");
            return result;
        }

        // 取最近60根K线进行识别
        List<StockData> window = data.subList(Math.max(0, data.size() - 60), data.size());
        List<String> patterns = new ArrayList<>();

        // 查找局部极值点
        List<PeakValley> peaks = findPeaks(window, 5);
        List<PeakValley> valleys = findValleys(window, 5);

        // 识别头肩顶
        checkHeadAndShouldersTop(peaks, valleys, patterns, result);

        // 识别头肩底
        checkHeadAndShouldersBottom(peaks, valleys, patterns, result);

        // 识别双顶
        checkDoubleTop(peaks, patterns, result);

        // 识别双底
        checkDoubleBottom(valleys, patterns, result);

        // 识别三角形
        checkTriangle(window, patterns, result);

        // 识别旗形
        checkFlag(window, patterns, result);

        result.setDetectedPatterns(patterns);

        if (!patterns.isEmpty()) {
            result.setSignal(String.join("; ", patterns));
        } else {
            result.setSignal("未识别到明显形态");
        }

        return result;
    }

    // ========== 极值点结构 ==========

    private static class PeakValley {
        final int index;    // 在窗口中的索引
        final double price; // 价格

        PeakValley(int index, double price) {
            this.index = index;
            this.price = price;
        }
    }

    /**
     * 查找局部高点
     * 比左右各 n 根K线的价格都高才认为是顶点
     */
    private List<PeakValley> findPeaks(List<StockData> window, int n) {
        List<PeakValley> peaks = new ArrayList<>();
        for (int i = n; i < window.size() - n; i++) {
            double high = window.get(i).getHigh();
            boolean isPeak = true;
            for (int j = 1; j <= n; j++) {
                if (high < window.get(i - j).getHigh() || high <= window.get(i + j).getHigh()) {
                    isPeak = false;
                    break;
                }
            }
            if (isPeak) {
                peaks.add(new PeakValley(i, high));
            }
        }
        return peaks;
    }

    /**
     * 查找局部低点
     */
    private List<PeakValley> findValleys(List<StockData> window, int n) {
        List<PeakValley> valleys = new ArrayList<>();
        for (int i = n; i < window.size() - n; i++) {
            double low = window.get(i).getLow();
            boolean isValley = true;
            for (int j = 1; j <= n; j++) {
                if (low > window.get(i - j).getLow() || low >= window.get(i + j).getLow()) {
                    isValley = false;
                    break;
                }
            }
            if (isValley) {
                valleys.add(new PeakValley(i, low));
            }
        }
        return valleys;
    }

    // ========== 头肩顶 ==========

    private void checkHeadAndShouldersTop(List<PeakValley> peaks, List<PeakValley> valleys,
                                          List<String> patterns, PatternAnalysis result) {
        if (peaks.size() < 3 || valleys.size() < 2) return;

        // 找最近的3个高点：左肩、头、右肩
        for (int i = 0; i <= peaks.size() - 3; i++) {
            PeakValley leftShoulder = peaks.get(i);
            PeakValley head = peaks.get(i + 1);
            PeakValley rightShoulder = peaks.get(i + 2);

            // 头的价格最高
            if (head.price <= leftShoulder.price || head.price <= rightShoulder.price) continue;

            // 两肩价格相近（相差不超过肩价的15%）
            double shoulderAvg = (leftShoulder.price + rightShoulder.price) / 2;
            if (Math.abs(leftShoulder.price - rightShoulder.price) / shoulderAvg > 0.15) continue;

            // 找两肩之间的颈线（中间谷底）
            double neckline = Double.MAX_VALUE;
            for (PeakValley v : valleys) {
                if (v.index > leftShoulder.index && v.index < head.index) {
                    neckline = Math.min(neckline, v.price);
                }
            }
            for (PeakValley v : valleys) {
                if (v.index > head.index && v.index < rightShoulder.index) {
                    neckline = Math.min(neckline, v.price);
                }
            }

            if (neckline < Double.MAX_VALUE) {
                patterns.add("头肩顶形态（右肩低于左肩可能确认，关注颈线" + String.format("%.2f", neckline) + "元支撑）");
                result.setHasHeadAndShoulders(true);
                return;
            }
        }
    }

    // ========== 头肩底 ==========

    private void checkHeadAndShouldersBottom(List<PeakValley> peaks, List<PeakValley> valleys,
                                             List<String> patterns, PatternAnalysis result) {
        if (valleys.size() < 3 || peaks.size() < 2) return;

        for (int i = 0; i <= valleys.size() - 3; i++) {
            PeakValley leftShoulder = valleys.get(i);
            PeakValley head = valleys.get(i + 1);
            PeakValley rightShoulder = valleys.get(i + 2);

            // 头的价格最低
            if (head.price >= leftShoulder.price || head.price >= rightShoulder.price) continue;

            // 两肩价格相近
            double shoulderAvg = (leftShoulder.price + rightShoulder.price) / 2;
            if (Math.abs(leftShoulder.price - rightShoulder.price) / shoulderAvg > 0.15) continue;

            patterns.add("头肩底形态（关注颈线突破确认）");
            result.setHasHeadAndShoulders(true);
            return;
        }
    }

    // ========== 双顶 ==========

    private void checkDoubleTop(List<PeakValley> peaks, List<String> patterns, PatternAnalysis result) {
        if (peaks.size() < 2) return;

        // 找最近的两个高点
        PeakValley p1 = peaks.get(peaks.size() - 2);
        PeakValley p2 = peaks.get(peaks.size() - 1);

        // 两个高点价格相近
        double avg = (p1.price + p2.price) / 2;
        if (Math.abs(p1.price - p2.price) / avg > 0.03) return;

        // 两个高点之间至少间隔5根K线
        if (Math.abs(p2.index - p1.index) < 5) return;

        patterns.add("双顶形态（M顶，价格约" + String.format("%.2f", avg) + "元，注意回调风险）");
        result.setHasDoubleTop(true);
    }

    // ========== 双底 ==========

    private void checkDoubleBottom(List<PeakValley> valleys, List<String> patterns, PatternAnalysis result) {
        if (valleys.size() < 2) return;

        PeakValley v1 = valleys.get(valleys.size() - 2);
        PeakValley v2 = valleys.get(valleys.size() - 1);

        double avg = (v1.price + v2.price) / 2;
        if (Math.abs(v1.price - v2.price) / avg > 0.03) return;

        if (Math.abs(v2.index - v1.index) < 5) return;

        patterns.add("双底形态（W底，价格约" + String.format("%.2f", avg) + "元，关注反弹机会）");
        result.setHasDoubleBottom(true);
    }

    // ========== 三角形（收敛） ==========

    private void checkTriangle(List<StockData> window, List<String> patterns, PatternAnalysis result) {
        int n = Math.min(20, window.size() / 2);
        int start = window.size() - n;

        // 计算最近n根K线的高点趋势和低点趋势
        double highestHigh = 0, lowestLow = Double.MAX_VALUE;
        double firstHigh = window.get(start).getHigh();
        double firstLow = window.get(start).getLow();

        for (int i = start; i < window.size(); i++) {
            highestHigh = Math.max(highestHigh, window.get(i).getHigh());
            lowestLow = Math.min(lowestLow, window.get(i).getLow());
        }

        double highDecline = (firstHigh - window.get(window.size() - 1).getHigh()) / firstHigh;
        double lowRise = (window.get(window.size() - 1).getLow() - firstLow) / firstLow;

        // 高点在下降，低点在上升 → 收敛三角形
        if (highDecline > 0.02 && lowRise > 0.02) {
            double convergencePct = (highestHigh - lowestLow) / lowestLow;
            if (convergencePct < 0.15) {
                patterns.add("收敛三角形整理（振幅收窄，面临方向选择）");
                result.setHasTriangle(true);
            }
        }
    }

    // ========== 旗形 ==========

    private void checkFlag(List<StockData> window, List<String> patterns, PatternAnalysis result) {
        if (window.size() < 25) return;

        // 取前10根判断是否有剧烈单边
        double first10Change = (window.get(9).getClose() - window.get(0).getClose()) / window.get(0).getClose();

        if (Math.abs(first10Change) < 0.08) return; // 无明显单边

        // 后15根看是否进入窄幅整理
        double last15High = 0, last15Low = Double.MAX_VALUE;
        for (int i = window.size() - 15; i < window.size(); i++) {
            last15High = Math.max(last15High, window.get(i).getHigh());
            last15Low = Math.min(last15Low, window.get(i).getLow());
        }

        double range = (last15High - last15Low) / last15Low;
        if (range < 0.08) {
            String direction = first10Change > 0 ? "上涨" : "下跌";
            patterns.add(direction + "旗形整理（前期" + direction + "后进入整理，可能继续原有方向）");
            result.setHasFlag(true);
        }
    }
}
