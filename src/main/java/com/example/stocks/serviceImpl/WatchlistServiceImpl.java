package com.example.stocks.serviceImpl;

import com.example.stocks.service.WatchlistService;
import com.example.stocks.service.WatchlistStock;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 自选股管理服务实现（内存存储）
 */
@Service
public class WatchlistServiceImpl implements WatchlistService {

    private final ConcurrentHashMap<String, WatchlistStock> watchlist = new ConcurrentHashMap<>();

    @Override
    public boolean addStock(String stockCode, String stockName) {
        if (stockCode == null || stockCode.trim().isEmpty()) return false;
        watchlist.put(stockCode.trim(), new WatchlistStock(stockCode.trim(), stockName));
        return true;
    }

    @Override
    public boolean removeStock(String stockCode) {
        return watchlist.remove(stockCode) != null;
    }

    @Override
    public List<WatchlistStock> getWatchlist() {
        List<WatchlistStock> list = new ArrayList<>(watchlist.values());
        // 按添加时间倒序
        list.sort((a, b) -> Long.compare(b.getAddedTime(), a.getAddedTime()));
        return list;
    }

    @Override
    public boolean isWatched(String stockCode) {
        return watchlist.containsKey(stockCode);
    }

    @Override
    public void clearAll() {
        watchlist.clear();
    }
}
