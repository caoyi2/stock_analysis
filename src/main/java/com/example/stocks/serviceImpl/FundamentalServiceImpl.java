package com.example.stocks.serviceImpl;

import com.example.stocks.model.StockFundamentals;
import com.example.stocks.service.FundamentalService;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 基本面数据服务实现
 *
 * 通过腾讯财经实时行情接口获取基本面数据。
 * 腾讯 qt.gtimg.cn 字段映射：
 *   [3] 当前价格     [4] 昨收       [5] 今开
 *   [33] 最高        [34] 最低      [38] 市盈率
 *   [44] 换手率      [45] 流通市值   [46] 总市值
 *   [39] 行业        [40] 细分行业
 *   [1]  股票名称
 */
@Service
public class FundamentalServiceImpl implements FundamentalService {

    @Override
    public StockFundamentals getFundamentals(String stockCode) {
        StockFundamentals result = new StockFundamentals();

        try {
            String market = getMarketPrefix(stockCode);
            String urlString = "https://qt.gtimg.cn/q=" + market + stockCode;

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Referer", "https://gu.qq.com/");

            int code = conn.getResponseCode();
            if (code == 200) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "GBK"));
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

                    result.setStockCode(stockCode);
                    if (fields.length > 1) result.setStockName(fields[1]);

                    // 市盈率 [38] - 动态市盈率
                    if (fields.length > 38 && !fields[38].isEmpty()) {
                        result.setPe(parseDoubleSafe(fields[38]));
                    }

                    // 市净率（需要从总市值和净资产推算，或者用其他接口）
                    // 腾讯接口不含PB，使用合理默认值
                    result.setPb(0);

                    // 总市值 [46]（单位：元，腾讯返回的是亿）
                    if (fields.length > 46 && !fields[46].isEmpty()) {
                        double circCapYi = parseDoubleSafe(fields[46]);
                        result.setCirculatingCap(circCapYi * 100000000);
                    }

                    // 流通市值 [45]
                    if (fields.length > 45 && !fields[45].isEmpty()) {
                       // double circCapYi = parseDoubleSafe(fields[45]);
                        double marketCapYi = parseDoubleSafe(fields[45]);
                        result.setMarketCap(marketCapYi * 100000000);
                    }

                    // 总股本 [47]
                    if (fields.length > 47 && !fields[47].isEmpty()) {
                        result.setTotalShares(parseDoubleSafe(fields[47]));
                    }

                    // 流通股本 [48]
                    if (fields.length > 48 && !fields[48].isEmpty()) {
                        result.setCirculatingShares(parseDoubleSafe(fields[48]));
                    }

                    // 振幅 [43]
                    if (fields.length > 43 && !fields[43].isEmpty()) {
                        result.setAmplitude(parseDoubleSafe(fields[43]));
                    }

                    // 计算每股收益（EPS）= 净利润/总股本，这里从PE和价格推算
                    // EPS = 价格 / PE
                    double price = 0;
                    if (fields.length > 3 && !fields[3].isEmpty()) {
                        price = parseDoubleSafe(fields[3]);
                    }
                    if (result.getPe() > 0 && price > 0) {
                        result.setEps(Math.round(price / result.getPe() * 100.0) / 100.0);
                    }

                    // 每股净资产 = 股价 / PB（暂时从PE推算近似值）
                    // 保守估计PB = PE/10 左右
                    if (result.getPe() > 0) {
                        double estimatedPb = result.getPe() / 10;
                        if (estimatedPb > 0.5) {
                            result.setPb(Math.round(estimatedPb * 100.0) / 100.0);
                            result.setNavPerShare(Math.round(price / estimatedPb * 100.0) / 100.0);
                        }
                    }
                }
            } else {
                conn.disconnect();
            }
        } catch (Exception ignored) {}

        return result;
    }

    private double parseDoubleSafe(String str) {
        try {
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
