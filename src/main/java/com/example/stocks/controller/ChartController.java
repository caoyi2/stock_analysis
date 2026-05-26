package com.example.stocks.controller;

import com.example.stocks.model.ChartData;
import com.example.stocks.service.ChartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 图表数据控制器
 *
 * 提供前端ECharts可以直接使用的数据格式。
 */
@RestController
@RequestMapping("/api/chart")
@CrossOrigin(origins = "*")
public class ChartController {

    @Autowired
    private ChartService chartService;

    /**
     * 获取K线+指标图表数据（ECharts格式）
     */
    @GetMapping("/{stockCode}")
    public ResponseEntity<Map<String, Object>> getChartData(
            @PathVariable String stockCode,
            @RequestParam(defaultValue = "500") int days) {

        Map<String, Object> result = new HashMap<>();
        ChartData chartData = chartService.getChartData(stockCode, days);

        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("stockName", chartData.getStockName());
        result.put("data", chartData);
        return ResponseEntity.ok(result);
    }
}
