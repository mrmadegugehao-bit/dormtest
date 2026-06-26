<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><Money /></el-icon>
      寮費管理
    </div>

    <!-- KPI卡片 -->
    <div class="kpi-cards">
      <div class="kpi-card">
        <div class="kpi-icon" style="background: linear-gradient(135deg, #409eff, #337ecc);">
          <el-icon><UserFilled /></el-icon>
        </div>
        <div class="kpi-info">
          <div class="kpi-value">{{ summary.totalResidents }}</div>
          <div class="kpi-label">入居者数</div>
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon" style="background: linear-gradient(135deg, #67c23a, #529b2e);">
          <el-icon><OfficeBuilding /></el-icon>
        </div>
        <div class="kpi-info">
          <div class="kpi-value">{{ summary.emptyRooms }}</div>
          <div class="kpi-label">空室数</div>
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon" style="background: linear-gradient(135deg, #e6a23c, #d48806);">
          <el-icon><Money /></el-icon>
        </div>
        <div class="kpi-info">
          <div class="kpi-value">¥{{ summary.monthlyFeeTotal.toLocaleString() }}</div>
          <div class="kpi-label">当月寮費合計</div>
        </div>
      </div>
    </div>

    <!-- 图表 -->
    <div class="chart-row">
      <div class="chart-box">
        <div class="chart-title">寮別入居率</div>
        <div ref="barChartRef" class="chart-body"></div>
      </div>
      <div class="chart-box">
        <div class="chart-title">寮費推移</div>
        <div ref="lineChartRef" class="chart-body"></div>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="年月">
          <el-date-picker
            v-model="query.feeMonth"
            type="month"
            placeholder="月を選択"
            value-format="YYYY-MM"
            clearable
          />
        </el-form-item>
        <el-form-item label="支払状態">
          <el-select v-model="query.paymentStatus" placeholder="全て" clearable style="width: 120px;">
            <el-option label="未払" value="UNPAID" />
            <el-option label="支払済" value="PAID" />
            <el-option label="保留中" value="PENDING" />
          </el-select>
        </el-form-item>
        <el-form-item label="寮">
          <el-select v-model="query.dormId" placeholder="全て" clearable style="width: 160px;">
            <el-option v-for="d in dormOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="キーワード">
          <el-input v-model="query.keyword" placeholder="入居者・寮名" clearable style="width: 180px;" @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon>検索
          </el-button>
          <el-button :loading="calculating" @click="handleCalculate">再計算</el-button>
          <el-button @click="handleExport">
            <el-icon><Download /></el-icon>エクスポート
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="selection" width="50" />
        <el-table-column type="index" label="No." width="60" />
        <el-table-column prop="residentName" label="入居者" min-width="110" />
        <el-table-column prop="dormName" label="寮名称" min-width="130" />
        <el-table-column prop="roomName" label="部屋号" width="90" align="center" />
        <el-table-column prop="feeMonth" label="費用月" width="100" align="center" />
        <el-table-column prop="amount" label="金額(円)" width="110" align="right">
          <template #default="{ row }">
            ¥{{ row.amount.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column prop="billingRule" label="請求ルール" width="150" show-overflow-tooltip />
        <el-table-column prop="paymentStatus" label="支払状態" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="paymentTagType(row.paymentStatus)" size="small">
              {{ paymentLabel(row.paymentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="generatedAt" label="生成日" width="110" align="center" />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">詳細</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end;"
        @change="loadData"
      />
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="寮費詳細" width="500px">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="入居者">{{ detailData.residentName }}</el-descriptions-item>
        <el-descriptions-item label="費用月">{{ detailData.feeMonth }}</el-descriptions-item>
        <el-descriptions-item label="寮名称">{{ detailData.dormName }}</el-descriptions-item>
        <el-descriptions-item label="部屋号">{{ detailData.roomName }}</el-descriptions-item>
        <el-descriptions-item label="金額">¥{{ detailData.amount.toLocaleString() }}</el-descriptions-item>
        <el-descriptions-item label="支払状態">
          <el-tag :type="paymentTagType(detailData.paymentStatus)" size="small">{{ paymentLabel(detailData.paymentStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="請求ルール" :span="2">{{ detailData.billingRule }}</el-descriptions-item>
        <el-descriptions-item label="生成日">{{ detailData.generatedAt }}</el-descriptions-item>
        <el-descriptions-item label="更新日">{{ detailData.updatedAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getFees, getFeeSummary, calculateFees, exportFees, type FeeRecord } from '@/api/fees'
import { getDorms } from '@/api/dorms'
import type { Dorm, DashboardSummary } from '@/api/mockData'

const loading = ref(false)
const calculating = ref(false)
const tableData = ref<FeeRecord[]>([])
const total = ref(0)
const dormOptions = ref<Dorm[]>([])
const summary = ref<DashboardSummary>({
  totalResidents: 0, emptyRooms: 0, monthlyFeeTotal: 0,
  dormOccupancyRates: [], monthlyFeeTrend: [], pendingCheckins: 0, pendingCheckouts: 0
})

const query = reactive({
  keyword: '',
  feeMonth: '',
  dormId: '',
  paymentStatus: '',
  page: 1,
  pageSize: 10
})

// 详情
const detailVisible = ref(false)
const detailData = ref<FeeRecord | null>(null)

const barChartRef = ref<HTMLDivElement>()
const lineChartRef = ref<HTMLDivElement>()
let barChart: echarts.ECharts | null = null
let lineChart: echarts.ECharts | null = null

function paymentTagType(status: string) {
  const map: Record<string, string> = { UNPAID: 'danger', PAID: 'success', PENDING: 'warning' }
  return map[status] || 'info'
}

function paymentLabel(status: string) {
  const map: Record<string, string> = { UNPAID: '未払', PAID: '支払済', PENDING: '保留中' }
  return map[status] || status
}

async function loadSummary() {
  const res = await getFeeSummary()
  summary.value = res.data
  nextTick(() => initCharts())
}

async function loadData() {
  loading.value = true
  try {
    const res = await getFees(query)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function initCharts() {
  if (barChartRef.value) {
    barChart = echarts.init(barChartRef.value)
    const dormData = summary.value.dormOccupancyRates
    barChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: dormData.map(d => d.name.replace('寮', '')), axisLabel: { rotate: 20, fontSize: 11 } },
      yAxis: { type: 'value', name: '入居率(%)', max: 100 },
      series: [{
        type: 'bar', data: dormData.map(d => d.rate),
        itemStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'#e6a23c'},{offset:1,color:'#f3d19e'}]), borderRadius: [4,4,0,0] },
        barWidth: '50%', label: { show: true, position: 'top', formatter: '{c}%' }
      }]
    })
  }

  if (lineChartRef.value) {
    lineChart = echarts.init(lineChartRef.value)
    const feeData = summary.value.monthlyFeeTrend
    lineChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: feeData.map(d => d.month.substring(5)+'月'), boundaryGap: false },
      yAxis: { type: 'value', name: '金額(円)' },
      series: [{
        type: 'line', data: feeData.map(d => d.amount), smooth: true,
        lineStyle: { color: '#e6a23c', width: 3 }, itemStyle: { color: '#e6a23c' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(230,162,60,0.3)'},{offset:1,color:'rgba(230,162,60,0.02)'}])}
      }]
    })
  }
}

async function handleCalculate() {
  // 校验入居数据完整性
  if (summary.value.totalResidents === 0) {
    ElMessage.warning('入居データが存在しません。先に入寮データを登録してください。')
    return
  }
  calculating.value = true
  try {
    const month = query.feeMonth || '2026-05'
    const res = await calculateFees(month)
    ElMessage.success(res.message)
    await loadSummary()
    loadData()
  } finally {
    calculating.value = false
  }
}

async function handleExport() {
  try {
    const res = await exportFees(query)
    ElMessage.success(res.message + ': ' + res.data.fileName)
  } catch {
    // ignore
  }
}

function handleView(row: FeeRecord) { detailData.value = row; detailVisible.value = true }

function handleResize() {
  barChart?.resize()
  lineChart?.resize()
}

async function loadDormOptions() {
  const res = await getDorms({ pageSize: 100 })
  dormOptions.value = res.data.list
}

onMounted(() => {
  loadDormOptions()
  loadSummary()
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  barChart?.dispose()
  lineChart?.dispose()
})
</script>

<style scoped lang="scss">
.chart-body {
  width: 100%;
  height: 300px;
}
</style>
