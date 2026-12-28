<template>
  <a-upload
    :before-upload="beforeUpload"
    :show-upload-list="false"
    accept=".xlsx,.xls"
  >
    <a-button :loading="loading">
      <template #icon><upload-outlined /></template>
      {{ title }}
    </a-button>
  </a-upload>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { message } from 'ant-design-vue'
import { UploadOutlined } from '@ant-design/icons-vue'
import request from '@/utils/request'

const props = withDefaults(
  defineProps<{
    title?: string
    action?: string
  }>(),
  {
    title: '导入 Excel',
    action: '/apis/sys/admin/file/upload'
  }
)

const emit = defineEmits<{
  (e: 'success', data: any): void
  (e: 'error', err: any): void
}>()

const loading = ref(false)

function beforeUpload(file: File) {
  const isExcel =
    file.type.includes('sheet') ||
    file.name.endsWith('.xlsx') ||
    file.name.endsWith('.xls')
  if (!isExcel) {
    message.error('只能上传 Excel 文件')
    return false
  }
  uploadExcel(file)
  return false
}

async function uploadExcel(file: File) {
  loading.value = true
  try {
    const form = new FormData()
    form.append('file', file)
    const res: any = await request.post(props.action, form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    message.success('导入成功')
    emit('success', res.data || res)
  } catch (e: any) {
    message.error(e.message || '导入失败')
    emit('error', e)
  } finally {
    loading.value = false
  }
}
</script>
