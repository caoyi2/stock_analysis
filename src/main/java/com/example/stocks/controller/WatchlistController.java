package com.example.stocks.controller;

import com.example.stocks.service.WatchlistService;
import com.example.stocks.service.WatchlistStock;
import com.google.gson.JsonObject;
import com.example.stocks.serviceImpl.TencentStockDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自选股管理控制器
 */
@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin(origins = "*")
public class WatchlistController {

    @Autowired
    private WatchlistService watchlistService;

    @Autowired
    private TencentStockDataService tencentStockDataService;

    /**
     * 获取所有自选股
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getWatchlist() {
        Map<String, Object> result = new HashMap<>();
        List<WatchlistStock> list = watchlistService.getWatchlist();
        result.put("success", true);
        result.put("data", list);
        result.put("count", list.size());
        return ResponseEntity.ok(result);
    }

    /**
     * 添加自选股
     */
    @PostMapping("/add/{stockCode}")
    public ResponseEntity<Map<String, Object>> addStock(@PathVariable String stockCode) {
        Map<String, Object> result = new HashMap<>();

        // 自动获取股票名称
        JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
        String stockName = "未知";
        if (stockInfo != null && stockInfo.has("f14")) {
            stockName = stockInfo.get("f14").getAsString();
        }

        boolean added = watchlistService.addStock(stockCode, stockName);
        result.put("success", added);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("message", added ? "添加成功" : "添加失败");
        return ResponseEntity.ok(result);
    }

    /**
     * 通过股票代码和名称添加自选股
     */
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addStockWithName(
            @RequestParam String stockCode,
            @RequestParam(defaultValue = "") String stockName) {

        Map<String, Object> result = new HashMap<>();

        if (stockName.isEmpty()) {
            JsonObject stockInfo = tencentStockDataService.getStockInfo(stockCode);
            stockName = (stockInfo != null && stockInfo.has("f14"))
                    ? stockInfo.get("f14").getAsString() : "未知";
        }

        boolean added = watchlistService.addStock(stockCode, stockName);
        result.put("success", added);
        result.put("stockCode", stockCode);
        result.put("stockName", stockName);
        result.put("message", added ? "添加成功" : "添加失败");
        return ResponseEntity.ok(result);
    }

    /**
     * 删除自选股
     */
    @DeleteMapping("/remove/{stockCode}")
    public ResponseEntity<Map<String, Object>> removeStock(@PathVariable String stockCode) {
        Map<String, Object> result = new HashMap<>();
        boolean removed = watchlistService.removeStock(stockCode);
        result.put("success", removed);
        result.put("stockCode", stockCode);
        result.put("message", removed ? "删除成功" : "未找到该股票");
        return ResponseEntity.ok(result);
    }

    /**
     * 清空自选股
     */
    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearWatchlist() {
        watchlistService.clearAll();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "已清空自选股");
        return ResponseEntity.ok(result);
    }

    /**
     * 检查是否已在自选股中
     */
    @GetMapping("/check/{stockCode}")
    public ResponseEntity<Map<String, Object>> checkStock(@PathVariable String stockCode) {
        Map<String, Object> result = new HashMap<>();
        boolean watched = watchlistService.isWatched(stockCode);
        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("isWatched", watched);
        return ResponseEntity.ok(result);
    }
}
