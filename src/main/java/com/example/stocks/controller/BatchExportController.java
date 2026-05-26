package com.example.stocks.controller;

import com.example.stocks.model.*;
import com.example.stocks.service.StockAnalysisService;
import com.example.stocks.serviceImpl.TencentStockDataService;
import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 批量分析与CSV导出控制器
 */
@RestController
@RequestMapping("/api/batch")
@CrossOrigin(origins = "*")
public class BatchExportController {

    @Autowired
    private TencentStockDataService tencentStockDataService;

    @Autowired
    private StockAnalysisService stockAnalysisService;

    /**
     * 批量分析多只股票
     *
     * @param stockCodes 逗号分隔的股票代码
     */
    @GetMapping("/analyze")
    public ResponseEntity<Map<String, Object>> batchAnalyze(
            @RequestParam String stockCodes,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();
        String[] codes = stockCodes.split(",");
        List<Map<String, Object>> stockResults = new ArrayList<>();

        for (String code : codes) {
            code = code.trim();
            if (code.isEmpty()) continue;

            try {
                Map<String, Object> stockResult = analyzeSingle(code, days);
                stockResults.add(stockResult);
            } catch (Exception e) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("stockCode", code);
                errorResult.put("error", e.getMessage());
                stockResults.add(errorResult);
            }
        }

