package com.example.stocks.indicator;

import com.example.stocks.model.StockData;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * K线数据周期聚合器：将日K数据聚合为周K/月K
 */
@Component
public class KLineAggregator {

    /**
     * 将日K数据转换为周K数据
     * @param dailyData 日K数据（按时间升序）
     * @return 周K数据
     */
    public List<StockData> toWeekly(List<StockData> dailyData) {
        if (dailyData == null || dailyData.isEmpty()) {
            return Collections.emptyList();
        }

        List<StockData> sorted = dailyData.stream()
                .sorted(Comparator.comparing(StockData::getDate))
                .collect(Collectors.toList());

        List<List<StockData>> weeklyGroups = new ArrayList<>();
        List<StockData> currentWeek = new ArrayList<>();
        LocalDate weekStart = null;

        for (StockData data : sorted) {
            LocalDate monday = data.getDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

            if (weekStart == null || !weekStart.equals(monday)) {
                if (!currentWeek.isEmpty()) {
                    weeklyGroups.add(currentWeek);
                }
                currentWeek = new ArrayList<>();
                weekStart = monday;
            }
            currentWeek.add(data);
        }
        if (!currentWeek.isEmpty()) {
            weeklyGroups.add(currentWeek);
        }

        List<StockData> weeklyData = new ArrayList<>();
        String stockCode = sorted.get(0).getStockCode();

        for (List<StockData> week : weeklyGroups) {
            StockData aggregated = aggregateWeek(week, stockCode);
            weeklyData.add(aggregated);
        }

        return weeklyData;
    }

    /**
     * 将日K数据转换为月K数据
     * @param dailyData 日K数据
     * @return 月K数据
     */
    public List<StockData> toMonthly(List<StockData> dailyData) {
        if (dailyData == null || dailyData.isEmpty()) {
            return Collections.emptyList();
        }

        List<StockData> sorted = dailyData.stream()
                .sorted(Comparator.comparing(StockData::getDate))
                .collect(Collectors.toList());

        List<List<StockData>> monthlyGroups = new ArrayList<>();
        List<StockData> currentMonth = new ArrayList<>();
        int currentMonthValue = -1;

        for (StockData data : sorted) {
            int month = data.getDate().getYear() * 100 + data.getDate().getMonthValue();
            if (currentMonthValue != month) {
                if (!currentMonth.isEmpty()) {
                    monthlyGroups.add(currentMonth);
                }
                currentMonth = new ArrayList<>();
                currentMonthValue = month;
            }
            currentMonth.add(data);
        }
        if (!currentMonth.isEmpty()) {
            monthlyGroups.add(currentMonth);
        }

        List<StockData> monthlyData = new ArrayList<>();
        String stockCode = sorted.get(0).getStockCode();

        for (List<StockData> month : monthlyGroups) {
            StockData aggregated = aggregateMonth(month, stockCode);
            monthlyData.add(aggregated);
        }

        return monthlyData;
    }

    private StockData aggregateWeek(List<StockData> weekData, String stockCode) {
        StockData first = weekData.get(0);
        StockData last = weekData.get(weekData.size() - 1);

        StockData result = new StockData();
        result.setStockCode(stockCode);
        result.setDate(first.getDate()); // 使用周一日期
        result.setOpen(first.getOpen());
        result.setClose(last.getClose());
        result.setHigh(weekData.stream().mapToDouble(StockData::getHigh).max().orElse(0));
        result.setLow(weekData.stream().mapToDouble(StockData::getLow).min().orElse(0));
        result.setVolume(weekData.stream().mapToLong(StockData::getVolume).sum());
        result.setAmount(weekData.stream().mapToDouble(StockData::getAmount).sum());

        return result;
    }

    private StockData aggregateMonth(List<StockData> monthData, String stockCode) {
        StockData first = monthData.get(0);
        StockData last = monthData.get(monthData.size() - 1);

        StockData result = new StockData();
        result.setStockCode(stockCode);
        result.setDate(first.getDate()); // 使用月初日期
        result.setOpen(first.getOpen());
        result.setClose(last.getClose());
        result.setHigh(monthData.stream().mapToDouble(StockData::getHigh).max().orElse(0));
        result.setLow(monthData.stream().mapToDouble(StockData::getLow).min().orElse(0));
        result.setVolume(monthData.stream().mapToLong(StockData::getVolume).sum());
        result.setAmount(monthData.stream().mapToDouble(StockData::getAmount).sum());

        return result;
    }
}
