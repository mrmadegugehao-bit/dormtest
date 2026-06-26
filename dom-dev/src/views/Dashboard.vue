<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><Odometer /></el-icon>
      ダッシュボード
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
      <div class="kpi-card">
        <div class="kpi-icon" style="background: linear-gradient(135deg, #f56c6c, #e04b4b);">
          <el-icon><Bell /></el-icon>
        </div>
        <div class="kpi-info">
          <div class="kpi-value">{{ summary.pendingCheckins + summary.pendingCheckouts }}</div>
          <div class="kpi-label">承認待ち</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-row">
      <div class="chart-box">
        <div class="chart-title">寮別入居率</div>
        <div ref="barChartRef" class="chart-body"></div>
      </div>
      <div class="chart-box">
        <div class="chart-title">寮費推移（2026年）</div>
        <div ref="lineChartRef" class="chart-body"></div>
      </div>
    </div>

    <!-- 快捷操作 + 待审批列表 -->
    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px;">
      <!-- 快捷操作 -->
      <div class="table-card">
        <div class="chart-title" style="margin-bottom: 12px;">クイック操作</div>
        <div class="quick-actions">
          <el-button type="primary" @click="$router.push('/checkins/new')">
            <el-icon><Plus /></el-icon>入寮申請
          </el-button>
          <el-button type="success" @click="$router.push('/checkouts/new')">
            <el-icon><SwitchButton /></el-icon>退寮申請
          </el-button>
          <el-button type="warning" @click="$router.push('/fees')">
            <el-icon><Money /></el-icon>寮費管理
          </el-button>
          <el-button type="info" @click="$router.push('/dorms')">
            <el-icon><OfficeBuilding /></el-icon>寮管理
          </el-button>
        </div>
      </div>

      <!-- 待审批列表 -->
      <div class="table-card">
        <div class="chart-title" style="margin-bottom: 12px;">承認待ち一覧</div>
        <el-table :data="pendingItems" stripe size="small" style="width: 100%;">
          <el-table-column prop="type" label="種別" width="70">
            <template #default="{ row }">
              <el-tag :type="row.type === '入寮' ? 'primary' : 'warning'" size="small">
                {{ row.type }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="申請者" />
          <el-table-column prop="target" label="対象" />
          <el-table-column prop="date" label="日付" width="110" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getFeeSummary } from '@/api/fees'
import { mockCheckins, mockCheckouts, type DashboardSummary } from '@/api/mockData'

const barChartRef = ref<HTMLDivElement>()
const lineChartRef = ref<HTMLDivElement>()
let barChart: echarts.ECharts | null = null
let lineChart: echarts.ECharts | null = null

const summary = ref<DashboardSummary>({
  totalResidents: 0,
  emptyRooms: 0,
  monthlyFeeTotal: 0,
  dormOccupancyRates: [],
  monthlyFeeTrend: [],
  pendingCheckins: 0,
  pendingCheckouts: 0
})

// 待审批列表
const pendingItems = ref<any[]>([])

async function loadData() {
  const res = await getFeeSummary()
  summary.value = res.data

  // 构建待审批列表
  const checkins = mockCheckins.filter(c => c.status === 'PENDING').map(c => ({
    type: '入寮',
    name: c.applicantName,
    target: c.preferredDormName,
    date: c.preferredDate
  }))
  const checkouts = mockCheckouts.filter(c => c.status === 'PENDING').map(c => ({
    type: '退寮',
    name: c.residentName,
    target: c.dormName + ' ' + c.roomName,
    date: c.plannedDate
  }))
  pendingItems.value = [...checkins, ...checkouts].slice(0, 5)

  nextTick(() => {
    initCharts()
  })
}

function initCharts() {
  // 柱状图 - 寮別入居率
  if (barChartRef.value) {
    barChart = echarts.init(barChartRef.value)
    const dormData = summary.value.dormOccupancyRates
    barChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: dormData.map(d => d.name.replace('寮', '')),
        axisLabel: { rotate: 20, fontSize: 11 }
      },
      yAxis: { type: 'value', name: '入居率(%)', max: 100 },
      series: [{
        name: '入居率',
        type: 'bar',
        data: dormData.map(d => d.rate),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: '#79bbff' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '50%',
        label: { show: true, position: 'top', formatter: '{c}%' }
      }]
    })
  }

  // 折线图 - 寮費推移
  if (lineChartRef.value) {
    lineChart = echarts.init(lineChartRef.value)
    const feeData = summary.value.monthlyFeeTrend
    lineChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: feeData.map(d => d.month.substring(5) + '月'),
        boundaryGap: false
      },
      yAxis: { type: 'value', name: '金額(円)' },
      series: [{
        name: '寮費合計',
        type: 'line',
        data: feeData.map(d => d.amount),
        smooth: true,
        lineStyle: { color: '#67c23a', width: 3 },
        itemStyle: { color: '#67c23a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103,194,58,0.3)' },
            { offset: 1, color: 'rgba(103,194,58,0.02)' }
          ])
        }
      }]
    })
  }
}

function handleResize() {
  barChart?.resize()
  lineChart?.resize()
}

onMounted(() => {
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
  height: 320px;
}
</style>
