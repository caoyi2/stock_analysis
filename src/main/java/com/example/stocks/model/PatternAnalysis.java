package com.example.stocks.model;

import java.util.List;

/**
 * K线形态识别结果
 */
public class PatternAnalysis {
    private List<String> detectedPatterns;  // 识别到的形态列表
    private boolean hasHeadAndShoulders;    // 头肩顶/底
    private boolean hasDoubleTop;           // 双顶
    private boolean hasDoubleBottom;        // 双底
    private boolean hasTriangle;            // 三角形
    private boolean hasFlag;                // 旗形
    private String signal;                  // 信号汇总

    public PatternAnalysis() {}

    public List<String> getDetectedPatterns() { return detectedPatterns; }
    public void setDetectedPatterns(List<String> detectedPatterns) { this.detectedPatterns = detectedPatterns; }

    public boolean isHasHeadAndShoulders() { return hasHeadAndShoulders; }
    public void setHasHeadAndShoulders(boolean hasHeadAndShoulders) { this.hasHeadAndShoulders = hasHeadAndShoulders; }

    public boolean isHasDoubleTop() { return hasDoubleTop; }
    public void setHasDoubleTop(boolean hasDoubleTop) { this.hasDoubleTop = hasDoubleTop; }

    public boolean isHasDoubleBottom() { return hasDoubleBottom; }
    public void setHasDoubleBottom(boolean hasDoubleBottom) { this.hasDoubleBottom = hasDoubleBottom; }

    public boolean isHasTriangle() { return hasTriangle; }
    public void setHasTriangle(boolean hasTriangle) { this.hasTriangle = hasTriangle; }

    public boolean isHasFlag() { return hasFlag; }
    public void setHasFlag(boolean hasFlag) { this.hasFlag = hasFlag; }

    public String getSignal() { return signal; }
    public void setSignal(String signal) { this.signal = signal; }
}
