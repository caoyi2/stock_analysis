package com.example.stocks.indicator;

import com.example.stocks.model.ResonanceSignal;
import com.example.stocks.model.StockData;
import com.example.stocks.model.TechnicalIndicator;

import java.util.ArrayList;
import java.util.List;

/**
 * 多指标共振信号分析器
 *
 * 综合MA、MACD、RSI、KDJ、布林带、成交量等多个指标，
 * 统计买入信号和卖出信号的数量，判断整体共振方向。
 */
public class ResonanceAnalyzer {

    private static final int TOTAL_SIGNALS = 20; // 总信号数（10买入 + 10卖出）

    /**
     * 分析多指标共振信号
     *
     * @param data       K线数据
     * @param indicators 最新技术指标
     * @return 共振信号分析结果
     */
    public ResonanceSignal analyze(List<StockData> data, TechnicalIndicator indicators) {
        ResonanceSignal result = new ResonanceSignal();
        result.setTotalSignals(TOTAL_SIGNALS);

        if (data == null || data.size() < 5 || indicators == null) {
            result.setOverallSignal("观望");
            result.setDetails("数据不足");
            return result;
        }

        int buySignals = 0;
        int sellSignals = 0;
        List<String> buyDetails = new ArrayList<>();
        List<String> sellDetails = new ArrayList<>();

        StockData latest = data.get(data.size() - 1);
        StockData prev = data.size() > 1 ? data.get(data.size() - 2) : null;
        double price = latest.getClose();

        // ========== 1. MA均线信号 ==========
        if (indicators.getMa5() > 0) {
            if (price > indicators.getMa5()) {
                buySignals++;
                buyDetails.add("价格站上MA5");
            } else {
                sellSignals++;
                sellDetails.add("价格跌破MA5");
            }
        }

        if (indicators.getMa5() > 0 && indicators.getMa10() > 0) {
            if (indicators.getMa5() > indicators.getMa10()) {
                buySignals++;
                buyDetails.add("MA5上穿MA10（金叉）");
            } else {
                sellSignals++;
                sellDetails.add("MA5下穿MA10（死叉）");
            }
        }

        // ========== 2. MACD信号 ==========
        if (indicators.getMacd() > indicators.getSignal()) {
            buySignals++;
            buyDetails.add("MACD在Signal线上方（金叉状态）");
        } else {
            sellSignals++;
            sellDetails.add("MACD在Signal线下方（死叉状态）");
        }

        if (indicators.getHistogram() > 0) {
            buySignals++;
            buyDetails.add("MACD柱为正（多头动能）");
        } else {
            sellSignals++;
            sellDetails.add("MACD柱为负（空头动能）");
        }

        // ========== 3. RSI信号 ==========
        double rsi = indicators.getRsi();
        if (rsi > 0) {
            if (rsi < 30) {
                buySignals++;
                buyDetails.add("RSI超卖区域（< 30，反弹机会）");
            } else if (rsi > 70) {
                sellSignals++;
                sellDetails.add("RSI超买区域（> 70，回调风险）");
            } else if (rsi > 50) {
                buySignals++;
                buyDetails.add("RSI在强势区域（> 50）");
            } else {
                sellSignals++;
                sellDetails.add("RSI在弱势区域（< 50）");
            }
        }

        // ========== 4. KDJ信号 ==========
        if (indicators.getKdjK() > 0 && indicators.getKdjD() > 0) {
            if (indicators.getKdjK() > indicators.getKdjD()) {
                buySignals++;
                buyDetails.add("KDJ金叉（K > D）");
            } else {
                sellSignals++;
                sellDetails.add("KDJ死叉（K < D）");
            }

            if (indicators.getKdjK() < 20 && indicators.getKdjD() < 20) {
                buySignals++;
                buyDetails.add("KDJ超卖区域");
            } else if (indicators.getKdjK() > 80 && indicators.getKdjD() > 80) {
                sellSignals++;
                sellDetails.add("KDJ超买区域");
            }
        }

        // ========== 5. 布林带信号 ==========
        if (indicators.getBollUpper() > 0) {
            if (price <= indicators.getBollLower()) {
                buySignals++;
                buyDetails.add("价格触及布林下轨（支撑）");
            } else if (price >= indicators.getBollUpper()) {
                sellSignals++;
                sellDetails.add("价格触及布林上轨（压力）");
            }

            if (price > indicators.getBollMiddle()) {
                buySignals++;
                buyDetails.add("价格在布林中轨上方");
            } else {
                sellSignals++;
                sellDetails.add("价格在布林中轨下方");
            }
        }

        // ========== 6. 量价配合信号 ==========
        if (prev != null) {
            boolean priceUp = price > prev.getClose();
            boolean volumeUp = latest.getVolume() > prev.getVolume();

            if (priceUp && volumeUp) {
                buySignals++;
                buyDetails.add("量价齐升（健康上涨）");
            } else if (!priceUp && !volumeUp) {
                buySignals++;
                buyDetails.add("缩量下跌（杀跌动能减弱）");
            } else if (priceUp && !volumeUp) {
                sellSignals++;
                sellDetails.add("缩量上涨（上涨动能不足）");
            } else {
                sellSignals++;
                sellDetails.add("放量下跌（下跌动能增强）");
            }
        }

        // ========== 汇总结果 ==========
        result.setBuySignals(buySignals);
        result.setSellSignals(sellSignals);

        // 判断整体信号
        int netScore = buySignals - sellSignals;
        String overall;
        if (netScore >= 6) {
            overall = "强烈买入";
        } else if (netScore >= 3) {
            overall = "买入";
        } else if (netScore >= 1) {
            overall = "偏多";
        } else if (netScore >= -1) {
            overall = "观望";
        } else if (netScore >= -3) {
            overall = "偏空";
        } else if (netScore >= -6) {
            overall = "卖出";
        } else {
            overall = "强烈卖出";
        }
        result.setOverallSignal(overall);

        // 详细说明
        StringBuilder details = new StringBuilder();
        details.append("买入信号 ").append(buySignals).append("/").append(TOTAL_SIGNALS / 2)
               .append(" 个，卖出信号 ").append(sellSignals).append("/").append(TOTAL_SIGNALS / 2)
               .append(" 个\n");

        if (!buyDetails.isEmpty()) {
            details.append("【买入信号】\n");
            buyDetails.forEach(d -> details.append("  + ").append(d).append("\n"));
        }
        if (!sellDetails.isEmpty()) {
            details.append("【卖出信号】\n");
            sellDetails.forEach(d -> details.append("  - ").append(d).append("\n"));
        }

        result.setDetails(details.toString());

        return result;
    }
}
