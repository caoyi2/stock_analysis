package com.example.stocks.model;

import java.util.List;

/**
 * 行业板块分析结果
 */
public class SectorAnalysis {
    private String sectorName;           // 行业名称
    private String sectorCode;           // 行业代码
    private int stockCount;              // 行业股票数量
    private double avgChangePercent;     // 平均涨跌幅
    private int riseCount;               // 上涨家数
    private int fallCount;               // 下跌家数
    private List<StockSectorInfo> topStocks; // 领涨股
    private String analysis;             // 行业分析结论

    public SectorAnalysis() {}

    public String getSectorName() { return sectorName; }
    public void setSectorName(String sectorName) { this.sectorName = sectorName; }

    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }

    public int getStockCount() { return stockCount; }
    public void setStockCount(int stockCount) { this.stockCount = stockCount; }

    public double getAvgChangePercent() { return avgChangePercent; }
    public void setAvgChangePercent(double avgChangePercent) { this.avgChangePercent = avgChangePercent; }

    public int getRiseCount() { return riseCount; }
    public void setRiseCount(int riseCount) { this.riseCount = riseCount; }

    public int getFallCount() { return fallCount; }
    public void setFallCount(int fallCount) { this.fallCount = fallCount; }

    public List<StockSectorInfo> getTopStocks() { return topStocks; }
    public void setTopStocks(List<StockSectorInfo> topStocks) { this.topStocks = topStocks; }

    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }
}
