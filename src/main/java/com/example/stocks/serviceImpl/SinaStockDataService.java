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

/**
 * 新浪财经数据源实现
 */
@Service("sinaStockDataService")
public class SinaStockDataService implements StockDataService {

    @Override
    public List<StockData> getStockKLineData(String stockCode, int days) {
        List<StockData> stockDataList = new ArrayList<>();

        try {
            String market = getMarketPrefix(stockCode);

            String urlString = String.format(
                "https://money.finance.sina.com.cn/quotes_service/api/json_v2.php/CN_MarketData.getKLineData?symbol=%s&scale=240&ma=5&datalen=%d",
                market + stockCode,
                days
            );

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            conn.setRequestProperty("Accept", "*/*");
            conn.setRequestProperty("Referer", "https://finance.sina.com.cn/");

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                stockDataList = parseSinaResponse(response.toString().trim(), stockCode);
            }
            conn.disconnect();
        } catch (Exception e) {
            System.err.println("获取新浪K线数据异常: " + e.getClass().getName() + ": " + e.getMessage());
        }

        return stockDataList;
    }

    @Override
    public JsonObject getStockInfo(String stockCode) {
        try {
            String market = getMarketPrefix(stockCode);

            String urlString = String.format(
                "https://hq.sinajs.cn/?format=json&list=%s",
                market + stockCode
            );

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            conn.setRequestProperty("Referer", "https://finance.sina.com.cn/");

            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "GBK"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                return parseSinaStockInfo(response.toString(), stockCode);
            }
            conn.disconnect();
        } catch (Exception e) {
            System.err.println("获取新浪股票信息异常: " + e.getMessage());
        }

        return null;
    }

    private List<StockData> parseSinaResponse(String response, String stockCode) {
        List<StockData> stockDataList = new ArrayList<>();
        try {
            if (response == null || response.trim().isEmpty()) {
                return stockDataList;
            }

            JsonArray jsonArray;
            if (response.startsWith("[")) {
                jsonArray = JsonParser.parseString(response).getAsJsonArray();
            } else if (response.contains("=")) {
                String jsonPart = response.substring(response.indexOf("["), response.lastIndexOf("]") + 1);
                jsonArray = JsonParser.parseString(jsonPart).getAsJsonArray();
            } else {
                return stockDataList;
            }

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonElement element = jsonArray.get(i);
                if (element.isJsonObject()) {
                    JsonObject item = element.getAsJsonObject();
                    try {
                        StockData stockData = new StockData();
                        stockData.setStockCode(stockCode);
                        if (item.has("day")) {
                            stockData.setDate(LocalDate.parse(item.get("day").getAsString(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        }
                        if (item.has("open")) stockData.setOpen(item.get("open").getAsDouble());
                        if (item.has("high")) stockData.setHigh(item.get("high").getAsDouble());
                        if (item.has("low")) stockData.setLow(item.get("low").getAsDouble());
                        if (item.has("close")) stockData.setClose(item.get("close").getAsDouble());
                        if (item.has("volume")) stockData.setVolume(item.get("volume").getAsLong());
                        if (item.has("amount")) stockData.setAmount(item.get("amount").getAsDouble());
                        stockDataList.add(stockData);
                    } catch (Exception ignored) {
                    }
                } else if (element.isJsonArray()) {
                    JsonArray itemArray = element.getAsJsonArray();
                    if (itemArray.size() >= 7) {
                        StockData stockData = new StockData();
                        stockData.setStockCode(stockCode);
                        stockData.setDate(LocalDate.parse(itemArray.get(0).getAsString(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        stockData.setOpen(itemArray.get(1).getAsDouble());
                        stockData.setHigh(itemArray.get(2).getAsDouble());
                        stockData.setLow(itemArray.get(3).getAsDouble());
                        stockData.setClose(itemArray.get(4).getAsDouble());
                        stockData.setVolume(itemArray.get(5).getAsLong());
                        stockData.setAmount(itemArray.get(6).getAsDouble());
                        stockDataList.add(stockData);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return stockDataList;
    }

    private JsonObject parseSinaStockInfo(String response, String stockCode) {
        try {
            if (response == null || response.trim().isEmpty()) return null;

            String dataPart = response;
            if (response.contains("=")) {
                int equalIndex = response.indexOf("=");
                dataPart = response.substring(equalIndex + 1);
                if (dataPart.endsWith(";")) {
                    dataPart = dataPart.substring(0, dataPart.length() - 1);
                }
            }

            String[] fields = dataPart.split(",");
            if (fields.length < 32) return null;

            JsonObject result = new JsonObject();
            result.addProperty("f14", fields[0]);
            result.addProperty("f43", Double.parseDouble(fields[3]));
            result.addProperty("f12", stockCode);
            result.addProperty("f46", Double.parseDouble(fields[4]));
            result.addProperty("f45", Double.parseDouble(fields[5]));
            result.addProperty("f44", Double.parseDouble(fields[1]));

            return result;
        } catch (Exception e) {
            System.err.println("解析新浪股票信息失败: " + e.getMessage());
            return null;
        }
    }

    private String getMarketPrefix(String stockCode) {
        if (stockCode.startsWith("6")) return "sh";
        else if (stockCode.startsWith("0") || stockCode.startsWith("3")) return "sz";
        else if (stockCode.startsWith("8") || stockCode.startsWith("4")) return "bj";
        return "sh";
    }
}
