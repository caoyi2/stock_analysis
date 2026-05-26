// ============ 首页 ============
const HomePage = {
    template: `
        <div>
            <!-- 搜索栏 -->
            <div class="search-bar">
                <van-search v-model="searchCode" placeholder="输入股票代码，如 600519"
                    @search="goToStock" @clear="searchCode = ''"
                    :left-icon="''">
                    <template #action>
                        <van-button type="primary" size="small" @click="goToStock" round>分析</van-button>
                    </template>
                </van-search>
            </div>

            <!-- 大盘分析卡片 -->
            <div v-if="marketLoading" class="loading"><van-loading /> 加载大盘数据...</div>

            <div v-else-if="marketError" class="card" style="text-align:center;color:#999;">
                <van-icon name="info-o" /> 大盘数据加载失败
            </div>

            <div v-else class="market-card">
                <!-- 头部：标题 + 刷新按钮 -->
                <div class="market-header">
                    <div class="market-title-row">
                        <span class="market-title">📊 大盘分析</span>
                        <span class="market-time">{{ marketTime }}</span>
                    </div>
                    <van-button icon="replay" size="small" plain type="primary" @click="refreshMarket" :loading="marketRefreshing" round>刷新</van-button>
                </div>

                <!-- 三大指数快照 -->
                <div class="index-row">
                    <div v-for="idx in indexDataList" :key="idx.code" class="index-item" @click="goToStockDetail(idx.code)">
                        <div class="index-name">{{ idx.name }}</div>
                        <div class="index-price" :class="priceColor(idx.change)">{{ idx.price }}</div>
                        <div class="index-change" :class="priceColor(idx.change)">{{ idx.change }}</div>
                        <div class="index-ma">{{ idx.maArrangement }}</div>
                    </div>
                </div>

                <!-- AI整体判断 -->
                <div v-if="overallAssessment" class="market-ai-section" @click="showAllDetail = !showAllDetail">
                    <div class="ai-label">DeepSeek AI 判断</div>
                    <div class="ai-summary">{{ overallAssessment }}</div>
                    <div class="ai-expand">{{ showAllDetail ? '收起详情 ▲' : '展开完整分析 ▼' }}</div>
                </div>

                <!-- AI完整详情 -->
                <div v-if="showAllDetail" class="market-detail">
                    <div class="detail-section">
                        <div class="detail-label">短期走势</div>
                        <div class="detail-text">{{ shortTermTrend }}</div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">中期走势</div>
                        <div class="detail-text">{{ mediumTermTrend }}</div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">关键支撑</div>
                        <div class="detail-text">{{ keySupport }}</div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">关键阻力</div>
                        <div class="detail-text">{{ keyResistance }}</div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">量能分析</div>
                        <div class="detail-text">{{ volumeAnalysis }}</div>
                    </div>
                    <div class="detail-section">
                        <div class="detail-label">分化与共振</div>
                        <div class="detail-text">{{ divergence }}</div>
                    </div>
                    <div class="detail-section detail-risk">
                        <div class="detail-label">风险提示</div>
                        <div class="detail-text">{{ riskWarning }}</div>
                    </div>
                    <div class="detail-section detail-strategy">
                        <div class="detail-label">操作策略</div>
                        <div class="detail-text">{{ tradingStrategy }}</div>
                    </div>
                </div>
            </div>

            <!-- 自选股列表 -->
            <div v-if="watchlist.length > 0">
                <div class="watchlist-header">
                    <span class="watchlist-title">我的自选 ({{ watchlist.length }})</span>
                    <van-button icon="replay" size="small" plain type="primary" @click="refreshAll" :loading="refreshing">刷新</van-button>
                </div>
                <div v-for="s in watchlist" :key="s.stockCode" class="stock-item" @click="goToStockDetail(s.stockCode)">
                    <div class="stock-info">
                        <span class="stock-name">{{ s.stockName || s.stockCode }}</span>
                        <span class="stock-code">{{ s.stockCode }}</span>
                        <van-tag v-if="s._signal" :type="s._signalType" size="small" style="margin-left:6px;">{{ s._signal }}</van-tag>
                    </div>
                    <div class="stock-price">
                        <div class="price" :style="{ color: s._change >= 0 ? '#ee0a24' : '#07c160' }">
                            {{ s._price ? s._price.toFixed(2) : '--' }}
                        </div>
                        <div class="change" :style="{ color: s._change >= 0 ? '#ee0a24' : '#07c160' }">
                            {{ s._change >= 0 ? '+' : '' }}{{ s._change ? s._change.toFixed(2) + '%' : '' }}
                        </div>
                    </div>
                </div>
            </div>

            <!-- 空自选 -->
            <div v-else-if="!marketLoading" class="empty-state">
                <van-icon name="star-o" /> <p>还没有自选股</p>
                <p style="font-size:12px; color:#ccc;">在上方输入股票代码开始分析</p>
            </div>
        </div>
    `,
    data() {
        return {
            searchCode: '',
            watchlist: [],
            loading: true,
            refreshing: false,
            // 大盘数据
            marketLoading: true,
            marketError: false,
            marketRefreshing: false,
            marketTime: '',
            indexDataList: [],
            overallAssessment: '',
            keySupport: '',
            keyResistance: '',
            volumeAnalysis: '',
            divergence: '',
            shortTermTrend: '',
            mediumTermTrend: '',
            riskWarning: '',
            tradingStrategy: '',
            showAllDetail: false
        };
    },
    mounted() {
        this.loadMarketData();
        this.loadWatchlist();
    },
    methods: {
        // ===== 大盘 =====
        async loadMarketData() {
            this.marketLoading = true;
            this.marketError = false;
            try {
                const res = await API.getMarketAnalysis();
                if (res.success && res.analysis) {
                    this.applyMarketData(res.analysis);
                } else {
                    this.marketError = true;
                }
            } catch (e) {
                console.error(e);
                this.marketError = true;
            }
            this.marketLoading = false;
        },
        async refreshMarket() {
            this.marketRefreshing = true;
            try {
                const res = await API.refreshMarketAnalysis('首页刷新');
                if (res.success && res.analysis) {
                    this.applyMarketData(res.analysis);
                }
            } catch (e) { console.error(e); }
            this.marketRefreshing = false;
        },
        applyMarketData(d) {
            this.marketTime = d.analysisTime || '';
            this.indexDataList = d.indexDataList || [];
            this.overallAssessment = d.overallAssessment || '';
            this.keySupport = d.keySupport || '';
            this.keyResistance = d.keyResistance || '';
            this.volumeAnalysis = d.volumeAnalysis || '';
            this.divergence = d.divergence || '';
            this.shortTermTrend = d.shortTermTrend || '';
            this.mediumTermTrend = d.mediumTermTrend || '';
            this.riskWarning = d.riskWarning || '';
            this.tradingStrategy = d.tradingStrategy || '';
        },
        priceColor(change) {
            if (!change) return '';
            const v = parseFloat(change);
            if (isNaN(v)) return '';
            return v >= 0 ? 'up' : 'down';
        },

        // ===== 自选股 =====
        async loadWatchlist() {
            this.loading = true;
            try {
                const res = await API.getWatchlist();
                if (res.success) {
                    this.watchlist = res.data || [];
                    this.refreshSignals();
                }
            } catch (e) { console.error(e); }
            this.loading = false;
        },
        async refreshSignals() {
            if (this.watchlist.length === 0) return;
            const codes = this.watchlist.map(s => s.stockCode).join(',');
            try {
                const res = await API.batchAnalyze(codes, 60);
                if (res.success && res.results) {
                    res.results.forEach(r => {
                        const item = this.watchlist.find(s => s.stockCode === r.stockCode);
                        if (!item || r.error) return;
                        if (r.analysis && r.analysis.dailyIndicators) {
                            item._price = r.currentPrice;
                            const ind = r.analysis.dailyIndicators;
                            let buyCount = 0, sellCount = 0;
                            if (ind.ma5 > ind.ma10) buyCount++; else sellCount++;
                            if (ind.macd > ind.signal) buyCount++; else sellCount++;
                            if (ind.rsi > 50) buyCount++; else sellCount++;
                            if (ind.kdjK > ind.kdjD) buyCount++; else sellCount++;
                            const net = buyCount - sellCount;
                            if (net >= 2) { item._signal = '偏多'; item._signalType = 'danger'; }
                            else if (net <= -2) { item._signal = '偏空'; item._signalType = 'success'; }
                            else { item._signal = '中性'; item._signalType = 'warning'; }
                            if (r.analysis.dailyData && r.analysis.dailyData.length > 1) {
                                const data = r.analysis.dailyData;
                                const last = data[data.length - 1];
                                const prev = data[data.length - 2];
                                item._change = (last.close - prev.close) / prev.close * 100;
                            }
                        }
                    });
                }
            } catch (e) { console.error(e); }
        },
        async refreshAll() {
            this.refreshing = true;
            await this.loadWatchlist();
            this.refreshing = false;
        },
        goToStock() {
            const code = this.searchCode.trim();
            if (code) this.$router.push(`/stock/${code}`);
        },
        goToStockDetail(code) {
            this.$router.push(`/stock/${code}`);
        }
    }
};

