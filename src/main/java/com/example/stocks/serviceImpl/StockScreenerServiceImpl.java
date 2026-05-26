package com.example.stocks.serviceImpl;

import com.example.stocks.indicator.*;
import com.example.stocks.model.*;
import com.example.stocks.service.StockAnalysisService;
import com.example.stocks.service.StockScreenerService;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 条件选股服务实现
 */
@Service
public class StockScreenerServiceImpl implements StockScreenerService {

    @Autowired
    private TencentStockDataService tencentStockDataService;

    @Autowired
    private StockAnalysisService stockAnalysisService;

    private final ResonanceAnalyzer resonanceAnalyzer = new ResonanceAnalyzer();

    private static final Map<ScreenerCondition, String> CONDITION_DESCRIPTIONS = new LinkedHashMap<>();

    static {
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.MA5_ABOVE_MA10, "MA5金叉MA10（短期多头）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.MA5_BELOW_MA10, "MA5死叉MA10（短期空头）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.PRICE_ABOVE_MA5, "价格站上MA5");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.PRICE_BELOW_MA5, "价格跌破MA5");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.MACD_GOLDEN_CROSS, "MACD金叉（DIF上穿DEA）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.MACD_DEAD_CROSS, "MACD死叉（DIF下穿DEA）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.RSI_OVERSOLD, "RSI超卖（<30）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.RSI_OVERBOUGHT, "RSI超买（>70）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.RSI_MID_CROSS_UP, "RSI上穿50（转强）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.RSI_MID_CROSS_DOWN, "RSI下穿50（转弱）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.KDJ_GOLDEN_CROSS, "KDJ金叉（K上穿D）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.KDJ_DEAD_CROSS, "KDJ死叉（K下穿D）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.KDJ_OVERSOLD, "KDJ超卖（K<20）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.KDJ_OVERBOUGHT, "KDJ超买（K>80）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.BOLL_TOUCH_UPPER, "价格触及布林上轨");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.BOLL_TOUCH_LOWER, "价格触及布林下轨");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.VOLUME_BURST, "放量（量比>1.5）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.VOLUME_SHRINK, "缩量（量比<0.5）");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.RESONANCE_BUY, "共振买入信号");
        CONDITION_DESCRIPTIONS.put(ScreenerCondition.RESONANCE_SELL, "共振卖出信号");
    }

    @Override
    public boolean match(StockData data, TechnicalIndicator indicators, ScreenerCondition condition) {
        if (data == null || indicators == null) return false;

        switch (condition) {
            case MA5_ABOVE_MA10:
                return indicators.getMa5() > 0 && indicators.getMa10() > 0
                        && indicators.getMa5() > indicators.getMa10();
            case MA5_BELOW_MA10:
                return indicators.getMa5() > 0 && indicators.getMa10() > 0
                        && indicators.getMa5() < indicators.getMa10();
            case PRICE_ABOVE_MA5:
                return indicators.getMa5() > 0 && data.getClose() > indicators.getMa5();
            case PRICE_BELOW_MA5:
                return indicators.getMa5() > 0 && data.getClose() < indicators.getMa5();
            case MACD_GOLDEN_CROSS:
                return indicators.getMacd() > indicators.getSignal();
            case MACD_DEAD_CROSS:
                return indicators.getMacd() < indicators.getSignal();
            case RSI_OVERSOLD:
                return indicators.getRsi() > 0 && indicators.getRsi() < 30;
            case RSI_OVERBOUGHT:
                return indicators.getRsi() > 70;
            case RSI_MID_CROSS_UP:
                return indicators.getRsi() > 50;
            case RSI_MID_CROSS_DOWN:
                return indicators.getRsi() < 50 && indicators.getRsi() > 0;
            case KDJ_GOLDEN_CROSS:
                return indicators.getKdjK() > 0 && indicators.getKdjK() > indicators.getKdjD();
            case KDJ_DEAD_CROSS:
                return indicators.getKdjK() > 0 && indicators.getKdjK() < indicators.getKdjD();
            case KDJ_OVERSOLD:
                return indicators.getKdjK() > 0 && indicators.getKdjK() < 20;
            case KDJ_OVERBOUGHT:
                return indicators.getKdjK() > 80;
            case BOLL_TOUCH_UPPER:
                return indicators.getBollUpper() > 0 && data.getClose() >= indicators.getBollUpper();
            case BOLL_TOUCH_LOWER:
                return indicators.getBollLower() > 0 && data.getClose() <= indicators.getBollLower();
            case VOLUME_BURST:
                return true; // 需要额外数据，在screen方法中处理
            case VOLUME_SHRINK:
                return true; // 同上
            case RESONANCE_BUY:
                return true;
            case RESONANCE_SELL:
                return true;
            default:
                return false;
        }
    }

    @Override
    public List<ScreenerResult> screen(List<String> stockCodes, ScreenerCondition condition) {
        List<ScreenerResult> results = new ArrayList<>();

        for (String stockCode : stockCodes) {
            try {
                JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
                if (stockInfo == null) continue;

                String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
                List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, 500);

                if (stockData.isEmpty()) continue;

                StockData latest = stockData.get(stockData.size() - 1);
                TechnicalIndicator indicators = stockAnalysisService.calculateIndicators(stockData);

                double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;
                double changePercent = 0;
                if (stockData.size() > 1) {
                    StockData prev = stockData.get(stockData.size() - 2);
                    changePercent = (latest.getClose() - prev.getClose()) / prev.getClose() * 100;
                    changePercent = Math.round(changePercent * 100.0) / 100.0;
                }

                boolean matched = false;
                String matchedDesc = CONDITION_DESCRIPTIONS.getOrDefault(condition, condition.name());

                // 特殊处理需要额外数据的条件
                switch (condition) {
                    case VOLUME_BURST: {
                        VolumeCalculator vc = new VolumeCalculator();
                        VolumeCalculator.VolumeRatioResult vr = vc.calculateVolumeRatio(stockData);
                        matched = vr.getVolumeRatio() >= 1.5;
                        matchedDesc = "放量（量比=" + String.format("%.2f", vr.getVolumeRatio()) + "）";
                        break;
                    }
                    case VOLUME_SHRINK: {
                        VolumeCalculator vc = new VolumeCalculator();
                        VolumeCalculator.VolumeRatioResult vr = vc.calculateVolumeRatio(stockData);
                        matched = vr.getVolumeRatio() <= 0.5;
                        matchedDesc = "缩量（量比=" + String.format("%.2f", vr.getVolumeRatio()) + "）";
                        break;
                    }
                    case RESONANCE_BUY: {
                        ResonanceSignal signal = resonanceAnalyzer.analyze(stockData, indicators);
                        matched = signal.getBuySignals() >= signal.getSellSignals() + 3;
                        matchedDesc = "共振买入（买入" + signal.getBuySignals() + "/卖出" + signal.getSellSignals() + "）";
                        break;
                    }
                    case RESONANCE_SELL: {
                        ResonanceSignal signal = resonanceAnalyzer.analyze(stockData, indicators);
                        matched = signal.getSellSignals() >= signal.getBuySignals() + 3;
                        matchedDesc = "共振卖出（卖出" + signal.getSellSignals() + "/买入" + signal.getBuySignals() + "）";
                        break;
                    }
                    default:
                        matched = match(latest, indicators, condition);
                        break;
                }

                if (matched) {
                    results.add(new ScreenerResult(stockCode, stockName,
                            currentPrice, changePercent, matchedDesc));
                }
            } catch (Exception ignored) {}
        }

        return results;
    }

    @Override
    public List<String> getAvailableConditions() {
        return new ArrayList<>(CONDITION_DESCRIPTIONS.values());
    }
}
