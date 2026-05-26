package com.example.stocks.controller;

import com.example.stocks.cache.DeepSeekCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cache/deepseek")
@CrossOrigin(origins = "*")
public class DeepSeekCacheController {

    @Autowired
    private DeepSeekCacheService deepSeekCacheService;

    /**
     * 查询缓存状态
     *
     * @param stockCode 股票代码
     * @param days 天数
     * @return 缓存是否存在
     */
    @GetMapping("/status/{stockCode}")
    public ResponseEntity<Map<String, Object>> getCacheStatus(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();

        try {
            boolean exists = deepSeekCacheService.existsInCache(stockCode, days);
            
            result.put("success", true);
            result.put("stockCode", stockCode);
            result.put("days", days);
            result.put("exists", exists);
            result.put("message", exists ? "缓存存在" : "缓存不存在");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询缓存状态失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 清除指定股票的缓存
     *
     * @param stockCode 股票代码
     * @param days 天数
     * @return 操作结果
     */
    @DeleteMapping("/{stockCode}")
    public ResponseEntity<Map<String, Object>> clearStockCache(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();

        try {
            deepSeekCacheService.clearCache(stockCode, days);
            
            result.put("success", true);
            result.put("stockCode", stockCode);
            result.put("days", days);
            result.put("message", "缓存已清除: " + stockCode);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "清除缓存失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 清除指定股票所有天数的缓存
     *
     * @param stockCode 股票代码
     * @return 操作结果
     */
    @DeleteMapping("/all/{stockCode}")
    public ResponseEntity<Map<String, Object>> clearAllStockCaches(@PathVariable String stockCode) {

        Map<String, Object> result = new HashMap<>();

        try {
            deepSeekCacheService.clearStockAllCaches(stockCode);
            
            result.put("success", true);
            result.put("stockCode", stockCode);
            result.put("message", "股票 " + stockCode + " 的所有缓存已清除");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "清除所有缓存失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 清除所有DeepSeek分析缓存
     *
     * @return 操作结果
     */
    @DeleteMapping("/all")
    public ResponseEntity<Map<String, Object>> clearAllCaches() {

        Map<String, Object> result = new HashMap<>();

        try {
            deepSeekCacheService.clearAllCache();
            
            result.put("success", true);
            result.put("message", "所有DeepSeek分析缓存已清除");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "清除所有缓存失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 批量清除缓存
     *
     * @param stockCodes 股票代码列表（逗号分隔）
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Map<String, Object>> clearBatchCaches(
            @RequestParam String stockCodes,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();

        try {
            String[] codes = stockCodes.split(",");
            int clearedCount = 0;

            for (String code : codes) {
                code = code.trim();
                if (!code.isEmpty()) {
                    deepSeekCacheService.clearCache(code, days);
                    clearedCount++;
                }
            }

            result.put("success", true);
            result.put("clearedCount", clearedCount);
            result.put("message", "已清除 " + clearedCount + " 个股票的缓存");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "批量清除缓存失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getCacheStats() {

        Map<String, Object> result = new HashMap<>();

        try {
            long totalKeys = deepSeekCacheService.getCacheSize();
            
            result.put("success", true);
            result.put("totalKeys", totalKeys);
            result.put("ttlHours", 8);
            result.put("message", "当前缓存总数: " + totalKeys);

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取缓存统计失败: " + e.getMessage());
        }

        return ResponseEntity.ok(result);
    }
}