// ============ 股票详情页 ============
const StockDetailPage = {
    components: { KLineChart, MacdChart, RsiChart, KdjChart },
    template: `
        <div v-if="!ready" class="loading"><van-loading /> 加载中...</div>

        <div v-else>
            <!-- 头部 -->
           <div class="detail-header" style="margin:0;">
    <div style="display:flex; justify-content:space-between; align-items:center;">
        <div>
            <span class="name">{{ stockName }}</span>
            <span class="code">{{ stockCode }}</span>
        </div>
        <van-button icon="replay" size="small" round plain @click="refreshData" :loading="refreshing">
            刷新
        </van-button>
    </div>
    <div class="price-row">
        <span class="price">{{ currentPrice.toFixed(2) }}</span>
        <span class="change">{{ changeText }}</span>
    </div>
</div>
            <!-- 操作按钮 -->
            <div class="action-buttons">
                <div class="button-group primary-actions">
                    <van-button :type="watched ? 'default' : 'primary'" size="small" icon="star-o" @click="toggleWatchlist" round>
                        {{ watched ? '已自选' : '加自选' }}
                    </van-button>
                    <van-button type="success" size="small" icon="aim" @click="aiProvider = 'gemini'; loadAi()" :loading="aiLoading && aiProvider === 'gemini'" round>
                        Gemini AI
                    </van-button>
                    <van-button type="info" size="small" icon="chat-o" @click="aiProvider = 'deepseek'; loadAi()" :loading="aiLoading && aiProvider === 'deepseek'" round>
                        DeepSeek AI
                    </van-button>
                </div>
                
                <!-- 深度分析入口 -->
                <div class="button-group secondary-actions" style="margin-top:8px;">
                    <van-button size="small" icon="gold-coin-o" plain type="warning" @click="$router.push('/fund-flow/' + stockCode)" round>
                        资金流向
                    </van-button>
                    <van-button size="small" icon="medal-o" plain type="primary" @click="$router.push('/control/' + stockCode)" round>
                        控盘分析
                    </van-button>
                    <van-button size="small" icon="chart-trending-o" plain type="success" @click="$router.push('/ma5-analysis/' + stockCode)" round>
                        MA5分析
                    </van-button>
                </div>
            </div>

            <!-- 基本面 -->
            <div class="card" v-if="fundamentals">
                <div class="card-title">基本面</div>
                <div class="indicator-row">
                    <div class="indicator-item"><div class="label">市盈率</div><div class="value">{{ fundamentals.pe > 0 ? fundamentals.pe.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">市净率</div><div class="value">{{ fundamentals.pb > 0 ? fundamentals.pb.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">总市值</div><div class="value">{{ formatMarketCap(fundamentals.marketCap) }}</div></div>
                    <div class="indicator-item"><div class="label">流通市值</div><div class="value">{{ formatMarketCap(fundamentals.circulatingCap) }}</div></div>
                </div>
            </div>

            <!-- AI分析 -->
            <div class="card" v-if="aiResult">
                <div class="card-title" style="display:flex; align-items:center; gap:8px;">
                    AI 分析
                    <van-tag :type="aiSentimentTag" size="small">{{ aiResult.sentiment }}</van-tag>
                </div>
                <div class="ai-box">
                    <div class="text">{{ aiResult.analysis }}</div>
                </div>
                <div v-if="aiResult.recommendation" style="margin-top:10px;">
                    <van-tag :type="recTag" size="medium">{{ aiResult.recommendation }}</van-tag>
                    <span v-if="aiResult.targetPrice" style="margin-left:8px; font-size:13px; color:#666;">目标: {{ aiResult.targetPrice }}</span>
                    <span v-if="aiResult.stopLoss" style="margin-left:8px; font-size:13px; color:#666;">止损: {{ aiResult.stopLoss }}</span>
                </div>
                <div v-if="aiResult.riskWarning" style="margin-top:8px; padding:8px; background:#fff3e0; border-radius:6px; font-size:12px; color:#e65100;">
                    ⚠ {{ aiResult.riskWarning }}
                </div>
            </div>

            <!-- 行业 -->
            <div class="card" v-if="sector">
                <div class="card-title">行业归属</div>
                <div style="display:flex; align-items:center; gap:8px;">
                    <van-tag type="primary">{{ sector.sector }}</van-tag>
                    <van-button size="mini" plain @click="$router.push('/sector?name=' + sector.sector)">查看行业分析</van-button>
                </div>
            </div>

            <!-- 技术指标 -->
            <div class="card" v-if="indicators">
                <div class="card-title">技术指标</div>
                <div class="indicator-row">
                    <div class="indicator-item"><div class="label">MA5</div><div class="value">{{ indicators.ma5 ? indicators.ma5.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">MA10</div><div class="value">{{ indicators.ma10 ? indicators.ma10.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">MA20</div><div class="value">{{ indicators.ma20 ? indicators.ma20.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">MA60</div><div class="value">{{ indicators.ma60 ? indicators.ma60.toFixed(2) : '--' }}</div></div>
                </div>
                <div class="indicator-row" style="margin-top:8px;">
                    <div class="indicator-item"><div class="label">RSI</div><div class="value" :class="rsiClass">{{ indicators.rsi ? indicators.rsi.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">MACD</div><div class="value" :class="macdClass">{{ indicators.macd ? indicators.macd.toFixed(4) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">KDJ-K</div><div class="value">{{ indicators.kdjK ? indicators.kdjK.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">KDJ-D</div><div class="value">{{ indicators.kdjD ? indicators.kdjD.toFixed(2) : '--' }}</div></div>
                </div>
            </div>

            <!-- 成交量分析 -->
            <div class="card" v-if="volume">
                <div class="card-title">成交量分析</div>
                <div class="indicator-row">
                    <div class="indicator-item"><div class="label">OBV</div><div class="value" style="font-size:12px;">{{ formatNum(volume.obv) }}</div></div>
                    <div class="indicator-item"><div class="label">量比</div><div class="value">{{ volume.volumeRatio ? volume.volumeRatio.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">OBV趋势</div><div class="value" :class="volume.obvRising ? 'up' : 'down'">{{ volume.obvRising ? '上升' : '下降' }}</div></div>
                    <div class="indicator-item"><div class="label">量能</div><div class="value" style="font-size:12px;">{{ volume.volumeInterpretation }}</div></div>
                </div>
            </div>

            <!-- 筹码分析 -->
            <div class="card" v-if="chip">
                <div class="card-title">筹码分布</div>
                <div class="indicator-row">
                    <div class="indicator-item"><div class="label">平均成本</div><div class="value">{{ chip.averageCost ? chip.averageCost.toFixed(2) : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">获利盘</div><div class="value" :class="chip.profitRatio > 0.5 ? 'up' : 'down'">{{ chip.profitRatio ? (chip.profitRatio * 100).toFixed(1) + '%' : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">集中度</div><div class="value">{{ chip.concentrationRatio ? (chip.concentrationRatio * 100).toFixed(1) + '%' : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">峰值价</div><div class="value">{{ chip.chipPeakPrice ? chip.chipPeakPrice.toFixed(2) : '--' }}</div></div>
                </div>
            </div>

            <!-- 形态识别 -->
            <div class="card" v-if="pattern && pattern.detectedPatterns && pattern.detectedPatterns.length > 0">
                <div class="card-title">形态识别</div>
                <div v-for="p in pattern.detectedPatterns" :key="p" style="padding:4px 0; font-size:13px;">
                    <van-icon name="flag-o" style="color:#1989fa; margin-right:6px;" />{{ p }}
                </div>
            </div>

            <!-- 背离检测 -->
            <div class="card" v-if="divergence && (divergence.hasTopDivergence || divergence.hasBottomDivergence)">
                <div class="card-title">背离检测</div>
                <div v-if="divergence.hasTopDivergence" style="padding:4px 0; font-size:13px; color:#ee0a24;">
                    <van-icon name="warning-o" style="margin-right:6px;" />顶背离（看跌信号）
                </div>
                <div v-if="divergence.hasBottomDivergence" style="padding:4px 0; font-size:13px; color:#07c160;">
                    <van-icon name="success" style="margin-right:6px;" />底背离（看涨信号）
                </div>
            </div>

            <!-- 共振信号 -->
            <div class="card" v-if="resonance">
                <div class="card-title">共振信号</div>
                <div style="display:flex; align-items:center; gap:12px; margin-bottom:8px;">
                    <van-tag :type="resonanceTag" size="medium">{{ resonance.overallSignal }}</van-tag>
                    <span style="font-size:13px; color:#999;">买入{{ resonance.buySignals }} / 卖出{{ resonance.sellSignals }}</span>
                </div>
                <div v-if="resonance.details" style="font-size:12px; color:#666; white-space:pre-line; max-height:200px; overflow-y:auto;">
                    {{ resonance.details }}
                </div>
            </div>

            <!-- 图表 -->
            <KLineChart :chartData="chartData" v-if="chartData" />
            <MacdChart :chartData="chartData" v-if="chartData" />
            <RsiChart :chartData="chartData" v-if="chartData" />
            <KdjChart :chartData="chartData" v-if="chartData" />
             <!--<div class="button-group secondary-actions">
                    <van-dropdown-menu active-color="#1989fa">
                        <van-dropdown-item title="外部平台">
                            <van-cell-group>
                                <van-cell title="同花顺 K线图" is-link @click="openExternal('ths_chart')" />
                                <van-cell title="同花顺 基本面F10" is-link @click="openExternal('ths_basic')" />
                                <van-cell title="新浪行情" is-link @click="openExternal('sina')" />
                                <van-cell title="腾讯行情" is-link @click="openExternal('tencent')" />
                            </van-cell-group>
                        </van-dropdown-item>
                    </van-dropdown-menu>
                </div>-->

            <div style="height:20px;"></div>
        </div>
    `,
    data() {
        return {
            stockCode: '',
            stockName: '',
            currentPrice: 0,
            ready: false,
            watched: false,
            indicators: null,
            volume: null,
            chip: null,
            pattern: null,
            divergence: null,
            resonance: null,
            sector: null,
            fundamentals: null,
            chartData: null,
            aiResult: null,
            aiLoading: false,
            aiProvider: 'gemini',
            refreshing: false,  //
            lastAiProvider: null
        };
    },
    computed: {
        changeText() {
            if (!this.indicators || !this.chartData) return '';
            const d = this.chartData;
            if (!d.closes || d.closes.length < 2) return '';
            const change = (d.closes[d.closes.length - 1] - d.closes[d.closes.length - 2]) / d.closes[d.closes.length - 2] * 100;
            return (change >= 0 ? '+' : '') + change.toFixed(2) + '%';
        },
        rsiClass() {
            if (!this.indicators || !this.indicators.rsi) return '';
            return this.indicators.rsi > 70 ? 'up' : this.indicators.rsi < 30 ? 'down' : '';
        },
        macdClass() {
            if (!this.indicators || !this.indicators.macd) return '';
            return this.indicators.macd > 0 ? 'up' : 'down';
        },
        aiSentimentTag() {
            if (!this.aiResult) return 'default';
            const s = this.aiResult.sentiment || '';
            if (s.includes('看涨')) return 'danger';
            if (s.includes('看跌')) return 'success';
            return 'warning';
        },
        recTag() {
            if (!this.aiResult) return 'default';
            const r = this.aiResult.recommendation || '';
            if (r.includes('买入')) return 'danger';
            if (r.includes('卖出')) return 'success';
            return 'warning';
        },
        resonanceTag() {
            if (!this.resonance) return 'default';
            const s = this.resonance.overallSignal || '';
            if (s.includes('强烈买入')) return 'danger';
            if (s.includes('买入')) return 'danger';
            if (s.includes('卖出')) return 'success';
            if (s.includes('强烈卖出')) return 'success';
            return 'warning';
        }
    },
    async mounted() {
        this.stockCode = this.$route.params.code;
        await this.loadAll();
    },
    methods: {
        async loadAll() {
            try {
                const [enhanced, fund, sectorRes, chart] = await Promise.all([
                    API.getEnhancedAnalysis(this.stockCode),
                    API.getFundamentals(this.stockCode),
                    API.getSector(this.stockCode),
                    API.getChartData(this.stockCode)
                ]);

                if (enhanced.success) {
                    this.stockName = enhanced.stockName;
                    this.currentPrice = enhanced.currentPrice || 0;
                    if (enhanced.traditionalAnalysis) {
                        this.indicators = enhanced.traditionalAnalysis.dailyIndicators;
                    }
                    this.volume = enhanced.volumeAnalysis;
                    this.chip = enhanced.chipDistribution;
                    this.pattern = enhanced.patternAnalysis;
                    this.divergence = enhanced.divergenceAnalysis;
                    this.resonance = enhanced.resonanceSignal;
                }

                if (fund.success) {
                    this.fundamentals = fund.data;
                }

                if (sectorRes.success) {
                    this.sector = sectorRes;
                }

                if (chart.success) {
                    this.chartData = chart.data;
                }

                // 检查是否自选
                const wl = await API.getWatchlist();
                if (wl.success) {
                    this.watched = (wl.data || []).some(s => s.stockCode === this.stockCode);
                }
            } catch (e) {
                console.error(e);
                vant.showToast('加载失败');
            }
            this.ready = true;
        },
        async refreshData() {
            this.refreshing = true;
            try {
                // 刷新基础数据（清除K线缓存）
                const res = await API.refreshStockDetail(this.stockCode);
                if (res.success) {
                    this.stockName = res.stockName;
                    this.currentPrice = res.currentPrice || 0;
                    if (res.traditionalAnalysis) {
                        this.indicators = res.traditionalAnalysis.dailyIndicators;
                    }
                    this.volume = res.volumeAnalysis;
                    this.chip = res.chipDistribution;
                    this.pattern = res.patternAnalysis;
                    this.divergence = res.divergenceAnalysis;
                    this.resonance = res.resonanceSignal;

                    // 重新加载图表数据
                    const chart = await API.getChartData(this.stockCode);
                    if (chart.success) {
                        this.chartData = chart.data;
                    }

                    // 如果之前加载过AI分析，也刷新AI分析
                    if (this.lastAiProvider && this.aiResult) {
                        try {
                            let aiRes;
                            if (this.lastAiProvider === 'deepseek') {
                                // DeepSeek需要特殊处理，调用专门的刷新接口
                                aiRes = await API.refreshDeepSeekAnalysis(this.stockCode);
                            } else {
                                // Gemini没有缓存，直接重新调用
                                aiRes = await API.getGeminiAnalysis(this.stockCode);
                            }

                            if (aiRes && aiRes.success) {
                                this.aiResult = aiRes.aiAnalysis;
                            }
                        } catch (aiError) {
                            console.error('刷新AI分析失败:', aiError);
                            // AI刷新失败不影响整体刷新
                        }
                    }

                    vant.showToast({
                        message: '刷新成功',
                        icon: 'success'
                    });
                } else {
                    vant.showToast({
                        message: res.message || '刷新失败',
                        icon: 'fail'
                    });
                }
            } catch (e) {
                console.error(e);
                vant.showToast({
                    message: '刷新异常',
                    icon: 'fail'
                });
            } finally {
                this.refreshing = false;
            }
        },
        openExternal(source) {
            let url = '';
            const market = this.stockCode.startsWith('6') ? 'sh' : 'sz';
            const fullCode = market + this.stockCode;

            if (source === 'sina') {
                url = `https://finance.sina.com.cn/realstock/company/${fullCode}/nc.shtml`;
            } else if (source === 'tencent') {
                url = `https://gu.qq.com/${fullCode}`;
            } else if (source === 'ths_chart') {
                // 同花顺个股行情/K线图页面
                url = `http://stockpage.10jqka.com.cn/${this.stockCode}/`;
            } else if (source === 'ths_basic') {
                // 同花顺 F10 基本面资料页
                url = `http://basic.10jqka.com.cn/${this.stockCode}/index.html`;
            }

            if (url) {
                window.open(url, '_blank');
            }
        },
        async toggleWatchlist() {
            try {
                if (this.watched) {
                    await API.removeWatchlist(this.stockCode);
                    this.watched = false;
                    vant.showToast('已移除');
                } else {
                    await API.addWatchlist(this.stockCode);
                    this.watched = true;
                    vant.showToast('已添加');
                }
            } catch (e) {
                console.error(e);
            }
        },
        async loadAi() {
            this.aiLoading = true;
            this.lastAiProvider = this.aiProvider;  // ← 新增：记录使用的AI提供商
            try {
                let res;
                if (this.aiProvider === 'gemini') {
                    res = await API.getGeminiAnalysis(this.stockCode);
                } else {
                    res = await API.getDeepSeekAnalysis(this.stockCode);
                }
                if (res.success) {
                    this.aiResult = res.aiAnalysis;
                } else {
                    vant.showToast(res.message || 'AI分析失败');
                }
            } catch (e) {
                console.error(e);
                vant.showToast('AI服务异常');
            }
            this.aiLoading = false;
        },
        formatMarketCap(val) {
            if (!val || val === 0) return '--';
            const yi = val / 100000000;
            return yi.toFixed(2) + '亿';
        },
        formatNum(val) {
            if (!val) return '0';
            return val >= 10000 ? (val / 10000).toFixed(1) + '万' : val.toFixed(0);
        }
    }
};

