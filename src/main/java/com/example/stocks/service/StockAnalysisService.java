package com.example.stocks.service;

import com.example.stocks.model.*;
import java.util.List;

public interface StockAnalysisService {
    
    /**
     * 计算技术指标
     */
    TechnicalIndicator calculateIndicators(List<StockData> stockData);
    
    /**
     * 多周期分析
     */
    MultiTimeframeAnalysis performMultiTimeframeAnalysis(String stockCode, 
                                                        List<StockData> rawData);
    
    /**
     * 趋势分析
     */
    TrendAnalysis analyzeTrend(List<StockData> stockData, TechnicalIndicator indicators);
    
    /**
     * 综合趋势判断
     */
    OverallTrend determineOverallTrend(TrendAnalysis daily, 
                                      TrendAnalysis weekly, 
                                      TrendAnalysis monthly);
    
    /**
     * 筹码分布分析
     */
    ChipDistribution analyzeChipDistribution(List<StockData> stockData);

    /**
     * 成交量分析（OBV + 量比）
     */
    VolumeAnalysis analyzeVolume(List<StockData> stockData);

    /**
     * 价格形态识别
     */
    PatternAnalysis analyzePatterns(List<StockData> stockData);

    /**
     * 背离检测
     */
    DivergenceAnalysis detectDivergences(List<StockData> stockData, TechnicalIndicator indicators);

    /**
     * 多指标共振信号
     */
    ResonanceSignal analyzeResonance(List<StockData> stockData, TechnicalIndicator indicators);

    /**
     * 资金流向分析
     */
    MoneyFlowAnalysis analyzeMoneyFlow(List<StockData> stockData);

    /**
     * 控盘分析
     */
    ControlAnalysis analyzeControl(List<StockData> stockData, ChipDistribution chipDistribution, double fundStrength);

    /**
     * MA5增强分析
     */
    MA5Analysis analyzeMA5(List<StockData> stockData);
}
