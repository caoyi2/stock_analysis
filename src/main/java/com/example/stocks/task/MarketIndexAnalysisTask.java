package com.example.stocks.task;

import com.example.stocks.serviceImpl.MarketIndexService;
import com.example.stocks.vo.MarketIndexResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 大盘指数定时分析任务
 *
 * 1. 每个交易日 15:30（收盘后）：获取当日完整K线，调用DeepSeek分析
 * 2. 每个交易日 09:00（开盘前）：基于前一日数据，调用DeepSeek分析盘前展望
 */
@Component
public class MarketIndexAnalysisTask {

    private static final Logger logger = LoggerFactory.getLogger(MarketIndexAnalysisTask.class);

    @Autowired
    private MarketIndexService marketIndexService;

    // 缓存最近一次分析结果，供API查询
    private static MarketIndexResult latestResult;

    /**
     * 每个交易日15:30执行盘后分析
     */
    @Scheduled(cron = "0 30 15 * * MON-FRI")
    public void afterMarketAnalysis() {
        logger.info("========== [大盘定时任务] 开始收盘后分析 ==========");
        logger.info("执行时间: {} {}", LocalDate.now(), LocalTime.now());

        try {
            MarketIndexResult result = marketIndexService.analyzeMarket("收盘后分析");
            if (result != null && result.isSuccess()) {
                latestResult = result;
                logger.info("========== [大盘定时任务] 收盘后分析完成 ==========");
                logAnalysisSummary(result);
            } else {
                logger.warn("[大盘定时任务] 收盘后分析失败");
            }
        } catch (Exception e) {
            logger.error("[大盘定时任务] 收盘后分析异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 每个交易日09:00执行盘前分析
     */
    @Scheduled(cron = "0 0 9 * * MON-FRI")
    public void beforeMarketAnalysis() {
        logger.info("========== [大盘定时任务] 开始盘前分析 ==========");
        logger.info("执行时间: {} {}", LocalDate.now(), LocalTime.now());

        try {
            MarketIndexResult result = marketIndexService.analyzeMarket("盘前分析");
            if (result != null && result.isSuccess()) {
                latestResult = result;
                logger.info("========== [大盘定时任务] 盘前分析完成 ==========");
                logAnalysisSummary(result);
            } else {
                logger.warn("[大盘定时任务] 盘前分析失败");
            }
        } catch (Exception e) {
            logger.error("[大盘定时任务] 盘前分析异常: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取最近一次分析结果（供控制器读取）
     */
    public static MarketIndexResult getLatestResult() {
        return latestResult;
    }

    private void logAnalysisSummary(MarketIndexResult result) {
        if (result.getIndexDataList() != null) {
            for (MarketIndexResult.IndexData d : result.getIndexDataList()) {
                logger.info("  {}: 收盘{} ({}), 均线{}, 量能{}",
                        d.getName(), d.getPrice(), d.getChange(),
                        d.getMaArrangement(), d.getVolumeLevel());
            }
        }
        if (result.getOverallAssessment() != null) {
            logger.info("  DeepSeek判断: {}", result.getOverallAssessment());
        }
        if (result.getShortTermTrend() != null) {
            logger.info("  短期走势: {}", result.getShortTermTrend());
        }
        if (result.getRiskWarning() != null) {
            logger.info("  风险提示: {}", result.getRiskWarning());
        }
    }
}
