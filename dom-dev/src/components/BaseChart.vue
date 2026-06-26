// CodeGraphy: domain=common; type=Component
<template>
  <div ref="chartRef" class="base-chart" :style="{ height: height }" />
</template>

<script setup lang="ts">
// CodeGraphy: domain=common; type=Component
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

const props = withDefaults(defineProps<{
  option: EChartsOption
  height?: string
  theme?: string
}>(), {
  height: '300px'
})

const chartRef = ref<HTMLDivElement>()
let chart: echarts.ECharts | null = null

function initChart() {
  if (!chartRef.value) return
  chart?.dispose()
  chart = echarts.init(chartRef.value, props.theme)
  chart.setOption(props.option)
}

function resizeChart() {
  chart?.resize()
}

onMounted(() => {
  nextTick(initChart)
  window.addEventListener('resize', resizeChart)
})

onUnmounted(() => {
  window.removeEventListener('resize', resizeChart)
  chart?.dispose()
})

watch(() => props.option, () => {
  nextTick(initChart)
}, { deep: true })
</script>

<style scoped>
.base-chart {
  width: 100%;
}
</style>
