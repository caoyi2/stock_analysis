package com.example.stocks.indicator;

import com.example.stocks.model.ChipDistribution;
import com.example.stocks.model.ChipLevel;
import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 筹码分布分析器
 */
@Component
public class VolumeProfileAnalyzer {

    /**
     * 分析筹码分布
     * @param stockData K线数据
     * @return 筹码分布结果
     */
    public ChipDistribution analyze(List<StockData> stockData) {
        ChipDistribution distribution = new ChipDistribution();

        if (stockData == null || stockData.isEmpty()) {
            return distribution;
        }

        // 计算平均成本（成交量加权平均价 VWAP）
        double totalVolume = 0;
        double totalAmount = 0;
        for (StockData data : stockData) {
            totalVolume += data.getVolume();
            totalAmount += data.getAmount();
        }

        double averageCost = totalVolume > 0 ? totalAmount / totalVolume : 0;
        distribution.setAverageCost(averageCost);

        // 计算获利盘比例
        double currentPrice = stockData.get(stockData.size() - 1).getClose();
        long profitVolume = 0;
        for (StockData data : stockData) {
            // 将收盘价低于当前价的视为获利盘
            if (data.getClose() < currentPrice) {
                profitVolume += data.getVolume();
            }
        }
        distribution.setProfitRatio(totalVolume > 0 ? (double) profitVolume / totalVolume : 0);

        // 计算集中度
        double[] prices = stockData.stream().mapToDouble(StockData::getClose).toArray();
        double priceStdDev = calculateStandardDeviation(prices);
        double concentrationRatio = averageCost > 0
                ? 1.0 / (1.0 + priceStdDev / averageCost)
                : 0;
        distribution.setConcentrationRatio(concentrationRatio);

        // 找到筹码峰值价格（成交量最大的价格区间）
        distribution.setChipPeakPrice(findChipPeakPrice(stockData));

        // 生成各价位筹码分布
        distribution.setChipLevels(generateChipLevels(stockData));

        return distribution;
    }

    private double findChipPeakPrice(List<StockData> stockData) {
        return stockData.stream()
                .max(Comparator.comparingLong(StockData::getVolume))
                .map(StockData::getClose)
                .orElse(0.0);
    }

    private List<ChipLevel> generateChipLevels(List<StockData> stockData) {
        // 按收盘价四舍五入到小数点后一位进行分组
        Map<Double, Long> priceVolumeMap = new HashMap<>();
        for (StockData data : stockData) {
            double roundedPrice = Math.round(data.getClose() * 10.0) / 10.0;
            priceVolumeMap.merge(roundedPrice, data.getVolume(), Long::sum);
        }

        long totalVolume = priceVolumeMap.values().stream().mapToLong(Long::longValue).sum();

        List<ChipLevel> levels = new ArrayList<>();
        for (Map.Entry<Double, Long> entry : priceVolumeMap.entrySet()) {
            double percentage = totalVolume > 0 ? (double) entry.getValue() / totalVolume : 0;
            levels.add(new ChipLevel(entry.getKey(), entry.getValue(), percentage));
        }

        levels.sort(Comparator.comparingDouble(ChipLevel::getPrice));
        return levels;
    }

    private double calculateStandardDeviation(double[] values) {
        if (values.length == 0) return 0;
        double mean = Arrays.stream(values).average().orElse(0);
        double variance = Arrays.stream(values)
                .map(v -> Math.pow(v - mean, 2))
                .average()
                .orElse(0);
        return Math.sqrt(variance);
    }
}
