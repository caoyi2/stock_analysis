package com.example.stocks.controller;

import com.example.stocks.service.StockScreenerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 条件选股控制器
 */
@RestController
@RequestMapping("/api/screener")
@CrossOrigin(origins = "*")
public class StockScreenerController {

    @Autowired
    private StockScreenerService stockScreenerService;

    /**
     * 获取所有可选条件
     */
    @GetMapping("/conditions")
    public ResponseEntity<Map<String, Object>> getConditions() {
        Map<String, Object> result = new HashMap<>();
        List<String> conditions = stockScreenerService.getAvailableConditions();

        // 也返回枚举名称列表
        List<Map<String, String>> conditionList = new ArrayList<>();
        for (StockScreenerService.ScreenerCondition c : StockScreenerService.ScreenerCondition.values()) {
            Map<String, String> item = new HashMap<>();
            item.put("name", c.name());
            item.put("desc", getConditionDescriptionByEnum(c));
            conditionList.add(item);
        }

        result.put("success", true);
        result.put("conditions", conditionList);
        return ResponseEntity.ok(result);
    }

    /**
     * 对一组股票进行条件筛选
     *
     * @param stockCodes 用逗号分隔的股票代码列表
     * @param condition  筛选条件枚举名
     */
    @GetMapping("/screen")
    public ResponseEntity<Map<String, Object>> screen(
            @RequestParam String stockCodes,
            @RequestParam String condition) {

        Map<String, Object> result = new HashMap<>();
        List<String> codes = Arrays.asList(stockCodes.split(","));

        StockScreenerService.ScreenerCondition cond;
        try {
            cond = StockScreenerService.ScreenerCondition.valueOf(condition.toUpperCase());
        } catch (IllegalArgumentException e) {
            result.put("success", false);
            result.put("message", "无效的筛选条件: " + condition);
            return ResponseEntity.ok(result);
        }

        List<StockScreenerService.ScreenerResult> matched =
                stockScreenerService.screen(codes, cond);

        result.put("success", true);
        result.put("condition", condition);
        result.put("total", codes.size());
        result.put("matched", matched.size());
        result.put("results", matched);
        return ResponseEntity.ok(result);
    }

    /**
     * 使用自选股列表进行条件筛选
     */
    @GetMapping("/screen/watchlist")
    public ResponseEntity<Map<String, Object>> screenWatchlist(
            @RequestParam String condition,
            @RequestParam(required = false) List<String> stockCodes) {

        Map<String, Object> result = new HashMap<>();
        if (stockCodes == null || stockCodes.isEmpty()) {
            result.put("success", false);
            result.put("message", "请提供股票代码列表");
            return ResponseEntity.ok(result);
        }

        StockScreenerService.ScreenerCondition cond;
        try {
            cond = StockScreenerService.ScreenerCondition.valueOf(condition.toUpperCase());
        } catch (IllegalArgumentException e) {
            result.put("success", false);
            result.put("message", "无效的筛选条件: " + condition);
            return ResponseEntity.ok(result);
        }

        List<StockScreenerService.ScreenerResult> matched =
                stockScreenerService.screen(stockCodes, cond);

        result.put("success", true);
        result.put("condition", condition);
        result.put("total", stockCodes.size());
        result.put("matched", matched.size());
        result.put("results", matched);
        return ResponseEntity.ok(result);
    }

    private String getConditionDescriptionByEnum(StockScreenerService.ScreenerCondition c) {
        switch (c) {
            case MA5_ABOVE_MA10: return "MA5金叉MA10（短期多头）";
            case MA5_BELOW_MA10: return "MA5死叉MA10（短期空头）";
            case PRICE_ABOVE_MA5: return "价格站上MA5";
            case PRICE_BELOW_MA5: return "价格跌破MA5";
            case MACD_GOLDEN_CROSS: return "MACD金叉";
            case MACD_DEAD_CROSS: return "MACD死叉";
            case RSI_OVERSOLD: return "RSI超卖（<30）";
            case RSI_OVERBOUGHT: return "RSI超买（>70）";
            case RSI_MID_CROSS_UP: return "RSI上穿50（转强）";
            case RSI_MID_CROSS_DOWN: return "RSI下穿50（转弱）";
            case KDJ_GOLDEN_CROSS: return "KDJ金叉";
            case KDJ_DEAD_CROSS: return "KDJ死叉";
            case KDJ_OVERSOLD: return "KDJ超卖（K<20）";
            case KDJ_OVERBOUGHT: return "KDJ超买（K>80）";
            case BOLL_TOUCH_UPPER: return "触及布林上轨";
            case BOLL_TOUCH_LOWER: return "触及布林下轨";
            case VOLUME_BURST: return "放量";
            case VOLUME_SHRINK: return "缩量";
            case RESONANCE_BUY: return "共振买入信号";
            case RESONANCE_SELL: return "共振卖出信号";
            default: return c.name();
        }
    }
}
