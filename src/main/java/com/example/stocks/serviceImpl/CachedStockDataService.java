package com.example.stocks.serviceImpl;

import com.example.stocks.cache.KLineCacheService;
import com.example.stocks.model.StockData;
import com.example.stocks.service.StockDataService;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 带缓存的股票数据服务包装器
 *
 * 在TencentStockDataService基础上增加K线数据本地缓存。
 */
@Service("cachedStockDataService")
public class CachedStockDataService implements StockDataService {

    private final TencentStockDataService tencentStockDataService;
    private final KLineCacheService kLineCacheService;

    public CachedStockDataService(
            @Qualifier("tencentStockDataService") TencentStockDataService tencentStockDataService,
            KLineCacheService kLineCacheService) {
        this.tencentStockDataService = tencentStockDataService;
        this.kLineCacheService = kLineCacheService;
    }

    @Override
    public List<StockData> getStockKLineData(String stockCode, int days) {
        // 尝试从缓存获取
        List<StockData> cached = kLineCacheService.get(stockCode, days);
        if (cached != null) {
            System.out.println("使用缓存的K线数据: " + stockCode + ", " + days + "天");
            return cached;
        }

        // 缓存未命中，从远程获取
        List<StockData> data = tencentStockDataService.getStockKLineData(stockCode, days);
        if (!data.isEmpty()) {
            kLineCacheService.put(stockCode, days, data);
        }
        return data;
    }

    @Override
    public JsonObject getStockInfo(String stockCode) {
        return tencentStockDataService.getStockInfo(stockCode);
    }

    /**
     * 清除缓存
     */
    public void clearCache(String stockCode) {
        kLineCacheService.clear(stockCode);
    }

    /**
     * 清空所有缓存
     */
    public void clearAllCache() {
        kLineCacheService.clearAll();
    }

    /**
     * 获取缓存统计
     */
    public int getCacheSize() {
        return kLineCacheService.size();
    }
}
