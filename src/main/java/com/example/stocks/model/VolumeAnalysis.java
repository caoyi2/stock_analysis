package com.example.stocks.model;

/**
 * 成交量分析结果
 */
public class VolumeAnalysis {
    private double obv;              // OBV值
    private double obvMa5;           // OBV 5日均线
    private boolean obvRising;       // OBV是否上升趋势
    private double volumeRatio;      // 量比
    private double avgVolume5;       // 5日均量
    private String volumeInterpretation; // 量能解读

    public VolumeAnalysis() {}

    public double getObv() { return obv; }
    public void setObv(double obv) { this.obv = obv; }

    public double getObvMa5() { return obvMa5; }
    public void setObvMa5(double obvMa5) { this.obvMa5 = obvMa5; }

    public boolean isObvRising() { return obvRising; }
    public void setObvRising(boolean obvRising) { this.obvRising = obvRising; }

    public double getVolumeRatio() { return volumeRatio; }
    public void setVolumeRatio(double volumeRatio) { this.volumeRatio = volumeRatio; }

    public double getAvgVolume5() { return avgVolume5; }
    public void setAvgVolume5(double avgVolume5) { this.avgVolume5 = avgVolume5; }

    public String getVolumeInterpretation() { return volumeInterpretation; }
    public void setVolumeInterpretation(String volumeInterpretation) { this.volumeInterpretation = volumeInterpretation; }
}
