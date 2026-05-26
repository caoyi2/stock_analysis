package com.example.stocks.serviceImpl;

import com.example.stocks.model.SectorAnalysis;
import com.example.stocks.model.StockSectorInfo;
import com.example.stocks.service.SectorService;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 板块/行业分类分析服务实现
 *
 * 通过腾讯财经接口获取股票所属行业，
 * 并内置A股常用行业分类映射作为补充。
 */
@Service
public class SectorServiceImpl implements SectorService {

    // 行业缓存（股票代码 → 行业名称）
    private final Map<String, String> sectorCache = new ConcurrentHashMap<>();

    // 内置常用的A股行业分类（按股票代码前缀推断）
    private static final Map<String, String> STOCK_SECTOR_MAP = new LinkedHashMap<>();

    // 构建反向映射（行业 → 股票代码列表）
    private static Map<String, List<String>> sectorToStocks = new HashMap<>();

    static {
        // 银行
        STOCK_SECTOR_MAP.put("600000", "银行");
        STOCK_SECTOR_MAP.put("600015", "银行");
        STOCK_SECTOR_MAP.put("600016", "银行");
        STOCK_SECTOR_MAP.put("600036", "银行");
        STOCK_SECTOR_MAP.put("601009", "银行");
        STOCK_SECTOR_MAP.put("601166", "银行");
        STOCK_SECTOR_MAP.put("601169", "银行");
        STOCK_SECTOR_MAP.put("601229", "银行");
        STOCK_SECTOR_MAP.put("601288", "银行");
        STOCK_SECTOR_MAP.put("601328", "银行");
        STOCK_SECTOR_MAP.put("601398", "银行");
        STOCK_SECTOR_MAP.put("601818", "银行");
        STOCK_SECTOR_MAP.put("601939", "银行");
        STOCK_SECTOR_MAP.put("601988", "银行");
        STOCK_SECTOR_MAP.put("601998", "银行");
        STOCK_SECTOR_MAP.put("002142", "银行");

        // 白酒
        STOCK_SECTOR_MAP.put("600519", "白酒");
        STOCK_SECTOR_MAP.put("000858", "白酒");
        STOCK_SECTOR_MAP.put("000568", "白酒");
        STOCK_SECTOR_MAP.put("600809", "白酒");
        STOCK_SECTOR_MAP.put("000596", "白酒");
        STOCK_SECTOR_MAP.put("002304", "白酒");
        STOCK_SECTOR_MAP.put("600559", "白酒");
        STOCK_SECTOR_MAP.put("603369", "白酒");
        STOCK_SECTOR_MAP.put("000799", "白酒");
        STOCK_SECTOR_MAP.put("600702", "白酒");

        // 半导体
        STOCK_SECTOR_MAP.put("603986", "半导体");
        STOCK_SECTOR_MAP.put("600703", "半导体");
        STOCK_SECTOR_MAP.put("688981", "半导体");
        STOCK_SECTOR_MAP.put("688012", "半导体");
        STOCK_SECTOR_MAP.put("688008", "半导体");
        STOCK_SECTOR_MAP.put("002371", "半导体");
        STOCK_SECTOR_MAP.put("002049", "半导体");
        STOCK_SECTOR_MAP.put("300661", "半导体");
        STOCK_SECTOR_MAP.put("300782", "半导体");
        STOCK_SECTOR_MAP.put("688126", "半导体");

        // 新能源汽车
        STOCK_SECTOR_MAP.put("002594", "新能源汽车");
        STOCK_SECTOR_MAP.put("600104", "新能源汽车");
        STOCK_SECTOR_MAP.put("000625", "新能源汽车");
        STOCK_SECTOR_MAP.put("601238", "新能源汽车");
        STOCK_SECTOR_MAP.put("002074", "新能源汽车");
        STOCK_SECTOR_MAP.put("300750", "新能源汽车");
        STOCK_SECTOR_MAP.put("002466", "新能源汽车");
        STOCK_SECTOR_MAP.put("002460", "新能源汽车");
        STOCK_SECTOR_MAP.put("300014", "新能源汽车");
        STOCK_SECTOR_MAP.put("600733", "新能源汽车");

        // 医药
        STOCK_SECTOR_MAP.put("600276", "医药");
        STOCK_SECTOR_MAP.put("300760", "医药");
        STOCK_SECTOR_MAP.put("601607", "医药");
        STOCK_SECTOR_MAP.put("000538", "医药");
        STOCK_SECTOR_MAP.put("600196", "医药");
        STOCK_SECTOR_MAP.put("300015", "医药");
        STOCK_SECTOR_MAP.put("002007", "医药");
        STOCK_SECTOR_MAP.put("603259", "医药");
        STOCK_SECTOR_MAP.put("300122", "医药");
        STOCK_SECTOR_MAP.put("688180", "医药");

        // 证券
        STOCK_SECTOR_MAP.put("600030", "证券");
        STOCK_SECTOR_MAP.put("601211", "证券");
        STOCK_SECTOR_MAP.put("601688", "证券");
        STOCK_SECTOR_MAP.put("600837", "证券");
        STOCK_SECTOR_MAP.put("601066", "证券");
        STOCK_SECTOR_MAP.put("601878", "证券");
        STOCK_SECTOR_MAP.put("002736", "证券");
        STOCK_SECTOR_MAP.put("000776", "证券");
        STOCK_SECTOR_MAP.put("601236", "证券");
        STOCK_SECTOR_MAP.put("601377", "证券");

        // 房地产
        STOCK_SECTOR_MAP.put("600048", "房地产");
        STOCK_SECTOR_MAP.put("000002", "房地产");
        STOCK_SECTOR_MAP.put("001979", "房地产");
        STOCK_SECTOR_MAP.put("600383", "房地产");
        STOCK_SECTOR_MAP.put("600340", "房地产");
        STOCK_SECTOR_MAP.put("000069", "房地产");
        STOCK_SECTOR_MAP.put("600606", "房地产");
        STOCK_SECTOR_MAP.put("600325", "房地产");
        STOCK_SECTOR_MAP.put("002244", "房地产");
        STOCK_SECTOR_MAP.put("600895", "房地产");

        // 互联网/科技
        STOCK_SECTOR_MAP.put("002230", "互联网科技");
        STOCK_SECTOR_MAP.put("002415", "互联网科技");
        STOCK_SECTOR_MAP.put("000063", "互联网科技");
        STOCK_SECTOR_MAP.put("600941", "互联网科技");
        STOCK_SECTOR_MAP.put("688111", "互联网科技");
        STOCK_SECTOR_MAP.put("300059", "互联网科技");
        STOCK_SECTOR_MAP.put("002555", "互联网科技");
        STOCK_SECTOR_MAP.put("300033", "互联网科技");
        STOCK_SECTOR_MAP.put("002602", "互联网科技");
        STOCK_SECTOR_MAP.put("300418", "互联网科技");

        // 家电
        STOCK_SECTOR_MAP.put("000333", "家电");
        STOCK_SECTOR_MAP.put("600690", "家电");
        STOCK_SECTOR_MAP.put("000651", "家电");
        STOCK_SECTOR_MAP.put("002032", "家电");
        STOCK_SECTOR_MAP.put("002242", "家电");
        STOCK_SECTOR_MAP.put("000100", "家电");
        STOCK_SECTOR_MAP.put("002050", "家电");
        STOCK_SECTOR_MAP.put("600060", "家电");
        STOCK_SECTOR_MAP.put("603868", "家电");
        STOCK_SECTOR_MAP.put("002508", "家电");

        // 煤炭
        STOCK_SECTOR_MAP.put("601088", "煤炭");
        STOCK_SECTOR_MAP.put("600188", "煤炭");
        STOCK_SECTOR_MAP.put("601225", "煤炭");
        STOCK_SECTOR_MAP.put("600546", "煤炭");
        STOCK_SECTOR_MAP.put("000983", "煤炭");
        STOCK_SECTOR_MAP.put("600348", "煤炭");
        STOCK_SECTOR_MAP.put("601001", "煤炭");
        STOCK_SECTOR_MAP.put("600985", "煤炭");
        STOCK_SECTOR_MAP.put("601898", "煤炭");
        STOCK_SECTOR_MAP.put("600971", "煤炭");

        // 构建反向映射（行业 → 股票代码列表）
        for (Map.Entry<String, String> entry : STOCK_SECTOR_MAP.entrySet()) {
            sectorToStocks.computeIfAbsent(entry.getValue(), k -> new ArrayList<>()).add(entry.getKey());
        }
    }