// ============ 条件选股页 ============
// ============ 条件选股页 ============
const ScreenerPage = {
    template: `
        <div style="padding:12px;">
            <div class="card">
                <div class="card-title">条件选股</div>
                <van-field v-model="stockCodes" label="股票池" placeholder="输入股票代码，逗号分隔" rows="3" autosize type="textarea" />
                <van-field v-model="selectedCondition" is-link readonly label="筛选条件" placeholder="请选择条件" @click="showPicker = true" />
                <van-popup v-model:show="showPicker" position="bottom">
                    <van-picker :columns="conditions" @confirm="onConfirm" @cancel="showPicker = false" title="选择条件" />
                </van-popup>
                <div style="padding:12px;">
                    <van-button type="primary" block @click="doScreen" :loading="screening">开始筛选</van-button>
                </div>
            </div>

            <div v-if="results.length > 0" class="card">
                <div class="card-title">筛选结果 ({{ results.length }}/{{ totalChecked }})</div>
                <div v-for="r in results" :key="r.stockCode" class="stock-item" @click="$router.push('/stock/' + r.stockCode)">
                    <div class="stock-info">
                        <span class="stock-name">{{ r.stockName || r.stockCode }}</span>
                        <span class="stock-code">{{ r.stockCode }}</span>
                    </div>
                    <div class="stock-price" style="text-align:right;">
                        <div class="price" :style="{ color: (r.changePercent || 0) >= 0 ? '#ee0a24' : '#07c160' }">
                            {{ r.currentPrice ? r.currentPrice.toFixed(2) : '--' }}
                        </div>
                        <div style="font-size:11px; color:#999; margin-top:2px;">{{ r.matchedCondition }}</div>
                    </div>
                </div>
            </div>
        </div>
    `,
    data() {
        return {
            stockCodes: '600519,000858,600036,601166,600030,000002,600276,300750,002594,000333',
            selectedCondition: '',
            selectedConditionName: '',
            conditions: [],
            conditionsMap: {},
            showPicker: false,
            screening: false,
            results: [],
            totalChecked: 0
        };
    },
    async mounted() {
        try {
            const res = await API.getScreenerConditions();
            if (res.success) {
                // ✅ 修改这里：第474行
                this.conditions = res.conditions.map(c => ({
                    text: c.desc,
                    value: c.name
                }));
                this.conditionsMap = {};
                res.conditions.forEach(c => { this.conditionsMap[c.desc] = c.name; });
            }
        } catch (e) { console.error(e); }
    },
    methods: {
        onConfirm({ selectedOptions }) {
            // ✅ 修改这里：第482行
            this.selectedCondition = selectedOptions[0].text;
            this.showPicker = false;
        },
        async doScreen() {
            if (!this.selectedCondition || !this.stockCodes.trim()) {
                vant.showToast('请填写完整信息');
                return;
            }
            this.screening = true;
            const conditionName = this.conditionsMap[this.selectedCondition] || this.selectedCondition;
            try {
                const res = await API.screenStocks(this.stockCodes.replace(/\s/g, ''), conditionName);
                if (res.success) {
                    this.results = res.results || [];
                    this.totalChecked = res.total || 0;
                } else {
                    vant.showToast(res.message || '筛选失败');
                }
            } catch (e) {
                console.error(e);
                vant.showToast('请求失败');
            }
            this.screening = false;
        }
    }
};


