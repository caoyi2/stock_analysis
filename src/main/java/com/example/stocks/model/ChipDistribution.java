package com.example.stocks.model;

import java.util.List;

public class ChipDistribution {
    private double averageCost;           // 平均成本
    private double profitRatio;           // 获利盘比例 (0-1)
    private double concentrationRatio;    // 集中度 (0-1)
    private double chipPeakPrice;         // 筹码峰值价格
    private List<ChipLevel> chipLevels;   // 各价位筹码分布
    
    // 构造函数
    public ChipDistribution() {}
    
    // Getter和Setter方法
    public double getAverageCost() { return averageCost; }
    public void setAverageCost(double averageCost) { this.averageCost = averageCost; }
    
    public double getProfitRatio() { return profitRatio; }
    public void setProfitRatio(double profitRatio) { this.profitRatio = profitRatio; }
    
    public double getConcentrationRatio() { return concentrationRatio; }
    public void setConcentrationRatio(double concentrationRatio) { this.concentrationRatio = concentrationRatio; }
    
    public double getChipPeakPrice() { return chipPeakPrice; }
    public void setChipPeakPrice(double chipPeakPrice) { this.chipPeakPrice = chipPeakPrice; }
    
    public List<ChipLevel> getChipLevels() { return chipLevels; }
    public void setChipLevels(List<ChipLevel> chipLevels) { this.chipLevels = chipLevels; }
}



