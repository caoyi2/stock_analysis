package com.example.stocks.controller;

import com.example.stocks.cache.DeepSeekCacheService;
import com.example.stocks.cache.KLineCacheService;
import com.example.stocks.gemini.GeminiAnalysisService;
import com.example.stocks.model.*;
import com.example.stocks.service.StockAnalysisService;
import com.example.stocks.service.StockDataService;
import com.example.stocks.serviceImpl.DeepSeekAnalysisService;
import com.example.stocks.vo.GeminiAnalysisResult;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockController {

    @Autowired
    @Qualifier("sinaStockDataService")
    private StockDataService sinaStockDataService;

    @Autowired
    @Qualifier("tencentStockDataService")
    private StockDataService tencentStockDataService;

    @Autowired
    private StockAnalysisService stockAnalysisService;

    @Autowired
    private GeminiAnalysisService geminiAnalysisService;

    @Autowired
    private DeepSeekAnalysisService deepSeekAnalysisService;

    @Autowired
    private KLineCacheService kLineCacheService;

    @Autowired
    private DeepSeekCacheService deepSeekCacheService;

    @GetMapping("/deepseek/analyze/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeStockWithDeepSeek(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始使用 DeepSeek AI 分析股票: " + stockCode + " ==========");

        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取股票信息，请检查股票代码是否正确: " + stockCode);
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到股票数据，请检查股票代码是否正确");
            return ResponseEntity.ok(result);
        }

        MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
        ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
        VolumeAnalysis volumeAnalysis = stockAnalysisService.analyzeVolume(stockData);
        double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

        GeminiAnalysisResult aiResult = deepSeekAnalysisService.analyzeStock(
                stockCode, stockName, stockData,
                analysis.getDailyIndicators(), analysis.getDailyTrend(), chipDistribution
        );

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("currentPrice", currentPrice);
        result.put("dataCount", stockData.size());
        result.put("traditionalAnalysis", analysis);
        result.put("chipDistribution", chipDistribution);
        result.put("volumeAnalysis", volumeAnalysis);
        result.put("aiAnalysis", aiResult);
        result.put("dataSource", "腾讯财经 + DeepSeek AI");

        System.out.println("========== DeepSeek AI 分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/analyze/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeStock(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始分析股票: " + stockCode + " ==========");

        JsonObject stockInfo = sinaStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取股票信息，请检查股票代码是否正确: " + stockCode);
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = sinaStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到股票数据，请检查股票代码是否正确");
            return ResponseEntity.ok(result);
        }

        MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
        ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
        VolumeAnalysis volumeAnalysis = stockAnalysisService.analyzeVolume(stockData);
        double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("currentPrice", currentPrice);
        result.put("dataCount", stockData.size());
        result.put("analysis", analysis);
        result.put("chipDistribution", chipDistribution);
        result.put("volumeAnalysis", volumeAnalysis);

        System.out.println("========== 分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/data/{stockCode}")
    public ResponseEntity<Map<String, Object>> getStockData(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        List<StockData> stockData = sinaStockDataService.getStockKLineData(stockCode, days);
        JsonObject stockInfo = sinaStockDataService.getStockInfo(stockCode);
        String stockName = stockInfo != null && stockInfo.has("f14")
                ? stockInfo.get("f14").getAsString() : "未知";

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("data", stockData);
        result.put("count", stockData.size());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/tencent/analyze/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeStockWithTencent(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始使用腾讯财经分析股票: " + stockCode + " ==========");

        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取腾讯股票信息，请检查股票代码是否正确: " + stockCode);
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到腾讯股票数据，请检查股票代码是否正确");
            return ResponseEntity.ok(result);
        }

        MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
        ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
        VolumeAnalysis volumeAnalysis = stockAnalysisService.analyzeVolume(stockData);
        double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("currentPrice", currentPrice);
        result.put("dataCount", stockData.size());
        result.put("analysis", analysis);
        result.put("chipDistribution", chipDistribution);
        result.put("volumeAnalysis", volumeAnalysis);
        result.put("dataSource", "腾讯财经");

        System.out.println("========== 腾讯财经分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/tencent/data/{stockCode}")
    public ResponseEntity<Map<String, Object>> getTencentStockData(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);
        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        String stockName = stockInfo != null && stockInfo.has("f14")
                ? stockInfo.get("f14").getAsString() : "未知";

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("data", stockData);
        result.put("count", stockData.size());
        result.put("dataSource", "腾讯财经");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/gemini/analyze/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeStockWithGemini(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始使用 Gemini AI 分析股票: " + stockCode + " ==========");

        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取股票信息，请检查股票代码是否正确: " + stockCode);
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到股票数据，请检查股票代码是否正确");
            return ResponseEntity.ok(result);
        }

        MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
        ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
        VolumeAnalysis volumeAnalysis = stockAnalysisService.analyzeVolume(stockData);
        double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

        GeminiAnalysisResult aiResult = geminiAnalysisService.analyzeStock(
                stockCode, stockName, stockData,
                analysis.getDailyIndicators(), analysis.getDailyTrend(), chipDistribution
        );

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("currentPrice", currentPrice);
        result.put("dataCount", stockData.size());
        result.put("traditionalAnalysis", analysis);
        result.put("chipDistribution", chipDistribution);
        result.put("volumeAnalysis", volumeAnalysis);
        result.put("aiAnalysis", aiResult);
        result.put("dataSource", "腾讯财经 + Gemini AI");

        System.out.println("========== Gemini AI 分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    /**
     * 增强分析：传统分析 + 形态识别 + 背离检测 + 共振信号 + 成交量分析
     */
    @GetMapping("/enhanced/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeEnhanced(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始增强分析股票: " + stockCode + " ==========");

        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取股票信息，请检查股票代码是否正确: " + stockCode);
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到股票数据，请检查股票代码是否正确");
            return ResponseEntity.ok(result);
        }

        MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
        ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
        VolumeAnalysis volumeAnalysis = stockAnalysisService.analyzeVolume(stockData);
        PatternAnalysis patternAnalysis = stockAnalysisService.analyzePatterns(stockData);
        DivergenceAnalysis divergenceAnalysis = stockAnalysisService.detectDivergences(stockData, analysis.getDailyIndicators());
        ResonanceSignal resonanceSignal = stockAnalysisService.analyzeResonance(stockData, analysis.getDailyIndicators());
        MoneyFlowAnalysis moneyFlow = stockAnalysisService.analyzeMoneyFlow(stockData);
        ControlAnalysis controlAnalysis = stockAnalysisService.analyzeControl(stockData, chipDistribution, moneyFlow.getMainForceStrength());
        MA5Analysis ma5Analysis = stockAnalysisService.analyzeMA5(stockData);
        double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("currentPrice", currentPrice);
        result.put("dataCount", stockData.size());

        result.put("traditionalAnalysis", analysis);
        result.put("chipDistribution", chipDistribution);
        result.put("volumeAnalysis", volumeAnalysis);
        result.put("patternAnalysis", patternAnalysis);
        result.put("divergenceAnalysis", divergenceAnalysis);
        result.put("resonanceSignal", resonanceSignal);
        result.put("moneyFlow", moneyFlow);
        result.put("controlAnalysis", controlAnalysis);
        result.put("ma5Analysis", ma5Analysis);

        result.put("dataSource", "腾讯财经");

        System.out.println("========== 增强分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    /**
     * 刷新股票数据（清除缓存后重新获取）
     */
    @GetMapping("/refresh/{stockCode}")
    public ResponseEntity<Map<String, Object>> refreshStockData(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始刷新股票数据: " + stockCode + " ==========");

        try {
            // 清除该股票的K线缓存
            kLineCacheService.clear(stockCode);
            System.out.println("已清除缓存: " + stockCode);

            // 重新获取股票信息
            JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
            if (stockInfo == null) {
                result.put("success", false);
                result.put("message", "无法获取股票信息，请检查股票代码是否正确: " + stockCode);
                return ResponseEntity.ok(result);
            }

            String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";

            // 直接调用腾讯服务获取最新数据（不走缓存）
            List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

            if (stockData.isEmpty()) {
                result.put("success", false);
                result.put("message", "未获取到股票数据，请检查股票代码是否正确");
                return ResponseEntity.ok(result);
            }

            // 执行完整的分析
            MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
            ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
            VolumeAnalysis volumeAnalysis = stockAnalysisService.analyzeVolume(stockData);
            PatternAnalysis patternAnalysis = stockAnalysisService.analyzePatterns(stockData);
            DivergenceAnalysis divergenceAnalysis = stockAnalysisService.detectDivergences(stockData, analysis.getDailyIndicators());
            ResonanceSignal resonanceSignal = stockAnalysisService.analyzeResonance(stockData, analysis.getDailyIndicators());
            MoneyFlowAnalysis moneyFlow = stockAnalysisService.analyzeMoneyFlow(stockData);
            ControlAnalysis controlAnalysis = stockAnalysisService.analyzeControl(stockData, chipDistribution, moneyFlow.getMainForceStrength());
            MA5Analysis ma5Analysis = stockAnalysisService.analyzeMA5(stockData);
            double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

            result.put("success", true);
            result.put("stockCode", stockCode);
            result.put("stockName", stockName);
            result.put("currentPrice", currentPrice);
            result.put("dataCount", stockData.size());

            result.put("traditionalAnalysis", analysis);
            result.put("chipDistribution", chipDistribution);
            result.put("volumeAnalysis", volumeAnalysis);
            result.put("patternAnalysis", patternAnalysis);
            result.put("divergenceAnalysis", divergenceAnalysis);
            result.put("resonanceSignal", resonanceSignal);
            result.put("moneyFlow", moneyFlow);
            result.put("controlAnalysis", controlAnalysis);
            result.put("ma5Analysis", ma5Analysis);

            result.put("dataSource", "腾讯财经（实时刷新）");
            result.put("refreshed", true);

            System.out.println("========== 股票数据刷新完成 ==========");
        } catch (Exception e) {
            System.err.println("刷新股票数据失败: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "刷新失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    // ============================
    //  新增：资金流向 / 控盘 / MA5
    // ============================

    /**
     * 资金流向分析
     */
    @GetMapping("/fund-flow/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeFundFlow(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始资金流向分析: " + stockCode + " ==========");

        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取股票信息");
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到股票数据");
            return ResponseEntity.ok(result);
        }

        MoneyFlowAnalysis moneyFlow = stockAnalysisService.analyzeMoneyFlow(stockData);

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("moneyFlow", moneyFlow);
        result.put("dataSource", "腾讯财经");

        System.out.println("========== 资金流向分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    /**
     * 控盘分析
     */
    @GetMapping("/control/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeControl(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始控盘分析: " + stockCode + " ==========");

        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取股票信息");
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到股票数据");
            return ResponseEntity.ok(result);
        }

        ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
        MoneyFlowAnalysis moneyFlow = stockAnalysisService.analyzeMoneyFlow(stockData);
        ControlAnalysis control = stockAnalysisService.analyzeControl(stockData, chipDistribution, moneyFlow.getMainForceStrength());

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("chipDistribution", chipDistribution);
        result.put("moneyFlow", moneyFlow);
        result.put("controlAnalysis", control);
        result.put("dataSource", "腾讯财经");

        System.out.println("========== 控盘分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    /**
     * MA5均线增强分析
     */
    @GetMapping("/ma5-analysis/{stockCode}")
    public ResponseEntity<Map<String, Object>> analyzeMA5(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "100") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始MA5分析: " + stockCode + " ==========");

        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        if (stockInfo == null) {
            result.put("success", false);
            result.put("message", "无法获取股票信息");
            return ResponseEntity.ok(result);
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("success", false);
            result.put("message", "未获取到股票数据");
            return ResponseEntity.ok(result);
        }

        MA5Analysis ma5Analysis = stockAnalysisService.analyzeMA5(stockData);

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("ma5Analysis", ma5Analysis);
        result.put("dataSource", "腾讯财经");

        System.out.println("========== MA5分析完成 ==========");
        return ResponseEntity.ok(result);
    }

    /**
     * 刷新DeepSeek AI分析（清除缓存后重新调用AI）
     */
    @GetMapping("/refresh/deepseek/{stockCode}")
    public ResponseEntity<Map<String, Object>> refreshDeepSeekAnalysis(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();
        System.out.println("========== 开始刷新DeepSeek AI分析: " + stockCode + " ==========");

        try {
            // 清除DeepSeek分析缓存
            deepSeekCacheService.clearStockAllCaches(stockCode);
            System.out.println("已清除DeepSeek分析缓存: " + stockCode);

            // 清除K线缓存，确保使用最新数据
            kLineCacheService.clear(stockCode);
            System.out.println("已清除K线缓存: " + stockCode);

            // 获取股票信息
            JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
            if (stockInfo == null) {
                result.put("success", false);
                result.put("message", "无法获取股票信息: " + stockCode);
                return ResponseEntity.ok(result);
            }

            String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";

            // 获取最新K线数据
            List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

            if (stockData.isEmpty()) {
                result.put("success", false);
                result.put("message", "未获取到股票数据");
                return ResponseEntity.ok(result);
            }

            // 执行技术分析
            MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
            ChipDistribution chipDistribution = stockAnalysisService.analyzeChipDistribution(stockData);
            VolumeAnalysis volumeAnalysis = stockAnalysisService.analyzeVolume(stockData);
            double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

            // 调用DeepSeek AI分析（因为清除了缓存，会重新调用API）
            GeminiAnalysisResult aiResult = deepSeekAnalysisService.analyzeStock(
                    stockCode, stockName, stockData,
                    analysis.getDailyIndicators(), analysis.getDailyTrend(), chipDistribution
            );

            result.put("success", true);
            result.put("stockCode", stockCode);
            result.put("stockName", stockName);
            result.put("currentPrice", currentPrice);
            result.put("aiAnalysis", aiResult);
            result.put("dataSource", "腾讯财经 + DeepSeek AI（实时刷新）");
            result.put("refreshed", true);

            System.out.println("========== DeepSeek AI分析刷新完成 ==========");
        } catch (Exception e) {
            System.err.println("刷新DeepSeek分析失败: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "刷新失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }


}