    @Override
    public String getSector(String stockCode) {
        // 先查缓存
        String cached = sectorCache.get(stockCode);
        if (cached != null) return cached;

        // 查内置映射
        String sector = STOCK_SECTOR_MAP.get(stockCode);
        if (sector != null) {
            sectorCache.put(stockCode, sector);
            return sector;
        }

        // 尝试从腾讯接口获取行业信息
        sector = fetchSectorFromTencent(stockCode);
        if (sector != null && !sector.isEmpty()) {
            sectorCache.put(stockCode, sector);
            return sector;
        }

        return "其他";
    }

    @Override
    public List<String> getStocksInSector(String sectorName) {
        return sectorToStocks.getOrDefault(sectorName, Collections.emptyList());
    }

    @Override
    public SectorAnalysis analyzeSector(String sectorName) {
        SectorAnalysis result = new SectorAnalysis();
        result.setSectorName(sectorName);

        List<String> stocks = getStocksInSector(sectorName);
        result.setStockCount(stocks.size());

        if (stocks.isEmpty()) {
            result.setAnalysis("暂无该行业数据");
            return result;
        }

        int riseCount = 0;
        int fallCount = 0;
        double totalChange = 0;
        List<StockSectorInfo> stockInfos = new ArrayList<>();

        for (String stockCode : stocks) {
            try {
                StockSectorInfo info = fetchStockSectorInfo(stockCode, sectorName);
                if (info != null) {
                    stockInfos.add(info);
                    totalChange += info.getChangePercent();
                    if (info.getChangePercent() > 0) riseCount++;
                    else if (info.getChangePercent() < 0) fallCount++;
                }
            } catch (Exception ignored) {}
        }

        // 按涨跌幅排序
        stockInfos.sort((a, b) -> Double.compare(b.getChangePercent(), a.getChangePercent()));

        result.setRiseCount(riseCount);
        result.setFallCount(fallCount);
        result.setAvgChangePercent(stocks.size() > 0 ? totalChange / stocks.size() : 0);
        result.setTopStocks(stockInfos.subList(0, Math.min(5, stockInfos.size())));

        // 生成分析结论
        StringBuilder analysis = new StringBuilder();
        analysis.append("行业: ").append(sectorName).append("\n");
        analysis.append("样本股票: ").append(stocks.size()).append("只\n");
        analysis.append("平均涨跌幅: ").append(String.format("%.2f", result.getAvgChangePercent())).append("%\n");
        analysis.append("上涨: ").append(riseCount).append("家 | 下跌: ").append(fallCount).append("家\n");

        if (riseCount > fallCount * 1.5) {
            analysis.append("板块整体偏强，多数个股上涨");
        } else if (fallCount > riseCount * 1.5) {
            analysis.append("板块整体偏弱，多数个股下跌");
        } else {
            analysis.append("板块分化明显，涨跌互现");
        }

        result.setAnalysis(analysis.toString());
        return result;
    }

