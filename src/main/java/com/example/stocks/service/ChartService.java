package com.example.stocks.service;

import com.example.stocks.model.ChartData;

/**
 * 图表数据服务
 */
public interface ChartService {

    /**
     * 获取ECharts格式的K线+指标图表数据
     */
    ChartData getChartData(String stockCode, int days);
}
