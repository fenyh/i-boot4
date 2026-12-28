<template>
  <div style="padding: 24px">
    <a-card title="文件管理">
      <a-form layout="inline" :model="query" style="margin-bottom: 16px">
        <a-form-item label="文件名">
          <a-input v-model:value="query.originalFilename" placeholder="请输入文件名" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" v-permission="'sys:file:page'" @click="fetchData">查询</a-button>
        </a-form-item>
        <a-form-item style="margin-left: auto">
          <UploadChunk @success="fetchData" />
        </a-form-item>
      </a-form>
      <a-table :columns="columns" :data-source="data" :pagination="pagination" :loading="loading" row-key="id" @change="onPageChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" @click="onDownload(record)">下载</a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import UploadChunk from '@/components/UploadChunk.vue'
import { pageFiles } from '@/api/system/file'

const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ originalFilename: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '文件名', dataIndex: 'originalFilename', key: 'originalFilename' },
  { title: '大小', dataIndex: 'size', key: 'size' },
  { title: '上传时间', dataIndex: 'createTime', key: 'createTime' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const res: any = await pageFiles(query)
    const page = res.data || res
    data.value = page.list || page.records || page.rows || []
    pagination.total = page.size || page.total || 0
  } catch (e: any) {
    data.value = []
  } finally {
    loading.value = false
  }
}

function onPageChange(p: any) {
  pagination.current = p.current
  query.pageIndex = p.current
  query.pageSize = p.pageSize
  fetchData()
}
function onDownload(record: any) {
  if (record.url) {
    window.open(record.url, '_blank', 'noopener,noreferrer')
    return
  }
  message.info('该文件暂无可用下载地址')
}

onMounted(fetchData)
</script>
