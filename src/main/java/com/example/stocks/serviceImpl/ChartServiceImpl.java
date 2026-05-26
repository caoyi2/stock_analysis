package com.example.stocks.serviceImpl;

import com.example.stocks.indicator.*;
import com.example.stocks.model.*;
import com.example.stocks.service.ChartService;
import com.example.stocks.service.StockAnalysisService;
import com.example.stocks.service.StockDataService;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 图表数据服务实现
 *
 * 生成前端ECharts可直接渲染的数据格式。
 */
@Service
public class ChartServiceImpl implements ChartService {

    @Autowired
    @Qualifier("tencentStockDataService")
    private StockDataService stockDataService;

    @Autowired
    private StockAnalysisService stockAnalysisService;

    private final KDJCalculator kdjCalculator = new KDJCalculator();
    private final BollingerCalculator bollingerCalc = new BollingerCalculator();
    private final MACalculator maCalc = new MACalculator();

    @Override
    public ChartData getChartData(String stockCode, int days) {
        ChartData chartData = new ChartData();

        List<StockData> rawData = stockDataService.getStockKLineData(stockCode, days);
        JsonObject stockInfo = ((TencentStockDataService) stockDataService).getStockInfo(stockCode);

        if (rawData.isEmpty()) return chartData;

        String stockName = stockInfo != null && stockInfo.has("f14")
                ? stockInfo.get("f14").getAsString() : "未知";

        chartData.setStockCode(stockCode);
        chartData.setStockName(stockName);

        // ====== 基础K线数据 ======
        chartData.setDates(rawData.stream()
                .map(d -> d.getDate().toString())
                .collect(Collectors.toList()));
        chartData.setOpens(rawData.stream().map(StockData::getOpen).collect(Collectors.toList()));
        chartData.setCloses(rawData.stream().map(StockData::getClose).collect(Collectors.toList()));
        chartData.setHighs(rawData.stream().map(StockData::getHigh).collect(Collectors.toList()));
        chartData.setLows(rawData.stream().map(StockData::getLow).collect(Collectors.toList()));
        chartData.setVolumes(rawData.stream().map(StockData::getVolume).collect(Collectors.toList()));
        chartData.setAmounts(rawData.stream().map(StockData::getAmount).collect(Collectors.toList()));

        // ====== MA均线（滚动计算） ======
        MACalculator maCalc = new MACalculator();
        chartData.setMa5(rollingMa(rawData, maCalc, 5));
        chartData.setMa10(rollingMa(rawData, maCalc, 10));
        chartData.setMa20(rollingMa(rawData, maCalc, 20));
        chartData.setMa60(rollingMa(rawData, maCalc, 60));

        // ====== MACD ======
        MACDCalculator macdCalc = new MACDCalculator();
        List<Double> difList = new ArrayList<>();
        List<Double> deaList = new ArrayList<>();
        List<Double> histList = new ArrayList<>();
        for (int i = 0; i < rawData.size(); i++) {
            List<StockData> sub = rawData.subList(0, i + 1);
            MACDCalculator.MacdResult m = macdCalc.calculate(sub);
            difList.add(m.getDif());
            deaList.add(m.getDea());
            histList.add(m.getHistogram());
        }
        chartData.setMacdDif(difList);
        chartData.setMacdDea(deaList);
        chartData.setMacdHistogram(histList);

        // ====== RSI ======
        RSICalculator rsiCalc = new RSICalculator();
        List<Double> rsiList = new ArrayList<>();
        for (int i = 0; i < rawData.size(); i++) {
            List<StockData> sub = rawData.subList(0, i + 1);
            rsiList.add(rsiCalc.calculate(sub));
        }
        chartData.setRsi(rsiList);

        // ====== KDJ ======
        List<Double> kList = new ArrayList<>();
        List<Double> dList = new ArrayList<>();
        List<Double> jList = new ArrayList<>();
        for (int i = 10; i <= rawData.size(); i++) {
            List<StockData> sub = rawData.subList(0, i);
            KDJCalculator.KdjResult kdj = kdjCalculator.calculate(sub);
            kList.add(kdj.getK());
            dList.add(kdj.getD());
            jList.add(kdj.getJ());
        }
        // 补齐
        while (kList.size() < rawData.size()) {
            kList.add(0, 50.0);
            dList.add(0, 50.0);
            jList.add(0, 50.0);
        }
        chartData.setKdjK(kList);
        chartData.setKdjD(dList);
        chartData.setKdjJ(jList);

        // ====== 布林带 ======
        List<Double> bollU = new ArrayList<>();
        List<Double> bollM = new ArrayList<>();
        List<Double> bollL = new ArrayList<>();
        for (int i = 0; i < rawData.size(); i++) {
            List<StockData> sub = rawData.subList(0, i + 1);
            BollingerCalculator.BollingerResult b = bollingerCalc.calculate(sub);
            bollU.add(b.getUpper());
            bollM.add(b.getMiddle());
            bollL.add(b.getLower());
        }
        chartData.setBollUpper(bollU);
        chartData.setBollMiddle(bollM);
        chartData.setBollLower(bollL);

        // ====== 最新指标 ======
        chartData.setLatestIndicators(stockAnalysisService.calculateIndicators(rawData));

        return chartData;
    }

    // 滚动计算MA序列
    private List<Double> rollingMa(List<StockData> data, MACalculator calc, int period) {
        List<Double> result = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            List<StockData> sub = data.subList(0, i + 1);
            result.add(calc.calculate(sub, period));
        }
        return result;
    }
}
