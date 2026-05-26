package com.example.stocks.service;

import com.example.stocks.model.StockFundamentals;

/**
 * 新浪财经基本面数据服务接口
 */
public interface SinaFundamentalService {
    
    /**
     * 通过新浪财经获取股票基本面数据
     * 
     * @param stockCode 股票代码
     * @return 基本面数据
     */
    StockFundamentals getFundamentalsFromSina(String stockCode);
}
