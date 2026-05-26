// 全局组件

// K线图组件
const KLineChart = {
    props: ['chartData'],
    template: `
        <div class="card">
            <div class="card-title">K线图</div>
            <div ref="chartRef" class="chart-container"></div>
        </div>
    `,
    mounted() {
        this.$nextTick(() => this.renderChart());
    },
    watch: {
        chartData: { deep: true, handler() { this.$nextTick(() => this.renderChart()); } }
    },
    methods: {
        renderChart() {
            if (!this.chartData || !this.chartData.dates) return;
            const chart = echarts.init(this.$refs.chartRef);
            const d = this.chartData;

            // 构建K线数据 [open, close, low, high]
            const kData = [];
            for (let i = 0; i < d.dates.length; i++) {
                kData.push([d.opens[i], d.closes[i], d.lows[i], d.highs[i]]);
            }

            const option = {
                tooltip: {
                    trigger: 'axis',
                    axisPointer: { type: 'cross' }
                },
                grid: [
                    { left: '8%', right: '8%', top: '8%', height: '55%' },
                    { left: '8%', right: '8%', top: '72%', height: '20%' }
                ],
                xAxis: [
                    {
                        type: 'category',
                        data: d.dates,
                        axisLine: { onZero: false },
                        axisLabel: { showMinLabel: true, showMaxLabel: true, fontSize: 10 },
                        gridIndex: 0,
                        boundaryGap: true
                    },
                    {
                        type: 'category',
                        data: d.dates,
                        axisLabel: { show: false },
                        gridIndex: 1,
                        boundaryGap: true
                    }
                ],
                yAxis: [
                    { scale: true, gridIndex: 0, splitArea: { show: true } },
                    { scale: true, gridIndex: 1, splitNumber: 2, axisLabel: { show: true } }
                ],
                series: [
                    {
                        name: 'K线',
                        type: 'candlestick',
                        data: kData,
                        xAxisIndex: 0,
                        yAxisIndex: 0,
                        itemStyle: {
                            color: '#ee0a24',
                            color0: '#07c160',
                            borderColor: '#ee0a24',
                            borderColor0: '#07c160'
                        }
                    },
                    // MA5
                    ...(d.ma5 ? [{
                        name: 'MA5', type: 'line', data: d.ma5,
                        xAxisIndex: 0, yAxisIndex: 0,
                        smooth: true, symbol: 'none', lineStyle: { width: 1, color: '#ff8f1f' }
                    }] : []),
                    // MA10
                    ...(d.ma10 ? [{
                        name: 'MA10', type: 'line', data: d.ma10,
                        xAxisIndex: 0, yAxisIndex: 0,
                        smooth: true, symbol: 'none', lineStyle: { width: 1, color: '#1989fa' }
                    }] : []),
                    // MA20
                    ...(d.ma20 ? [{
                        name: 'MA20', type: 'line', data: d.ma20,
                        xAxisIndex: 0, yAxisIndex: 0,
                        smooth: true, symbol: 'none', lineStyle: { width: 1, color: '#8a2be2' }
                    }] : []),
                    // 成交量
                    {
                        name: '成交量',
                        type: 'bar',
                        data: d.volumes ? d.volumes.map((v, i) => ({
                            value: v,
                            itemStyle: {
                                color: i > 0 && d.closes[i] >= d.closes[i - 1] ? '#ee0a24' : '#07c160',
                                opacity: 0.4
                            }
                        })) : [],
                        xAxisIndex: 1,
                        yAxisIndex: 1
                    }
                ]
            };

            chart.setOption(option);
            window.addEventListener('resize', () => chart.resize());
            this._chart = chart;
        }
    },
    beforeUnmount() {
        if (this._chart) this._chart.dispose();
    }
};

// MACD指标图
const MacdChart = {
    props: ['chartData'],
    template: `
        <div class="card">
            <div class="card-title">MACD</div>
            <div ref="chartRef" class="chart-container-sm"></div>
        </div>
    `,
    mounted() { this.$nextTick(() => this.render()); },
    watch: { chartData: { deep: true, handler() { this.$nextTick(() => this.render()); } } },
    methods: {
        render() {
            if (!this.chartData || !this.chartData.macdDif) return;
            const chart = echarts.init(this.$refs.chartRef);
            const d = this.chartData;
            const dates = d.dates;

            chart.setOption({
                tooltip: { trigger: 'axis' },
                grid: { left: '8%', right: '8%', top: '10%', bottom: '10%' },
                xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 10 } },
                yAxis: { scale: true, splitArea: { show: true } },
                series: [
                    {
                        name: 'DIF', type: 'line', data: d.macdDif,
                        smooth: true, symbol: 'none', lineStyle: { width: 1.5, color: '#1989fa' }
                    },
                    {
                        name: 'DEA', type: 'line', data: d.macdDea,
                        smooth: true, symbol: 'none', lineStyle: { width: 1.5, color: '#ff8f1f' }
                    },
                    {
                        name: '柱状图', type: 'bar',
                        data: d.macdHistogram.map(v => ({
                            value: v,
                            itemStyle: { color: v >= 0 ? '#ee0a24' : '#07c160', opacity: 0.6 }
                        }))
                    }
                ]
            });
            this._chart = chart;
        }
    },
    beforeUnmount() { if (this._chart) this._chart.dispose(); }
};

