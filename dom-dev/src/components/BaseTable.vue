// CodeGraphy: domain=common; type=Component
<template>
  <div class="table-card">
    <div class="table-toolbar">
      <span>{{ totalLabel }} {{ total }} {{ unitLabel }}</span>
      <slot name="actions" />
    </div>

    <el-table :data="data" stripe v-loading="loading" @selection-change="onSelect">
      <!-- 選択列 -->
      <el-table-column v-if="selectable" type="selection" width="50" />
      <!-- 番号列 -->
      <el-table-column v-if="showIndex" type="index" label="No." width="60" />
      <!-- 動的列 -->
      <slot name="columns" />
      <!-- 操作列 -->
      <el-table-column v-if="$slots.operations" label="操作" :width="opWidth" fixed="right">
        <template #default="scope">
          <slot name="operations" v-bind="scope" />
        </template>
      </el-table-column>
      <!-- 空状態 -->
      <template #empty>
        <el-empty :description="emptyText" />
      </template>
    </el-table>

    <el-pagination
      v-if="showPagination"
      v-model:current-page="currentPage"
      v-model:page-size="currentPageSize"
      :total="total"
      :page-sizes="pageSizes"
      layout="total, sizes, prev, pager, next"
      class="table-pagination"
      @change="$emit('pageChange')"
    />
  </div>
</template>

<script setup lang="ts">
// CodeGraphy: domain=common; type=Component
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  data: any[]
  total: number
  loading?: boolean
  selectable?: boolean
  showIndex?: boolean
  showPagination?: boolean
  page?: number
  pageSize?: number
  pageSizes?: number[]
  totalLabel?: string
  unitLabel?: string
  emptyText?: string
  opWidth?: string | number
}>(), {
  loading: false,
  selectable: true,
  showIndex: true,
  showPagination: true,
  page: 1,
  pageSize: 10,
  pageSizes: () => [10, 20, 50],
  totalLabel: '合計',
  unitLabel: '件',
  emptyText: 'データがありません',
  opWidth: 200
})

const emit = defineEmits<{
  'update:page': [v: number]
  'update:pageSize': [v: number]
  pageChange: []
  selectionChange: [rows: any[]]
}>()

const currentPage = computed({
  get: () => props.page,
  set: (v) => emit('update:page', v)
})
const currentPageSize = computed({
  get: () => props.pageSize,
  set: (v) => emit('update:pageSize', v)
})

function onSelect(rows: any[]) {
  emit('selectionChange', rows)
}
</script>

<style scoped>
.table-toolbar {
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.table-pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
