// API 接口封装
const API = {
    BASE: '', // 同域访问

    // 获取股票分析（增强版）
    async getEnhancedAnalysis(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/enhanced/${stockCode}`, { params: { days } });
        return res.data;
    },

    // 获取Gemini AI分析
    async getGeminiAnalysis(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/gemini/analyze/${stockCode}`, { params: { days } });
        return res.data;
    },

    // 获取DeepSeek AI分析
    async getDeepSeekAnalysis(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/deepseek/analyze/${stockCode}`, { params: { days } });
        return res.data;
    },

    // 获取图表数据
    async getChartData(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/chart/${stockCode}`, { params: { days } });
        return res.data;
    },

    // 获取基本面
    async getFundamentals(stockCode) {
        const res = await axios.get(`${this.BASE}/api/fundamentals/${stockCode}`);
        return res.data;
    },

    // 获取行业
    async getSector(stockCode) {
        const res = await axios.get(`${this.BASE}/api/sector/${stockCode}`);
        return res.data;
    },

    // 行业分析
    async getSectorAnalysis(sectorName) {
        const res = await axios.get(`${this.BASE}/api/sector/analysis/${encodeURIComponent(sectorName)}`);
        return res.data;
    },

    // 自选股列表
    async getWatchlist() {
        const res = await axios.get(`${this.BASE}/api/watchlist`);
        return res.data;
    },

    // 添加自选股
    async addWatchlist(stockCode) {
        const res = await axios.post(`${this.BASE}/api/watchlist/add/${stockCode}`);
        return res.data;
    },

    // 删除自选股
    async removeWatchlist(stockCode) {
        const res = await axios.delete(`${this.BASE}/api/watchlist/remove/${stockCode}`);
        return res.data;
    },

    // 条件选股
    async screenStocks(stockCodes, condition) {
        const res = await axios.get(`${this.BASE}/api/screener/screen`, {
            params: { stockCodes, condition }
        });
        return res.data;
    },

    // 获取可选条件
    async getScreenerConditions() {
        const res = await axios.get(`${this.BASE}/api/screener/conditions`);
        return res.data;
    },

    // 回测
    async runBacktest(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/backtest/${stockCode}`, { params: { days } });
        return res.data;
    },

    // 批量分析
    async batchAnalyze(stockCodes, days = 500) {
        const res = await axios.get(`${this.BASE}/api/batch/analyze`, {
            params: { stockCodes, days }
        });
        return res.data;
    },

    // ===== 大盘指数分析 =====

    // 获取大盘分析结果
    async getMarketAnalysis() {
        const res = await axios.get(`${this.BASE}/api/market/index/analysis`);
        return res.data;
    },

    // 刷新大盘分析
    async refreshMarketAnalysis(type = '手动刷新') {
        const res = await axios.get(`${this.BASE}/api/market/index/analysis/refresh`, {
            params: { type }
        });
        return res.data;
    },

    // 获取大盘实时指标快照
    async getMarketIndicators() {
        const res = await axios.get(`${this.BASE}/api/market/index/indicators`);
        return res.data;
    },
    // 刷新股票详情数据（不走缓存）
    async refreshStockDetail(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/refresh/${stockCode}`, { params: { days } });
        return res.data;
    },
    // 刷新DeepSeek AI分析（不走缓存）
    async refreshDeepSeekAnalysis(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/refresh/deepseek/${stockCode}`, { params: { days } });
        return res.data;
    },

    // ===== 资金流向 / 控盘 / MA5 =====

    // 获取资金流向分析
    async getFundFlowAnalysis(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/fund-flow/${stockCode}`, { params: { days } });
        return res.data;
    },

    // 获取控盘分析
    async getControlAnalysis(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/control/${stockCode}`, { params: { days } });
        return res.data;
    },

    // 获取MA5分析
    async getMA5Analysis(stockCode, days = 500) {
        const res = await axios.get(`${this.BASE}/api/stocks/ma5-analysis/${stockCode}`, { params: { days } });
        return res.data;
    }
};
