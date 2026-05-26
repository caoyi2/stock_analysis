package com.example.stocks.indicator;

import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * RSI (相对强弱指标) 计算器
 */
@Component
public class RSICalculator {

    private static final int DEFAULT_PERIOD = 14;

    /**
     * 计算RSI值
     * @param stockData K线数据（按时间升序）
     * @return RSI值 (0-100)，数据不足时返回50
     */
    public double calculate(List<StockData> stockData) {
        return calculate(stockData, DEFAULT_PERIOD);
    }

    /**
     * 计算RSI值
     * @param stockData K线数据
     * @param period 周期
     * @return RSI值
     */
    public double calculate(List<StockData> stockData, int period) {
        if (stockData == null || stockData.size() <= period) {
            return 50;
        }

        double[] closes = stockData.stream().mapToDouble(StockData::getClose).toArray();
        double gain = 0;
        double loss = 0;

        for (int i = 1; i <= period; i++) {
            double change = closes[i] - closes[i - 1];
            if (change > 0) {
                gain += change;
            } else {
                loss -= change;
            }
        }

        gain /= period;
        loss /= period;

        // 使用平滑后的后续值
        for (int i = period + 1; i < closes.length; i++) {
            double change = closes[i] - closes[i - 1];
            if (change > 0) {
                gain = (gain * (period - 1) + change) / period;
                loss = (loss * (period - 1)) / period;
            } else {
                gain = (gain * (period - 1)) / period;
                loss = (loss * (period - 1) - change) / period;
            }
        }

        if (loss == 0) {
            return 100;
        }
        double rs = gain / loss;
        return 100 - (100 / (1 + rs));
    }
}
