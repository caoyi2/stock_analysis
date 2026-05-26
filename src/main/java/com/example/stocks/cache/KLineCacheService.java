package com.example.stocks.cache;

import com.example.stocks.model.StockData;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * K线数据本地缓存服务
 *
 * 对从外部API获取的K线原始数据进行内存缓存，
 * 减少重复请求，提高响应速度。
 */
@Service
public class KLineCacheService {

    // 缓存条目
    private static class CacheEntry {
        final List<StockData> data;
        final long timestamp;
        final long ttlMs;

        CacheEntry(List<StockData> data, long ttlMs) {
            this.data = data;
            this.timestamp = System.currentTimeMillis();
            this.ttlMs = ttlMs;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > ttlMs;
        }
    }

    // 缓存: key="stockCode:days", value=CacheEntry
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    // 默认缓存5分钟
    private static final long DEFAULT_TTL_MS = 5 * 60 * 1000;

    /**
     * 从缓存获取
     */
    public List<StockData> get(String stockCode, int days) {
        String key = buildKey(stockCode, days);
        CacheEntry entry = cache.get(key);
        if (entry != null && !entry.isExpired()) {
            return entry.data;
        }
        if (entry != null) {
            cache.remove(key);
        }
        return null;
    }

    /**
     * 存入缓存
     */
    public void put(String stockCode, int days, List<StockData> data) {
        String key = buildKey(stockCode, days);
        cache.put(key, new CacheEntry(data, DEFAULT_TTL_MS));
    }

    /**
     * 清除某只股票的所有缓存
     */
    public void clear(String stockCode) {
        cache.keySet().removeIf(k -> k.startsWith(stockCode + ":"));
    }

    /**
     * 清空全部缓存
     */
    public void clearAll() {
        cache.clear();
    }

    /**
     * 获取缓存大小
     */
    public int size() {
        return cache.size();
    }

    /**
     * 清理过期缓存
     */
    public void evictExpired() {
        cache.values().removeIf(CacheEntry::isExpired);
    }

    private String buildKey(String stockCode, int days) {
        return stockCode + ":" + days;
    }
}
