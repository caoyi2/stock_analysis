package com.example.stocks.serviceImpl;

import com.example.stocks.cache.DeepSeekCacheService;
import com.example.stocks.config.DeepSeekConfig;
import com.example.stocks.deepseekvo.DeepSeekRequest;
import com.example.stocks.deepseekvo.DeepSeekResponse;
import com.example.stocks.indicator.*;
import com.example.stocks.model.StockData;
import com.example.stocks.vo.MarketIndexResult;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * A股大盘指数分析服务
 *
 * 获取上证指数、深证成指、创业板指K线数据，
 * 计算技术指标，调用DeepSeek进行AI分析。
 */
@Service
public class MarketIndexService {

    private static final Logger logger = LoggerFactory.getLogger(MarketIndexService.class);

    // 三大指数定义
    public static final String[][] INDICES = {
        {"上证指数", "000001", "sh"},
        {"深证成指", "399001", "sz"},
        {"创业板指", "399006", "sz"},
    };

    private static final String TENCENT_KLINE_URL = "https://web.ifzq.gtimg.cn/appstock/app/fqkline/get?param=%s,day,,,%d,qfq";

    private static final String MARKET_CACHE_PREFIX = "market:index:analysis:";
    private static final long MARKET_CACHE_TTL_HOURS = 8;

    private final WebClient webClient;
    private final Gson gson;
    private final HttpClient httpClient;

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    @Autowired
    private DeepSeekCacheService cacheService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final MACalculator maCalc = new MACalculator();
    private final MACDCalculator macdCalc = new MACDCalculator();
    private final RSICalculator rsiCalc = new RSICalculator();
    private final KDJCalculator kdjCalc = new KDJCalculator();
    private final BollingerCalculator bollCalc = new BollingerCalculator();
    private final VolumeCalculator volCalc = new VolumeCalculator();