// ============ 行业板块页 ============
const SectorPage = {
    template: `
        <div style="padding:12px;">
            <div class="card">
                <div class="card-title">行业板块查询</div>
                <van-field v-model="sectorName" placeholder="输入行业名称，如 白酒、银行、半导体"
                    @keypress.enter="loadSector" />
                <div style="padding:0 0 12px; display:flex; flex-wrap:wrap; gap:6px;">
                    <van-tag v-for="s in hotSectors" :key="s" style="cursor:pointer;" plain
                        @click="sectorName = s; loadSector()">{{ s }}</van-tag>
                </div>
                <van-button type="primary" block @click="loadSector" :loading="loading">查询行业分析</van-button>
            </div>

            <div v-if="analysis" class="card">
                <div class="card-title">{{ analysis.sectorName }} 行业分析</div>
                <div class="indicator-row">
                    <div class="indicator-item"><div class="label">样本数</div><div class="value">{{ analysis.stockCount }}</div></div>
                    <div class="indicator-item"><div class="label">平均涨跌</div><div class="value" :class="(analysis.avgChangePercent || 0) >= 0 ? 'up' : 'down'">{{ analysis.avgChangePercent ? analysis.avgChangePercent.toFixed(2) + '%' : '--' }}</div></div>
                    <div class="indicator-item"><div class="label">上涨</div><div class="value up">{{ analysis.riseCount }}</div></div>
                    <div class="indicator-item"><div class="label">下跌</div><div class="value down">{{ analysis.fallCount }}</div></div>
                </div>
                <div v-if="analysis.analysis" style="margin-top:8px; padding:8px; background:#f8f9fc; border-radius:6px; font-size:12px; color:#666; white-space:pre-line;">
                    {{ analysis.analysis }}
                </div>
            </div>

            <div v-if="analysis && analysis.topStocks && analysis.topStocks.length > 0" class="card">
                <div class="card-title">领涨股</div>
                <div v-for="s in analysis.topStocks" :key="s.stockCode" class="stock-item" @click="$router.push('/stock/' + s.stockCode)">
                    <div class="stock-info">
                        <span class="stock-name">{{ s.stockName || s.stockCode }}</span>
                        <span class="stock-code">{{ s.stockCode }}</span>
                    </div>
                    <div class="stock-price">
                        <div class="price" :style="{ color: (s.changePercent || 0) >= 0 ? '#ee0a24' : '#07c160' }">
                            {{ s.currentPrice ? s.currentPrice.toFixed(2) : '--' }}
                        </div>
                        <div class="change" :style="{ color: (s.changePercent || 0) >= 0 ? '#ee0a24' : '#07c160' }">
                            {{ s.changePercent >= 0 ? '+' : '' }}{{ s.changePercent ? s.changePercent.toFixed(2) + '%' : '' }}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `,
    data() {
        return {
            sectorName: '',
            analysis: null,
            loading: false,
            hotSectors: ['白酒', '银行', '半导体', '新能源汽车', '医药', '证券', '房地产', '家电', '煤炭']
        };
    },
    mounted() {
        const name = this.$route.query.name;
        if (name) {
            this.sectorName = name;
            this.loadSector();
        }
    },
    methods: {
        async loadSector() {
            if (!this.sectorName.trim()) return;
            this.loading = true;
            try {
                const res = await API.getSectorAnalysis(this.sectorName);
                if (res.success) {
                    this.analysis = res.data;
                }
            } catch (e) { console.error(e); }
            this.loading = false;
        }
    }
};

