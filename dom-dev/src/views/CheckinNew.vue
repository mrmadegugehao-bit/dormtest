<template>
  <div class="page-container">
    <div class="page-title">
      <el-icon><UserFilled /></el-icon>
      入寮申請作成
    </div>

    <div class="table-card" style="max-width: 700px;">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" size="large">
        <el-form-item label="申請者氏名" prop="applicantName">
          <el-input v-model="form.applicantName" placeholder="氏名を入力" />
        </el-form-item>
        <el-form-item label="社員種別" prop="applicantType">
          <el-radio-group v-model="form.applicantType">
            <el-radio value="JAPANESE">日本人社員</el-radio>
            <el-radio value="CHINA_ASSIGNMENT">中国出向者</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="性別" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="MALE">男性</el-radio>
            <el-radio value="FEMALE">女性</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="希望寮" prop="preferredDormId">
          <el-select v-model="form.preferredDormId" placeholder="寮を選択" style="width: 100%;">
            <el-option v-for="d in dormOptions" :key="d.id" :label="`${d.name}（${d.occupiedCount}/${d.capacity}名）`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="希望入寮日" prop="preferredDate">
          <el-date-picker
            v-model="form.preferredDate"
            type="date"
            placeholder="日付を選択"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="備考">
          <el-input v-model="form.remarks" type="textarea" :rows="3" placeholder="特記事項があれば入力" />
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
import { createCheckin } from '@/api/checkins'
import { getDorms } from '@/api/dorms'
import type { Dorm } from '@/api/mockData'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)
const dormOptions = ref<Dorm[]>([])

const form = reactive({
  applicantName: '',
  applicantType: 'JAPANESE',
  gender: 'MALE',
  preferredDormId: '',
  preferredDate: '',
  remarks: ''
})

const rules: FormRules = {
  applicantName: [{ required: true, message: '氏名を入力してください', trigger: 'blur' }],
  applicantType: [{ required: true, message: '社員種別を選択してください', trigger: 'change' }],
  gender: [{ required: true, message: '性別を選択してください', trigger: 'change' }],
  preferredDormId: [{ required: true, message: '希望寮を選択してください', trigger: 'change' }],
  preferredDate: [
    { required: true, message: '希望入寮日を選択してください', trigger: 'change' },
    {
      validator: (_rule, value, callback) => {
        if (value && value < new Date().toISOString().split('T')[0]) {
          callback(new Error('希望入寮日は本日以降の日付を選択してください'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ]
}

async function loadDormOptions() {
  const res = await getDorms({ pageSize: 100 })
  dormOptions.value = res.data.list
}

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  // 校验性别与寮类型一致性
  const selectedDorm = dormOptions.value.find(d => d.id === form.preferredDormId)
  if (selectedDorm && selectedDorm.genderType !== form.gender) {
    ElMessage.warning(`選択した寮「${selectedDorm.name}」は${selectedDorm.genderType === 'MALE' ? '男性' : '女性'}専用です。性別を一致させてください。`)
    return
  }

  submitting.value = true
  try {
    await createCheckin(form)
    ElMessage.success('入寮申請を提出しました')
    router.push('/checkins')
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