    public MarketIndexService() {
        this.webClient = WebClient.builder().build();
        this.gson = new Gson();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * 分析大盘三大指数（含缓存）
     */
    public MarketIndexResult analyzeMarket(String analysisType) {
        return analyzeMarket(analysisType, false);
    }

    /**
     * 分析大盘三大指数
     *
     * @param analysisType 分析类型
     * @param forceRefresh 是否强制刷新（跳过缓存）
     */
    public MarketIndexResult analyzeMarket(String analysisType, boolean forceRefresh) {
        String cacheKey = "MARKET_INDEX_" + LocalDate.now() + "_" + analysisType;
        int days = 120;

        // 尝试从缓存获取（非强制刷新时）
        if (!forceRefresh) {
            MarketIndexResult cached = loadFromCache(cacheKey);
            if (cached != null) {
                cached.setFromCache(true);
                return cached;
            }
        }

        MarketIndexResult result = new MarketIndexResult();
        result.setAnalysisType(analysisType);
        result.setAnalysisTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        try {
            // 1. 获取三大指数数据
            List<MarketIndexResult.IndexData> indexDataList = new ArrayList<>();
            for (String[] idx : INDICES) {
                MarketIndexResult.IndexData data = fetchSingleIndex(idx[0], idx[1], idx[2]);
                if (data != null) {
                    indexDataList.add(data);
                }
                Thread.sleep(300);
            }

            if (indexDataList.isEmpty()) {
                result.setSuccess(false);
                return result;
            }
            result.setIndexDataList(indexDataList);

            // 2. 构建DeepSeek Prompt
            String prompt = buildPrompt(indexDataList, analysisType);

            // 3. 调用DeepSeek
            String aiResponse = callDeepSeekAPI(prompt);
            if (aiResponse != null) {
                parseAiResponse(aiResponse, result);
            }

            result.setSuccess(true);

            // 4. 保存到缓存
            saveToCache(cacheKey, result);

        } catch (Exception e) {
            logger.error("大盘指数分析失败: {}", e.getMessage(), e);
            result.setSuccess(false);
        }

        return result;
    }

    /**
     * 获取单个指数数据并计算指标
     */
    private MarketIndexResult.IndexData fetchSingleIndex(String name, String code, String market) {
        try {
            String fullCode = market + code;
            List<StockData> kline = fetchKLine(fullCode, 120);
            if (kline.isEmpty()) {
                logger.warn("获取{}数据为空", name);
                return null;
            }

            StockData last = kline.get(kline.size() - 1);
            StockData prev = kline.size() >= 2 ? kline.get(kline.size() - 2) : last;
            double changePct = (last.getClose() - prev.getClose()) / prev.getClose() * 100;

            MarketIndexResult.IndexData d = new MarketIndexResult.IndexData();
            d.setName(name);
            d.setCode(code);
            d.setMarket(market);
            d.setPrice(String.format("%.2f", last.getClose()));
            d.setChange(String.format("%+.2f%%", changePct));
            d.setOpen(String.format("%.2f", last.getOpen()));
            d.setHigh(String.format("%.2f", last.getHigh()));
            d.setLow(String.format("%.2f", last.getLow()));

            // MA
            double ma5 = maCalc.calculate(kline, 5);
            double ma10 = maCalc.calculate(kline, 10);
            double ma20 = maCalc.calculate(kline, 20);
            double ma60 = maCalc.calculate(kline, 60);
            d.setMa5(formatPrice(ma5));
            d.setMa10(formatPrice(ma10));
            d.setMa20(formatPrice(ma20));
            d.setMa60(formatPrice(ma60));

            double price = last.getClose();
            String arrangement;
            if (ma5 > ma10 && ma10 > ma20) arrangement = "多头排列";
            else if (ma5 < ma10 && ma10 < ma20) arrangement = "空头排列";
            else arrangement = "交叉缠绕";
            d.setMaArrangement(arrangement);

            StringBuilder pos = new StringBuilder();
            List<String> above = new ArrayList<>(), below = new ArrayList<>();
            double[][] mas = {{ma5, 5}, {ma10, 10}, {ma20, 20}, {ma60, 60}};
            for (double[] m : mas) {
                if (m[0] > 0) {
                    String label = "MA" + (int) m[1];
                    if (price > m[0]) above.add(label);
                    else below.add(label);
                }
            }
            if (!above.isEmpty()) pos.append("收于").append(String.join(",", above)).append("之上");
            if (!below.isEmpty()) {
                if (!above.isEmpty()) pos.append("，");
                pos.append(String.join(",", below)).append("之下");
            }
            d.setMaPosition(pos.toString());

            // MACD
            MACDCalculator.MacdResult macd = macdCalc.calculate(kline);
            d.setMacdDif(String.format("%.2f", macd.getDif()));
            d.setMacdDea(String.format("%.2f", macd.getDea()));
            d.setMacdHist(String.format("%.2f", macd.getHistogram()));

            String macdCross;
            if (kline.size() >= 3) {
                MACDCalculator.MacdResult prevMacd = macdCalc.calculate(kline.subList(0, kline.size() - 1));
                if (prevMacd.getDif() < prevMacd.getDea() && macd.getDif() > macd.getDea()) {
                    macdCross = "金叉";
                } else if (prevMacd.getDif() > prevMacd.getDea() && macd.getDif() < macd.getDea()) {
                    macdCross = "死叉";
                } else {
                    macdCross = "DIF在DEA" + (macd.getDif() > macd.getDea() ? "上方" : "下方");
                }
            } else {
                macdCross = "DIF在DEA" + (macd.getDif() > macd.getDea() ? "上方" : "下方");
            }
            d.setMacdCross(macdCross);

            String barTrend;
            if (macd.getHistogram() > 0) {
                barTrend = "红柱";
                // 检查红柱变化
                if (kline.size() >= 3) {
                    MACDCalculator.MacdResult prevMacd = macdCalc.calculate(kline.subList(0, kline.size() - 1));
                    barTrend = macd.getHistogram() > prevMacd.getHistogram() ? "红柱扩大" : "红柱缩小";
                }
            } else {
                barTrend = "绿柱";
                if (kline.size() >= 3) {
                    MACDCalculator.MacdResult prevMacd = macdCalc.calculate(kline.subList(0, kline.size() - 1));
                    barTrend = macd.getHistogram() < prevMacd.getHistogram() ? "绿柱扩大" : "绿柱缩小";
                }
            }
            d.setMacdBar(barTrend);

            // KDJ
            KDJCalculator.KdjResult kdj = kdjCalc.calculate(kline);
            d.setKdjK(String.format("%.1f", kdj.getK()));
            d.setKdjD(String.format("%.1f", kdj.getD()));
            d.setKdjJ(String.format("%.1f", kdj.getJ()));
            String kdjZone;
            if (kdj.getJ() > 100) kdjZone = "J值超买";
            else if (kdj.getJ() < 0) kdjZone = "J值超卖";
            else if (kdj.getK() > 80 && kdj.getD() > 80) kdjZone = "高位区域";
            else if (kdj.getK() < 20 && kdj.getD() < 20) kdjZone = "低位区域";
            else kdjZone = "中性区域";
            d.setKdjZone(kdjZone);

            // RSI
            double rsi = rsiCalc.calculate(kline);
            d.setRsi(String.format("%.1f", rsi));
            String rsiZone;
            if (rsi > 70) rsiZone = "超买";
            else if (rsi > 50) rsiZone = "偏强";
            else if (rsi > 30) rsiZone = "偏弱";
            else rsiZone = "超卖";
            d.setRsiZone(rsiZone);

            // 布林带
            BollingerCalculator.BollingerResult boll = bollCalc.calculate(kline);
            d.setBollUpper(formatPrice(boll.getUpper()));
            d.setBollMiddle(formatPrice(boll.getMiddle()));
            d.setBollLower(formatPrice(boll.getLower()));

            double bbWidth = boll.getUpper() - boll.getLower();
            double posPct = bbWidth > 0 ? (price - boll.getLower()) / bbWidth * 100 : 50;
            String bollPos;
            if (price >= boll.getUpper()) bollPos = "触及上轨";
            else if (price <= boll.getLower()) bollPos = "触及下轨";
            else if (posPct > 70) bollPos = "上轨附近";
            else if (posPct < 30) bollPos = "下轨附近";
            else bollPos = "中轨附近";
            d.setBollPosition(bollPos);

            // 量能
            d.setVolume(String.format("%.0f万手", last.getVolume() / 10000.0));
            d.setAmount(String.format("%.2f亿", last.getAmount() / 100000000.0));

            VolumeCalculator.VolumeRatioResult vr = volCalc.calculateVolumeRatio(kline);
            d.setVolumeRatio(String.format("%.2f", vr.getVolumeRatio()));
            d.setVolumeLevel(vr.getInterpretation());

            VolumeCalculator.ObvResult obv = volCalc.calculateObv(kline);
            d.setObv(obv.isObvRising() ? "OBV上升" : "OBV下降");

            logger.info("{}: 收盘{} ({}), 均线{}, MACD{}, KDJ{}/{}/{}, RSI{}",
                    name, d.getPrice(), d.getChange(), arrangement,
                    macdCross, d.getKdjK(), d.getKdjD(), d.getKdjJ(), d.getRsi());

            return d;

        } catch (Exception e) {
            logger.error("获取{}指标失败: {}", name, e.getMessage());
            return null;
        }
    }

    /**
     * HTTP获取腾讯K线数据
     */
    private List<StockData> fetchKLine(String fullCode, int days) {
        List<StockData> result = new ArrayList<>();
        try {
            String url = String.format(TENCENT_KLINE_URL, fullCode, days);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", "Mozilla/5.0")
                    .header("Referer", "https://gu.qq.com/")
                    .GET()
                    .timeout(Duration.ofSeconds(15))
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) return result;

            String json = resp.body();
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.has("data")) return result;
            JsonObject data = root.getAsJsonObject("data");

            // 找到指数数据对象
            JsonObject stockObj = null;
            for (String key : data.keySet()) {
                if (data.get(key).isJsonObject()) {
                    JsonObject candidate = data.getAsJsonObject(key);
                    if (candidate.has("day") || candidate.has("qfqday")) {
                        stockObj = candidate;
                        break;
                    }
                }
            }
            if (stockObj == null) return result;

            // 获取K线数组
            var klines = stockObj.has("qfqday") ? stockObj.getAsJsonArray("qfqday")
                     : stockObj.has("day") ? stockObj.getAsJsonArray("day") : null;
            if (klines == null) return result;

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (int i = 0; i < klines.size(); i++) {
                var item = klines.get(i).getAsJsonArray();
                if (item.size() < 6) continue;
                StockData sd = new StockData();
                sd.setStockCode(fullCode);
                sd.setDate(LocalDate.parse(item.get(0).getAsString(), fmt));
                sd.setOpen(item.get(1).getAsDouble());
                sd.setClose(item.get(2).getAsDouble());
                sd.setHigh(item.get(3).getAsDouble());
                sd.setLow(item.get(4).getAsDouble());
                sd.setVolume((long) item.get(5).getAsDouble());
                if (item.size() >= 7) sd.setAmount(item.get(6).getAsDouble());
                result.add(sd);
            }
        } catch (Exception e) {
            logger.error("获取K线数据失败 {}: {}", fullCode, e.getMessage());
        }
        return result;
    }

    /**
     * 构建DeepSeek Prompt
     */
    private String buildPrompt(List<MarketIndexResult.IndexData> dataList, String analysisType) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是一位资深A股市场技术分析师。请根据以下三大指数的实时技术指标数据，");
        sb.append("对A股大盘整体走势进行专业综合分析。\n\n");
        sb.append("分析类型: ").append(analysisType).append("\n");
        sb.append("分析基准日期: 2026-05-15\n\n");
        sb.append("=".repeat(60)).append("\n\n");

        for (MarketIndexResult.IndexData d : dataList) {
            sb.append("【").append(d.getName()).append("】\n");
            sb.append("  收盘: ").append(d.getPrice()).append(" (").append(d.getChange()).append(")\n");
            sb.append("  开盘: ").append(d.getOpen()).append(" 最高: ").append(d.getHigh()).append(" 最低: ").append(d.getLow()).append("\n");
            sb.append("  均线: MA5=").append(d.getMa5()).append(" MA10=").append(d.getMa10())
              .append(" MA20=").append(d.getMa20()).append(" MA60=").append(d.getMa60()).append("\n");
            sb.append("  排列: ").append(d.getMaArrangement()).append(" | ").append(d.getMaPosition()).append("\n");
            sb.append("  MACD: DIF=").append(d.getMacdDif()).append(" DEA=").append(d.getMacdDea())
              .append(" 柱=").append(d.getMacdHist()).append(" | ").append(d.getMacdCross()).append(" | ").append(d.getMacdBar()).append("\n");
            sb.append("  KDJ: K=").append(d.getKdjK()).append(" D=").append(d.getKdjD()).append(" J=").append(d.getKdjJ())
              .append(" | ").append(d.getKdjZone()).append("\n");
            sb.append("  RSI(14): ").append(d.getRsi()).append(" - ").append(d.getRsiZone()).append("\n");
            sb.append("  布林: 上轨=").append(d.getBollUpper()).append(" 中轨=").append(d.getBollMiddle())
              .append(" 下轨=").append(d.getBollLower()).append(" | ").append(d.getBollPosition()).append("\n");
            sb.append("  量能: 成交=").append(d.getVolume()).append(" 金额=").append(d.getAmount())
              .append(" 量比=").append(d.getVolumeRatio()).append(" | ").append(d.getVolumeLevel()).append(" | ").append(d.getObv()).append("\n\n");
        }

        sb.append("=".repeat(60)).append("\n\n");
        sb.append("请从以下维度进行综合分析，并**只返回纯JSON格式**（不要markdown标记，不要代码块，只返回JSON对象）：\n\n");
        sb.append("{\n");
        sb.append("  \"overallAssessment\": \"整体判断（看涨/看跌/震荡），150字以内，从多周期多指标综合研判\",\n");
        sb.append("  \"keySupport\": \"关键支撑位分析，结合三大指数共同支撑区域，100字以内\",\n");
        sb.append("  \"keyResistance\": \"关键阻力位分析，100字以内\",\n");
        sb.append("  \"volumeAnalysis\": \"量能分析，结合三大指数量价配合情况，100字以内\",\n");
        sb.append("  \"divergence\": \"三大指数走势分化或共振分析，80字以内\",\n");
        sb.append("  \"shortTermTrend\": \"短期（1-5个交易日）走势预判，100字以内\",\n");
        sb.append("  \"mediumTermTrend\": \"中期（1-4周）走势预判，100字以内\",\n");
        sb.append("  \"riskWarning\": \"风险提示，80字以内\",\n");
        sb.append("  \"tradingStrategy\": \"操作策略建议，100字以内\"\n");
        sb.append("}\n");

        return sb.toString();
    }

    /**
     * 调用DeepSeek API
     */
    private String callDeepSeekAPI(String prompt) {
        try {
            DeepSeekRequest request = new DeepSeekRequest(prompt);
            request.setModel(deepSeekConfig.getModel());
            request.setTemperature(0.3);
            request.setMax_tokens(2048);
            String requestBody = gson.toJson(request);

            String response = webClient.post()
                    .uri(deepSeekConfig.getApiUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + deepSeekConfig.getApiKey())
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(60))
                    .block();

            logger.info("DeepSeek API调用成功，分析完成");
            return response;

        } catch (Exception e) {
            logger.error("调用DeepSeek API失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 解析DeepSeek AI响应
     */
    private void parseAiResponse(String responseJson, MarketIndexResult result) {
        try {
            DeepSeekResponse resp = gson.fromJson(responseJson, DeepSeekResponse.class);
            String text = resp.getGeneratedText();
            if (text == null) return;

            // 提取JSON
            JsonObject json = null;
            try {
                json = JsonParser.parseString(text).getAsJsonObject();
            } catch (Exception e) {
                int start = text.indexOf("{");
                int end = text.lastIndexOf("}");
                if (start >= 0 && end > start) {
                    json = JsonParser.parseString(text.substring(start, end + 1)).getAsJsonObject();
                }
            }

            if (json == null) {
                logger.warn("无法解析DeepSeek返回的JSON");
                return;
            }

            if (json.has("overallAssessment")) result.setOverallAssessment(json.get("overallAssessment").getAsString());
            if (json.has("keySupport")) result.setKeySupport(json.get("keySupport").getAsString());
            if (json.has("keyResistance")) result.setKeyResistance(json.get("keyResistance").getAsString());
            if (json.has("volumeAnalysis")) result.setVolumeAnalysis(json.get("volumeAnalysis").getAsString());
            if (json.has("divergence")) result.setDivergence(json.get("divergence").getAsString());
            if (json.has("shortTermTrend")) result.setShortTermTrend(json.get("shortTermTrend").getAsString());
            if (json.has("mediumTermTrend")) result.setMediumTermTrend(json.get("mediumTermTrend").getAsString());
            if (json.has("riskWarning")) result.setRiskWarning(json.get("riskWarning").getAsString());
            if (json.has("tradingStrategy")) result.setTradingStrategy(json.get("tradingStrategy").getAsString());

        } catch (Exception e) {
            logger.error("解析AI响应失败: {}", e.getMessage());
        }
    }

    /**
     * 读取缓存
     */
    private MarketIndexResult loadFromCache(String key) {
        try {
            String cacheKey = MARKET_CACHE_PREFIX + key;
            ValueOperations<String, Object> ops = redisTemplate.opsForValue();
            Object cachedData = ops.get(cacheKey);

            if (cachedData != null) {
                logger.info("大盘分析缓存命中: {}", cacheKey);
                if (cachedData instanceof MarketIndexResult) {
                    return (MarketIndexResult) cachedData;
                } else if (cachedData instanceof String) {
                    return gson.fromJson((String) cachedData, MarketIndexResult.class);
                }
            } else {
                logger.debug("大盘分析缓存未命中: {}", cacheKey);
            }
        } catch (Exception e) {
            logger.error("读取大盘分析缓存失败: {}", e.getMessage(), e);
        }

        return null;
    }

    /**
     * 保存到缓存
     */
    private void saveToCache(String key, MarketIndexResult result) {
        try {
            String cacheKey = MARKET_CACHE_PREFIX + key;
            ValueOperations<String, Object> ops = redisTemplate.opsForValue();

            ops.set(cacheKey, result, MARKET_CACHE_TTL_HOURS, TimeUnit.HOURS);

            logger.info("大盘分析缓存已保存: {}, 过期时间: {}小时", cacheKey, MARKET_CACHE_TTL_HOURS);
        } catch (Exception e) {
            logger.error("保存大盘分析缓存失败: {}", e.getMessage(), e);
        }
    }

    private String formatPrice(double price) {
        return price > 0 ? String.format("%.0f", price) : "-";
    }
}
