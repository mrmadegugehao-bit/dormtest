// CodeGraphy: domain=common; type=Component
<template>
  <div class="search-form">
    <el-form :model="model" inline>
      <slot name="fields" />
      <el-form-item>
        <el-button type="primary" @click="$emit('search')">
          <el-icon><Search /></el-icon>{{ searchText }}
        </el-button>
        <el-button @click="$emit('reset')">{{ resetText }}</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  model: Record<string, any>
  searchText?: string
  resetText?: string
}>()

defineEmits<{
  search: []
  reset: []
}>()
</script>
