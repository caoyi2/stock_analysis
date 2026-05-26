package com.example.stocks.model;

/**
 * 控盘分析结果
 */
public class ControlAnalysis {
    // === 控盘系数 ===
    private double controlFactor;             // 控盘系数 (0~1)
    private String controlLevel;              // 控盘级别: 高度控盘/中度控盘/轻度控盘/分散
    private String controlInterpretation;     // 控盘解读

    // === 筹码分析 ===
    private double concentrationTrend;        // 集中度变化率 (>1 趋集中, <1 趋分散)
    private double deviationRate;             // 均价偏离率: (现价-VWAP)/VWAP × 100%
    private double profitPressure;            // 获利抛压系数 (基于获利比例)
    private String deviationInterpretation;   // 偏离解读

    // === 量价配合 ===
    private double volumePriceCorrelation;    // 量价配合度 (-1~1)
    private String volumePriceInterpretation; // 量价配合解读

    // === 综合 ===
    private String overallAssessment;         // 综合评估

    public ControlAnalysis() {}

    public double getControlFactor() { return controlFactor; }
    public void setControlFactor(double controlFactor) { this.controlFactor = controlFactor; }

    public String getControlLevel() { return controlLevel; }
    public void setControlLevel(String controlLevel) { this.controlLevel = controlLevel; }

    public String getControlInterpretation() { return controlInterpretation; }
    public void setControlInterpretation(String controlInterpretation) { this.controlInterpretation = controlInterpretation; }

    public double getConcentrationTrend() { return concentrationTrend; }
    public void setConcentrationTrend(double concentrationTrend) { this.concentrationTrend = concentrationTrend; }

    public double getDeviationRate() { return deviationRate; }
    public void setDeviationRate(double deviationRate) { this.deviationRate = deviationRate; }

    public double getProfitPressure() { return profitPressure; }
    public void setProfitPressure(double profitPressure) { this.profitPressure = profitPressure; }

    public String getDeviationInterpretation() { return deviationInterpretation; }
    public void setDeviationInterpretation(String deviationInterpretation) { this.deviationInterpretation = deviationInterpretation; }

    public double getVolumePriceCorrelation() { return volumePriceCorrelation; }
    public void setVolumePriceCorrelation(double volumePriceCorrelation) { this.volumePriceCorrelation = volumePriceCorrelation; }

    public String getVolumePriceInterpretation() { return volumePriceInterpretation; }
    public void setVolumePriceInterpretation(String volumePriceInterpretation) { this.volumePriceInterpretation = volumePriceInterpretation; }

    public String getOverallAssessment() { return overallAssessment; }
    public void setOverallAssessment(String overallAssessment) { this.overallAssessment = overallAssessment; }
}
