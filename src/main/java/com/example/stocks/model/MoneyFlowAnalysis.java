package com.example.stocks.model;

import java.util.List;

/**
 * 资金流向分析结果
 */
public class MoneyFlowAnalysis {
    // === 主力资金 ===
    private double mainForceNetFlow;          // 主力资金净流入(估算)
    private double mainForceStrength;         // 主力资金强度 (净流入/总成交额, -1~1)
    private String mainForceInterpretation;   // 主力资金解读

    // === N日累积 ===
    private double cumulativeNetFlow5;        // 5日累积净流入
    private double cumulativeNetFlow10;       // 10日累积净流入
    private double cumulativeNetFlow20;       // 20日累积净流入

    // === 资金趋势 ===
    private List<Double> dailyNetFlow;        // 每日资金流向序列
    private List<Double> dailyMainForceFlow;  // 每日主力资金序列
    private String fundTrendInterpretation;   // 资金趋势解读

    // === 大单占比 ===
    private double largeOrderRatio;           // 大单成交占比(估算)
    private String largeOrderInterpretation;  // 大单解读

    public MoneyFlowAnalysis() {}

    public double getMainForceNetFlow() { return mainForceNetFlow; }
    public void setMainForceNetFlow(double mainForceNetFlow) { this.mainForceNetFlow = mainForceNetFlow; }

    public double getMainForceStrength() { return mainForceStrength; }
    public void setMainForceStrength(double mainForceStrength) { this.mainForceStrength = mainForceStrength; }

    public String getMainForceInterpretation() { return mainForceInterpretation; }
    public void setMainForceInterpretation(String mainForceInterpretation) { this.mainForceInterpretation = mainForceInterpretation; }

    public double getCumulativeNetFlow5() { return cumulativeNetFlow5; }
    public void setCumulativeNetFlow5(double cumulativeNetFlow5) { this.cumulativeNetFlow5 = cumulativeNetFlow5; }

    public double getCumulativeNetFlow10() { return cumulativeNetFlow10; }
    public void setCumulativeNetFlow10(double cumulativeNetFlow10) { this.cumulativeNetFlow10 = cumulativeNetFlow10; }

    public double getCumulativeNetFlow20() { return cumulativeNetFlow20; }
    public void setCumulativeNetFlow20(double cumulativeNetFlow20) { this.cumulativeNetFlow20 = cumulativeNetFlow20; }

    public List<Double> getDailyNetFlow() { return dailyNetFlow; }
    public void setDailyNetFlow(List<Double> dailyNetFlow) { this.dailyNetFlow = dailyNetFlow; }

    public List<Double> getDailyMainForceFlow() { return dailyMainForceFlow; }
    public void setDailyMainForceFlow(List<Double> dailyMainForceFlow) { this.dailyMainForceFlow = dailyMainForceFlow; }

    public String getFundTrendInterpretation() { return fundTrendInterpretation; }
    public void setFundTrendInterpretation(String fundTrendInterpretation) { this.fundTrendInterpretation = fundTrendInterpretation; }

    public double getLargeOrderRatio() { return largeOrderRatio; }
    public void setLargeOrderRatio(double largeOrderRatio) { this.largeOrderRatio = largeOrderRatio; }

    public String getLargeOrderInterpretation() { return largeOrderInterpretation; }
    public void setLargeOrderInterpretation(String largeOrderInterpretation) { this.largeOrderInterpretation = largeOrderInterpretation; }
}
