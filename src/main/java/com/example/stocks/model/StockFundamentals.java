package com.example.stocks.model;

/**
 * 股票基本面数据
 */
public class StockFundamentals {
    private String stockCode;
    private String stockName;

    // 估值指标
    private double pe;              // 市盈率（动态）
    private double pb;              // 市净率
    private double marketCap;       // 总市值（元）
    private double circulatingCap;  // 流通市值（元）

    // 财务指标
    private double eps;             // 每股收益
    private double navPerShare;     // 每股净资产
    private double revenue;         // 营业收入（元）
    private double profit;          // 净利润（元）

    // 股本
    private double totalShares;     // 总股本
    private double circulatingShares; // 流通股本
    private double amplitude;       // 振幅

    public StockFundamentals() {}

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }

    public double getPe() { return pe; }
    public void setPe(double pe) { this.pe = pe; }

    public double getPb() { return pb; }
    public void setPb(double pb) { this.pb = pb; }

    public double getMarketCap() { return marketCap; }
    public void setMarketCap(double marketCap) { this.marketCap = marketCap; }

    public double getCirculatingCap() { return circulatingCap; }
    public void setCirculatingCap(double circulatingCap) { this.circulatingCap = circulatingCap; }

    public double getEps() { return eps; }
    public void setEps(double eps) { this.eps = eps; }

    public double getNavPerShare() { return navPerShare; }
    public void setNavPerShare(double navPerShare) { this.navPerShare = navPerShare; }

    public double getRevenue() { return revenue; }
    public void setRevenue(double revenue) { this.revenue = revenue; }

    public double getProfit() { return profit; }
    public void setProfit(double profit) { this.profit = profit; }

    public double getTotalShares() { return totalShares; }
    public void setTotalShares(double totalShares) { this.totalShares = totalShares; }

    public double getCirculatingShares() { return circulatingShares; }
    public void setCirculatingShares(double circulatingShares) { this.circulatingShares = circulatingShares; }

    public double getAmplitude() { return amplitude; }
    public void setAmplitude(double amplitude) { this.amplitude = amplitude; }
}
