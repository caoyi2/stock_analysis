package com.example.stocks.indicator;

import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 移动平均线计算器
 */
@Component
public class MACalculator {

    /**
     * 计算MA值
     * @param stockData K线数据（按时间升序）
     * @param period 周期
     * @return 最近一个周期的MA值
     */
    public double calculate(List<StockData> stockData, int period) {
        if (stockData == null || stockData.size() < period) {
            return 0;
        }
        double sum = 0;
        int size = stockData.size();
        for (int i = size - period; i < size; i++) {
            sum += stockData.get(i).getClose();
        }
        return sum / period;
    }

    /**
     * 计算MA序列
     * @param stockData K线数据
     * @param period 周期
     * @return 每个位置对应的MA值（前period-1个为0）
     */
    public double[] calculateSeries(List<StockData> stockData, int period) {
        if (stockData == null || stockData.isEmpty()) {
            return new double[0];
        }
        int size = stockData.size();
        double[] result = new double[size];
        if (size < period) {
            return result;
        }
        double sum = 0;
        for (int i = 0; i < period; i++) {
            sum += stockData.get(i).getClose();
        }
        result[period - 1] = sum / period;
        for (int i = period; i < size; i++) {
            sum = sum - stockData.get(i - period).getClose() + stockData.get(i).getClose();
            result[i] = sum / period;
        }
        return result;
    }
}
