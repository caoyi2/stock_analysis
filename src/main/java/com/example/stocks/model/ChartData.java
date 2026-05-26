package com.example.stocks.model;

import java.util.List;
import java.util.Map;

/**
 * ECharts图表数据封装
 *
 * 包含前端渲染K线图、指标图所需的全部数据。
 */
public class ChartData {
    private String stockCode;
    private String stockName;

    // 基础K线数据
    private List<String> dates;           // 日期列表
    private List<Double> opens;           // 开盘价列表
    private List<Double> closes;          // 收盘价列表
    private List<Double> highs;           // 最高价列表
    private List<Double> lows;            // 最低价列表
    private List<Long> volumes;           // 成交量列表
    private List<Double> amounts;         // 成交额列表

    // MA均线
    private List<Double> ma5;             // MA5
    private List<Double> ma10;            // MA10
    private List<Double> ma20;            // MA20
    private List<Double> ma60;            // MA60

    // MACD
    private List<Double> macdDif;         // DIF线
    private List<Double> macdDea;         // DEA线
    private List<Double> macdHistogram;   // 柱状图

    // RSI
    private List<Double> rsi;

    // KDJ
    private List<Double> kdjK;
    private List<Double> kdjD;
    private List<Double> kdjJ;

    // 布林带
    private List<Double> bollUpper;
    private List<Double> bollMiddle;
    private List<Double> bollLower;

    // 最新技术指标
    private TechnicalIndicator latestIndicators;

    public ChartData() {}

    public String getStockCode() { return stockCode; }
    public void setStockCode(String stockCode) { this.stockCode = stockCode; }

    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }

    public List<String> getDates() { return dates; }
    public void setDates(List<String> dates) { this.dates = dates; }

    public List<Double> getOpens() { return opens; }
    public void setOpens(List<Double> opens) { this.opens = opens; }

    public List<Double> getCloses() { return closes; }
    public void setCloses(List<Double> closes) { this.closes = closes; }

    public List<Double> getHighs() { return highs; }
    public void setHighs(List<Double> highs) { this.highs = highs; }

    public List<Double> getLows() { return lows; }
    public void setLows(List<Double> lows) { this.lows = lows; }

    public List<Long> getVolumes() { return volumes; }
    public void setVolumes(List<Long> volumes) { this.volumes = volumes; }

    public List<Double> getAmounts() { return amounts; }
    public void setAmounts(List<Double> amounts) { this.amounts = amounts; }

    public List<Double> getMa5() { return ma5; }
    public void setMa5(List<Double> ma5) { this.ma5 = ma5; }

    public List<Double> getMa10() { return ma10; }
    public void setMa10(List<Double> ma10) { this.ma10 = ma10; }

    public List<Double> getMa20() { return ma20; }
    public void setMa20(List<Double> ma20) { this.ma20 = ma20; }

    public List<Double> getMa60() { return ma60; }
    public void setMa60(List<Double> ma60) { this.ma60 = ma60; }

    public List<Double> getMacdDif() { return macdDif; }
    public void setMacdDif(List<Double> macdDif) { this.macdDif = macdDif; }

    public List<Double> getMacdDea() { return macdDea; }
    public void setMacdDea(List<Double> macdDea) { this.macdDea = macdDea; }

    public List<Double> getMacdHistogram() { return macdHistogram; }
    public void setMacdHistogram(List<Double> macdHistogram) { this.macdHistogram = macdHistogram; }

    public List<Double> getRsi() { return rsi; }
    public void setRsi(List<Double> rsi) { this.rsi = rsi; }

    public List<Double> getKdjK() { return kdjK; }
    public void setKdjK(List<Double> kdjK) { this.kdjK = kdjK; }

    public List<Double> getKdjD() { return kdjD; }
    public void setKdjD(List<Double> kdjD) { this.kdjD = kdjD; }

    public List<Double> getKdjJ() { return kdjJ; }
    public void setKdjJ(List<Double> kdjJ) { this.kdjJ = kdjJ; }

    public List<Double> getBollUpper() { return bollUpper; }
    public void setBollUpper(List<Double> bollUpper) { this.bollUpper = bollUpper; }

    public List<Double> getBollMiddle() { return bollMiddle; }
    public void setBollMiddle(List<Double> bollMiddle) { this.bollMiddle = bollMiddle; }

    public List<Double> getBollLower() { return bollLower; }
    public void setBollLower(List<Double> bollLower) { this.bollLower = bollLower; }

    public TechnicalIndicator getLatestIndicators() { return latestIndicators; }
    public void setLatestIndicators(TechnicalIndicator latestIndicators) { this.latestIndicators = latestIndicators; }
}
