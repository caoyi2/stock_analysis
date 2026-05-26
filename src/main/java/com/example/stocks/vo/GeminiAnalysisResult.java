package com.example.stocks.vo;

public class GeminiAnalysisResult {
    private boolean success;
    private String analysis;
    private String recommendation;
    private String riskWarning;
    private String targetPrice;
    private String stopLoss;
    private String sentiment;
    private long timestamp;
    private boolean fromCache;
    
    public GeminiAnalysisResult() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }
    
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    
    public String getRiskWarning() { return riskWarning; }
    public void setRiskWarning(String riskWarning) { this.riskWarning = riskWarning; }
    
    public String getTargetPrice() { return targetPrice; }
    public void setTargetPrice(String targetPrice) { this.targetPrice = targetPrice; }
    
    public String getStopLoss() { return stopLoss; }
    public void setStopLoss(String stopLoss) { this.stopLoss = stopLoss; }
    
    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    public boolean isFromCache() { return fromCache; }
    public void setFromCache(boolean fromCache) { this.fromCache = fromCache; }
}
