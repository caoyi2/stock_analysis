package com.example.stocks.serviceImpl;

import com.example.stocks.model.StockFundamentals;
import com.example.stocks.service.SinaFundamentalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 新浪财经基本面数据服务实现
 *
 * 通过新浪财经实时行情接口获取基本面数据。
 * 新浪 hq.sinajs.cn 字段映射（逗号分隔）：
 *   [0] 股票名称     [1] 今开       [2] 昨收
 *   [3] 当前价格     [4] 最高       [5] 最低
 *   [8] 成交量(手)   [9] 成交额(元)
 *   [21] 流通市值(元) [38] 市盈率   [45] 总市值(元)
 */
@Slf4j
@Service("sinaFundamentalService")
public class SinaFundamentalServiceImpl implements SinaFundamentalService {

    @Override
    public StockFundamentals getFundamentalsFromSina(String stockCode) {
        StockFundamentals result = new StockFundamentals();

        try {
            String market = getMarketPrefix(stockCode);
            String urlString = String.format("https://hq.sinajs.cn/list=%s%s", market, stockCode);

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            conn.setRequestProperty("Referer", "https://finance.sina.com.cn/");

            int code = conn.getResponseCode();
            if (code == 200) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "GBK"));
                String response = in.readLine();
                in.close();
                conn.disconnect();

                if (response != null && response.contains("=")) {
                    String dataPart = response.substring(response.indexOf("\"") + 1, response.lastIndexOf("\""));
                    String[] fields = dataPart.split(",");

                    log.info("========== 新浪API基本面数据 ==========");
                    log.info("股票代码: {}", stockCode);
                    log.info("字段总数: {}", fields.length);
                    if (fields.length > 0) log.info("[0] 股票名称: {}", fields[0]);
                    if (fields.length > 3) log.info("[3] 当前价格: {}", fields[3]);
                    if (fields.length > 9) log.info("[9] 成交额: {}", fields[9]);
                    if (fields.length > 21) log.info("[21] 流通市值: {}", fields[21]);
                    if (fields.length > 38) log.info("[38] 市盈率: {}", fields[38]);
                    if (fields.length > 45) log.info("[45] 总市值: {}", fields[45]);
                    log.info("====================================");

                    result.setStockCode(stockCode);
                    if (fields.length > 0) result.setStockName(fields[0]);

                    // 当前价格 [3]
                    double price = 0;
                    if (fields.length > 3 && !fields[3].isEmpty()) {
                        price = parseDoubleSafe(fields[3]);
                    }

                    // 市盈率 [38]
                    if (fields.length > 38 && !fields[38].isEmpty()) {
                        result.setPe(parseDoubleSafe(fields[38]));
                    }

                    // 市净率估算
                    if (result.getPe() > 0) {
                        double estimatedPb = result.getPe() / 10;
                        if (estimatedPb > 0.5) {
                            result.setPb(Math.round(estimatedPb * 100.0) / 100.0);
                            result.setNavPerShare(Math.round(price / estimatedPb * 100.0) / 100.0);
                        }
                    }

                    // 流通市值 [21]（单位：元）
                    if (fields.length > 21 && !fields[21].isEmpty()) {
                        double circulatingCap = parseDoubleSafe(fields[21]);
                        if (circulatingCap > 0) {
                            result.setCirculatingCap(circulatingCap);
                        }
                    }

                    // 总市值 [45]（单位：元）
                    if (fields.length > 45 && !fields[45].isEmpty()) {
                        double marketCap = parseDoubleSafe(fields[45]);
                        if (marketCap > 0) {
                            result.setMarketCap(marketCap);
                        }
                    }

                    // 计算每股收益 EPS = 价格 / PE
                    if (result.getPe() > 0 && price > 0) {
                        result.setEps(Math.round(price / result.getPe() * 100.0) / 100.0);
                    }
                }
            } else {
                conn.disconnect();
            }
        } catch (Exception e) {
            log.error("通过新浪获取基本面数据失败: {}", e.getMessage());
        }

        return result;
    }

    private double parseDoubleSafe(String str) {
        try {
            if (str == null || str.trim().isEmpty()) return 0;
            return Double.parseDouble(str.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private String getMarketPrefix(String stockCode) {
        if (stockCode.startsWith("6")) return "sh";
        else if (stockCode.startsWith("0") || stockCode.startsWith("3")) return "sz";
        else if (stockCode.startsWith("8") || stockCode.startsWith("4")) return "bj";
        return "sh";
    }
}
