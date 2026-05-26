package com.example.stocks.controller;

import com.example.stocks.model.BacktestResult;
import com.example.stocks.service.BacktestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 历史回测控制器
 */
@RestController
@RequestMapping("/api/backtest")
@CrossOrigin(origins = "*")
public class BacktestController {

    @Autowired
    private BacktestService backtestService;

    /**
     * 运行策略回测
     *
     * @param stockCode 股票代码
     * @param days      回测数据天数（默认500，约2年）
     */
    @GetMapping("/{stockCode}")
    public ResponseEntity<Map<String, Object>> runBacktest(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();
        BacktestResult backtestResult = backtestService.runBacktest(stockCode, days);

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("data", backtestResult);
        return ResponseEntity.ok(result);
    }
}
