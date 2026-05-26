package com.example.stocks.service;

import java.util.List;

/**
 * 自选股管理服务
 */
public interface WatchlistService {

    /**
     * 添加自选股
     */
    boolean addStock(String stockCode, String stockName);

    /**
     * 删除自选股
     */
    boolean removeStock(String stockCode);

    /**
     * 获取所有自选股
     */
    List<WatchlistStock> getWatchlist();

    /**
     * 检查是否已在自选股中
     */
    boolean isWatched(String stockCode);

    /**
     * 清空自选股
     */
    void clearAll();
}