    @Override
    public boolean isSameSector(String stockCode1, String stockCode2) {
        String sector1 = getSector(stockCode1);
        String sector2 = getSector(stockCode2);
        return sector1 != null && sector1.equals(sector2);
    }

    // ========== 腾讯接口获取行业和实时行情 ==========

    private String fetchSectorFromTencent(String stockCode) {
        try {
            String market = getMarketPrefix(stockCode);
            String urlString = "https://qt.gtimg.cn/q=" + market + stockCode;

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            int code = conn.getResponseCode();
            if (code == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "GBK"));
                String response = in.readLine();
                in.close();
                conn.disconnect();

                if (response != null && response.contains("~")) {
                    String dataPart = response;
                    if (response.contains("=")) {
                        dataPart = response.substring(response.indexOf("=") + 1);
                        if (dataPart.endsWith(";")) {
                            dataPart = dataPart.substring(0, dataPart.length() - 1);
                        }
                    }
                    String[] fields = dataPart.split("~");
                    // fields[39] = 行业, fields[40] = 细分行业
                    if (fields.length > 40 && fields[39] != null && !fields[39].isEmpty()) {
                        return fields[39].trim();
                    }
                }
            } else {
                conn.disconnect();
            }
        } catch (Exception ignored) {}
        return null;
    }

    private StockSectorInfo fetchStockSectorInfo(String stockCode, String sectorName) {
        try {
            String market = getMarketPrefix(stockCode);
            String urlString = "https://qt.gtimg.cn/q=" + market + stockCode;

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            int code = conn.getResponseCode();
            if (code == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "GBK"));
                String response = in.readLine();
                in.close();
                conn.disconnect();

                if (response != null && response.contains("~")) {
                    String dataPart = response;
                    if (response.contains("=")) {
                        dataPart = response.substring(response.indexOf("=") + 1);
                        if (dataPart.endsWith(";")) {
                            dataPart = dataPart.substring(0, dataPart.length() - 1);
                        }
                    }
                    String[] fields = dataPart.split("~");
                    if (fields.length > 40) {
                        StockSectorInfo info = new StockSectorInfo();
                        info.setStockCode(stockCode);
                        info.setStockName(fields[1]);
                        info.setCurrentPrice(Double.parseDouble(fields[3]));
                        double yesterdayClose = Double.parseDouble(fields[4]);
                        double change = (info.getCurrentPrice() - yesterdayClose) / yesterdayClose * 100;
                        info.setChangePercent(Math.round(change * 100.0) / 100.0);
                        info.setSectorName(sectorName);
                        return info;
                    }
                }
            } else {
                conn.disconnect();
            }
        } catch (Exception ignored) {}
        return null;
    }

    private String getMarketPrefix(String stockCode) {
        if (stockCode.startsWith("6")) return "sh";
        else if (stockCode.startsWith("0") || stockCode.startsWith("3")) return "sz";
        else if (stockCode.startsWith("8") || stockCode.startsWith("4")) return "bj";
        return "sh";
    }
}
