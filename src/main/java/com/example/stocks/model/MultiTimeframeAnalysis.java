// src/main/java/com/example/stocks/model/MultiTimeframeAnalysis.java
package com.example.stocks.model;

import java.util.List;

public class MultiTimeframeAnalysis {
    private String stockCode;
    private List<StockData> dailyData;    // 日线数据
    private List<StockData> weeklyData;   // 周线数据
    private List<StockData> monthlyData;  // 月线数据
    
    private TechnicalIndicator dailyIndicators;
    private TechnicalIndicator weeklyIndicators;
    private TechnicalIndicator monthlyIndicators;
    
    private TrendAnalysis dailyTrend;
    private TrendAnalysis weeklyTrend;
    private TrendAnalysis monthlyTrend;
    
    private OverallTrend overallTrend;
    
    // 构造函数
    public MultiTimeframeAnalysis() {}
    
    // Getter和Setter方法
    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }
    
    public List<StockData> getDailyData() { return dailyData; }
    public void setDailyData(List<StockData> dailyData) { this.dailyData = dailyData; }
    
    public List<StockData> getWeeklyData() { return weeklyData; }
    public void setWeeklyData(List<StockData> weeklyData) { this.weeklyData = weeklyData; }
    
    public List<StockData> getMonthlyData() { return monthlyData; }
    public void setMonthlyData(List<StockData> monthlyData) { this.monthlyData = monthlyData; }
    
    public TechnicalIndicator getDailyIndicators() { return dailyIndicators; }
    public void setDailyIndicators(TechnicalIndicator dailyIndicators) { this.dailyIndicators = dailyIndicators; }
    
    public TechnicalIndicator getWeeklyIndicators() { return weeklyIndicators; }
    public void setWeeklyIndicators(TechnicalIndicator weeklyIndicators) { this.weeklyIndicators = weeklyIndicators; }
    
    public TechnicalIndicator getMonthlyIndicators() { return monthlyIndicators; }
    public void setMonthlyIndicators(TechnicalIndicator monthlyIndicators) { this.monthlyIndicators = monthlyIndicators; }
    
    public TrendAnalysis getDailyTrend() { return dailyTrend; }
    public void setDailyTrend(TrendAnalysis dailyTrend) { this.dailyTrend = dailyTrend; }
    
    public TrendAnalysis getWeeklyTrend() { return weeklyTrend; }
    public void setWeeklyTrend(TrendAnalysis weeklyTrend) { this.weeklyTrend = weeklyTrend; }
    
    public TrendAnalysis getMonthlyTrend() { return monthlyTrend; }
    public void setMonthlyTrend(TrendAnalysis monthlyTrend) { this.monthlyTrend = monthlyTrend; }
    
    public OverallTrend getOverallTrend() { return overallTrend; }
    public void setOverallTrend(OverallTrend overallTrend) { this.overallTrend = overallTrend; }
}
