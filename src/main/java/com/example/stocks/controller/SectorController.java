package com.example.stocks.controller;

import com.example.stocks.model.SectorAnalysis;
import com.example.stocks.service.SectorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 板块/行业分析控制器
 */
@RestController
@RequestMapping("/api/sector")
@CrossOrigin(origins = "*")
public class SectorController {

    @Autowired
    private SectorService sectorService;

    /**
     * 查询股票所属行业
     */
    @GetMapping("/{stockCode}")
    public ResponseEntity<Map<String, Object>> getSector(@PathVariable String stockCode) {
        Map<String, Object> result = new HashMap<>();
        String sector = sectorService.getSector(stockCode);
        result.put("success", true);
        result.put("stockCode", stockCode);
        result.put("sector", sector);
        return ResponseEntity.ok(result);
    }

    /**
     * 分析某个行业的整体表现
     */
    @GetMapping("/analysis/{sectorName}")
    public ResponseEntity<Map<String, Object>> analyzeSector(@PathVariable String sectorName) {
        Map<String, Object> result = new HashMap<>();
        SectorAnalysis analysis = sectorService.analyzeSector(sectorName);
        result.put("success", true);
        result.put("data", analysis);
        return ResponseEntity.ok(result);
    }

    /**
     * 判断两个股票是否同行业
     */
    @GetMapping("/compare")
    public ResponseEntity<Map<String, Object>> compareSector(
            @RequestParam String stockCode1,
            @RequestParam String stockCode2) {
        Map<String, Object> result = new HashMap<>();
        boolean same = sectorService.isSameSector(stockCode1, stockCode2);
        String sector1 = sectorService.getSector(stockCode1);
        String sector2 = sectorService.getSector(stockCode2);

        result.put("success", true);
        result.put("stockCode1", stockCode1);
        result.put("sector1", sector1);
        result.put("stockCode2", stockCode2);
        result.put("sector2", sector2);
        result.put("sameSector", same);
        return ResponseEntity.ok(result);
    }
}
