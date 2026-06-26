<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><Grid /></el-icon>
      部屋管理
    </div>

    <SearchForm :model="query" @search="handleSearch" @reset="handleReset">
      <template #fields>
        <el-form-item label="キーワード">
          <el-input v-model="query.keyword" placeholder="部屋名・寮名" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="所属寮">
          <el-select v-model="query.dormId" placeholder="全て" clearable style="width:180px">
            <el-option v-for="d in dormOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="定員">
          <el-select v-model="query.capacity" placeholder="全て" clearable style="width:120px">
            <el-option label="1名" :value="1" />
            <el-option label="2名" :value="2" />
            <el-option label="3名" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状態">
          <el-select v-model="query.status" placeholder="全て" clearable style="width:120px">
            <el-option label="空室" value="EMPTY" />
            <el-option label="利用中" value="IN_USE" />
            <el-option label="予約済" value="RESERVED" />
          </el-select>
        </el-form-item>
      </template>
    </SearchForm>

    <BaseTable
      :data="tableData" :total="total" :loading="loading"
      :page="query.page" :page-size="query.pageSize" op-width="180"
      @page-change="loadData"
    >
      <template #actions>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新規部屋
        </el-button>
      </template>
      <template #columns>
        <el-table-column prop="dormName" label="所属寮" min-width="130" />
        <el-table-column prop="name" label="部屋名称" min-width="110" />
        <el-table-column prop="area" label="面積(m²)" width="90" align="center" />
        <el-table-column prop="capacity" label="定員" width="70" align="center" />
        <el-table-column label="入居中" width="80" align="center">
          <template #default="{ row }">
            {{ row.occupiedCount }} / {{ row.capacity }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状態" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </template>
      <template #operations="{ row }">
        <el-button link type="primary" size="small" @click="handleView(row)">詳細</el-button>
        <el-button link type="primary" size="small" @click="handleEdit(row)">編集</el-button>
        <el-popconfirm title="この部屋を削除してもよろしいですか？" @confirm="handleDelete(row.id)">
          <template #reference>
            <el-button link type="danger" size="small">削除</el-button>
          </template>
        </el-popconfirm>
      </template>
    </BaseTable>

    <BaseForm
      v-model="dialogVisible"
      :title="isEdit ? '部屋情報編集' : '新規部屋追加'"
      :form="form" :rules="rules" :submitting="submitting"
      @submit="handleSubmit" @closed="formReset"
    >
      <template #default>
        <el-form-item label="所属寮" prop="dormId">
          <el-select v-model="form.dormId" placeholder="寮を選択" style="width:100%">
            <el-option v-for="d in dormOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋名称" prop="name">
          <el-input v-model="form.name" placeholder="例：101号室" />
        </el-form-item>
        <el-form-item label="面積(m²)" prop="area">
          <el-input-number v-model="form.area" :min="10" :max="100" :precision="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="定員" prop="capacity">
          <el-select v-model="form.capacity" style="width:100%">
            <el-option label="1名（個室）" :value="1" />
            <el-option label="2名（二人部屋）" :value="2" />
            <el-option label="3名（三人部屋）" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="種別">
          <el-input v-model="form.type" placeholder="例：個室、二人部屋" />
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </template>
    </BaseForm>

    <el-dialog v-model="detailVisible" title="部屋詳細" width="550px">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="部屋名称">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="所属寮">{{ detailData.dormName }}</el-descriptions-item>
        <el-descriptions-item label="面積">{{ detailData.area }} m²</el-descriptions-item>
        <el-descriptions-item label="定員">{{ detailData.capacity }}名</el-descriptions-item>
        <el-descriptions-item label="状態">
          <el-tag :type="statusTagType(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="入居中">{{ detailData.occupiedCount }}名</el-descriptions-item>
        <el-descriptions-item label="種別">{{ detailData.type || '-' }}</el-descriptions-item>
        <el-descriptions-item label="登録日">{{ detailData.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="更新日">{{ detailData.updatedAt }}</el-descriptions-item>
        <el-descriptions-item label="備考" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">閉じる</el-button>
        <el-button type="primary" @click="detailVisible = false; handleEdit(detailData!)">編集</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
// CodeGraphy: domain=room; type=View
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormRules } from 'element-plus'
import { getRooms, createRoom, updateRoom, deleteRoom, type Room } from '@/api/rooms'
import { getDorms } from '@/api/dorms'
import type { Dorm } from '@/api/mockData'
import SearchForm from '@/components/SearchForm.vue'
import BaseTable from '@/components/BaseTable.vue'
import BaseForm from '@/components/BaseForm.vue'

const loading = ref(false)
const tableData = ref<Room[]>([])
const total = ref(0)
const dormOptions = ref<Dorm[]>([])

const query = reactive({
  keyword: '',
  dormId: '',
  capacity: undefined as number | undefined,
  status: '',
  page: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref('')
const form = reactive({
  dormId: '',
  name: '',
  area: 25,
  capacity: 2,
  type: '',
  remark: ''
})

const rules: FormRules = {
  dormId: [{ required: true, message: '所属寮を選択してください', trigger: 'change' }],
  name: [{ required: true, message: '部屋名称を入力してください', trigger: 'blur' }],
  area: [{ required: true, message: '面積を入力してください', trigger: 'blur' }],
  capacity: [{ required: true, message: '定員を選択してください', trigger: 'change' }]
}

const detailVisible = ref(false)
const detailData = ref<Room | null>(null)

function statusTagType(status: string) {
  const map: Record<string, string> = { EMPTY: 'info', IN_USE: 'success', RESERVED: 'warning' }
  return map[status] || 'info'
}

function statusLabel(status: string) {
  const map: Record<string, string> = { EMPTY: '空室', IN_USE: '利用中', RESERVED: '予約済' }
  return map[status] || status
}

async function loadDormOptions() {
  const res = await getDorms({ pageSize: 100 })
  dormOptions.value = res.data.list
}

async function loadData() {
  loading.value = true
  try {
    const res = await getRooms(query)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleSearch() { query.page = 1; loadData() }

function handleReset() {
  query.keyword = ''
  query.dormId = ''
  query.capacity = undefined
  query.status = ''
  query.page = 1
  loadData()
}

function handleAdd() {
  isEdit.value = false; editId.value = ''
  Object.assign(form, { dormId: '', name: '', area: 25, capacity: 2, type: '', remark: '' })
  dialogVisible.value = true
}

function handleEdit(row: Room) {
  isEdit.value = true; editId.value = row.id
  Object.assign(form, { dormId: row.dormId, name: row.name, area: row.area, capacity: row.capacity, type: row.type, remark: row.remark })
  dialogVisible.value = true
}

function formReset() {
  Object.assign(form, { dormId: '', name: '', area: 25, capacity: 2, type: '', remark: '' })
}

function handleView(row: Room) { detailData.value = row; detailVisible.value = true }

async function handleSubmit() {
  submitting.value = true
  try {
    if (isEdit.value) { await updateRoom(editId.value, form as any); ElMessage.success('部屋情報を更新しました') }
    else { await createRoom(form as any); ElMessage.success('部屋を追加しました') }
    dialogVisible.value = false
    loadData()
  } catch (error: any) { ElMessage.error(error.message || '操作失敗') }
  finally { submitting.value = false }
}

async function handleDelete(id: string) {
  const room = tableData.value.find(r => r.id === id)
  if (room && room.status === 'IN_USE') {
    ElMessage.warning('この部屋は使用中のため削除できません。先に入居者を退寮処理してください。')
    return
  }
  try { await deleteRoom(id); ElMessage.success('部屋を削除しました'); loadData() }
  catch (error: any) { ElMessage.error(error.message || '削除失敗') }
}

onMounted(() => {
  loadDormOptions()
  loadData()
})
</script>
