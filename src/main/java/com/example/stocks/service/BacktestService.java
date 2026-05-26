package com.example.stocks.service;

import com.example.stocks.model.BacktestResult;

/**
 * 历史回测服务
 */
public interface BacktestService {

    /**
     * 运行回测（基于共振信号策略）
     */
    BacktestResult runBacktest(String stockCode, int days);
}
