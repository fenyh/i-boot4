<template>
  <div style="padding: 24px">
    <a-card title="用户管理">
      <a-form layout="inline" :model="query" style="margin-bottom: 16px">
        <a-form-item label="用户名">
          <a-input v-model:value="query.userName" placeholder="用户名" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="fetchData">查询</a-button>
          <a-button style="margin-left: 8px" @click="reset">重置</a-button>
        </a-form-item>
        <a-form-item style="margin-left: auto">
          <a-button type="primary" v-permission="'sys:user:add'" @click="goAdd">新增</a-button>
        </a-form-item>
      </a-form>
      <a-table :columns="columns" :data-source="data" :pagination="pagination" :loading="loading" row-key="id" @change="onPageChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'dicStatus'"><DictText dict-type="sys_status_code" :value="record.dicStatus" /></template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" v-permission="'sys:user:update'" @click="goEdit(record)">编辑</a-button>
              <a-button type="link" v-permission="'sys:user:reset'" @click="openReset(record)">重置密码</a-button>
              <a-switch v-permission="'sys:user:changeStatus'" :checked="record.dicStatus === '1'" checked-children="启用" un-checked-children="停用" @change="(checked: boolean) => onStatus(record, checked)" />
              <a-popconfirm title="确认删除?" @confirm="onDel(record)">
                <a-button type="link" danger v-permission="'sys:user:del'">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="resetOpen" title="重置密码" ok-text="确认" cancel-text="取消" @ok="submitReset">
      <a-input-password v-model:value="resetPsd" placeholder="请输入新密码" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { listUser, delUser, resetPassword, changeStatus } from '@/api/system/user'
import { encryptByRsa } from '@/utils/rsa'
import DictText from '@/components/DictText.vue'

const router = useRouter()
const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ userName: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })
const resetOpen = ref(false)
const resetRecord = ref<any>()
const resetPsd = ref('')

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '用户名', dataIndex: 'userName', key: 'userName' },
  { title: '昵称', dataIndex: 'userNickName', key: 'userNickName' },
  { title: '部门', dataIndex: 'departmentName', key: 'departmentName' },
  { title: '手机号', dataIndex: 'phoneNum', key: 'phoneNum' },
  { title: '状态', dataIndex: 'dicStatus', key: 'dicStatus' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const res: any = await listUser(query)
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
  query.userName = ''
  query.pageIndex = 1
  fetchData()
}
function goAdd() {
  router.push('/system/user/form')
}
function goEdit(record: any) {
  router.push({ path: '/system/user/form', query: { id: record.id } })
}
async function onDel(record: any) {
  try {
    await delUser({ id: record.id })
    message.success('删除成功')
    fetchData()
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

function openReset(record: any) { resetRecord.value = record; resetPsd.value = ''; resetOpen.value = true }
async function submitReset() {
  if (!resetRecord.value || !resetPsd.value) return
  await resetPassword({ id: resetRecord.value.id, psd: await encryptByRsa(resetPsd.value) })
  message.success('密码已重置'); resetOpen.value = false
}
async function onStatus(record: any, checked: boolean) {
  try { await changeStatus({ id: record.id, dicStatus: checked ? '1' : '0' }); record.dicStatus = checked ? '1' : '0'; message.success('状态已更新') }
  catch { record.dicStatus = checked ? '0' : '1' }
}

onMounted(fetchData)
</script>
