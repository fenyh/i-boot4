<template>
  <div style="padding: 24px">
    <a-card title="操作日志">
      <a-form layout="inline" :model="query" style="margin-bottom: 16px">
        <a-form-item label="模块">
          <a-input v-model:value="query.moduleName" placeholder="请输入模块名称" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="fetchData">查询</a-button>
          <a-button style="margin-left: 8px" @click="reset">重置</a-button>
        </a-form-item>
      </a-form>
      <a-table :columns="columns" :data-source="data" :pagination="pagination" :loading="loading" row-key="id" @change="onPageChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-button type="link" v-permission="'sys:operation:log:get'" @click="goDetail(record)">详情</a-button>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="detailOpen" title="操作日志详情" :footer="null">
      <a-descriptions bordered :column="1" v-if="detail">
        <a-descriptions-item label="模块">{{ detail.moduleName }}</a-descriptions-item>
        <a-descriptions-item label="操作人">{{ detail.operationUserName }}</a-descriptions-item>
        <a-descriptions-item label="操作类型">{{ detail.operationType }}</a-descriptions-item>
        <a-descriptions-item label="请求地址">{{ detail.requestUrl }}</a-descriptions-item>
        <a-descriptions-item label="请求参数"><pre>{{ detail.requestParam }}</pre></a-descriptions-item>
        <a-descriptions-item label="返回结果"><pre>{{ detail.result }}</pre></a-descriptions-item>
      </a-descriptions>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { pageOperationLog, getOperationLog } from '@/api/system/log'

const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ moduleName: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })
const detailOpen = ref(false)
const detail = ref<any>()

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '模块', dataIndex: 'moduleName', key: 'moduleName' },
  { title: '操作类型', dataIndex: 'operationType', key: 'operationType' },
  { title: '操作人', dataIndex: 'operationUserName', key: 'operationUserName' },
  { title: '耗时(ms)', dataIndex: 'timeConsuming', key: 'timeConsuming' },
  { title: '时间', dataIndex: 'createTime', key: 'createTime' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const res: any = await pageOperationLog(query)
    const page = res.data || res
    data.value = page.records || page.rows || page.list || []
    pagination.total = page.size ?? page.total ?? 0
  } catch (e: any) {
    message.error(e.message || '查询失败')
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
function reset() {
  query.moduleName = ''
  query.pageIndex = 1
  fetchData()
}
async function goDetail(record: any) {
  try { const res: any = await getOperationLog({ id: record.id }); detail.value = res?.data || res; detailOpen.value = true }
  catch (e: any) { message.error(e.message || '加载详情失败') }
}

onMounted(fetchData)
</script>
