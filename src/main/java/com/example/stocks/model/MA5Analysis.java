package com.example.stocks.model;

import java.util.List;

/**
 * 五日均线(MA5)增强分析结果
 */
public class MA5Analysis {
    // === 斜率 ===
    private double ma5Slope;                 // MA5斜率 (最近5日线性回归)

    // === 偏离率 ===
    private double priceDeviationRate;        // 收盘价偏离MA5的百分比
    private double maGapRate;                 // MA5与MA10的乖离率

    // === 信号 ===
    private int signalScore;                  // 综合信号评分 (-3 ~ +3)
    private String signalInterpretation;      // 信号解读: 买入/卖出/中性

    // === 金叉死叉 ===
    private boolean goldenCross;              // 是否金叉
    private boolean deathCross;               // 是否死叉
    private int crossDays;                    // 距离交叉的天数
    private double crossConfidence;           // 交叉信号置信度 (0~1)

    // === 支撑压力 ===
    private boolean supportTest;              // 是否回踩MA5支撑
    private boolean resistanceTest;           // 是否触碰MA5压力
    private String supportResistanceInterpretation; // 支撑压力解读

    // === MA5趋势序列 ===
    private List<Double> ma5Series;           // MA5序列 (可视化用)

    // === 综合 ===
    private double trendStrength;             // MA5趋势强度 (0~1)

    public MA5Analysis() {}

    public double getMa5Slope() { return ma5Slope; }
    public void setMa5Slope(double ma5Slope) { this.ma5Slope = ma5Slope; }

    public double getPriceDeviationRate() { return priceDeviationRate; }
    public void setPriceDeviationRate(double priceDeviationRate) { this.priceDeviationRate = priceDeviationRate; }

    public double getMaGapRate() { return maGapRate; }
    public void setMaGapRate(double maGapRate) { this.maGapRate = maGapRate; }

    public int getSignalScore() { return signalScore; }
    public void setSignalScore(int signalScore) { this.signalScore = signalScore; }

    public String getSignalInterpretation() { return signalInterpretation; }
    public void setSignalInterpretation(String signalInterpretation) { this.signalInterpretation = signalInterpretation; }

    public boolean isGoldenCross() { return goldenCross; }
    public void setGoldenCross(boolean goldenCross) { this.goldenCross = goldenCross; }

    public boolean isDeathCross() { return deathCross; }
    public void setDeathCross(boolean deathCross) { this.deathCross = deathCross; }

    public int getCrossDays() { return crossDays; }
    public void setCrossDays(int crossDays) { this.crossDays = crossDays; }

    public double getCrossConfidence() { return crossConfidence; }
    public void setCrossConfidence(double crossConfidence) { this.crossConfidence = crossConfidence; }

    public boolean isSupportTest() { return supportTest; }
    public void setSupportTest(boolean supportTest) { this.supportTest = supportTest; }

    public boolean isResistanceTest() { return resistanceTest; }
    public void setResistanceTest(boolean resistanceTest) { this.resistanceTest = resistanceTest; }

    public String getSupportResistanceInterpretation() { return supportResistanceInterpretation; }
    public void setSupportResistanceInterpretation(String supportResistanceInterpretation) { this.supportResistanceInterpretation = supportResistanceInterpretation; }

    public List<Double> getMa5Series() { return ma5Series; }
    public void setMa5Series(List<Double> ma5Series) { this.ma5Series = ma5Series; }

    public double getTrendStrength() { return trendStrength; }
    public void setTrendStrength(double trendStrength) { this.trendStrength = trendStrength; }
}
