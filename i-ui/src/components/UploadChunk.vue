<template>
  <div>
    <a-upload-dragger
      :before-upload="beforeUpload"
      :file-list="fileList"
      :multiple="false"
      :show-upload-list="true"
    >
      <p class="ant-upload-drag-icon">
        <inbox-outlined />
      </p>
      <p class="ant-upload-text">点击或拖拽文件到此区域上传</p>
      <p class="ant-upload-hint">支持分片上传，大文件自动分片（每片 5MB）</p>
    </a-upload-dragger>
    <a-progress v-if="percent > 0 && percent < 100" :percent="percent" style="margin-top: 12px" />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { message } from 'ant-design-vue'
import { InboxOutlined } from '@ant-design/icons-vue'
import request from '@/utils/request'

const emit = defineEmits<{
  (e: 'success', data: any): void
}>()

const fileList = ref<any[]>([])
const percent = ref(0)
const CHUNK_SIZE = 5 * 1024 * 1024

function beforeUpload(file: File) {
  fileList.value = [
    {
      uid: '-1',
      name: file.name,
      status: 'uploading'
    }
  ]
  handleChunkUpload(file)
  return false
}

async function handleChunkUpload(file: File) {
  try {
    percent.value = 1
    // 1. 初始化分片
    const initRes: any = await request.get('/apis/sys/admin/file/part/upload/init', {
      params: {
        originalFilename: file.name
      }
    })
    const initData = initRes.data || initRes
    const uploadId = initData.id
    // 2. 逐片上传
    const totalChunks = Math.ceil(file.size / CHUNK_SIZE)
    for (let i = 0; i < totalChunks; i++) {
      const start = i * CHUNK_SIZE
      const end = Math.min(file.size, start + CHUNK_SIZE)
      const chunk = file.slice(start, end)
      const form = new FormData()
      form.append('file', chunk)
      await request.post('/apis/sys/admin/file/part/upload', form, {
        params: {
          id: uploadId,
          partNumber: i + 1
        },
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      percent.value = Math.round(((i + 1) / totalChunks) * 90)
    }
    // 3. 合片
    const completeRes: any = await request.post('/apis/sys/admin/file/part/upload/complete', {
      id: uploadId
    })
    percent.value = 100
    message.success('上传成功')
    fileList.value = [
      {
        uid: '-1',
        name: file.name,
        status: 'done'
      }
    ]
    emit('success', completeRes.data || completeRes)
  } catch (e: any) {
    message.error(e.message || '上传失败，已回退为普通上传')
    // 回退普通上传
    try {
      const form = new FormData()
      form.append('file', file)
      const res: any = await request.post('/apis/sys/admin/file/upload', form, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      message.success('普通上传成功')
      emit('success', res.data || res)
      percent.value = 100
    } catch (err: any) {
      message.error(err.message || '上传失败')
      percent.value = 0
      fileList.value = []
    }
  }
}
</script>
