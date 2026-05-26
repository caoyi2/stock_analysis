package com.example.stocks.serviceImpl;

import com.example.stocks.indicator.ResonanceAnalyzer;
import com.example.stocks.model.*;
import com.example.stocks.service.BacktestService;
import com.example.stocks.service.StockAnalysisService;
import com.example.stocks.service.StockDataService;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 历史回测服务实现
 *
 * 策略：基于共振信号的简单买卖策略
 * - 买入信号 >= 卖出信号 + 3 → 买入/持有
 * - 卖出信号 >= 买入信号 + 3 → 卖出/空仓
 * - 否则保持当前仓位
 */
@Service
public class BacktestServiceImpl implements BacktestService {

    private final StockDataService stockDataService;
    private final StockAnalysisService stockAnalysisService;
    private final ResonanceAnalyzer resonanceAnalyzer = new ResonanceAnalyzer();

    public BacktestServiceImpl(
            @Qualifier("tencentStockDataService") StockDataService stockDataService,
            StockAnalysisService stockAnalysisService) {
        this.stockDataService = stockDataService;
        this.stockAnalysisService = stockAnalysisService;
    }

    @Override
    public BacktestResult runBacktest(String stockCode, int days) {
        BacktestResult result = new BacktestResult();
        result.setStockCode(stockCode);
        result.setStrategyName("共振信号策略（买入信号≥卖出+3则持仓，反之空仓）");

        JsonObject stockInfo = ((TencentStockDataService) stockDataService).getStockInfo(stockCode);
        String stockName = stockInfo != null && stockInfo.has("f14")
                ? stockInfo.get("f14").getAsString() : "未知";
        result.setStockName(stockName);

        List<StockData> data = stockDataService.getStockKLineData(stockCode, days);
        if (data.size() < 60) {
            result.setStartDate("数据不足");
            return result;
        }

        result.setStartDate(data.get(0).getDate().toString());
        result.setEndDate(data.get(data.size() - 1).getDate().toString());
        result.setTradingDays(data.size());

        // ====== 运行回测 ======
        boolean inPosition = false;
        double cash = 1.0;           // 初始资金1
        double position = 0;         // 持股数量
        double buyPrice = 0;
        double peak = 1.0;           // 用于计算最大回撤
        double maxDrawdown = 0;

        List<Double> equityCurve = new ArrayList<>();
        List<Double> buyHoldCurve = new ArrayList<>();
        List<String> dates = new ArrayList<>();
        List<BacktestResult.TradeRecord> trades = new ArrayList<>();
        BacktestResult.TradeRecord currentTrade = null;

        int totalTrades = 0, winTrades = 0, lossTrades = 0;

        // 回测从第30根K线开始（需要足够数据计算指标）
        for (int i = 30; i < data.size(); i++) {
            List<StockData> history = data.subList(0, i + 1);
            StockData today = data.get(i);
            double price = today.getClose();

            // 计算当日指标
            TechnicalIndicator indicators = stockAnalysisService.calculateIndicators(history);
            ResonanceSignal signal = resonanceAnalyzer.analyze(history, indicators);

            boolean shouldBuy = signal.getBuySignals() >= signal.getSellSignals() + 3;
            boolean shouldSell = signal.getSellSignals() >= signal.getBuySignals() + 3;

            // 买入信号 && 空仓 → 买入
            if (shouldBuy && !inPosition) {
                inPosition = true;
                buyPrice = price;
                position = cash / price;
                cash = 0;

                currentTrade = new BacktestResult.TradeRecord();
                currentTrade.setEntryDate(today.getDate().toString());
                currentTrade.setEntryPrice(price);
                totalTrades++;
            }

            // 卖出信号 && 持仓 → 卖出
            if (shouldSell && inPosition) {
                inPosition = false;
                cash = position * price;

                if (currentTrade != null) {
                    currentTrade.setExitDate(today.getDate().toString());
                    currentTrade.setExitPrice(price);
                    double tradeReturn = (price - currentTrade.getEntryPrice()) / currentTrade.getEntryPrice() * 100;
                    currentTrade.setReturnPct(Math.round(tradeReturn * 100.0) / 100.0);
                    currentTrade.setWin(tradeReturn > 0);
                    trades.add(currentTrade);

                    if (tradeReturn > 0) winTrades++;
                    else lossTrades++;
                    currentTrade = null;
                }
            }

            // 计算总资产
            double totalValue = inPosition ? position * price : cash;
            equityCurve.add(totalValue);

            // 买入持有曲线
            double buyHoldValue = price / data.get(30).getClose();
            buyHoldCurve.add(buyHoldValue);

            dates.add(today.getDate().toString());

            // 最大回撤
            if (totalValue > peak) peak = totalValue;
            double drawdown = (peak - totalValue) / peak * 100;
            if (drawdown > maxDrawdown) maxDrawdown = drawdown;
        }

        // 最后平仓
        if (inPosition) {
            double lastPrice = data.get(data.size() - 1).getClose();
            cash = position * lastPrice;
            if (currentTrade != null) {
                currentTrade.setExitDate(data.get(data.size() - 1).getDate().toString());
                currentTrade.setExitPrice(lastPrice);
                double tradeReturn = (lastPrice - currentTrade.getEntryPrice()) / currentTrade.getEntryPrice() * 100;
                currentTrade.setReturnPct(Math.round(tradeReturn * 100.0) / 100.0);
                currentTrade.setWin(tradeReturn > 0);
                trades.add(currentTrade);
                if (tradeReturn > 0) winTrades++;
                else lossTrades++;
            }
        }

        // ====== 计算结果 ======
        double firstPrice = data.get(30).getClose();
        double lastPriceVal = data.get(data.size() - 1).getClose();

        // 策略总收益
        result.setTotalReturn(Math.round((cash - 1.0) * 10000.0) / 100.0);

        // 买入持有收益
        double buyHoldReturn = (lastPriceVal - firstPrice) / firstPrice * 100;
        result.setBuyHoldReturn(Math.round(buyHoldReturn * 100.0) / 100.0);

        // 超额收益
        result.setExcessReturn(Math.round((result.getTotalReturn() - result.getBuyHoldReturn()) * 100.0) / 100.0);

        // 年化收益率（粗略：按250个交易日计算）
        double years = (data.size() - 30) / 250.0;
        if (years > 0) {
            double annualized = (Math.pow(1 + result.getTotalReturn() / 100, 1.0 / years) - 1) * 100;
            result.setAnnualizedReturn(Math.round(annualized * 100.0) / 100.0);
        }

        // 最大回撤
        result.setMaxDrawdown(Math.round(maxDrawdown * 100.0) / 100.0);

        // 交易统计
        result.setTotalTrades(totalTrades);
        result.setWinTrades(winTrades);
        result.setLossTrades(lossTrades);
        result.setWinRate(totalTrades > 0 ? Math.round((double) winTrades / totalTrades * 10000.0) / 100.0 : 0);

        // 曲线数据
        result.setEquityCurve(equityCurve);
        result.setBuyHoldCurve(buyHoldCurve);
        result.setDates(dates);
        result.setTrades(trades);

        return result;
    }
}
