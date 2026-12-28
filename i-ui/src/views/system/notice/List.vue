<template>
  <div style="padding: 24px">
    <a-card title="通知公告">
      <a-form layout="inline" :model="query" style="margin-bottom: 16px">
        <a-form-item label="标题">
          <a-input v-model:value="query.title" placeholder="请输入标题" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="fetchData">查询</a-button>
          <a-button style="margin-left: 8px" @click="reset">重置</a-button>
        </a-form-item>
        <a-form-item style="margin-left: auto">
          <a-button type="primary" v-permission="'sys:notice:add'" @click="goAdd">新增</a-button>
        </a-form-item>
      </a-form>
      <a-table :columns="columns" :data-source="data" :pagination="pagination" :loading="loading" row-key="id" @change="onPageChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'dicNotice'"><DictText dict-type="sys_notice_type" :value="record.dicNotice" /></template>
          <template v-else-if="column.key === 'dicStatus'"><DictText dict-type="sys_status_code" :value="record.dicStatus" /></template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" v-permission="'sys:notice:update'" @click="goEdit(record)">编辑</a-button>
              <a-popconfirm title="确认删除?" @confirm="onDel(record)">
                <a-button type="link" danger v-permission="'sys:notice:del'">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { pageNotice, delNotice } from '@/api/system/notice'
import DictText from '@/components/DictText.vue'

const router = useRouter()
const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ title: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '公告类型', dataIndex: 'dicNotice', key: 'dicNotice' },
  { title: '状态', dataIndex: 'dicStatus', key: 'dicStatus' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const res: any = await pageNotice(query)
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
  query.title = ''
  query.pageIndex = 1
  fetchData()
}
function goAdd() {
  router.push('/system/notice/form')
}
function goEdit(record: any) {
  router.push({ path: '/system/notice/form', query: { id: record.id } })
}
async function onDel(record: any) {
  try {
    await delNotice({ id: record.id })
    message.success('删除成功')
    fetchData()
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

onMounted(fetchData)
</script>
