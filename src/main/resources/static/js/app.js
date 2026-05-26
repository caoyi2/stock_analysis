// Vue 应用入口
const { createApp, ref, computed } = Vue;
const { createRouter, createWebHashHistory } = VueRouter;

// 路由配置
const routes = [
    { path: '/', name: 'home', component: HomePage, meta: { title: '股票分析系统' } },
    { path: '/stock/:code', name: 'stock', component: StockDetailPage, meta: { title: '股票详情' } },
    { path: '/screener', name: 'screener', component: ScreenerPage, meta: { title: '条件选股' } },
    { path: '/sector', name: 'sector', component: SectorPage, meta: { title: '行业板块' } },
    { path: '/backtest', name: 'backtest', component: BacktestPage, meta: { title: '历史回测' } },
    { path: '/fund-flow/:code', name: 'fundFlow', component: FundFlowPage, meta: { title: '资金流向' } },
    { path: '/control/:code', name: 'control', component: ControlPage, meta: { title: '控盘分析' } },
    { path: '/ma5-analysis/:code', name: 'ma5Analysis', component: MA5Page, meta: { title: 'MA5分析' } },
];

const router = createRouter({
    history: createWebHashHistory(),
    routes
});

const app = createApp({
    data() {
        return {
            activeTab: 0
        };
    },
    computed: {
        navTitle() {
            return this.$route.meta?.title || '股票分析系统';
        },
        isHome() {
            return this.$route.path === '/';
        }
    },
    methods: {
        goBack() {
            if (!this.isHome) {
                router.back();
            }
        },
        onTabChange(active) {
            // Tab切换由route属性自动处理
        }
    }
});

app.use(router);
app.use(vant);

// 注册全局组件
app.component('KLineChart', KLineChart);
app.component('MacdChart', MacdChart);
app.component('RsiChart', RsiChart);
app.component('KdjChart', KdjChart);

app.mount('#app');
