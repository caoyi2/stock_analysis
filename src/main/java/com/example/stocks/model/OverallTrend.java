package com.example.stocks.model;

import com.example.stocks.enums.TrendType;

public class OverallTrend {
    private TrendType overallDirection;
    private double confidence; // 置信度 (0-1)
    private String recommendation; // 投资建议
    private String reasoning; // 推理过程
    
    // 构造函数
    public OverallTrend() {}
    
    // Getter和Setter方法
    public TrendType getOverallDirection() { return overallDirection; }
    public void setOverallDirection(TrendType overallDirection) { this.overallDirection = overallDirection; }
    
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    
    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }
}
