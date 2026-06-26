<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><SwitchButton /></el-icon>
      退寮申請作成
    </div>

    <div class="table-card" style="max-width: 700px;">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" size="large">
        <el-form-item label="退寮者氏名" prop="residentName">
          <el-input v-model="form.residentName" placeholder="氏名を入力" />
        </el-form-item>
        <el-form-item label="所属寮" prop="dormId">
          <el-select v-model="form.dormId" placeholder="寮を選択" style="width: 100%;" @change="onDormChange">
            <el-option v-for="d in dormOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部屋号" prop="roomId">
          <el-select v-model="form.roomId" placeholder="部屋を選択" style="width: 100%;" :disabled="!form.dormId">
            <el-option v-for="r in roomOptions" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="退寮予定日" prop="plannedDate">
          <el-date-picker
            v-model="form.plannedDate"
            type="date"
            placeholder="日付を選択"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="退寮理由" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="退寮理由を入力" />
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="form.remarks" type="textarea" :rows="2" placeholder="特記事項があれば入力" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            申請を提出する
          </el-button>
          <el-button @click="$router.back()">戻る</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { createCheckout } from '@/api/checkouts'
import { getDorms } from '@/api/dorms'
import { getRooms } from '@/api/rooms'
import type { Dorm, Room } from '@/api/mockData'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const dormOptions = ref<Dorm[]>([])
const roomOptions = ref<Room[]>([])

const form = reactive({
  residentName: '',
  dormId: '',
  roomId: '',
  plannedDate: '',
  reason: '',
  remarks: ''
})

const rules: FormRules = {
  residentName: [{ required: true, message: '氏名を入力してください', trigger: 'blur' }],
  dormId: [{ required: true, message: '所属寮を選択してください', trigger: 'change' }],
  roomId: [{ required: true, message: '部屋を選択してください', trigger: 'change' }],
  plannedDate: [
    { required: true, message: '退寮予定日を選択してください', trigger: 'change' },
    {
      validator: (_rule, value, callback) => {
        if (value && value < new Date().toISOString().split('T')[0]) {
          callback(new Error('退寮予定日は本日以降の日付を選択してください'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  reason: [{ required: true, message: '退寮理由を入力してください', trigger: 'blur' }]
}

async function loadDormOptions() {
  const res = await getDorms({ pageSize: 100 })
  dormOptions.value = res.data.list
}

async function onDormChange(dormId: string) {
  form.roomId = ''
  if (dormId) {
    const res = await getRooms({ dormId, pageSize: 100 })
    roomOptions.value = res.data.list.filter(r => r.status === 'IN_USE')
  } else {
    roomOptions.value = []
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await createCheckout(form)
    ElMessage.success('退寮申請を提出しました')
    router.push('/checkouts')
  } catch (error: any) {
    ElMessage.error(error.message || '申請失敗')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadDormOptions()
})
</script>
