<template>
  <div class="page">
    <a-card title="在线用户">
      <a-form layout="inline" :model="query" class="toolbar">
        <a-form-item label="用户名"><a-input v-model:value="query.userName" allow-clear /></a-form-item>
        <a-form-item label="昵称"><a-input v-model:value="query.userNickName" allow-clear /></a-form-item>
        <a-button type="primary" @click="fetchData">查询</a-button>
        <a-button @click="reset">重置</a-button>
      </a-form>
      <a-table :columns="columns" :data-source="data" :loading="loading" row-key="id" :pagination="pagination" @change="change">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-popconfirm title="确认踢下线?" @confirm="operate(kickoutUser, { id: record.id })"><a-button type="link" v-permission="'sys:kickout:user'">踢下线</a-button></a-popconfirm>
              <a-button type="link" danger v-permission="'sys:disable:user'" @click="operate(disableUser, { id: record.id })">封禁30分钟</a-button>
              <a-button type="link" v-permission="'sys:disable:user:time'" @click="openDisableTime(record)">封禁至指定时间</a-button>
              <a-button type="link" v-permission="'sys:undisable:user'" @click="operate(undisableUser, { id: record.id })">解封</a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="timeOpen" title="封禁至指定时间" @ok="submitDisableTime">
      <a-form layout="vertical"><a-form-item label="解封时间" required><a-date-picker v-model:value="disableTime" show-time format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></a-form-item></a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { pageOnlineUser, kickoutUser, disableUser, disableUserToTime, undisableUser } from '@/api/system/online'

const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ userName: '', userNickName: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })
const timeOpen = ref(false)
const disableTime = ref<any>()
const disableRecord = ref<any>()
const columns = [
  { title: '用户名', dataIndex: 'userName', key: 'userName' },
  { title: '昵称', dataIndex: 'userNickName', key: 'userNickName' },
  { title: '部门', dataIndex: 'departmentName', key: 'departmentName' },
  { title: '手机号', dataIndex: 'phoneNum', key: 'phoneNum' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const r: any = await pageOnlineUser(query)
    const p = r?.data || r
    data.value = p.list || p.records || []
    pagination.total = p.size || p.total || 0
  } catch (e: any) {
    message.error(e.message || '在线用户查询失败')
  } finally {
    loading.value = false
  }
}
function change(p: any) { query.pageIndex = p.current; query.pageSize = p.pageSize; fetchData() }
function reset() { query.userName = ''; query.userNickName = ''; query.pageIndex = 1; fetchData() }
function openDisableTime(record: any) { disableRecord.value = record; disableTime.value = undefined; timeOpen.value = true }
async function submitDisableTime() {
  if (!disableRecord.value || !disableTime.value) return
  try {
    const value = disableTime.value?.toDate ? disableTime.value.toDate() : new Date(disableTime.value)
    await disableUserToTime({ id: disableRecord.value.id, toTime: value.toISOString() })
    message.success('用户已封禁至指定时间')
    timeOpen.value = false
    await fetchData()
  } catch (e: any) { message.error(e.message || '封禁失败') }
}
async function operate(fn: any, params: any) {
  try { await fn(params); message.success('操作成功'); await fetchData() }
  catch (e: any) { message.error(e.message || '操作失败') }
}
onMounted(fetchData)
</script>

<style scoped>
.page { padding: 0; }
.toolbar { margin-bottom: 16px; }
</style>
