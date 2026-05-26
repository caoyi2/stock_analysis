package com.example.stocks.service;

import com.example.stocks.model.StockFundamentals;

/**
 * 基本面数据服务
 */
public interface FundamentalService {

    /**
     * 获取股票基本面数据
     */
    StockFundamentals getFundamentals(String stockCode);
}
