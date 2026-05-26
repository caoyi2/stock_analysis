package com.example.stocks.service;

import com.example.stocks.model.SectorAnalysis;
import com.example.stocks.model.StockData;

import java.util.List;
import java.util.Map;

/**
 * 板块/行业分类分析服务
 */
public interface SectorService {

    /**
     * 根据股票代码获取所属行业
     */
    String getSector(String stockCode);

    /**
     * 获取某行业的所有股票代码
     */
    List<String> getStocksInSector(String sectorName);

    /**
     * 分析某个行业的整体表现
     */
    SectorAnalysis analyzeSector(String sectorName);

    /**
     * 判断两个股票是否同行业
     */
    boolean isSameSector(String stockCode1, String stockCode2);
}