// ============ 资金流向分析页 ============
const FundFlowPage = {
    template: `
        <div v-if="!ready" class="loading"><van-loading /> 加载中...</div>
        <div v-else style="padding:12px;">
            <!-- 头部 -->
            <div class="detail-header" style="margin:0;">
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <div>
                        <span class="name">{{ stockName }}</span>
                        <span class="code">{{ stockCode }}</span>
                    </div>
                    <van-button icon="replay" size="small" plain round @click="loadData" :loading="loading" style="color:#fff; border-color:rgba(255,255,255,0.5);">刷新</van-button>
                </div>
                <div class="price-row">
                    <span class="price">{{ currentPrice.toFixed(2) }}</span>
                </div>
            </div>

            <!-- 主力资金概览 -->
            <div class="card">
                <div class="card-title">主力资金概览</div>
                <div style="display:flex; align-items:center; gap:12px; margin-bottom:12px;">
                    <div :style="{
                        width: '64px', height: '64px', borderRadius: '50%',
                        display: 'flex', alignItems: 'center', justifyContent: 'center',
                        fontSize: '14px', fontWeight: 'bold', color: '#fff',
                        background: netFlowColor
                    }">
                        {{ mainForceStrength > 0 ? '流入' : '流出' }}
                    </div>
                    <div style="flex:1;">
                        <div style="font-size:20px; font-weight:bold; color:mainForceStrength >= 0 ? '#ee0a24' : '#07c160';">
                            {{ mainForceStrength >= 0 ? '+' : '' }}{{ (mainForceStrength * 100).toFixed(2) }}%
                        </div>
                        <div style="font-size:12px; color:#999;">主力资金强度 (净流入/总成交额)</div>
                    </div>
                </div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">净流入(估算)</div>
                        <div class="value" :style="{ color: mainForceNetFlow >= 0 ? '#ee0a24' : '#07c160' }">{{ formatMoney(mainForceNetFlow) }}</div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">大单占比</div>
                        <div class="value">{{ (largeOrderRatio * 100).toFixed(1) }}%</div>
                    </div>
                </div>
                <div style="margin-top:8px; padding:8px; background:#f8f9fc; border-radius:6px; font-size:12px; color:#666;">
                    {{ mainForceInterpretation }}
                </div>
            </div>

            <!-- N日累积 -->
            <div class="card">
                <div class="card-title">N日累积资金流</div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">5日累积</div>
                        <div class="value" :style="{ color: cumulativeNetFlow5 >= 0 ? '#ee0a24' : '#07c160' }">{{ formatMoney(cumulativeNetFlow5) }}</div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">10日累积</div>
                        <div class="value" :style="{ color: cumulativeNetFlow10 >= 0 ? '#ee0a24' : '#07c160' }">{{ formatMoney(cumulativeNetFlow10) }}</div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">20日累积</div>
                        <div class="value" :style="{ color: cumulativeNetFlow20 >= 0 ? '#ee0a24' : '#07c160' }">{{ formatMoney(cumulativeNetFlow20) }}</div>
                    </div>
                </div>
                <div style="margin-top:8px; font-size:12px; color:#999;">
                    <span>正值=净流入，负值=净流出</span>
                </div>
            </div>

            <!-- 资金趋势 -->
            <div class="card">
                <div class="card-title">资金趋势</div>
                <div style="padding:4px 0;">
                    <van-tag :type="fundTrendType" size="medium" style="margin-bottom:8px;">{{ fundTrendInterpretation }}</van-tag>
                </div>
                <!-- 简易资金条 -->
                <div style="margin-top:8px;">
                    <div v-for="(v, i) in last10Flow" :key="i" class="fund-bar-row">
                        <span style="font-size:10px; color:#999; width:50px;">T-{{ last10Flow.length - 1 - i }}</span>
                        <div class="fund-bar-track">
                            <div class="fund-bar-fill" :style="{
                                width: Math.abs(v) / maxAbsFlow * 100 + '%',
                                background: v >= 0 ? '#ee0a24' : '#07c160',
                                marginLeft: v >= 0 ? '50%' : (50 - Math.abs(v) / maxAbsFlow * 50) + '%'
                            }"></div>
                        </div>
                        <span style="font-size:10px; width:60px; text-align:right;" :style="{ color: v >= 0 ? '#ee0a24' : '#07c160' }">
                            {{ v >= 0 ? '+' : '' }}{{ (v / 10000).toFixed(0) }}万
                        </span>
                    </div>
                </div>
            </div>

            <!-- 大单分析 -->
            <div class="card">
                <div class="card-title">大单分析</div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">大单占比</div>
                        <div class="value">{{ (largeOrderRatio * 100).toFixed(1) }}%</div>
                    </div>
                </div>
                <div style="margin-top:8px; padding:8px; background:#f8f9fc; border-radius:6px; font-size:12px; color:#666;">
                    {{ largeOrderInterpretation }}
                </div>
            </div>

            <!-- 说明 -->
            <div style="padding:12px; text-align:center; font-size:11px; color:#ccc; line-height:1.6;">
                资金流向为基于K线数据的估算值<br>
                仅供参考，不构成投资建议
            </div>
        </div>
    `,
    data() {
        return {
            stockCode: '',
            stockName: '',
            currentPrice: 0,
            ready: false,
            loading: false,
            mainForceNetFlow: 0,
            mainForceStrength: 0,
            mainForceInterpretation: '',
            cumulativeNetFlow5: 0,
            cumulativeNetFlow10: 0,
            cumulativeNetFlow20: 0,
            largeOrderRatio: 0,
            largeOrderInterpretation: '',
            fundTrendInterpretation: '',
            dailyNetFlow: []
        };
    },
    computed: {
        netFlowColor() {
            return this.mainForceStrength >= 0 ? '#ee0a24' : '#07c160';
        },
        fundTrendType() {
            const t = this.fundTrendInterpretation;
            if (!t) return 'default';
            if (t.includes('流入') || t.includes('向好') || t.includes('企稳')) return 'danger';
            if (t.includes('流出') || t.includes('向淡') || t.includes('转弱')) return 'success';
            return 'warning';
        },
        last10Flow() {
            return this.dailyNetFlow.slice(-10);
        },
        maxAbsFlow() {
            const flows = this.last10Flow;
            if (flows.length === 0) return 1;
            const max = Math.max(...flows.map(v => Math.abs(v)));
            return max > 0 ? max : 1;
        }
    },
    async mounted() {
        this.stockCode = this.$route.params.code;
        await this.loadData();
    },
    methods: {
        async loadData() {
            this.loading = true;
            try {
                const res = await API.getFundFlowAnalysis(this.stockCode);
                if (res.success) {
                    this.stockName = res.stockName;
                    const mf = res.moneyFlow;
                    if (mf) {
                        this.mainForceNetFlow = mf.mainForceNetFlow || 0;
                        this.mainForceStrength = mf.mainForceStrength || 0;
                        this.mainForceInterpretation = mf.mainForceInterpretation || '';
                        this.cumulativeNetFlow5 = mf.cumulativeNetFlow5 || 0;
                        this.cumulativeNetFlow10 = mf.cumulativeNetFlow10 || 0;
                        this.cumulativeNetFlow20 = mf.cumulativeNetFlow20 || 0;
                        this.largeOrderRatio = mf.largeOrderRatio || 0;
                        this.largeOrderInterpretation = mf.largeOrderInterpretation || '';
                        this.fundTrendInterpretation = mf.fundTrendInterpretation || '';
                        this.dailyNetFlow = mf.dailyNetFlow || [];
                    }
                } else {
                    vant.showToast(res.message || '获取数据失败');
                }
            } catch (e) {
                console.error(e);
                vant.showToast('请求失败');
            }
            this.loading = false;
            this.ready = true;
        },
        formatMoney(val) {
            if (!val) return '0';
            const abs = Math.abs(val);
            if (abs >= 100000000) return (val / 100000000).toFixed(2) + '亿';
            if (abs >= 10000) return (val / 10000).toFixed(1) + '万';
            return val.toFixed(0);
        }
    }
};

