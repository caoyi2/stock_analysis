package com.example.stocks.service;

import com.example.stocks.model.*;
import com.example.stocks.vo.GeminiAnalysisResult;

import java.util.List;

/**
 * AI股票分析服务接口
 */
public interface AIAnalysisService {
    
    /**
     * 分析股票
     *
     * @param stockCode 股票代码
     * @param stockName 股票名称
     * @param klineData K线数据
     * @param indicators 技术指标
     * @param trendAnalysis 趋势分析
     * @param chipDistribution 筹码分布
     * @return 分析结果
     */
    GeminiAnalysisResult analyzeStock(
            String stockCode,
            String stockName,
            List<StockData> klineData,
            TechnicalIndicator indicators,
            TrendAnalysis trendAnalysis,
            ChipDistribution chipDistribution);
}