// RSI指标图
const RsiChart = {
    props: ['chartData'],
    template: `
        <div class="card">
            <div class="card-title">RSI (14)</div>
            <div ref="chartRef" class="chart-container-sm"></div>
        </div>
    `,
    mounted() { this.$nextTick(() => this.render()); },
    watch: { chartData: { deep: true, handler() { this.$nextTick(() => this.render()); } } },
    methods: {
        render() {
            if (!this.chartData || !this.chartData.rsi) return;
            const chart = echarts.init(this.$refs.chartRef);
            chart.setOption({
                tooltip: { trigger: 'axis' },
                grid: { left: '8%', right: '8%', top: '10%', bottom: '10%' },
                xAxis: { type: 'category', data: this.chartData.dates, axisLabel: { fontSize: 10 } },
                yAxis: { min: 0, max: 100, splitArea: { show: true }, axisLabel: { fontSize: 10 } },
                visualMap: {
                    show: false, dimension: 0,
                    pieces: [
                        { lte: 30, color: '#07c160' },
                        { gt: 30, lt: 70, color: '#999' },
                        { gte: 70, color: '#ee0a24' }
                    ]
                },
                series: [{
                    name: 'RSI', type: 'line', data: this.chartData.rsi,
                    smooth: true, symbol: 'none', lineStyle: { width: 1.5, color: '#8a2be2' },
                    areaStyle: { opacity: 0.1 },
                    markLine: {
                        data: [
                            { yAxis: 70, label: { formatter: '超买 70' }, lineStyle: { color: '#ee0a24', type: 'dashed' } },
                            { yAxis: 30, label: { formatter: '超卖 30' }, lineStyle: { color: '#07c160', type: 'dashed' } },
                            { yAxis: 50, label: { formatter: '50' }, lineStyle: { color: '#999', type: 'dashed' } }
                        ]
                    }
                }]
            });
            this._chart = chart;
        }
    },
    beforeUnmount() { if (this._chart) this._chart.dispose(); }
};

// KDJ指标图
const KdjChart = {
    props: ['chartData'],
    template: `
        <div class="card">
            <div class="card-title">KDJ</div>
            <div ref="chartRef" class="chart-container-sm"></div>
        </div>
    `,
    mounted() { this.$nextTick(() => this.render()); },
    watch: { chartData: { deep: true, handler() { this.$nextTick(() => this.render()); } } },
    methods: {
        render() {
            if (!this.chartData || !this.chartData.kdjK) return;
            const chart = echarts.init(this.$refs.chartRef);
            chart.setOption({
                tooltip: { trigger: 'axis' },
                grid: { left: '8%', right: '8%', top: '10%', bottom: '10%' },
                xAxis: { type: 'category', data: this.chartData.dates, axisLabel: { fontSize: 10 } },
                yAxis: { min: 0, max: 100, scale: false, splitArea: { show: true } },
                series: [
                    { name: 'K', type: 'line', data: this.chartData.kdjK, smooth: true, symbol: 'none', lineStyle: { width: 1.5, color: '#1989fa' } },
                    { name: 'D', type: 'line', data: this.chartData.kdjD, smooth: true, symbol: 'none', lineStyle: { width: 1.5, color: '#ff8f1f' } },
                    { name: 'J', type: 'line', data: this.chartData.kdjJ, smooth: true, symbol: 'none', lineStyle: { width: 1, color: '#8a2be2', type: 'dashed' } },
                ].concat([
                    { type: 'line', markLine: { silent: true, data: [
                        { yAxis: 80, label: { formatter: '超买 80' }, lineStyle: { color: '#ee0a24', type: 'dashed' } },
                        { yAxis: 20, label: { formatter: '超卖 20' }, lineStyle: { color: '#07c160', type: 'dashed' } }
                    ]}, data: [] }
                ])
            });
            this._chart = chart;
        }
    },
    beforeUnmount() { if (this._chart) this._chart.dispose(); }
};