// ============ 控盘分析页 ============
const ControlPage = {
    template: `
        <div v-if="!ready" class="loading"><van-loading /> 加载中...</div>
        <div v-else style="padding:12px;">
            <div class="detail-header" style="margin:0;">
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <div>
                        <span class="name">{{ stockName }}</span>
                        <span class="code">{{ stockCode }}</span>
                    </div>
                    <van-button icon="replay" size="small" plain round @click="loadData" :loading="loading" style="color:#fff; border-color:rgba(255,255,255,0.5);">刷新</van-button>
                </div>
                <div class="price-row">
                    <span class="price">{{ currentPrice.toFixed(2) }}</span>
                </div>
            </div>

            <!-- 控盘概览 -->
            <div class="card">
                <div class="card-title">控盘概览</div>
                <div class="control-meter">
                    <div class="meter-value" :style="{ color: controlLevelColor }">{{ controlLevel }}</div>
                    <div class="meter-bar">
                        <div class="meter-fill" :style="{ width: controlFactor * 100 + '%', background: controlLevelColor }"></div>
                    </div>
                    <div class="meter-labels">
                        <span>分散</span>
                        <span>轻度</span>
                        <span>中度</span>
                        <span>高度</span>
                    </div>
                </div>
                <div style="margin-top:8px; padding:8px; background:#f8f9fc; border-radius:6px; font-size:12px; color:#666;">
                    {{ controlInterpretation }}
                </div>
            </div>

            <!-- 筹码分析 -->
            <div class="card">
                <div class="card-title">筹码分析</div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">集中度</div>
                        <div class="value">{{ (chipConcentration * 100).toFixed(1) }}%</div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">集中趋势</div>
                        <div class="value" :style="{ color: concentrationTrend >= 1 ? '#ee0a24' : '#07c160' }">
                            {{ concentrationTrend >= 1 ? '趋集中' : '趋分散' }}
                        </div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">获利比例</div>
                        <div class="value" :style="{ color: profitRatio > 0.5 ? '#ee0a24' : '#07c160' }">
                            {{ (profitRatio * 100).toFixed(1) }}%
                        </div>
                    </div>
                </div>
            </div>

            <!-- 与成本偏离 -->
            <div class="card">
                <div class="card-title">价格与成本偏离</div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">平均成本</div>
                        <div class="value">{{ avgCost > 0 ? avgCost.toFixed(2) : '--' }}</div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">偏离率</div>
                        <div class="value" :style="{ color: deviationRate >= 0 ? '#ee0a24' : '#07c160' }">
                            {{ deviationRate >= 0 ? '+' : '' }}{{ deviationRate.toFixed(2) }}%
                        </div>
                    </div>
                </div>
                <div style="margin-top:8px; padding:8px; background:#f8f9fc; border-radius:6px; font-size:12px; color:#666;">
                    {{ deviationInterpretation }}
                </div>
            </div>

            <!-- 量价配合 -->
            <div class="card">
                <div class="card-title">量价配合</div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">配合度</div>
                        <div class="value" :style="{ color: volumePriceCorrelation > 0 ? '#ee0a24' : '#07c160' }">
                            {{ (volumePriceCorrelation * 100).toFixed(1) }}%
                        </div>
                    </div>
                </div>
                <div style="margin-top:8px; padding:8px; background:#f8f9fc; border-radius:6px; font-size:12px; color:#666;">
                    {{ volumePriceInterpretation }}
                </div>
            </div>

            <!-- 综合评估 -->
            <div class="card" style="border-left:3px solid #667eea;">
                <div class="card-title">综合评估</div>
                <div style="font-size:13px; line-height:1.8; color:#333; white-space:pre-line;">
                    {{ overallAssessment }}
                </div>
            </div>

            <div style="height:20px;"></div>
        </div>
    `,
    data() {
        return {
            stockCode: '',
            stockName: '',
            currentPrice: 0,
            ready: false,
            loading: false,
            controlFactor: 0,
            controlLevel: '',
            controlInterpretation: '',
            chipConcentration: 0,
            concentrationTrend: 1,
            profitRatio: 0,
            avgCost: 0,
            deviationRate: 0,
            deviationInterpretation: '',
            volumePriceCorrelation: 0,
            volumePriceInterpretation: '',
            overallAssessment: ''
        };
    },
    computed: {
        controlLevelColor() {
            const m = { '高度控盘': '#ee0a24', '中度控盘': '#ff8f1f', '轻度控盘': '#1989fa', '分散': '#07c160' };
            return m[this.controlLevel] || '#999';
        }
    },
    async mounted() {
        this.stockCode = this.$route.params.code;
        await this.loadData();
    },
    methods: {
        async loadData() {
            this.loading = true;
            try {
                const res = await API.getControlAnalysis(this.stockCode);
                if (res.success) {
                    this.stockName = res.stockName;
                    const chip = res.chipDistribution;
                    if (chip) {
                        this.chipConcentration = chip.concentrationRatio || 0;
                        this.profitRatio = chip.profitRatio || 0;
                        this.avgCost = chip.averageCost || 0;
                    }
                    const ca = res.controlAnalysis;
                    if (ca) {
                        this.controlFactor = ca.controlFactor || 0;
                        this.controlLevel = ca.controlLevel || '';
                        this.controlInterpretation = ca.controlInterpretation || '';
                        this.concentrationTrend = ca.concentrationTrend || 1;
                        this.deviationRate = ca.deviationRate || 0;
                        this.deviationInterpretation = ca.deviationInterpretation || '';
                        this.volumePriceCorrelation = ca.volumePriceCorrelation || 0;
                        this.volumePriceInterpretation = ca.volumePriceInterpretation || '';
                        this.overallAssessment = ca.overallAssessment || '';
                    }
                    try {
                        const info = await axios.get(`/api/stocks/data/${this.stockCode}`, { params: { days: 5 } });
                        if (info.data.success && info.data.data && info.data.data.length > 0) {
                            const d = info.data.data;
                            this.currentPrice = d[d.length - 1].close || 0;
                        }
                    } catch(e) {}
                } else {
                    vant.showToast(res.message || '获取数据失败');
                }
            } catch (e) {
                console.error(e);
                vant.showToast('请求失败');
            }
            this.loading = false;
            this.ready = true;
        }
    }
};

