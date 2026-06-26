<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><UserFilled /></el-icon>
      入寮管理
    </div>

    <!-- 搜索筛选 -->
    <div class="search-form">
      <el-form :model="query" inline>
        <el-form-item label="キーワード">
          <el-input v-model="query.keyword" placeholder="申請者・寮名" clearable @clear="handleSearch" @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状態">
          <el-select v-model="query.status" placeholder="全て" clearable style="width: 120px;">
            <el-option label="審査中" value="PENDING" />
            <el-option label="承認済" value="APPROVED" />
            <el-option label="却下" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="入寮希望日">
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
        <el-button type="primary" @click="$router.push('/checkins/new')">
          <el-icon><Plus /></el-icon>新規申請
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column type="selection" width="50" />
        <el-table-column type="index" label="No." width="60" />
        <el-table-column prop="applicantName" label="申請者" min-width="110" />
        <el-table-column prop="applicantType" label="社員種別" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.applicantType === 'JAPANESE' ? '' : 'success'" size="small">
              {{ row.applicantType === 'JAPANESE' ? '日本人' : '中国出向' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="preferredDormName" label="希望寮" min-width="130" />
        <el-table-column prop="preferredDate" label="希望入寮日" width="120" align="center" />
        <el-table-column prop="status" label="状態" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assignedRoomName" label="配属部屋" width="100" align="center">
          <template #default="{ row }">
            {{ row.assignedRoomName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              link type="success" size="small"
              @click="handleApprove(row)"
            >承認</el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              link type="danger" size="small"
              @click="handleReject(row)"
            >却下</el-button>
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

    <!-- 审批通过弹窗 -->
    <el-dialog v-model="approveVisible" title="入寮申請承認" width="480px" :close-on-click-modal="false">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="申請者">
          <span>{{ currentItem?.applicantName }}</span>
        </el-form-item>
        <el-form-item label="希望寮">
          <span>{{ currentItem?.preferredDormName }}</span>
        </el-form-item>
        <el-form-item label="配属部屋" required>
          <el-select v-model="approveForm.assignedRoomId" placeholder="部屋を選択" style="width: 100%;">
            <el-option
              v-for="r in availableRooms"
              :key="r.id"
              :label="`${r.name}（${r.occupiedCount}/${r.capacity}名）`"
              :value="r.id"
              :disabled="r.occupiedCount >= r.capacity"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="コメント">
          <el-input v-model="approveForm.reviewComment" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="submitting" @click="doApprove">承認する</el-button>
      </template>
    </el-dialog>

    <!-- 审批拒绝弹窗 -->
    <el-dialog v-model="rejectVisible" title="入寮申請却下" width="400px" :close-on-click-modal="false">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="却下理由" required>
          <el-input v-model="rejectForm.reviewComment" type="textarea" :rows="3" placeholder="却下理由を入力してください" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">キャンセル</el-button>
        <el-button type="danger" :loading="submitting" @click="doReject">却下する</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="入寮申請詳細" width="500px">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="申請者">{{ detailData.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="社員種別">
          {{ detailData.applicantType === 'JAPANESE' ? '日本人' : '中国出向' }}
        </el-descriptions-item>
        <el-descriptions-item label="性別">{{ detailData.gender }}</el-descriptions-item>
        <el-descriptions-item label="状態">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="希望寮">{{ detailData.preferredDormName }}</el-descriptions-item>
        <el-descriptions-item label="希望入寮日">{{ detailData.preferredDate }}</el-descriptions-item>
        <el-descriptions-item label="配属部屋">{{ detailData.assignedRoomName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="審査コメント" :span="2">{{ detailData.reviewComment || '-' }}</el-descriptions-item>
        <el-descriptions-item label="備考" :span="2">{{ detailData.remarks || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申請日">{{ detailData.createdAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getCheckins, approveCheckin, rejectCheckin, type CheckinApplication } from '@/api/checkins'
import { getRooms } from '@/api/rooms'
import type { Room } from '@/api/mockData'

const loading = ref(false)
const tableData = ref<CheckinApplication[]>([])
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
const rejectVisible = ref(false)
const submitting = ref(false)
const currentItem = ref<CheckinApplication | null>(null)
const availableRooms = ref<Room[]>([])
const approveForm = reactive({ assignedRoomId: '', reviewComment: '' })
const rejectForm = reactive({ reviewComment: '' })

// 详情
const detailVisible = ref(false)
const detailData = ref<CheckinApplication | null>(null)

function statusTagType(status: string) {
  const map: Record<string, string> = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status: string) {
  const map: Record<string, string> = { PENDING: '審査中', APPROVED: '承認済', REJECTED: '却下' }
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
    const res = await getCheckins(query)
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

async function handleApprove(row: CheckinApplication) {
  currentItem.value = row
  approveForm.assignedRoomId = ''
  approveForm.reviewComment = ''
  // 加载对应寮的可用房间
  const res = await getRooms({ dormId: row.preferredDormId, pageSize: 100 })
  availableRooms.value = res.data.list
  approveVisible.value = true
}

async function doApprove() {
  if (!currentItem.value || !approveForm.assignedRoomId) {
    ElMessage.warning('配属部屋を選択してください')
    return
  }
  submitting.value = true
  try {
    await approveCheckin(currentItem.value.id, approveForm)
    ElMessage.success('申請を承認しました')
    approveVisible.value = false
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失敗')
  } finally {
    submitting.value = false
  }
}

function handleReject(row: CheckinApplication) {
  currentItem.value = row
  rejectForm.reviewComment = ''
  rejectVisible.value = true
}

async function doReject() {
  if (!currentItem.value || !rejectForm.reviewComment) {
    ElMessage.warning('却下理由を入力してください')
    return
  }
  submitting.value = true
  try {
    await rejectCheckin(currentItem.value.id, rejectForm)
    ElMessage.success('申請を却下しました')
    rejectVisible.value = false
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失敗')
  } finally {
    submitting.value = false
  }
}

function handleView(row: CheckinApplication) {
  detailData.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadData()
})
</script>
