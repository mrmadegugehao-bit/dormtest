<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><OfficeBuilding /></el-icon>
      寮管理
    </div>

    <SearchForm :model="query" @search="handleSearch" @reset="handleReset">
      <template #fields>
        <el-form-item label="キーワード">
          <el-input v-model="query.keyword" placeholder="名称・住所" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="性別種別">
          <el-select v-model="query.genderType" placeholder="全て" clearable style="width:140px">
            <el-option label="男性" value="MALE" />
            <el-option label="女性" value="FEMALE" />
          </el-select>
        </el-form-item>
        <el-form-item label="所在地">
          <el-input v-model="query.location" placeholder="所在地" clearable style="width:140px" @keyup.enter="handleSearch" />
        </el-form-item>
      </template>
    </SearchForm>

    <BaseTable
      :data="tableData" :total="total" :loading="loading"
      :page="query.page" :page-size="query.pageSize" op-width="200"
      @page-change="loadData"
    >
      <template #actions>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新規寮
        </el-button>
      </template>
      <template #columns>
        <el-table-column prop="name" label="寮名称" min-width="140" />
        <el-table-column prop="address" label="住所" min-width="200" show-overflow-tooltip />
        <el-table-column prop="dormType" label="寮種別" width="110" />
        <el-table-column prop="roomCount" label="部屋数" width="80" align="center" />
        <el-table-column label="容量" width="120" align="center">
          <template #default="{ row }">
            <span>{{ row.occupiedCount }} / {{ row.capacity }}</span>
            <el-progress
              :percentage="row.capacity > 0 ? Math.round(row.occupiedCount / row.capacity * 100) : 0"
              :stroke-width="6" style="width:80px;margin-left:8px;display:inline-flex"
            />
          </template>
        </el-table-column>
      </template>
      <template #operations="{ row }">
        <el-button link type="primary" size="small" @click="handleView(row)">詳細</el-button>
        <el-button link type="primary" size="small" @click="handleEdit(row)">編集</el-button>
        <el-popconfirm title="この寮を削除してもよろしいですか？" @confirm="handleDelete(row.id)">
          <template #reference>
            <el-button link type="danger" size="small">削除</el-button>
          </template>
        </el-popconfirm>
      </template>
    </BaseTable>

    <BaseForm
      v-model="dialogVisible"
      :title="isEdit ? '寮情報編集' : '新規寮追加'"
      :form="form" :rules="rules" :submitting="submitting"
      @submit="handleSubmit" @closed="formReset"
    >
      <template #default>
        <el-form-item label="寮名称" prop="name">
          <el-input v-model="form.name" placeholder="寮名称を入力" />
        </el-form-item>
        <el-form-item label="住所" prop="address">
          <el-input v-model="form.address" placeholder="住所を入力" />
        </el-form-item>
        <el-form-item label="性別種別" prop="genderType">
          <el-radio-group v-model="form.genderType">
            <el-radio value="MALE">男性</el-radio>
            <el-radio value="FEMALE">女性</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="寮種別" prop="dormType">
          <el-select v-model="form.dormType" placeholder="寮種別を選択" style="width:100%">
            <el-option label="男性寮" value="男性寮" />
            <el-option label="女性寮" value="女性寮" />
            <el-option label="混在寮" value="混在寮" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋数" prop="roomCount">
          <el-input-number v-model="form.roomCount" :min="1" :max="999" :precision="0" style="width:100%" placeholder="部屋数" />
        </el-form-item>
        <el-form-item label="定員" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="9999" :precision="0" style="width:100%" placeholder="定員" />
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="備考" />
        </el-form-item>
      </template>
    </BaseForm>

    <el-dialog v-model="detailVisible" title="寮詳細" width="550px">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="寮名称">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="性別種別">
          <el-tag :type="detailData.genderType === 'MALE' ? 'primary' : 'danger'" size="small">
            {{ detailData.genderType === 'MALE' ? '男性' : '女性' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="住所" :span="2">{{ detailData.address }}</el-descriptions-item>
        <el-descriptions-item label="寮種別">{{ detailData.dormType }}</el-descriptions-item>
        <el-descriptions-item label="部屋数">{{ detailData.roomCount }}室</el-descriptions-item>
        <el-descriptions-item label="定員">{{ detailData.capacity }}名</el-descriptions-item>
        <el-descriptions-item label="入居数">{{ detailData.occupiedCount }}名</el-descriptions-item>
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
// CodeGraphy: domain=dorm; type=View
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormRules } from 'element-plus'
import { getDorms, createDorm, updateDorm, deleteDorm, type Dorm } from '@/api/dorms'
import SearchForm from '@/components/SearchForm.vue'
import BaseTable from '@/components/BaseTable.vue'
import BaseForm from '@/components/BaseForm.vue'

const loading = ref(false)
const tableData = ref<Dorm[]>([])
const total = ref(0)

const query = reactive({ keyword: '', genderType: '', location: '', page: 1, pageSize: 10 })

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const editId = ref('')
const form = reactive<Partial<Dorm>>({ name: '', address: '', genderType: 'MALE', dormType: '', roomCount: 0, capacity: 0, remark: '' })

const rules: FormRules = {
  name: [{ required: true, message: '寮名称を入力してください', trigger: 'blur' }],
  address: [{ required: true, message: '住所を入力してください', trigger: 'blur' }],
  genderType: [{ required: true, message: '性別種別を選択してください', trigger: 'change' }],
  dormType: [{ required: true, message: '寮種別を選択してください', trigger: 'change' }],
  roomCount: [
    { required: true, message: '部屋数を入力してください', trigger: 'blur' },
    { type: 'number', min: 1, message: '部屋数は1以上の整数を入力してください', trigger: 'blur' }
  ],
  capacity: [
    { required: true, message: '定員を入力してください', trigger: 'blur' },
    { type: 'number', min: 1, message: '定員は1以上の整数を入力してください', trigger: 'blur' }
  ]
}

const detailVisible = ref(false)
const detailData = ref<Dorm | null>(null)

async function loadData() {
  loading.value = true
  try {
    const res = await getDorms(query)
    tableData.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

function handleSearch() { query.page = 1; loadData() }
function handleReset() { query.keyword = ''; query.genderType = ''; query.location = ''; query.page = 1; loadData() }

function handleAdd() {
  isEdit.value = false; editId.value = ''
  Object.assign(form, { name: '', address: '', genderType: 'MALE', dormType: '', roomCount: 0, capacity: 0, remark: '' })
  dialogVisible.value = true
}

function handleEdit(row: Dorm) {
  isEdit.value = true; editId.value = row.id
  Object.assign(form, { name: row.name, address: row.address, genderType: row.genderType, dormType: row.dormType, roomCount: row.roomCount, capacity: row.capacity, remark: row.remark })
  dialogVisible.value = true
}

function formReset() { Object.assign(form, { name: '', address: '', genderType: 'MALE', dormType: '', roomCount: 0, capacity: 0, remark: '' }) }
function handleView(row: Dorm) { detailData.value = row; detailVisible.value = true }

async function handleSubmit() {
  submitting.value = true
  try {
    if (isEdit.value) { await updateDorm(editId.value, form); ElMessage.success('寮情報を更新しました') }
    else { await createDorm(form); ElMessage.success('寮を追加しました') }
    dialogVisible.value = false
    loadData()
  } catch (error: any) { ElMessage.error(error.message || '操作失敗') }
  finally { submitting.value = false }
}

async function handleDelete(id: string) {
  const dorm = tableData.value.find(d => d.id === id)
  if (dorm && (dorm.occupiedCount > 0 || dorm.roomCount > 0)) {
    ElMessage.warning('この寮には部屋または入居記録が存在するため、削除できません。先に部屋と入居者を処理してください。')
    return
  }
  try { await deleteDorm(id); ElMessage.success('削除しました'); loadData() }
  catch (error: any) { ElMessage.error(error.message || '削除失敗') }
}

onMounted(loadData)
</script>