        result.put("success", true);
        result.put("total", codes.length);
        result.put("analyzed", stockResults.size());
        result.put("results", stockResults);
        return ResponseEntity.ok(result);
    }

    /**
     * 导出分析结果为CSV
     */
    @GetMapping("/export/csv")
    public void exportCsv(
            @RequestParam String stockCodes,
            @RequestParam(defaultValue = "500") int days,
            HttpServletResponse response) {

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=stock_analysis_" + System.currentTimeMillis() + ".csv");
        response.setCharacterEncoding("UTF-8");

        try {
            // 写入BOM（Excel识别UTF-8需要）
            OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
            writer.write('\uFEFF');

            // CSV头
            writer.write("股票代码,股票名称,最新价,涨跌幅(%),趋势,趋势强度,支撑位,阻力位,");
            writer.write("MA5,MA10,MA20,MA60,RSI,MACD,KDJ-K,KDJ-D,KDJ-J,");
            writer.write("OBV,量比,量能解读,");
            writer.write("平均成本,获利盘(%),筹码集中度(%),筹码峰值,");
            writer.write("共振信号,买入信号,卖出信号,");
            writer.write("市盈率,总市值(亿)");
            writer.write("\n");

            String[] codes = stockCodes.split(",");
            for (String code : codes) {
                code = code.trim();
                if (code.isEmpty()) continue;

                try {
                    writer.write(exportSingleCsvRow(code, days));
                    writer.write("\n");
                    writer.flush();
                } catch (Exception ignored) {}
            }

            writer.flush();
        } catch (Exception e) {
            throw new RuntimeException("CSV导出失败", e);
        }
    }

    // ========== 私有方法 ==========

    private Map<String, Object> analyzeSingle(String stockCode, int days) {
        Map<String, Object> result = new HashMap<>();
        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);

        if (stockInfo == null) {
            result.put("stockCode", stockCode);
            result.put("error", "无法获取股票信息");
            return result;
        }

        String stockName = stockInfo.has("f14") ? stockInfo.get("f14").getAsString() : "未知";
        List<StockData> stockData = tencentStockDataService.getStockKLineData(stockCode, days);

        if (stockData.isEmpty()) {
            result.put("stockCode", stockCode);
            result.put("error", "无法获取K线数据");
            return result;
        }

        MultiTimeframeAnalysis analysis = stockAnalysisService.performMultiTimeframeAnalysis(stockCode, stockData);
        ChipDistribution chip = stockAnalysisService.analyzeChipDistribution(stockData);
        VolumeAnalysis volume = stockAnalysisService.analyzeVolume(stockData);
        ResonanceSignal resonance = stockAnalysisService.analyzeResonance(stockData, analysis.getDailyIndicators());
        double currentPrice = stockInfo.has("f43") ? stockInfo.get("f43").getAsDouble() : 0;

        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("currentPrice", currentPrice);
        result.put("analysis", analysis);
        result.put("chipDistribution", chip);
        result.put("volumeAnalysis", volume);
        result.put("resonanceSignal", resonance);
        return result;
    }

    @SuppressWarnings("unchecked")
    private String exportSingleCsvRow(String stockCode, int days) {
        Map<String, Object> analyzed = analyzeSingle(stockCode, days);
        if (analyzed.containsKey("error")) return "";

        StringBuilder row = new StringBuilder();

        // 基本信息
        row.append(csvEscape((String) analyzed.getOrDefault("stockCode", ""))).append(",");
        row.append(csvEscape((String) analyzed.getOrDefault("stockName", ""))).append(",");

        double price = (double) analyzed.getOrDefault("currentPrice", 0.0);
        row.append(String.format("%.2f", price)).append(",");

        // 涨跌幅
        double change = 0;
        row.append(String.format("%.2f", change)).append(",");

        // 趋势分析
        MultiTimeframeAnalysis mta = (MultiTimeframeAnalysis) analyzed.get("analysis");
        if (mta != null && mta.getDailyTrend() != null) {
            TrendAnalysis trend = mta.getDailyTrend();
            row.append(csvEscape(trend.getTrendType() != null ? trend.getTrendType().name() : "")).append(",");
            row.append(String.format("%.2f", trend.getStrength())).append(",");
            row.append(String.format("%.2f", trend.getSupportLevel())).append(",");
            row.append(String.format("%.2f", trend.getResistanceLevel())).append(",");
        } else {
            row.append(",,,,");
        }

        // 技术指标
        TechnicalIndicator ind = mta != null ? mta.getDailyIndicators() : null;
        if (ind != null) {
            row.append(String.format("%.2f", ind.getMa5())).append(",");
            row.append(String.format("%.2f", ind.getMa10())).append(",");
            row.append(String.format("%.2f", ind.getMa20())).append(",");
            row.append(String.format("%.2f", ind.getMa60())).append(",");
            row.append(String.format("%.2f", ind.getRsi())).append(",");
            row.append(String.format("%.4f", ind.getMacd())).append(",");
            row.append(String.format("%.2f", ind.getKdjK())).append(",");
            row.append(String.format("%.2f", ind.getKdjD())).append(",");
            row.append(String.format("%.2f", ind.getKdjJ())).append(",");
        } else {
            row.append(",,,,,,,,,,");
        }

        // 成交量分析
        VolumeAnalysis vol = (VolumeAnalysis) analyzed.get("volumeAnalysis");
        if (vol != null) {
            row.append(String.format("%.0f", vol.getObv())).append(",");
            row.append(String.format("%.2f", vol.getVolumeRatio())).append(",");
            row.append(csvEscape(vol.getVolumeInterpretation())).append(",");
        } else {
            row.append(",,,");
        }

        // 筹码分布
        ChipDistribution chip = (ChipDistribution) analyzed.get("chipDistribution");
        if (chip != null) {
            row.append(String.format("%.2f", chip.getAverageCost())).append(",");
            row.append(String.format("%.2f", chip.getProfitRatio() * 100)).append(",");
            row.append(String.format("%.2f", chip.getConcentrationRatio() * 100)).append(",");
            row.append(String.format("%.2f", chip.getChipPeakPrice())).append(",");
        } else {
            row.append(",,,,");
        }

        // 共振信号
        ResonanceSignal resonance = (ResonanceSignal) analyzed.get("resonanceSignal");
        if (resonance != null) {
            row.append(csvEscape(resonance.getOverallSignal())).append(",");
            row.append(resonance.getBuySignals()).append(",");
            row.append(resonance.getSellSignals()).append(",");
        } else {
            row.append(",,");
        }

        // 基本面
        row.append(","); // PE（暂空）
        row.append(","); // 市值（暂空）

        return row.toString();
    }

    private String csvEscape(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
