package com.example.stocks.task;

import com.example.stocks.cache.KLineCacheService;
import com.example.stocks.model.*;
import com.example.stocks.service.StockAnalysisService;
import com.example.stocks.service.WatchlistService;
import com.example.stocks.service.WatchlistStock;
import com.example.stocks.serviceImpl.TencentStockDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 定时股票分析任务
 *
 * 每个交易日15:30（收盘后）自动分析自选股，
 * 打印分析摘要到日志。
 */
@Component
public class StockAnalysisTask {

    private static final Logger logger = LoggerFactory.getLogger(StockAnalysisTask.class);

    @Autowired
    private WatchlistService watchlistService;

    @Autowired
    private TencentStockDataService tencentStockDataService;

    @Autowired
    private StockAnalysisService stockAnalysisService;

    @Autowired
    private KLineCacheService kLineCacheService;

    /**
     * 每个交易日15:30执行盘后分析
     * cron: 秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 30 15 * * MON-FRI")
    public void afterMarketAnalysis() {
        List<WatchlistStock> watchlist = watchlistService.getWatchlist();

        if (watchlist.isEmpty()) {
            logger.info("[定时任务] 自选股为空，跳过盘后分析");
            return;
        }

        logger.info("========== [定时任务] 开始盘后自选股分析 ==========");
        logger.info("分析时间: {} {}", LocalDate.now(), LocalTime.now());
        logger.info("自选股数量: {}", watchlist.size());

        List<String> buySignals = new ArrayList<>();
        List<String> sellSignals = new ArrayList<>();
        int analyzedCount = 0;

        for (WatchlistStock stock : watchlist) {
            try {
                String code = stock.getStockCode();

                // 清除缓存确保获取最新数据
                kLineCacheService.clear(code);

                List<StockData> data = tencentStockDataService.getStockKLineData(code, 100);
                if (data.isEmpty()) continue;

                TechnicalIndicator indicators = stockAnalysisService.calculateIndicators(data);
                ResonanceSignal resonance = stockAnalysisService.analyzeResonance(data, indicators);
                TrendAnalysis trend = stockAnalysisService.analyzeTrend(data, indicators);

                String signal = resonance.getOverallSignal();
                double price = data.get(data.size() - 1).getClose();

                logger.info("[自选股] {} ({}) | 价格: {:.2f} | 趋势: {} | 信号: {} | 买入{} 卖出{}",
                        stock.getStockName(), code, price,
                        trend.getTrendType(),
                        signal,
                        resonance.getBuySignals(),
                        resonance.getSellSignals());

                if ("强烈买入".equals(signal) || "买入".equals(signal)) {
                    buySignals.add(stock.getStockName() + "(" + code + ") - " + signal);
                } else if ("强烈卖出".equals(signal) || "卖出".equals(signal)) {
                    sellSignals.add(stock.getStockName() + "(" + code + ") - " + signal);
                }

                analyzedCount++;
            } catch (Exception e) {
                logger.error("[定时任务] 分析{}失败: {}", stock.getStockCode(), e.getMessage());
            }
        }

        // 打印汇总
        logger.info("========== [定时任务] 盘后分析完成 ==========");
        logger.info("成功分析: {} / {} 只", analyzedCount, watchlist.size());

        if (!buySignals.isEmpty()) {
            logger.info("=== 买入信号 {} 只 ===", buySignals.size());
            buySignals.forEach(s -> logger.info("  买入: {}", s));
        }

        if (!sellSignals.isEmpty()) {
            logger.info("=== 卖出信号 {} 只 ===", sellSignals.size());
            sellSignals.forEach(s -> logger.info("  卖出: {}", s));
        }

        if (buySignals.isEmpty() && sellSignals.isEmpty()) {
            logger.info("无明显的买卖信号");
        }
    }

    /**
     * 每小时清理过期缓存
     */
    @Scheduled(fixedRate = 3600000)
    public void evictCache() {
        kLineCacheService.evictExpired();
    }
}