// ============ MA5分析页 ============
const MA5Page = {
    template: `
        <div v-if="!ready" class="loading"><van-loading /> 加载中...</div>
        <div v-else style="padding:12px;">
            <div class="detail-header" style="margin:0;">
                <div style="display:flex; justify-content:space-between; align-items:center;">
                    <div>
                        <span class="name">{{ stockName }}</span>
                        <span class="code">{{ stockCode }}</span>
                    </div>
                    <van-button icon="replay" size="small" plain round @click="loadData" :loading="loading" style="color:#fff; border-color:rgba(255,255,255,0.5);">刷新</van-button>
                </div>
                <div class="price-row">
                    <span class="price">{{ currentPrice.toFixed(2) }}</span>
                </div>
            </div>

            <!-- 综合信号 -->
            <div class="card">
                <div class="card-title">MA5 综合信号</div>
                <div class="signal-big" :style="{ background: signalColor, color: '#fff' }">{{ signalInterpretation }}</div>
                <div style="margin-top:8px;">
                    <div class="indicator-row">
                        <div class="indicator-item">
                            <div class="label">信号评分</div>
                            <div class="value" :style="{ color: signalColor }">{{ signalScore >= 0 ? '+' : '' }}{{ signalScore }}</div>
                        </div>
                        <div class="indicator-item">
                            <div class="label">趋势强度</div>
                            <div class="value" :style="{ color: trendStrengthColor }">{{ (trendStrength * 100).toFixed(0) }}%</div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- MA5斜率与趋势 -->
            <div class="card">
                <div class="card-title">MA5斜率与趋势</div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">MA5斜率</div>
                        <div class="value" :style="{ color: ma5Slope >= 0 ? '#ee0a24' : '#07c160' }">{{ ma5Slope >= 0 ? '+' : '' }}{{ ma5Slope.toFixed(4) }}</div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">趋势方向</div>
                        <div class="value" :style="{ color: ma5Slope >= 0 ? '#ee0a24' : '#07c160' }">{{ ma5Slope >= 0 ? '向上' : '向下' }}</div>
                    </div>
                </div>
            </div>

            <!-- 偏离分析 -->
            <div class="card">
                <div class="card-title">偏离分析</div>
                <div class="indicator-row">
                    <div class="indicator-item">
                        <div class="label">价格偏离MA5</div>
                        <div class="value" :style="{ color: priceDeviationRate >= 0 ? '#ee0a24' : '#07c160' }">{{ priceDeviationRate >= 0 ? '+' : '' }}{{ priceDeviationRate.toFixed(2) }}%</div>
                    </div>
                    <div class="indicator-item">
                        <div class="label">MA5-MA10乖离</div>
                        <div class="value" :style="{ color: maGapRate >= 0 ? '#ee0a24' : '#07c160' }">{{ maGapRate >= 0 ? '+' : '' }}{{ maGapRate.toFixed(2) }}%</div>
                    </div>
                </div>
                <div style="margin-top:8px;">
                    <div style="display:flex; gap:4px; font-size:12px;">
                        <van-tag v-if="priceDeviationRate > 3" type="warning">超买偏离</van-tag>
                        <van-tag v-else-if="priceDeviationRate < -3" type="primary">超卖偏离</van-tag>
                        <van-tag v-else type="default">正常范围</van-tag>
                        <van-tag v-if="maGapRate > 2" type="danger">短期强势</van-tag>
                        <van-tag v-else-if="maGapRate < -2" type="success">短期弱势</van-tag>
                    </div>
                </div>
            </div>

            <!-- 金叉死叉 -->
            <div class="card">
                <div class="card-title">交叉信号</div>
                <div v-if="goldenCross" style="padding:12px; background:linear-gradient(135deg,#fff5f5,#ffe8e8); border-radius:8px; text-align:center;">
                    <van-icon name="up" style="font-size:24px; color:#ee0a24;" />
                    <div style="font-size:16px; font-weight:bold; color:#ee0a24; margin:4px 0;">金叉信号</div>
                    <div style="font-size:12px; color:#999;">MA5上穿MA10 ({{ crossDays }}天前)</div>
                    <div v-if="crossConfidence > 0" style="margin-top:4px;">
                        <van-tag type="danger">置信度 {{ (crossConfidence * 100).toFixed(0) }}%</van-tag>
                    </div>
                </div>
                <div v-else-if="deathCross" style="padding:12px; background:linear-gradient(135deg,#f0fff4,#e8ffee); border-radius:8px; text-align:center;">
                    <van-icon name="down" style="font-size:24px; color:#07c160;" />
                    <div style="font-size:16px; font-weight:bold; color:#07c160; margin:4px 0;">死叉信号</div>
                    <div style="font-size:12px; color:#999;">MA5下穿MA10 ({{ crossDays }}天前)</div>
                    <div v-if="crossConfidence > 0" style="margin-top:4px;">
                        <van-tag type="success">置信度 {{ (crossConfidence * 100).toFixed(0) }}%</van-tag>
                    </div>
                </div>
                <div v-else style="padding:12px; text-align:center; color:#999; font-size:13px;">
                    <van-icon name="pause-circle-o" style="font-size:20px; margin-bottom:4px; display:block;" />
                    近5日无金叉/死叉信号
                </div>
            </div>

            <!-- 支撑压力 -->
            <div class="card">
                <div class="card-title">支撑与压力</div>
                <div v-if="supportTest" style="padding:8px; background:#f0f9ff; border-radius:6px;">
                    <van-icon name="success" style="color:#1989fa; margin-right:6px;" />
                    <span style="font-size:13px;">{{ supportResistanceInterpretation }}</span>
                </div>
                <div v-else-if="resistanceTest" style="padding:8px; background:#fff5f5; border-radius:6px;">
                    <van-icon name="warning-o" style="color:#ee0a24; margin-right:6px;" />
                    <span style="font-size:13px;">{{ supportResistanceInterpretation }}</span>
                </div>
                <div v-else style="padding:8px 0; font-size:12px; color:#999;">
                    {{ supportResistanceInterpretation }}
                </div>
            </div>

            <div class="card">
                <div class="card-title">MA5走势</div>
                <div ref="ma5Chart" style="height:160px;"></div>
            </div>

            <div style="height:20px;"></div>
        </div>
    `,
    data() {
        return {
            stockCode: '',
            stockName: '',
            currentPrice: 0,
            ready: false,
            loading: false,
            ma5Slope: 0,
            priceDeviationRate: 0,
            maGapRate: 0,
            signalScore: 0,
            signalInterpretation: '',
            goldenCross: false,
            deathCross: false,
            crossDays: 0,
            crossConfidence: 0,
            supportTest: false,
            resistanceTest: false,
            supportResistanceInterpretation: '',
            trendStrength: 0,
            ma5Series: []
        };
    },
    computed: {
        signalColor() {
            if (this.signalScore >= 2) return '#ee0a24';
            if (this.signalScore >= 1) return '#ff8f1f';
            if (this.signalScore <= -2) return '#07c160';
            if (this.signalScore <= -1) return '#1989fa';
            return '#999';
        },
        trendStrengthColor() {
            const s = this.trendStrength;
            if (s > 0.3) return '#ee0a24';
            if (s < -0.3) return '#07c160';
            return '#ff8f1f';
        }
    },
    async mounted() {
        this.stockCode = this.$route.params.code;
        await this.loadData();
    },
    methods: {
        async loadData() {
            this.loading = true;
            try {
                const res = await API.getMA5Analysis(this.stockCode);
                if (res.success) {
                    this.stockName = res.stockName;
                    const ma = res.ma5Analysis;
                    if (ma) {
                        this.ma5Slope = ma.ma5Slope || 0;
                        this.priceDeviationRate = ma.priceDeviationRate || 0;
                        this.maGapRate = ma.maGapRate || 0;
                        this.signalScore = ma.signalScore || 0;
                        this.signalInterpretation = ma.signalInterpretation || '';
                        this.goldenCross = ma.goldenCross || false;
                        this.deathCross = ma.deathCross || false;
                        this.crossDays = ma.crossDays || 0;
                        this.crossConfidence = ma.crossConfidence || 0;
                        this.supportTest = ma.supportTest || false;
                        this.resistanceTest = ma.resistanceTest || false;
                        this.supportResistanceInterpretation = ma.supportResistanceInterpretation || '';
                        this.trendStrength = ma.trendStrength || 0;
                        this.ma5Series = ma.ma5Series || [];
                    }
                    try {
                        const info = await axios.get(`/api/stocks/data/${this.stockCode}`, { params: { days: 5 } });
                        if (info.data.success && info.data.data && info.data.data.length > 0) {
                            const d = info.data.data;
                            this.currentPrice = d[d.length - 1].close || 0;
                        }
                    } catch(e) {}
                } else {
                    vant.showToast(res.message || '获取数据失败');
                }
            } catch (e) {
                console.error(e);
                vant.showToast('请求失败');
            }
            this.loading = false;
            this.ready = true;
            this.$nextTick(() => this.renderMa5Chart());
        },
        renderMa5Chart() {
            if (!this.$refs.ma5Chart || this.ma5Series.length < 5) return;
            const chart = echarts.init(this.$refs.ma5Chart);
            const series = this.ma5Series.filter(v => v > 0);
            if (series.length < 5) return;
            chart.setOption({
                grid: { left: '3%', right: '3%', top: '5%', bottom: '5%' },
                xAxis: { type: 'category', show: false },
                yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#eee' } } },
                series: [{
                    type: 'line',
                    data: series,
                    smooth: true,
                    lineStyle: { color: '#ff8f1f', width: 2 },
                    areaStyle: {
                        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                            { offset: 0, color: 'rgba(255,143,31,0.3)' },
                            { offset: 1, color: 'rgba(255,143,31,0.02)' }
                        ])
                    },
                    symbol: 'none'
                }]
            });
        }
    }
};

