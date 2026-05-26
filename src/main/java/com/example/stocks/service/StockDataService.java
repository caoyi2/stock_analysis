package com.example.stocks.service;

import com.example.stocks.model.StockData;
import com.google.gson.JsonObject;

import java.util.List;

/**
 * 股票数据获取接口
 */
public interface StockDataService {

    /**
     * 获取股票K线数据
     * @param stockCode 股票代码
     * @param days 交易日数
     * @return K线数据列表
     */
    List<StockData> getStockKLineData(String stockCode, int days);

    /**
     * 获取股票基本信息
     * @param stockCode 股票代码
     * @return 股票信息JSON
     */
    JsonObject getStockInfo(String stockCode);
}
