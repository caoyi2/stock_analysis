package com.example.stocks.model;

/**
 * 背离检测结果
 */
public class DivergenceAnalysis {
    private boolean hasTopDivergence;      // 顶背离（价格新高但指标走弱）
    private boolean hasBottomDivergence;   // 底背离（价格新低但指标走强）
    private String divergenceType;         // 背离类型：MACD / RSI
    private String signal;                 // 信号汇总

    public DivergenceAnalysis() {}

    public boolean isHasTopDivergence() { return hasTopDivergence; }
    public void setHasTopDivergence(boolean hasTopDivergence) { this.hasTopDivergence = hasTopDivergence; }

    public boolean isHasBottomDivergence() { return hasBottomDivergence; }
    public void setHasBottomDivergence(boolean hasBottomDivergence) { this.hasBottomDivergence = hasBottomDivergence; }

    public String getDivergenceType() { return divergenceType; }
    public void setDivergenceType(String divergenceType) { this.divergenceType = divergenceType; }

    public String getSignal() { return signal; }
    public void setSignal(String signal) { this.signal = signal; }
}
