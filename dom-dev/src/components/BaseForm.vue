// CodeGraphy: domain=common; type=Component
<template>
  <el-dialog
    v-model="visible"
    :title="title"
    :width="width"
    :close-on-click-modal="false"
    @closed="$emit('closed')"
  >
    <el-form ref="formRef" :model="form" :rules="rules" :label-width="labelWidth" class="dialog-form">
      <slot :form="form" />
    </el-form>
    <template #footer>
      <el-button @click="visible = false">{{ cancelText }}</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">
        {{ submitText }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
// CodeGraphy: domain=common; type=Component
import { ref, computed } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'

const props = withDefaults(defineProps<{
  modelValue: boolean
  title?: string
  width?: string
  labelWidth?: string
  rules?: FormRules
  form?: Record<string, any>
  submitting?: boolean
  submitText?: string
  cancelText?: string
}>(), {
  width: '550px',
  labelWidth: '100px',
  rules: () => ({}),
  form: () => ({}),
  submitting: false,
  submitText: '保存',
  cancelText: 'キャンセル'
})

const emit = defineEmits<{
  'update:modelValue': [v: boolean]
  submit: []
  closed: []
}>()

const formRef = ref<FormInstance>()

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

async function handleSubmit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  emit('submit')
}
</script>
