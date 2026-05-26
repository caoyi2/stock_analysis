package com.example.stocks.service;

import com.example.stocks.model.StockData;
import com.example.stocks.model.TechnicalIndicator;

import java.util.List;

/**
 * 条件选股服务
 */
public interface StockScreenerService {

    /**
     * 筛选条件
     */
    enum ScreenerCondition {
        MA5_ABOVE_MA10,       // MA5上穿MA10（金叉）
        MA5_BELOW_MA10,       // MA5下穿MA10（死叉）
        PRICE_ABOVE_MA5,      // 价格站上MA5
        PRICE_BELOW_MA5,      // 价格跌破MA5
        MACD_GOLDEN_CROSS,    // MACD金叉
        MACD_DEAD_CROSS,      // MACD死叉
        RSI_OVERSOLD,         // RSI超卖（<30）
        RSI_OVERBOUGHT,       // RSI超买（>70）
        RSI_MID_CROSS_UP,     // RSI上穿50
        RSI_MID_CROSS_DOWN,   // RSI下穿50
        KDJ_GOLDEN_CROSS,     // KDJ金叉
        KDJ_DEAD_CROSS,       // KDJ死叉
        KDJ_OVERSOLD,         // KDJ超卖（K<20）
        KDJ_OVERBOUGHT,       // KDJ超买（K>80）
        BOLL_TOUCH_UPPER,     // 触及布林上轨
        BOLL_TOUCH_LOWER,     // 触及布林下轨
        VOLUME_BURST,         // 放量（量比>1.5）
        VOLUME_SHRINK,        // 缩量（量比<0.5）
        RESONANCE_BUY,        // 共振买入信号（买入信号>=卖出信号+3）
        RESONANCE_SELL,       // 共振卖出信号（卖出信号>=买入信号+3）
    }

    /**
     * 选股结果项
     */
    class ScreenerResult {
        private String stockCode;
        private String stockName;
        private double currentPrice;
        private double changePercent;
        private String matchedCondition;

        public ScreenerResult() {}

        public ScreenerResult(String stockCode, String stockName, double currentPrice,
                              double changePercent, String matchedCondition) {
            this.stockCode = stockCode;
            this.stockName = stockName;
            this.currentPrice = currentPrice;
            this.changePercent = changePercent;
            this.matchedCondition = matchedCondition;
        }

        public String getStockCode() { return stockCode; }
        public void setStockCode(String stockCode) { this.stockCode = stockCode; }

        public String getStockName() { return stockName; }
        public void setStockName(String stockName) { this.stockName = stockName; }

        public double getCurrentPrice() { return currentPrice; }
        public void setCurrentPrice(double currentPrice) { this.currentPrice = currentPrice; }

        public double getChangePercent() { return changePercent; }
        public void setChangePercent(double changePercent) { this.changePercent = changePercent; }

        public String getMatchedCondition() { return matchedCondition; }
        public void setMatchedCondition(String matchedCondition) { this.matchedCondition = matchedCondition; }
    }

    /**
     * 对单只股票执行条件判断
     *
     * @param data       K线数据
     * @param indicators 技术指标
     * @param condition  筛选条件
     * @return 是否匹配
     */
    boolean match(StockData data, TechnicalIndicator indicators, ScreenerCondition condition);

    /**
     * 对一组股票进行批量筛选
     *
     * @param stockCodes 股票代码列表
     * @param condition  筛选条件
     * @return 匹配的股票列表
     */
    List<ScreenerResult> screen(List<String> stockCodes, ScreenerCondition condition);

    /**
     * 获取所有可选条件的描述
     */
    List<String> getAvailableConditions();
}
