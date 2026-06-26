<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><Setting /></el-icon>
      システム設定
    </div>

    <div class="table-card">
      <el-tabs v-model="activeTab" type="border-card">
        <!-- 角色权限管理 -->
        <el-tab-pane label="役割権限管理" name="roles">
          <div style="margin-bottom: 12px; display: flex; justify-content: space-between; align-items: center;">
            <span style="color: #909399; font-size: 13px;">
              各役割の権限を設定します。変更後「権限を保存」をクリックしてください。
            </span>
            <el-button type="primary" size="small" @click="handleAddRole">
              <el-icon><Plus /></el-icon>新規役割
            </el-button>
          </div>
          <el-table :data="roles" stripe border style="width: 100%;">
            <el-table-column prop="name" label="役割名" width="120" align="center">
              <template #default="{ row }">
                <el-tag :type="roleTagType(row.name)" size="small">{{ roleLabel(row.name) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="説明" min-width="250" show-overflow-tooltip />
            <el-table-column label="権限" min-width="400">
              <template #default="{ row }">
                <el-checkbox-group v-model="row._perms" @change="(val: string[]) => onPermChange(row, val)">
                  <el-checkbox label="all" :disabled="row.name === 'ADMIN'">全権限</el-checkbox>
                  <el-checkbox label="dashboard:read">ダッシュボード</el-checkbox>
                  <el-checkbox label="dorms:read">寮:閲覧</el-checkbox>
                  <el-checkbox label="dorms:write">寮:編集</el-checkbox>
                  <el-checkbox label="rooms:read">部屋:閲覧</el-checkbox>
                  <el-checkbox label="rooms:write">部屋:編集</el-checkbox>
                  <el-checkbox label="checkins:read">入寮:閲覧</el-checkbox>
                  <el-checkbox label="checkins:write">入寮:編集</el-checkbox>
                  <el-checkbox label="checkouts:read">退寮:閲覧</el-checkbox>
                  <el-checkbox label="checkouts:write">退寮:編集</el-checkbox>
                  <el-checkbox label="fees:read">寮費:閲覧</el-checkbox>
                  <el-checkbox label="fees:write">寮費:編集</el-checkbox>
                </el-checkbox-group>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template #default="{ row }">
                <el-button type="primary" size="small" :loading="savingId === row.id" @click="handleSavePerm(row)">
                  権限を保存
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 新增角色弹窗 -->
          <el-dialog v-model="roleDialogVisible" title="新規役割追加" width="500px" :close-on-click-modal="false">
            <el-form :model="newRoleForm" label-width="100px">
              <el-form-item label="役割名" required>
                <el-input v-model="newRoleForm.name" placeholder="例：AUDITOR" />
              </el-form-item>
              <el-form-item label="表示名" required>
                <el-input v-model="newRoleForm.label" placeholder="例：監査者" />
              </el-form-item>
              <el-form-item label="説明">
                <el-input v-model="newRoleForm.description" type="textarea" :rows="2" placeholder="役割の説明" />
              </el-form-item>
              <el-form-item label="権限" required>
                <el-checkbox-group v-model="newRoleForm.permissions">
                  <el-checkbox label="dashboard:read">ダッシュボード</el-checkbox>
                  <el-checkbox label="dorms:read">寮:閲覧</el-checkbox>
                  <el-checkbox label="dorms:write">寮:編集</el-checkbox>
                  <el-checkbox label="rooms:read">部屋:閲覧</el-checkbox>
                  <el-checkbox label="rooms:write">部屋:編集</el-checkbox>
                  <el-checkbox label="checkins:read">入寮:閲覧</el-checkbox>
                  <el-checkbox label="checkins:write">入寮:編集</el-checkbox>
                  <el-checkbox label="checkouts:read">退寮:閲覧</el-checkbox>
                  <el-checkbox label="checkouts:write">退寮:編集</el-checkbox>
                  <el-checkbox label="fees:read">寮費:閲覧</el-checkbox>
                  <el-checkbox label="fees:write">寮費:編集</el-checkbox>
                </el-checkbox-group>
              </el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="roleDialogVisible = false">キャンセル</el-button>
              <el-button type="primary" :loading="roleSaving" @click="doAddRole">追加</el-button>
            </template>
          </el-dialog>
        </el-tab-pane>

        <!-- Excel数据导入 -->
        <el-tab-pane label="Excelデータインポート" name="import">
          <div style="padding: 20px 0;">
            <el-alert
              title="インポート手順"
              type="info"
              :closable="false"
              style="margin-bottom: 20px;"
            >
              <template #default>
                <ol style="margin: 8px 0; padding-left: 20px;">
                  <li>テンプレートに従ってExcelファイルを作成してください</li>
                  <li>ファイルをアップロードしてください（.xlsx形式のみ対応）</li>
                  <li>自動的にデータ検証が行われ、結果が表示されます</li>
                </ol>
              </template>
            </el-alert>

            <el-upload
              ref="uploadRef"
              drag
              :auto-upload="false"
              :on-change="handleFileChange"
              :limit="1"
              accept=".xlsx,.xls"
              style="max-width: 500px;"
            >
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">
                ファイルをここにドロップ または <em>クリックしてアップロード</em>
              </div>
              <template #tip>
                <div class="el-upload__tip">.xlsx / .xls ファイルのみ対応、最大10MB</div>
              </template>
            </el-upload>

            <div style="margin-top: 20px;">
              <el-button type="primary" :loading="importing" :disabled="!uploadFile" @click="handleImport">
                <el-icon><Upload /></el-icon>インポート実行
              </el-button>
              <el-button @click="handleDownloadTemplate">
                <el-icon><Download /></el-icon>テンプレートダウンロード
              </el-button>
            </div>

            <!-- 导入结果 -->
            <el-alert
              v-if="importResult"
              :title="importResult.message"
              :type="importResult.failedRows > 0 ? 'warning' : 'success'"
              :closable="false"
              style="margin-top: 16px;"
            />
          </div>
        </el-tab-pane>

        <!-- 操作日志 -->
        <el-tab-pane label="操作ログ" name="logs">
          <div class="search-form" style="padding: 16px; margin-bottom: 12px;">
            <el-form :model="logQuery" inline>
              <el-form-item label="操作者">
                <el-input v-model="logQuery.operator" placeholder="操作者" clearable style="width: 130px;" />
              </el-form-item>
              <el-form-item label="操作">
                <el-input v-model="logQuery.action" placeholder="操作内容" clearable style="width: 130px;" />
              </el-form-item>
              <el-form-item label="日付範囲">
                <el-date-picker
                  v-model="logDateRange"
                  type="daterange"
                  range-separator="〜"
                  start-placeholder="開始"
                  end-placeholder="終了"
                  value-format="YYYY-MM-DD"
                  style="width: 240px;"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="loadLogs">
                  <el-icon><Search /></el-icon>検索
                </el-button>
                <el-button @click="resetLogQuery">リセット</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-table :data="logs" stripe border v-loading="logLoading" style="width: 100%;">
            <el-table-column type="index" label="No." width="60" />
            <el-table-column prop="operator" label="操作者" width="110" />
            <el-table-column prop="action" label="操作" width="130" />
            <el-table-column prop="target" label="対象" min-width="130" />
            <el-table-column prop="result" label="結果" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.result === '成功' ? 'success' : 'danger'" size="small">
                  {{ row.result }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="timestamp" label="日時" width="170" />
            <el-table-column prop="detail" label="詳細" min-width="200" show-overflow-tooltip />
          </el-table>

          <el-pagination
            v-model:current-page="logQuery.page"
            v-model:page-size="logQuery.pageSize"
            :total="logTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            style="margin-top: 16px; justify-content: flex-end;"
            @change="loadLogs"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getRoles, updateRolePermissions, importExcel, getLogs, type Role, type OperationLog } from '@/api/system'

// ======== 角色权限管理 ========
const activeTab = ref('roles')
const roles = ref<(Role & { _perms: string[] })[]>([])
const savingId = ref('')

function roleTagType(name: string) {
  const map: Record<string, string> = { ADMIN: 'danger', MANAGER: 'warning', FINANCE: 'success', USER: 'info' }
  return map[name] || 'info'
}

function roleLabel(name: string) {
  const map: Record<string, string> = { ADMIN: '管理者', MANAGER: '寮管理者', FINANCE: '財務', USER: '一般' }
  return map[name] || name
}

function onPermChange(row: Role & { _perms: string[] }, val: string[]) {
  if (val.includes('all')) {
    row._perms = ['all']
  }
}

async function loadRoles() {
  const res = await getRoles()
  roles.value = res.data.list.map(r => ({
    ...r,
    _perms: [...r.permissions]
  }))
}

async function handleSavePerm(row: Role & { _perms: string[] }) {
  if (!row._perms || row._perms.length === 0) {
    ElMessage.warning('少なくとも1つの権限を選択してください')
    return
  }
  savingId.value = row.id
  try {
    await updateRolePermissions(row.id, row._perms)
    ElMessage.success('権限を更新しました')
  } catch (error: any) {
    ElMessage.error(error.message || '更新失敗')
  } finally {
    savingId.value = ''
  }
}

// ======== 新增角色 ========
const roleDialogVisible = ref(false)
const roleSaving = ref(false)
const newRoleForm = reactive({
  name: '',
  label: '',
  description: '',
  permissions: [] as string[]
})

function handleAddRole() {
  newRoleForm.name = ''
  newRoleForm.label = ''
  newRoleForm.description = ''
  newRoleForm.permissions = []
  roleDialogVisible.value = true
}

async function doAddRole() {
  if (!newRoleForm.name.trim() || !newRoleForm.label.trim()) {
    ElMessage.warning('役割名と表示名を入力してください')
    return
  }
  if (newRoleForm.permissions.length === 0) {
    ElMessage.warning('少なくとも1つの権限を選択してください')
    return
  }
  roleSaving.value = true
  try {
    // Mock: 添加到本地 roles 列表
    const newRole = {
      id: 'role_' + Date.now(),
      name: newRoleForm.name.trim().toUpperCase(),
      label: newRoleForm.label.trim(),
      description: newRoleForm.description,
      permissions: [...newRoleForm.permissions],
      createdAt: new Date().toISOString().split('T')[0],
      updatedAt: new Date().toISOString().split('T')[0],
      _perms: [...newRoleForm.permissions]
    }
    roles.value.push(newRole as any)
    ElMessage.success('新しい役割を追加しました')
    roleDialogVisible.value = false
  } catch (error: any) {
    ElMessage.error(error.message || '追加失敗')
  } finally {
    roleSaving.value = false
  }
}

// ======== Excel导入 ========
const uploadFile = ref<any>(null)
const importing = ref(false)
const importResult = ref<any>(null)

function handleFileChange(file: any) {
  uploadFile.value = file
  importResult.value = null
}

async function handleImport() {
  if (!uploadFile.value) {
    ElMessage.warning('ファイルを選択してください')
    return
  }
  importing.value = true
  try {
    const formData = new FormData()
    formData.append('file', uploadFile.value.raw)
    const res = await importExcel(formData)
    importResult.value = res.data
  } catch (error: any) {
    ElMessage.error(error.message || 'インポート失敗')
  } finally {
    importing.value = false
  }
}

function handleDownloadTemplate() {
  ElMessage.info('テンプレートダウンロード機能（モック）')
}

// ======== 操作日志 ========
const logs = ref<OperationLog[]>([])
const logTotal = ref(0)
const logLoading = ref(false)
const logDateRange = ref<string[]>([])

const logQuery = reactive({
  operator: '',
  action: '',
  startDate: '',
  endDate: '',
  page: 1,
  pageSize: 10
})

async function loadLogs() {
  // 校验日期范围不超过90天
  if (logDateRange.value && logDateRange.value.length === 2) {
    const start = new Date(logDateRange.value[0])
    const end = new Date(logDateRange.value[1])
    const diffDays = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24))
    if (diffDays > 90) {
      ElMessage.warning('ログの検索範囲は最大90日間です')
      return
    }
    logQuery.startDate = logDateRange.value[0]
    logQuery.endDate = logDateRange.value[1]
  } else {
    logQuery.startDate = ''
    logQuery.endDate = ''
  }
  logLoading.value = true
  try {
    const res = await getLogs(logQuery)
    logs.value = res.data.list
    logTotal.value = res.data.total
  } finally {
    logLoading.value = false
  }
}

function resetLogQuery() {
  logQuery.operator = ''
  logQuery.action = ''
  logDateRange.value = []
  logQuery.startDate = ''
  logQuery.endDate = ''
  logQuery.page = 1
  loadLogs()
}

onMounted(() => {
  loadRoles()
  loadLogs()
})
</script>
