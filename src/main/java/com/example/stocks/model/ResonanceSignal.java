package com.example.stocks.model;

/**
 * 多指标共振信号
 */
public class ResonanceSignal {
    private int buySignals;       // 买入信号数量
    private int sellSignals;      // 卖出信号数量
    private int totalSignals;     // 总信号数量
    private String overallSignal; // 综合信号：强烈买入/买入/观望/卖出/强烈卖出
    private String details;       // 详细说明

    public ResonanceSignal() {}

    public int getBuySignals() { return buySignals; }
    public void setBuySignals(int buySignals) { this.buySignals = buySignals; }

    public int getSellSignals() { return sellSignals; }
    public void setSellSignals(int sellSignals) { this.sellSignals = sellSignals; }

    public int getTotalSignals() { return totalSignals; }
    public void setTotalSignals(int totalSignals) { this.totalSignals = totalSignals; }

    public String getOverallSignal() { return overallSignal; }
    public void setOverallSignal(String overallSignal) { this.overallSignal = overallSignal; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
