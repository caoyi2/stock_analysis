package com.example.stocks.controller;

import com.example.stocks.serviceImpl.MarketIndexService;
import com.example.stocks.task.MarketIndexAnalysisTask;
import com.example.stocks.vo.MarketIndexResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * A股大盘指数分析控制器
 *
 * GET  /api/market/index/analysis    获取最近一次大盘分析结果
 * GET  /api/market/index/analysis/refresh   刷新大盘分析（立即执行）
 */
@RestController
@RequestMapping("/api/market/index")
@CrossOrigin(origins = "*")
public class MarketIndexController {

    @Autowired
    private MarketIndexService marketIndexService;

    /**
     * 获取最近一次大盘分析结果
     * 由定时任务在收盘后（15:30）和盘前（09:00）自动生成
     */
    @GetMapping("/analysis")
    public ResponseEntity<Map<String, Object>> getMarketAnalysis() {
        Map<String, Object> result = new HashMap<>();

        MarketIndexResult latest = MarketIndexAnalysisTask.getLatestResult();
        if (latest == null) {
            // 首次调用时立即生成
            latest = marketIndexService.analyzeMarket("主动查询");
            if (latest == null || !latest.isSuccess()) {
                result.put("success", false);
                result.put("message", "大盘分析尚未生成，请稍后重试");
                return ResponseEntity.ok(result);
            }
        }

        result.put("success", true);
        result.put("analysis", latest);
        result.put("message", "大盘分析已就绪");
        return ResponseEntity.ok(result);
    }

    /**
     * 立即刷新大盘分析
     */
    @GetMapping("/analysis/refresh")
    public ResponseEntity<Map<String, Object>> refreshMarketAnalysis(
            @RequestParam(defaultValue = "手动刷新") String type) {
        Map<String, Object> result = new HashMap<>();

        MarketIndexResult analysis = marketIndexService.analyzeMarket(type, true);
        if (analysis == null || !analysis.isSuccess()) {
            result.put("success", false);
            result.put("message", "大盘分析失败，请稍后重试");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("analysis", analysis);
        result.put("message", "大盘分析已完成");
        return ResponseEntity.ok(result);
    }

    /**
     * 获取三大指数的实时技术指标快照（不含AI分析）
     */
    @GetMapping("/indicators")
    public ResponseEntity<Map<String, Object>> getMarketIndicators() {
        Map<String, Object> result = new HashMap<>();

        MarketIndexResult analysis = marketIndexService.analyzeMarket("仅指标");
        if (analysis == null || !analysis.isSuccess()) {
            result.put("success", false);
            result.put("message", "获取指标失败");
            return ResponseEntity.ok(result);
        }

        result.put("success", true);
        result.put("indexDataList", analysis.getIndexDataList());
        result.put("analysisTime", analysis.getAnalysisTime());
        return ResponseEntity.ok(result);
    }
}
