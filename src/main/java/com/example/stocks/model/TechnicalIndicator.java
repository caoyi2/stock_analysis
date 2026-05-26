// src/main/java/com/example/stocks/model/TechnicalIndicator.java
package com.example.stocks.model;

public class TechnicalIndicator {
    private double ma5;      // 5日均线
    private double ma10;     // 10日均线
    private double ma20;     // 20日均线
    private double ma60;     // 60日均线
    private double rsi;      // RSI指标
    private double macd;     // MACD指标
    private double signal;   // MACD信号线
    private double histogram;// MACD柱状图
    private double bollUpper;// 布林带上轨
    private double bollMiddle;// 布林带中轨
    private double bollLower;// 布林带下轨
    
    // KDJ指标
    private double kdjK;     // KDJ-K值
    private double kdjD;     // KDJ-D值
    private double kdjJ;     // KDJ-J值

    // 构造函数
    public TechnicalIndicator() {}

    // Getter和Setter方法
    public double getMa5() { return ma5; }
    public void setMa5(double ma5) { this.ma5 = ma5; }

    public double getMa10() { return ma10; }
    public void setMa10(double ma10) { this.ma10 = ma10; }

    public double getMa20() { return ma20; }
    public void setMa20(double ma20) { this.ma20 = ma20; }

    public double getMa60() { return ma60; }
    public void setMa60(double ma60) { this.ma60 = ma60; }

    public double getRsi() { return rsi; }
    public void setRsi(double rsi) { this.rsi = rsi; }

    public double getMacd() { return macd; }
    public void setMacd(double macd) { this.macd = macd; }

    public double getSignal() { return signal; }
    public void setSignal(double signal) { this.signal = signal; }

    public double getHistogram() { return histogram; }
    public void setHistogram(double histogram) { this.histogram = histogram; }

    public double getBollUpper() { return bollUpper; }
    public void setBollUpper(double bollUpper) { this.bollUpper = bollUpper; }

    public double getBollMiddle() { return bollMiddle; }
    public void setBollMiddle(double bollMiddle) { this.bollMiddle = bollMiddle; }

    public double getBollLower() { return bollLower; }
    public void setBollLower(double bollLower) { this.bollLower = bollLower; }

    public double getKdjK() { return kdjK; }
    public void setKdjK(double kdjK) { this.kdjK = kdjK; }

    public double getKdjD() { return kdjD; }
    public void setKdjD(double kdjD) { this.kdjD = kdjD; }

    public double getKdjJ() { return kdjJ; }
    public void setKdjJ(double kdjJ) { this.kdjJ = kdjJ; }
}
