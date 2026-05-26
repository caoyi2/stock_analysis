package com.example.stocks.serviceImpl;


import com.example.stocks.model.StockData;
import com.example.stocks.service.StockDataService;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service("tencentStockDataService")
public class TencentStockDataService implements StockDataService {

    //private static final String TENCENT_KLINE_URL = "https://web.ifzq.gtimg.cn/appstock/app/fqkline/get?param=%s,day,,,100,qfq";
    // 新代码（动态天数）
    // private static final String TENCENT_KLINE_URL = "...param=%s,day,,,%d,qfq";
    private static final String TENCENT_KLINE_URL = "https://web.ifzq.gtimg.cn/appstock/app/fqkline/get?param=%s,day,,,%d,qfq";

    private static final String TENCENT_QUOTE_URL = "https://qt.gtimg.cn/q=%s";

    public List<StockData> getStockKLineData(String stockCode, int days) {
        List<StockData> stockDataList = new ArrayList<>();
        
        try {
            String market = getMarketPrefix(stockCode);
            
            System.out.println("========== 开始请求腾讯K线数据 ==========");
            System.out.println("股票代码: " + stockCode);
            
            String fullCode = market + stockCode;
            String urlString = String.format(TENCENT_KLINE_URL, fullCode, days);
            
            System.out.println("请求URL: " + urlString);
            
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(100000);
            conn.setReadTimeout(100000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            conn.setRequestProperty("Accept", "*/*");
            conn.setRequestProperty("Referer", "https://gu.qq.com/");
            
            int responseCode = conn.getResponseCode();
            System.out.println("HTTP响应码: " + responseCode);
            
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                
                String responseBody = response.toString().trim();
                System.out.println("响应长度: " + responseBody.length());
                
                stockDataList = parseKLineResponse(responseBody, stockCode, days);
                System.out.println("解析得到 " + stockDataList.size() + " 条数据");
            } else {
                System.err.println("HTTP错误，响应码: " + responseCode);
            }
            
            conn.disconnect();
            
        } catch (Exception e) {
            System.err.println("获取腾讯K线数据异常: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("========== 腾讯K线数据请求结束 ==========");
        return stockDataList;
    }

    public JsonObject getStockInfo(String stockCode) {
        try {
            String market = getMarketPrefix(stockCode);
            String fullCode = market + stockCode;
            
            System.out.println("========== 开始请求腾讯股票信息 ==========");
            
            String urlString = String.format(TENCENT_QUOTE_URL, fullCode);
            System.out.println("股票信息URL: " + urlString);
            
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            conn.setRequestProperty("Referer", "https://gu.qq.com/");
            
            int responseCode = conn.getResponseCode();
            System.out.println("股票信息响应码: " + responseCode);
            
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "GBK"));
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                
                String responseBody = response.toString();
                System.out.println("股票信息响应: " + responseBody);
                
                JsonObject stockInfo = parseStockInfo(responseBody, stockCode);
                return stockInfo;
            } else {
                System.err.println("获取股票信息失败，响应码: " + responseCode);
            }
            
            conn.disconnect();
            
        } catch (Exception e) {
            System.err.println("获取腾讯股票信息异常: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("========== 腾讯股票信息请求结束 ==========");
        return null;
    }

    private List<StockData> parseKLineResponse(String response, String stockCode, int days) {
        List<StockData> stockDataList = new ArrayList<>();

        try {
            if (response == null || response.trim().isEmpty()) {
                System.err.println("响应内容为空");
                return stockDataList;
            }

            // 验证响应是否为 JSON 格式
            if (!response.trim().startsWith("{")) {
                System.err.println("腾讯 API 返回非 JSON 格式响应: " +
                        response.substring(0, Math.min(100, response.length())));
                return stockDataList;
            }

            // 解析 JSON
            JsonElement rootElement = JsonParser.parseString(response);
            if (!rootElement.isJsonObject()) {
                System.err.println("响应根节点不是 JsonObject 类型: " + rootElement.getClass().getSimpleName());
                return stockDataList;
            }

            JsonObject root = rootElement.getAsJsonObject();

            // 检查 data 字段
            if (!root.has("data")) {
                System.err.println("响应中没有 data 字段");
                return stockDataList;
            }

            JsonElement dataElement = root.get("data");
            if (!dataElement.isJsonObject()) {
                System.err.println("data 字段不是 JsonObject 类型: " + dataElement.getClass().getSimpleName());
                return stockDataList;
            }

            JsonObject data = dataElement.getAsJsonObject();

            // 定位股票数据
            String market = getMarketPrefix(stockCode);
            String fullCode = market + stockCode;

            JsonObject stockData = null;

            if (data.has(fullCode)) {
                JsonElement stockElement = data.get(fullCode);
                if (stockElement.isJsonObject()) {
                    stockData = stockElement.getAsJsonObject();
                    System.out.println("找到股票数据: " + fullCode);
                } else {
                    System.err.println(fullCode + " 字段不是 JsonObject 类型");
                }
            } else {
                System.err.println("没有找到股票数据: " + fullCode);
                System.out.println("data 中的所有 key: " + data.keySet());

                // 尝试模糊匹配
                for (String key : data.keySet()) {
                    if (key.contains(stockCode)) {
                        JsonElement element = data.get(key);
                        if (element.isJsonObject()) {
                            stockData = element.getAsJsonObject();
                            System.out.println("使用匹配的 key: " + key);
                            break;
                        }
                    }
                }
            }

            if (stockData == null) {
                System.err.println("无法找到股票数据对象");
                return stockDataList;
            }

            // 获取 K 线数据
            JsonArray klines = null;

            if (stockData.has("qfqday")) {
                JsonElement klinesElement = stockData.get("qfqday");
                if (klinesElement.isJsonArray()) {
                    klines = klinesElement.getAsJsonArray();
                    System.out.println("使用前复权日线数据(qfqday)，数组大小: " + klines.size());
                } else {
                    System.err.println("qfqday 字段不是 JsonArray 类型");
                }
            }

            if (klines == null && stockData.has("day")) {
                JsonElement klinesElement = stockData.get("day");
                if (klinesElement.isJsonArray()) {
                    klines = klinesElement.getAsJsonArray();
                    System.out.println("使用日线数据(day)，数组大小: " + klines.size());
                } else {
                    System.err.println("day 字段不是 JsonArray 类型");
                }
            }

            if (klines == null) {
                System.err.println("没有 K 线数据，可用字段: " + stockData.keySet());
                return stockDataList;
            }

            // 解析 K 线数据
            for (int i = 0; i < klines.size(); i++) {
                JsonElement element = klines.get(i);

                try {
                    // 跳过非数组格式的数据
                    if (!element.isJsonArray()) {
                        System.out.println("跳过非数组格式的第" + (i + 1) + "条数据，类型: " +
                                element.getClass().getSimpleName());
                        continue;
                    }

                    JsonArray item = element.getAsJsonArray();

                    if (item.size() >= 6) {
                        StockData sd = new StockData();
                        sd.setStockCode(stockCode);

                        sd.setDate(LocalDate.parse(item.get(0).getAsString(),
                                DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        sd.setOpen(item.get(1).getAsDouble());
                        sd.setClose(item.get(2).getAsDouble());
                        sd.setHigh(item.get(3).getAsDouble());
                        sd.setLow(item.get(4).getAsDouble());

                        double volumeDouble = item.get(5).getAsDouble();
                        sd.setVolume((long) volumeDouble);

                        if (item.size() >= 7) {
                            try {
                                sd.setAmount(item.get(6).getAsDouble());
                            } catch (Exception e) {
                                // 第7个元素可能是除权信息对象(如 {"nd":"2025","fh_sh":"239.57"})，非数字
                                // 按均价估算成交额
                                sd.setAmount((sd.getHigh() + sd.getLow() + sd.getClose()) / 3.0 * volumeDouble);
                            }
                        } else {
                            // 腾讯API部分数据不含成交额字段，按均价估算
                            sd.setAmount((sd.getHigh() + sd.getLow() + sd.getClose()) / 3.0 * volumeDouble);
                        }

                        stockDataList.add(sd);
                    }
                } catch (Exception e) {
                    // 区分不同类型的解析错误
                    if (e.getMessage() != null && e.getMessage().contains("JsonObject")) {
                        System.out.println("跳过非数组格式的第" + (i + 1) + "条数据");
                    } else {
                        System.err.println("解析第" + (i + 1) + "条数据失败: " + e.getMessage());
                    }
                }
            }

            System.out.println("成功解析 " + stockDataList.size() + " 条腾讯 K 线数据");

        } catch (Exception e) {
            System.err.println("解析腾讯响应失败: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
        }

        return stockDataList;
    }


    private JsonObject parseStockInfo(String response, String stockCode) {
        try {
            if (response == null || response.trim().isEmpty()) {
                return null;
            }
            
            String dataPart = response;
            if (response.contains("=")) {
                int equalIndex = response.indexOf("=");
                dataPart = response.substring(equalIndex + 1);
                if (dataPart.endsWith(";")) {
                    dataPart = dataPart.substring(0, dataPart.length() - 1);
                }
            }
            
            String[] fields = dataPart.split("~");
            
            if (fields.length < 50) {
                System.err.println("腾讯股票信息字段数量不足: " + fields.length);
                return null;
            }
            
            JsonObject result = new JsonObject();
            
            String name = fields[1];
            double currentPrice = Double.parseDouble(fields[3]);
            double yesterdayClose = Double.parseDouble(fields[4]);
            double todayOpen = Double.parseDouble(fields[5]);
            double highPrice = Double.parseDouble(fields[33]);
            double lowPrice = Double.parseDouble(fields[34]);
            
            result.addProperty("f14", name);
            result.addProperty("f43", currentPrice);
            result.addProperty("f12", stockCode);
            result.addProperty("f46", highPrice);
            result.addProperty("f45", lowPrice);
            result.addProperty("f44", todayOpen);
            
            System.out.println("腾讯-股票名称: " + name);
            System.out.println("腾讯-当前价格: " + currentPrice);
            System.out.println("腾讯-最高价: " + highPrice);
            System.out.println("腾讯-最低价: " + lowPrice);
            System.out.println("腾讯-今开: " + todayOpen);
            System.out.println("腾讯-昨收: " + yesterdayClose);
            
            return result;
            
        } catch (Exception e) {
            System.err.println("解析腾讯股票信息失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private String getMarketPrefix(String stockCode) {
        if (stockCode.startsWith("6")) {
            return "sh";
        } else if (stockCode.startsWith("0") || stockCode.startsWith("3")) {
            return "sz";
        } else if (stockCode.startsWith("8") || stockCode.startsWith("4")) {
            return "bj";
        }
        return "sh";
    }
}