// ============ 历史回测页 ============
const BacktestPage = {
    template: `
        <div style="padding:12px;">
            <div class="card">
                <div class="card-title">历史回测</div>
                <van-field v-model="stockCode" placeholder="输入股票代码，如 600519" label="股票代码" />
                <van-field v-model="days" label="回测天数" placeholder="默认500天" type="number" />
                <div style="padding:12px;">
                    <van-button type="primary" block @click="runBacktest" :loading="loading">运行回测</van-button>
                </div>
            </div>

            <div v-if="result && result.totalTrades > 0" class="card">
                <div class="card-title">{{ result.stockName || result.stockCode }} 回测报告</div>
                <div style="display:grid; grid-template-columns:1fr 1fr; gap:12px; padding:8px 0;">
                    <div class="backtest-stat">
                        <div class="number" :class="result.totalReturn >= 0 ? 'up' : 'down'">{{ result.totalReturn >= 0 ? '+' : '' }}{{ result.totalReturn.toFixed(2) }}%</div>
                        <div class="desc">策略总收益</div>
                    </div>
                    <div class="backtest-stat">
                        <div class="number" :class="result.buyHoldReturn >= 0 ? 'up' : 'down'">{{ result.buyHoldReturn >= 0 ? '+' : '' }}{{ result.buyHoldReturn.toFixed(2) }}%</div>
                        <div class="desc">买入持有</div>
                    </div>
                    <div class="backtest-stat">
                        <div class="number">{{ result.winRate.toFixed(1) }}%</div>
                        <div class="desc">胜率</div>
                    </div>
                    <div class="backtest-stat">
                        <div class="number down">{{ result.maxDrawdown.toFixed(2) }}%</div>
                        <div class="desc">最大回撤</div>
                    </div>
                    <div class="backtest-stat">
                        <div class="number">{{ result.totalTrades }}</div>
                        <div class="desc">交易次数</div>
                    </div>
                    <div class="backtest-stat">
                        <div class="number" :class="result.annualizedReturn >= 0 ? 'up' : 'down'">{{ result.annualizedReturn >= 0 ? '+' : '' }}{{ result.annualizedReturn.toFixed(2) }}%</div>
                        <div class="desc">年化收益</div>
                    </div>
                </div>
                <div style="font-size:12px; color:#999; text-align:center; padding-top:8px; border-top:1px solid #f0f0f0;">
                    超额收益: <span :style="{ color: result.excessReturn >= 0 ? '#ee0a24' : '#07c160' }">{{ result.excessReturn >= 0 ? '+' : '' }}{{ result.excessReturn.toFixed(2) }}%</span>
                    | 策略: {{ result.strategyName }}
                </div>
            </div>

            <div v-if="result && result.totalTrades === 0 && result.startDate !== '数据不足'" class="card">
                <div class="card-title">{{ result.stockName }} 回测结果</div>
                <div style="text-align:center; padding:20px; color:#999;">回测区间无交易信号产生，建议增加数据天数</div>
            </div>
        </div>
    `,
    data() {
        return {
            stockCode: '600519',
            days: 500,
            result: null,
            loading: false
        };
    },
    methods: {
        async runBacktest() {
            if (!this.stockCode.trim()) return;
            this.loading = true;
            try {
                const res = await API.runBacktest(this.stockCode, this.days);
                if (res.success) {
                    this.result = res.data;
                } else {
                    vant.showToast(res.message || '回测失败');
                }
            } catch (e) {
                console.error(e);
                vant.showToast('请求失败');
            }
            this.loading = false;
        }
    }
};
