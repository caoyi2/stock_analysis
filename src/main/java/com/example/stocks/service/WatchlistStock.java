package com.example.stocks.service;

/**
 * 自选股项
 */
public class WatchlistStock {
    private String stockCode;
    private String stockName;
    private long addedTime;

    public WatchlistStock() {}

    public WatchlistStock(String stockCode, String stockName) {
        this.stockCode = stockCode;
        this.stockName = stockName;
        this.addedTime = System.currentTimeMillis();
    }

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }

    public long getAddedTime() { return addedTime; }
    public void setAddedTime(long addedTime) { this.addedTime = addedTime; }
}
