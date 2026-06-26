<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><Key /></el-icon>
      鍵管理
    </div>

    <SearchForm :model="query" @search="handleSearch" @reset="handleReset">
      <template #fields>
        <el-form-item label="キーワード">
          <el-input v-model="query.keyword" placeholder="鍵番号・名称・借用人" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="所属寮">
          <el-select v-model="query.dormId" placeholder="全て" clearable style="width:180px">
            <el-option v-for="d in dormOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状態">
          <el-select v-model="query.status" placeholder="全て" clearable style="width:120px">
            <el-option label="在庫" value="IN_STOCK" />
            <el-option label="貸出中" value="LENT_OUT" />
            <el-option label="紛失" value="LOST" />
          </el-select>
        </el-form-item>
      </template>
    </SearchForm>

    <BaseTable
      :data="tableData" :total="total" :loading="loading"
      :page="query.page" :page-size="query.pageSize" op-width="240"
      @page-change="loadData"
    >
      <template #actions>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新規鍵登録
        </el-button>
      </template>
      <template #columns>
        <el-table-column prop="keyNumber" label="鍵番号" width="110" />
        <el-table-column prop="keyName" label="鍵名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="dormName" label="所属寮" min-width="120" />
        <el-table-column prop="roomName" label="部屋号" width="90" align="center" />
        <el-table-column prop="status" label="状態" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="holderName" label="借用人" width="100" align="center">
          <template #default="{ row }">
            <span>{{ row.holderName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="lendDate" label="貸出日" width="110" align="center">
          <template #default="{ row }">
            {{ row.lendDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="備考" min-width="120" show-overflow-tooltip />
      </template>
      <template #operations="{ row }">
        <el-button
          v-if="row.status === 'IN_STOCK'"
          link type="success" size="small"
          @click="handleLend(row)"
        >貸出</el-button>
        <el-button
          v-if="row.status === 'LENT_OUT'"
          link type="warning" size="small"
          @click="handleReturn(row)"
        >返却</el-button>
        <el-button link type="primary" size="small" @click="handleEdit(row)">編集</el-button>
        <el-popconfirm title="この鍵を削除してもよろしいですか？" @confirm="handleDelete(row.id)">
          <template #reference>
            <el-button link type="danger" size="small">削除</el-button>
          </template>
        </el-popconfirm>
      </template>
    </BaseTable>

    <!-- 新增/编辑弹窗 -->
    <BaseForm
      v-model="dialogVisible"
      :title="isEdit ? '鍵情報編集' : '新規鍵登録'"
      :form="form" :rules="rules" :submitting="submitting"
      @submit="handleSubmit" @closed="formReset"
    >
      <template #default>
        <el-form-item label="鍵番号" prop="keyNumber">
          <el-input v-model="form.keyNumber" placeholder="例：KEY-013" />
        </el-form-item>
        <el-form-item label="鍵名称" prop="keyName">
          <el-input v-model="form.keyName" placeholder="例：東京第一寮 205号室" />
        </el-form-item>
        <el-form-item label="所属寮" prop="dormId">
          <el-select v-model="form.dormId" placeholder="寮を選択" style="width:100%" @change="onFormDormChange">
            <el-option v-for="d in dormOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋号" prop="roomId">
          <el-select v-model="form.roomId" placeholder="部屋を選択" style="width:100%" :disabled="!form.dormId">
            <el-option v-for="r in formRoomOptions" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="備考" />
        </el-form-item>
      </template>
    </BaseForm>

    <!-- 貸出弹窗 -->
    <el-dialog v-model="lendVisible" title="鍵貸出" width="450px" :close-on-click-modal="false">
      <el-form :model="lendForm" label-width="100px">
        <el-form-item label="鍵番号">
          <span>{{ currentItem?.keyNumber }} - {{ currentItem?.keyName }}</span>
        </el-form-item>
        <el-form-item label="借用人" required>
          <el-input v-model="lendForm.holderName" placeholder="借用人氏名を入力" />
        </el-form-item>
        <el-form-item label="貸出日" required>
          <el-date-picker
            v-model="lendForm.lendDate"
            type="date"
            placeholder="日付を選択"
            value-format="YYYY-MM-DD"
            style="width:100%"
          />
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="lendForm.remark" type="textarea" :rows="2" placeholder="備考" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="lendVisible = false">キャンセル</el-button>
        <el-button type="primary" :loading="submitting" @click="doLend">貸出する</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
// CodeGraphy: domain=key; type=View
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormRules } from 'element-plus'
import { getKeys, createKey, updateKey, deleteKey, lendKey, returnKey, type KeyRecord } from '@/api/keys'
import { getDorms } from '@/api/dorms'
import { getRooms } from '@/api/rooms'
import type { Dorm, Room } from '@/api/mockData'
import SearchForm from '@/components/SearchForm.vue'
import BaseTable from '@/components/BaseTable.vue'
import BaseForm from '@/components/BaseForm.vue'

const loading = ref(false)
const tableData = ref<KeyRecord[]>([])
const total = ref(0)
const dormOptions = ref<Dorm[]>([])

const query = reactive({
  keyword: '',
  dormId: '',
  status: '',
  page: 1,
  pageSize: 10
})

// 新增/编辑表单
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref('')
const form = reactive({
  keyNumber: '',
  keyName: '',
  dormId: '',
  roomId: '',
  remark: ''
})
const formRoomOptions = ref<Room[]>([])

const rules: FormRules = {
  keyNumber: [{ required: true, message: '鍵番号を入力してください', trigger: 'blur' }],
  keyName: [{ required: true, message: '鍵名称を入力してください', trigger: 'blur' }],
  dormId: [{ required: true, message: '所属寮を選択してください', trigger: 'change' }],
  roomId: [{ required: true, message: '部屋を選択してください', trigger: 'change' }]
}

// 貸出
const lendVisible = ref(false)
const currentItem = ref<KeyRecord | null>(null)
const lendForm = reactive({
  holderName: '',
  lendDate: '',
  remark: ''
})

function statusTagType(status: string) {
  const map: Record<string, string> = { IN_STOCK: 'success', LENT_OUT: 'warning', LOST: 'danger' }
  return map[status] || 'info'
}

function statusLabel(status: string) {
  const map: Record<string, string> = { IN_STOCK: '在庫', LENT_OUT: '貸出中', LOST: '紛失' }
  return map[status] || status
}

async function loadDormOptions() {
  const res = await getDorms({ pageSize: 100 })
  dormOptions.value = res.data.list
}

async function loadData() {
  loading.value = true
  try {
    const res = await getKeys(query)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleSearch() { query.page = 1; loadData() }
function handleReset() {
  query.keyword = ''; query.dormId = ''; query.status = ''
  query.page = 1; loadData()
}

function formReset() {
  Object.assign(form, { keyNumber: '', keyName: '', dormId: '', roomId: '', remark: '' })
  formRoomOptions.value = []
}

async function onFormDormChange(dormId: string) {
  form.roomId = ''
  if (dormId) {
    const res = await getRooms({ dormId, pageSize: 100 })
    formRoomOptions.value = res.data.list
  } else {
    formRoomOptions.value = []
  }
}

function handleAdd() {
  isEdit.value = false; editId.value = ''
  formReset()
  dialogVisible.value = true
}

function handleEdit(row: KeyRecord) {
  isEdit.value = true; editId.value = row.id
  Object.assign(form, {
    keyNumber: row.keyNumber, keyName: row.keyName,
    dormId: row.dormId, roomId: row.roomId, remark: row.remark
  })
  // 触发联动加载部屋选项
  onFormDormChange(row.dormId).then(() => {
    form.roomId = row.roomId
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateKey(editId.value, form)
      ElMessage.success('鍵情報を更新しました')
    } else {
      await createKey(form)
      ElMessage.success('鍵を登録しました')
    }
    dialogVisible.value = false
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失敗')
  } finally { submitting.value = false }
}

async function handleDelete(id: string) {
  try {
    await deleteKey(id)
    ElMessage.success('削除しました')
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || '削除失敗')
  }
}

// 貸出
function handleLend(row: KeyRecord) {
  currentItem.value = row
  lendForm.holderName = ''
  lendForm.lendDate = new Date().toISOString().split('T')[0]
  lendForm.remark = ''
  lendVisible.value = true
}

async function doLend() {
  if (!lendForm.holderName) {
    ElMessage.warning('借用人を入力してください')
    return
  }
  if (!lendForm.lendDate) {
    ElMessage.warning('貸出日を選択してください')
    return
  }
  if (!currentItem.value) return
  submitting.value = true
  try {
    await lendKey(currentItem.value.id, {
      holderName: lendForm.holderName,
      lendDate: lendForm.lendDate,
      remark: lendForm.remark
    })
    ElMessage.success('鍵を貸出しました')
    lendVisible.value = false
    loadData()
  } catch (error: any) {
    ElMessage.error(error.message || '貸出失敗')
  } finally { submitting.value = false }
}

// 返却
function handleReturn(row: KeyRecord) {
  ElMessageBox.confirm(
    `「${row.keyNumber} ${row.keyName}」\n借用人：${row.holderName}\n\nこの鍵を返却処理しますか？`,
    '鍵返却確認',
    { type: 'info', confirmButtonText: '返却する', cancelButtonText: 'キャンセル' }
  ).then(async () => {
    try {
      await returnKey(row.id, { returnDate: new Date().toISOString().split('T')[0] })
      ElMessage.success('鍵を返却しました')
      loadData()
    } catch (error: any) {
      ElMessage.error(error.message || '返却失敗')
    }
  }).catch(() => { /* 取消 */ })
}

onMounted(() => {
  loadDormOptions()
  loadData()
})
</script>
