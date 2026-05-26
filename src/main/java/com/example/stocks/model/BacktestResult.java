package com.example.stocks.model;

import java.util.List;

/**
 * 回测结果
 */
public class BacktestResult {
    private String stockCode;
    private String stockName;
    private String strategyName;

    // 回测参数
    private String startDate;
    private String endDate;
    private int tradingDays;

    // 策略表现
    private double totalReturn;          // 总收益率(%)
    private double annualizedReturn;     // 年化收益率(%)
    private double maxDrawdown;          // 最大回撤(%)
    private double winRate;              // 胜率(%)
    private int totalTrades;             // 总交易次数
    private int winTrades;               // 盈利交易次数
    private int lossTrades;              // 亏损交易次数

    // 对比买入持有
    private double buyHoldReturn;        // 买入持有收益率(%)
    private double excessReturn;         // 超额收益(%)

    // 资金曲线
    private List<Double> equityCurve;    // 策略资金曲线
    private List<Double> buyHoldCurve;   // 买入持有资金曲线
    private List<String> dates;          // 对应日期

    // 交易记录
    private List<TradeRecord> trades;

    public BacktestResult() {}

    public static class TradeRecord {
        private String entryDate;
        private String exitDate;
        private double entryPrice;
        private double exitPrice;
        private double returnPct;
        private boolean isWin;

        public TradeRecord() {}

        public String getEntryDate() { return entryDate; }
        public void setEntryDate(String entryDate) { this.entryDate = entryDate; }

        public String getExitDate() { return exitDate; }
        public void setExitDate(String exitDate) { this.exitDate = exitDate; }

        public double getEntryPrice() { return entryPrice; }
        public void setEntryPrice(double entryPrice) { this.entryPrice = entryPrice; }

        public double getExitPrice() { return exitPrice; }
        public void setExitPrice(double exitPrice) { this.exitPrice = exitPrice; }

        public double getReturnPct() { return returnPct; }
        public void setReturnPct(double returnPct) { this.returnPct = returnPct; }

        public boolean isWin() { return isWin; }
        public void setWin(boolean win) { isWin = win; }
    }

    // Getter/Setter
    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }

    public String getStrategyName() { return strategyName; }
    public void setStrategyName(String strategyName) { this.strategyName = strategyName; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public int getTradingDays() { return tradingDays; }
    public void setTradingDays(int tradingDays) { this.tradingDays = tradingDays; }

    public double getTotalReturn() { return totalReturn; }
    public void setTotalReturn(double totalReturn) { this.totalReturn = totalReturn; }

    public double getAnnualizedReturn() { return annualizedReturn; }
    public void setAnnualizedReturn(double annualizedReturn) { this.annualizedReturn = annualizedReturn; }

    public double getMaxDrawdown() { return maxDrawdown; }
    public void setMaxDrawdown(double maxDrawdown) { this.maxDrawdown = maxDrawdown; }

    public double getWinRate() { return winRate; }
    public void setWinRate(double winRate) { this.winRate = winRate; }

    public int getTotalTrades() { return totalTrades; }
    public void setTotalTrades(int totalTrades) { this.totalTrades = totalTrades; }

    public int getWinTrades() { return winTrades; }
    public void setWinTrades(int winTrades) { this.winTrades = winTrades; }

    public int getLossTrades() { return lossTrades; }
    public void setLossTrades(int lossTrades) { this.lossTrades = lossTrades; }

    public double getBuyHoldReturn() { return buyHoldReturn; }
    public void setBuyHoldReturn(double buyHoldReturn) { this.buyHoldReturn = buyHoldReturn; }

    public double getExcessReturn() { return excessReturn; }
    public void setExcessReturn(double excessReturn) { this.excessReturn = excessReturn; }

    public List<Double> getEquityCurve() { return equityCurve; }
    public void setEquityCurve(List<Double> equityCurve) { this.equityCurve = equityCurve; }

    public List<Double> getBuyHoldCurve() { return buyHoldCurve; }
    public void setBuyHoldCurve(List<Double> buyHoldCurve) { this.buyHoldCurve = buyHoldCurve; }

    public List<String> getDates() { return dates; }
    public void setDates(List<String> dates) { this.dates = dates; }

    public List<TradeRecord> getTrades() { return trades; }
    public void setTrades(List<TradeRecord> trades) { this.trades = trades; }
}
