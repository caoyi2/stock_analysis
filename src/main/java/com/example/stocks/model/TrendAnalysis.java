package com.example.stocks.model;

import com.example.stocks.enums.TrendType;

public class TrendAnalysis {
    private TrendType trendType;
    private double strength;     // 趋势强度 (0-1)
    private double supportLevel; // 支撑位
    private double resistanceLevel; // 阻力位
    private String analysis;     // 分析结论
    
    // 构造函数
    public TrendAnalysis() {}
    
    // Getter和Setter方法
    public TrendType getTrendType() { return trendType; }
    public void setTrendType(TrendType trendType) { this.trendType = trendType; }
    
    public double getStrength() { return strength; }
    public void setStrength(double strength) { this.strength = strength; }
    
    public double getSupportLevel() { return supportLevel; }
    public void setSupportLevel(double supportLevel) { this.supportLevel = supportLevel; }
    
    public double getResistanceLevel() { return resistanceLevel; }
    public void setResistanceLevel(double resistanceLevel) { this.resistanceLevel = resistanceLevel; }
    
    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }
}