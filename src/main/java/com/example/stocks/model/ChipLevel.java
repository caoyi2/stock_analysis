package com.example.stocks.model;

public class ChipLevel {
    private double price;      // 价格
    private long volume;       // 成交量
    private double percentage; // 占比 (0-1)
    
    // 构造函数
    public ChipLevel() {}
    
    public ChipLevel(double price, long volume, double percentage) {
        this.price = price;
        this.volume = volume;
        this.percentage = percentage;
    }
    
    // Getter和Setter方法
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public long getVolume() { return volume; }
    public void setVolume(long volume) { this.volume = volume; }
    
    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
}
