<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><SwitchButton /></el-icon>
      退寮管理
    </div>

    <!-- 搜索筛选 -->
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="キーワード">
          <el-input v-model="query.keyword" placeholder="申請者・部屋" clearable @clear="handleSearch" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状態">
          <el-select v-model="query.status" placeholder="全て" clearable style="width: 120px;">
            <el-option label="審査中" value="PENDING" />
            <el-option label="承認済" value="APPROVED" />
            <el-option label="完了" value="COMPLETED" />
            <el-option label="却下" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="退寮予定日">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="〜"
            start-placeholder="開始"
            end-placeholder="終了"
            value-format="YYYY-MM-DD"
            style="width: 240px;"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>検索
          </el-button>
          <el-button @click="handleReset">リセット</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <div style="margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center;">
        <span>合計 {{ total }} 件</span>
        <el-button type="primary" @click="$router.push('/checkouts/new')">
          <el-icon><Plus /></el-icon>新規申請
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="selection" width="50" />
        <el-table-column type="index" label="No." width="60" />
        <el-table-column prop="residentName" label="申請者" min-width="110" />
        <el-table-column prop="dormName" label="寮名称" min-width="130" />
        <el-table-column prop="roomName" label="部屋号" width="90" align="center" />
        <el-table-column prop="plannedDate" label="退寮予定日" width="120" align="center" />
        <el-table-column prop="reason" label="理由" min-width="120" show-overflow-tooltip />
        <el-table-column prop="status" label="状態" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" link type="success" size="small" @click="handleApprove(row)">承認</el-button>
            <el-button v-if="row.status === 'APPROVED'" link type="primary" size="small" @click="handleComplete(row)">完了</el-button>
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

    <!-- 审批弹窗 -->
    <el-dialog v-model="approveVisible" title="退寮申請承認" width="450px" :close-on-click-modal="false">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="申請者">
          <span>{{ currentItem?.residentName }}</span>
        </el-form-item>
        <el-form-item label="部屋号">
          <span>{{ currentItem?.roomName }}</span>
        </el-form-item>
        <el-form-item label="審査コメント" required>
          <el-input v-model="approveForm.reviewComment" type="textarea" :rows="3" placeholder="審査コメントを入力してください" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="submitting" @click="doApprove">承認する</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="退寮申請詳細" width="500px">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="申請者">{{ detailData.residentName }}</el-descriptions-item>
        <el-descriptions-item label="状態">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="寮名称">{{ detailData.dormName }}</el-descriptions-item>
        <el-descriptions-item label="部屋号">{{ detailData.roomName }}</el-descriptions-item>
        <el-descriptions-item label="退寮予定日">{{ detailData.plannedDate }}</el-descriptions-item>
        <el-descriptions-item label="理由" :span="2">{{ detailData.reason }}</el-descriptions-item>
        <el-descriptions-item label="審査コメント" :span="2">{{ detailData.reviewComment || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申請日">{{ detailData.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCheckouts, approveCheckout, completeCheckout, type CheckoutApplication } from '@/api/checkouts'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<CheckoutApplication[]>([])
const total = ref(0)
const dateRange = ref<string[]>([])

const query = reactive({
  keyword: '',
  status: '',
  startDate: '',
  endDate: '',
  page: 1,
  pageSize: 10
})

// 审批
const approveVisible = ref(false)
const currentItem = ref<CheckoutApplication | null>(null)
const approveForm = reactive({ reviewComment: '' })

// 详情
const detailVisible = ref(false)
const detailData = ref<CheckoutApplication | null>(null)

function statusTagType(status: string) {
  const map: Record<string, string> = { PENDING: 'warning', APPROVED: 'success', COMPLETED: '', REJECTED: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status: string) {
  const map: Record<string, string> = { PENDING: '審査中', APPROVED: '承認済', COMPLETED: '完了', REJECTED: '却下' }
  return map[status] || status
}

async function loadData() {
  loading.value = true
  try {
    if (dateRange.value && dateRange.value.length === 2) {
      query.startDate = dateRange.value[0]
      query.endDate = dateRange.value[1]
    } else {
      query.startDate = ''
      query.endDate = ''
    }
    const res = await getCheckouts(query)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadData()
}

function handleReset() {
  query.keyword = ''
  query.status = ''
  dateRange.value = []
  query.startDate = ''
  query.endDate = ''
  query.page = 1
  loadData()
}

function handleApprove(row: CheckoutApplication) {
  currentItem.value = row
  approveForm.reviewComment = ''
  approveVisible.value = true
}

async function doApprove() {
  if (!currentItem.value || !approveForm.reviewComment.trim()) {
    ElMessage.warning('審査コメントを入力してください')
    return
  }
  submitting.value = true
  try {
    await approveCheckout(currentItem.value.id, { reviewComment: approveForm.reviewComment })
    ElMessage.success('退寮申請を承認しました')
    approveVisible.value = false
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失敗')
  } finally {
    submitting.value = false
  }
}

async function handleComplete(row: CheckoutApplication) {
  try {
    await ElMessageBox.confirm(
      `${row.residentName}の退寮処理を完了しますか？\n部屋が解放され、寮の入居数が更新されます。`,
      '退寮完了確認',
      { type: 'warning' }
    )
    await completeCheckout(row.id)
    ElMessage.success('退寮処理が完了しました')
    loadData()
  } catch {
    // 取消
  }
}

function handleView(row: CheckoutApplication) {
  detailData.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>
