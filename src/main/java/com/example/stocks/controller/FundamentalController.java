package com.example.stocks.controller;

import com.example.stocks.model.StockFundamentals;
import com.example.stocks.service.FundamentalService;
import com.example.stocks.service.SinaFundamentalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 基本面数据控制器
 */
@RestController
@RequestMapping("/api/fundamentals")
@CrossOrigin(origins = "*")
public class FundamentalController {

    @Autowired
    private FundamentalService fundamentalService;

    @Autowired
    @Qualifier("sinaFundamentalService")
    private SinaFundamentalService sinaFundamentalService;

    /**
     * 获取股票基本面数据（PE、PB、市值、EPS等）
     */
    @GetMapping("/{stockCode}")
    public ResponseEntity<Map<String, Object>> getTenFundamentals(@PathVariable String stockCode) {
        Map<String, Object> result = new HashMap<>();
        StockFundamentals fundamentals = fundamentalService.getFundamentals(stockCode);

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("data", fundamentals);
        return ResponseEntity.ok(result);
    }

    /**
     * 获取股票基本面数据（PE、PB、市值、EPS等）- 使用新浪财经数据源
     */
    @GetMapping("sina/{stockCode}")
    public ResponseEntity<Map<String, Object>> getFundamentals(@PathVariable String stockCode) {
        Map<String, Object> result = new HashMap<>();
        StockFundamentals fundamentals = sinaFundamentalService.getFundamentalsFromSina(stockCode);

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("data", fundamentals);
        return ResponseEntity.ok(result);
    }
}
