// src/main/java/com/example/stocks/model/StockData.java
package com.example.stocks.model;

import java.time.LocalDate;
import java.util.List;

public class StockData {
    private String stockCode;
    private String stockName;
    private LocalDate date;
    private double open;
    private double high;
    private double low;
    private double close;
    private long volume;
    private double amount;
    
    // 构造函数
    public StockData() {}
    
    public StockData(String stockCode, String stockName, LocalDate date, double open, 
                    double high, double low, double close, long volume, double amount) {
        this.stockCode = stockCode;
        this.stockName = stockName;
        this.date = date;
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
        this.volume = volume;
        this.amount = amount;
    }
    
    // Getter和Setter方法
    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }
    
    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public double getOpen() { return open; }
    public void setOpen(double open) { this.open = open; }
    
    public double getHigh() { return high; }
    public void setHigh(double high) { this.high = high; }
    
    public double getLow() { return low; }
    public void setLow(double low) { this.low = low; }
    
    public double getClose() { return close; }
    public void setClose(double close) { this.close = close; }
    
    public long getVolume() { return volume; }
    public void setVolume(long volume) { this.volume = volume; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
