package com.example.stocks.vo;

import java.util.List;

/**
 * A股大盘指数分析结果
 */
public class MarketIndexResult {
    private boolean success;
    private String analysisTime;
    private String analysisType; // "收盘后分析" 或 "盘前分析"
    private List<IndexData> indexDataList;

    // DeepSeek AI分析结果
    private String overallAssessment;
    private String keySupport;
    private String keyResistance;
    private String volumeAnalysis;
    private String divergence;
    private String shortTermTrend;
    private String mediumTermTrend;
    private String riskWarning;
    private String tradingStrategy;

    private long timestamp;
    private boolean fromCache;

    public MarketIndexResult() {
        this.timestamp = System.currentTimeMillis();
    }

    // Getters & Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getAnalysisTime() { return analysisTime; }
    public void setAnalysisTime(String analysisTime) { this.analysisTime = analysisTime; }

    public String getAnalysisType() { return analysisType; }
    public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }

    public List<IndexData> getIndexDataList() { return indexDataList; }
    public void setIndexDataList(List<IndexData> indexDataList) { this.indexDataList = indexDataList; }

    public String getOverallAssessment() { return overallAssessment; }
    public void setOverallAssessment(String overallAssessment) { this.overallAssessment = overallAssessment; }

    public String getKeySupport() { return keySupport; }
    public void setKeySupport(String keySupport) { this.keySupport = keySupport; }

    public String getKeyResistance() { return keyResistance; }
    public void setKeyResistance(String keyResistance) { this.keyResistance = keyResistance; }

    public String getVolumeAnalysis() { return volumeAnalysis; }
    public void setVolumeAnalysis(String volumeAnalysis) { this.volumeAnalysis = volumeAnalysis; }

    public String getDivergence() { return divergence; }
    public void setDivergence(String divergence) { this.divergence = divergence; }

    public String getShortTermTrend() { return shortTermTrend; }
    public void setShortTermTrend(String shortTermTrend) { this.shortTermTrend = shortTermTrend; }

    public String getMediumTermTrend() { return mediumTermTrend; }
    public void setMediumTermTrend(String mediumTermTrend) { this.mediumTermTrend = mediumTermTrend; }

    public String getRiskWarning() { return riskWarning; }
    public void setRiskWarning(String riskWarning) { this.riskWarning = riskWarning; }

    public String getTradingStrategy() { return tradingStrategy; }
    public void setTradingStrategy(String tradingStrategy) { this.tradingStrategy = tradingStrategy; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isFromCache() { return fromCache; }
    public void setFromCache(boolean fromCache) { this.fromCache = fromCache; }

    /**
     * 单个指数数据快照
     */
    public static class IndexData {
        private String name;        // 上证指数
        private String code;        // 000001
        private String market;      // sh/sz
        private String price;
        private String change;
        private String open;
        private String high;
        private String low;
        private String ma5;
        private String ma10;
        private String ma20;
        private String ma60;
        private String maArrangement;
        private String maPosition;
        private String macdDif;
        private String macdDea;
        private String macdHist;
        private String macdCross;
        private String macdBar;
        private String kdjK;
        private String kdjD;
        private String kdjJ;
        private String kdjZone;
        private String rsi;
        private String rsiZone;
        private String bollUpper;
        private String bollMiddle;
        private String bollLower;
        private String bollPosition;
        private String volume;
        private String amount;
        private String volumeRatio;
        private String volumeLevel;
        private String obv;

        // Getters & Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getMarket() { return market; }
        public void setMarket(String market) { this.market = market; }
        public String getPrice() { return price; }
        public void setPrice(String price) { this.price = price; }
        public String getChange() { return change; }
        public void setChange(String change) { this.change = change; }
        public String getOpen() { return open; }
        public void setOpen(String open) { this.open = open; }
        public String getHigh() { return high; }
        public void setHigh(String high) { this.high = high; }
        public String getLow() { return low; }
        public void setLow(String low) { this.low = low; }
        public String getMa5() { return ma5; }
        public void setMa5(String ma5) { this.ma5 = ma5; }
        public String getMa10() { return ma10; }
        public void setMa10(String ma10) { this.ma10 = ma10; }
        public String getMa20() { return ma20; }
        public void setMa20(String ma20) { this.ma20 = ma20; }
        public String getMa60() { return ma60; }
        public void setMa60(String ma60) { this.ma60 = ma60; }
        public String getMaArrangement() { return maArrangement; }
        public void setMaArrangement(String maArrangement) { this.maArrangement = maArrangement; }
        public String getMaPosition() { return maPosition; }
        public void setMaPosition(String maPosition) { this.maPosition = maPosition; }
        public String getMacdDif() { return macdDif; }
        public void setMacdDif(String macdDif) { this.macdDif = macdDif; }
        public String getMacdDea() { return macdDea; }
        public void setMacdDea(String macdDea) { this.macdDea = macdDea; }
        public String getMacdHist() { return macdHist; }
        public void setMacdHist(String macdHist) { this.macdHist = macdHist; }
        public String getMacdCross() { return macdCross; }
        public void setMacdCross(String macdCross) { this.macdCross = macdCross; }
        public String getMacdBar() { return macdBar; }
        public void setMacdBar(String macdBar) { this.macdBar = macdBar; }
        public String getKdjK() { return kdjK; }
        public void setKdjK(String kdjK) { this.kdjK = kdjK; }
        public String getKdjD() { return kdjD; }
        public void setKdjD(String kdjD) { this.kdjD = kdjD; }
        public String getKdjJ() { return kdjJ; }
        public void setKdjJ(String kdjJ) { this.kdjJ = kdjJ; }
        public String getKdjZone() { return kdjZone; }
        public void setKdjZone(String kdjZone) { this.kdjZone = kdjZone; }
        public String getRsi() { return rsi; }
        public void setRsi(String rsi) { this.rsi = rsi; }
        public String getRsiZone() { return rsiZone; }
        public void setRsiZone(String rsiZone) { this.rsiZone = rsiZone; }
        public String getBollUpper() { return bollUpper; }
        public void setBollUpper(String bollUpper) { this.bollUpper = bollUpper; }
        public String getBollMiddle() { return bollMiddle; }
        public void setBollMiddle(String bollMiddle) { this.bollMiddle = bollMiddle; }
        public String getBollLower() { return bollLower; }
        public void setBollLower(String bollLower) { this.bollLower = bollLower; }
        public String getBollPosition() { return bollPosition; }
        public void setBollPosition(String bollPosition) { this.bollPosition = bollPosition; }
        public String getVolume() { return volume; }
        public void setVolume(String volume) { this.volume = volume; }
        public String getAmount() { return amount; }
        public void setAmount(String amount) { this.amount = amount; }
        public String getVolumeRatio() { return volumeRatio; }
        public void setVolumeRatio(String volumeRatio) { this.volumeRatio = volumeRatio; }
        public String getVolumeLevel() { return volumeLevel; }
        public void setVolumeLevel(String volumeLevel) { this.volumeLevel = volumeLevel; }
        public String getObv() { return obv; }
        public void setObv(String obv) { this.obv = obv; }
    }
}
