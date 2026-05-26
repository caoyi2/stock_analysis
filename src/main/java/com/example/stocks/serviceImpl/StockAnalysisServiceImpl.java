package com.example.stocks.serviceImpl;

import com.example.stocks.indicator.*;
import com.example.stocks.model.*;
import com.example.stocks.service.StockAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockAnalysisServiceImpl implements StockAnalysisService {

    @Autowired
    private MACalculator maCalculator;

    @Autowired
    private RSICalculator rsiCalculator;

    @Autowired
    private MACDCalculator macdCalculator;

    @Autowired
    private BollingerCalculator bollingerCalculator;

    @Autowired
    private TrendAnalyzer trendAnalyzer;

    @Autowired
    private VolumeProfileAnalyzer volumeProfileAnalyzer;

    @Autowired
    private KLineAggregator kLineAggregator;

    private final KDJCalculator kdjCalculator = new KDJCalculator();

    @Autowired
    private MoneyFlowCalculator moneyFlowCalculator;

    @Autowired
    private ControlAnalysisCalculator controlAnalysisCalculator;

    @Autowired
    private MA5Analyzer ma5Analyzer;

    @Override
    public TechnicalIndicator calculateIndicators(List<StockData> stockData) {
        if (stockData == null || stockData.isEmpty()) {
            return new TechnicalIndicator();
        }

        TechnicalIndicator indicator = new TechnicalIndicator();

        indicator.setMa5(maCalculator.calculate(stockData, 5));
        indicator.setMa10(maCalculator.calculate(stockData, 10));
        indicator.setMa20(maCalculator.calculate(stockData, 20));
        indicator.setMa60(maCalculator.calculate(stockData, 60));

        indicator.setRsi(rsiCalculator.calculate(stockData));

        MACDCalculator.MacdResult macd = macdCalculator.calculate(stockData);
        indicator.setMacd(macd.getDif());
        indicator.setSignal(macd.getDea());
        indicator.setHistogram(macd.getHistogram());

        BollingerCalculator.BollingerResult boll = bollingerCalculator.calculate(stockData);
        indicator.setBollUpper(boll.getUpper());
        indicator.setBollMiddle(boll.getMiddle());
        indicator.setBollLower(boll.getLower());

        // KDJ计算
        KDJCalculator.KdjResult kdj = kdjCalculator.calculate(stockData);
        indicator.setKdjK(kdj.getK());
        indicator.setKdjD(kdj.getD());
        indicator.setKdjJ(kdj.getJ());

        return indicator;
    }

    @Override
    public MultiTimeframeAnalysis performMultiTimeframeAnalysis(String stockCode, List<StockData> rawData) {
        MultiTimeframeAnalysis analysis = new MultiTimeframeAnalysis();
        analysis.setStockCode(stockCode);

        // 真正的周K/月K聚合
        List<StockData> dailyData = rawData;
        List<StockData> weeklyData = kLineAggregator.toWeekly(rawData);
        List<StockData> monthlyData = kLineAggregator.toMonthly(rawData);

        analysis.setDailyData(dailyData);
        analysis.setWeeklyData(weeklyData);
        analysis.setMonthlyData(monthlyData);

        // 各周期技术指标
        TechnicalIndicator dailyIndicators = calculateIndicators(dailyData);
        TechnicalIndicator weeklyIndicators = calculateIndicators(weeklyData);
        TechnicalIndicator monthlyIndicators = calculateIndicators(monthlyData);

        analysis.setDailyIndicators(dailyIndicators);
        analysis.setWeeklyIndicators(weeklyIndicators);
        analysis.setMonthlyIndicators(monthlyIndicators);

        // 各周期趋势分析
        TrendAnalysis dailyTrend = trendAnalyzer.analyze(dailyData, dailyIndicators);
        TrendAnalysis weeklyTrend = trendAnalyzer.analyze(weeklyData, weeklyIndicators);
        TrendAnalysis monthlyTrend = trendAnalyzer.analyze(monthlyData, monthlyIndicators);

        analysis.setDailyTrend(dailyTrend);
        analysis.setWeeklyTrend(weeklyTrend);
        analysis.setMonthlyTrend(monthlyTrend);

        // 综合判断
        OverallTrend overallTrend = trendAnalyzer.determineOverall(dailyTrend, weeklyTrend, monthlyTrend);
        analysis.setOverallTrend(overallTrend);

        return analysis;
    }

    @Override
    public TrendAnalysis analyzeTrend(List<StockData> stockData, TechnicalIndicator indicators) {
        return trendAnalyzer.analyze(stockData, indicators);
    }

    @Override
    public OverallTrend determineOverallTrend(TrendAnalysis daily, TrendAnalysis weekly, TrendAnalysis monthly) {
        return trendAnalyzer.determineOverall(daily, weekly, monthly);
    }

    @Override
    public ChipDistribution analyzeChipDistribution(List<StockData> stockData) {
        return volumeProfileAnalyzer.analyze(stockData);
    }

    private final VolumeCalculator volumeCalculator = new VolumeCalculator();
    private final PatternRecognizer patternRecognizer = new PatternRecognizer();
    private final DivergenceDetector divergenceDetector = new DivergenceDetector();
    private final ResonanceAnalyzer resonanceAnalyzer = new ResonanceAnalyzer();

    @Override
    public VolumeAnalysis analyzeVolume(List<StockData> stockData) {
        VolumeAnalysis result = new VolumeAnalysis();

        VolumeCalculator.ObvResult obv = volumeCalculator.calculateObv(stockData);
        result.setObv(obv.getObv());
        result.setObvMa5(obv.getObvMa5());
        result.setObvRising(obv.isObvRising());

        VolumeCalculator.VolumeRatioResult vr = volumeCalculator.calculateVolumeRatio(stockData);
        result.setVolumeRatio(vr.getVolumeRatio());
        result.setAvgVolume5(vr.getAvgVolume5());
        result.setVolumeInterpretation(vr.getInterpretation());

        return result;
    }

    @Override
    public PatternAnalysis analyzePatterns(List<StockData> stockData) {
        return patternRecognizer.recognize(stockData);
    }

    @Override
    public DivergenceAnalysis detectDivergences(List<StockData> stockData, TechnicalIndicator indicators) {
        return divergenceDetector.detect(stockData, indicators);
    }

    @Override
    public ResonanceSignal analyzeResonance(List<StockData> stockData, TechnicalIndicator indicators) {
        return resonanceAnalyzer.analyze(stockData, indicators);
    }

    @Override
    public MoneyFlowAnalysis analyzeMoneyFlow(List<StockData> stockData) {
        return moneyFlowCalculator.analyze(stockData);
    }

    @Override
    public ControlAnalysis analyzeControl(List<StockData> stockData, ChipDistribution chipDistribution, double fundStrength) {
        return controlAnalysisCalculator.analyze(stockData, chipDistribution, fundStrength);
    }

    @Override
    public MA5Analysis analyzeMA5(List<StockData> stockData) {
        return ma5Analyzer.analyze(stockData);
    }
}
