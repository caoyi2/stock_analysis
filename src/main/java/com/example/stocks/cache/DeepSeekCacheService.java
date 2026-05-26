package com.example.stocks.cache;


import com.example.stocks.vo.GeminiAnalysisResult;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class DeepSeekCacheService {

    private static final Logger logger = LoggerFactory.getLogger(DeepSeekCacheService.class);
    
    private static final String CACHE_KEY_PREFIX = "deepseek:analysis:";
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private final Gson gson = new Gson();
    
    private long cacheTtlHours = 8;

    /**
     * 生成缓存键
     *
     * @param stockCode 股票代码
     * @param days 天数
     * @return 缓存键
     */
    private String generateCacheKey(String stockCode, int days) {
        return CACHE_KEY_PREFIX + stockCode + ":days:" + days;
    }

    /**
     * 从缓存获取分析结果
     *
     * @param stockCode 股票代码
     * @param days 天数
     * @return 分析结果，如果缓存不存在则返回null
     */
    public GeminiAnalysisResult getFromCache(String stockCode, int days) {
        try {
            String key = generateCacheKey(stockCode, days);
            ValueOperations<String, Object> ops = redisTemplate.opsForValue();
            Object cachedData = ops.get(key);
            
            if (cachedData != null) {
                logger.info("缓存命中: {}", key);
                if (cachedData instanceof GeminiAnalysisResult) {
                    return (GeminiAnalysisResult) cachedData;
                } else if (cachedData instanceof String) {
                    return gson.fromJson((String) cachedData, GeminiAnalysisResult.class);
                }
            } else {
                logger.debug("缓存未命中: {}", key);
            }
        } catch (Exception e) {
            logger.error("从缓存获取数据失败: {}", e.getMessage(), e);
        }
        
        return null;
    }

    /**
     * 将分析结果存入缓存
     *
     * @param stockCode 股票代码
     * @param days 天数
     * @param analysisResult 分析结果
     */
    public void saveToCache(String stockCode, int days, GeminiAnalysisResult analysisResult) {
        try {
            String key = generateCacheKey(stockCode, days);
            ValueOperations<String, Object> ops = redisTemplate.opsForValue();
            
            ops.set(key, analysisResult, cacheTtlHours, TimeUnit.HOURS);
            
            logger.info("缓存已保存: {}, 过期时间: {}小时", key, cacheTtlHours);
        } catch (Exception e) {
            logger.error("保存数据到缓存失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 清除指定股票的缓存
     *
     * @param stockCode 股票代码
     * @param days 天数
     */
    public void clearCache(String stockCode, int days) {
        try {
            String key = generateCacheKey(stockCode, days);
            Boolean deleted = redisTemplate.delete(key);
            
            if (Boolean.TRUE.equals(deleted)) {
                logger.info("缓存已清除: {}", key);
            } else {
                logger.warn("缓存不存在，无需清除: {}", key);
            }
        } catch (Exception e) {
            logger.error("清除缓存失败: {}", e.getMessage(), e);
        }
    }

// ... existing code ...

    /**
     * 清除所有DeepSeek分析缓存
     */
    public void clearAllCache() {
        try {
            redisTemplate.delete(
                    redisTemplate.keys(CACHE_KEY_PREFIX + "*")
            );
            logger.info("所有DeepSeek分析缓存已清除");
        } catch (Exception e) {
            logger.error("清除所有缓存失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 检查缓存是否存在
     *
     * @param stockCode 股票代码
     * @param days 天数
     * @return 是否存在
     */
    public boolean existsInCache(String stockCode, int days) {
        try {
            String key = generateCacheKey(stockCode, days);
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            logger.error("检查缓存存在性失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 清除指定股票所有天数的缓存
     *
     * @param stockCode 股票代码
     */
    public void clearStockAllCaches(String stockCode) {
        try {
            String pattern = CACHE_KEY_PREFIX + stockCode + ":*";
            redisTemplate.delete(
                    redisTemplate.keys(pattern)
            );
            logger.info("股票 {} 的所有缓存已清除", stockCode);
        } catch (Exception e) {
            logger.error("清除股票所有缓存失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取缓存总数
     *
     * @return 缓存键数量
     */
    public long getCacheSize() {
        try {
            return redisTemplate.keys(CACHE_KEY_PREFIX + "*").size();
        } catch (Exception e) {
            logger.error("获取缓存大小失败: {}", e.getMessage(), e);
            return 0;
        }
    }

    public void setCacheTtlHours(long cacheTtlHours) {
        this.cacheTtlHours = cacheTtlHours;
    }
}
