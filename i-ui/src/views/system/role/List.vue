<template>
  <div style="padding: 24px">
    <a-card title="角色管理">
      <a-form layout="inline" :model="query" style="margin-bottom: 16px">
        <a-form-item label="角色名称">
          <a-input v-model:value="query.roleName" placeholder="请输入角色名称" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="fetchData">查询</a-button>
          <a-button style="margin-left: 8px" @click="reset">重置</a-button>
        </a-form-item>
        <a-form-item style="margin-left: auto">
          <a-button type="primary" v-permission="'sys:role:add'" @click="goAdd">新增</a-button>
        </a-form-item>
      </a-form>
      <a-table :columns="columns" :data-source="data" :pagination="pagination" :loading="loading" row-key="id" @change="onPageChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'dicStatus'"><DictText dict-type="sys_status_code" :value="record.dicStatus" /></template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" v-permission="'sys:role:update'" @click="goEdit(record)">编辑</a-button>
              <a-button type="link" v-permission="'sys:role:menu:add'" @click="openMenuAuth(record)">菜单授权</a-button>
              <a-button type="link" v-permission="'sys:role:user:add'" @click="openUserAuth(record)">分配用户</a-button>
              <a-popconfirm title="确认删除?" @confirm="onDel(record)">
                <a-button type="link" danger v-permission="'sys:role:del'">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="menuAuthOpen" title="菜单授权" ok-text="保存" cancel-text="取消" @ok="saveMenuAuth">
      <a-tree v-model:checked-keys="checkedMenuIds" checkable default-expand-all :tree-data="menuTree" :field-names="{ title: 'title', key: 'key', children: 'children' }" />
    </a-modal>
    <a-modal v-model:open="userAuthOpen" title="分配用户" ok-text="保存" cancel-text="取消" @ok="saveUserAuth">
      <a-select v-model:value="checkedUserIds" mode="multiple" show-search option-filter-prop="label" style="width: 100%" placeholder="请选择用户" :options="userOptions" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { listRole, delRole, getRoleMenu, addRoleMenu, addRoleUser, listRoleUser } from '@/api/system/role'
import { listUser } from '@/api/system/user'
import { listMenu } from '@/api/system/menu'
import DictText from '@/components/DictText.vue'

const router = useRouter()
const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ roleName: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })
const menuAuthOpen = ref(false)
const menuAuthRoleId = ref<number | string>()
const checkedMenuIds = ref<Array<string | number>>([])
const menuTree = ref<any[]>([])
const userAuthOpen = ref(false)
const userAuthRoleId = ref<number | string>()
const checkedUserIds = ref<Array<string | number>>([])
const userOptions = ref<any[]>([])

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '角色名称', dataIndex: 'roleName', key: 'roleName' },
  { title: '权限标识', dataIndex: 'mark', key: 'mark' },
  { title: '状态', dataIndex: 'dicStatus', key: 'dicStatus' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const res: any = await listRole(query)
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
  query.roleName = ''
  query.pageIndex = 1
  fetchData()
}
function goAdd() {
  router.push('/system/role/form')
}
function goEdit(record: any) {
  router.push({ path: '/system/role/form', query: { id: record.id } })
}
async function onDel(record: any) {
  try {
    await delRole({ id: record.id })
    message.success('删除成功')
    fetchData()
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}
function toMenuTree(list: any[]) {
  const nodes = list.map(item => ({ title: item.menuName, key: String(item.id), id: item.id, children: [] as any[] }))
  const map = new Map(nodes.map(item => [String(item.id), item])); const roots: any[] = []
  nodes.forEach(item => { const source = list.find(x => String(x.id) === String(item.id)); const parentId = source?.parentId ?? source?.pId ?? 0; const parent = map.get(String(parentId)); if (parent) parent.children.push(item); else roots.push(item) })
  const clean = (items: any[]) => items.map(item => { if (!item.children.length) delete item.children; else clean(item.children); return item })
  return clean(roots)
}
async function openMenuAuth(record: any) {
  menuAuthRoleId.value = record.id
  const [allRes, selectedRes]: any[] = await Promise.all([listMenu({}), getRoleMenu({ id: record.id })])
  const all = allRes?.data || allRes || []; const selected = selectedRes?.data || selectedRes || {}
  menuTree.value = toMenuTree(Array.isArray(all) ? all : all.records || all.list || [])
  checkedMenuIds.value = (selected.menuIds || []).map((id: any) => String(id)); menuAuthOpen.value = true
}
async function saveMenuAuth() {
  if (!menuAuthRoleId.value) return
  await addRoleMenu({ roleId: menuAuthRoleId.value, menuIds: checkedMenuIds.value.map(id => Number(id)) })
  message.success('菜单授权已保存'); menuAuthOpen.value = false
}

async function openUserAuth(record: any) {
  userAuthRoleId.value = record.id
  const [allRes, selectedRes]: any[] = await Promise.all([
    listUser({ pageIndex: 1, pageSize: 500 }),
    listRoleUser({ id: record.id, pageIndex: 1, pageSize: 500 })
  ])
  const all = allRes?.data || allRes || {}
  const users = all.records || all.rows || all.list || []
  userOptions.value = users.map((u: any) => ({ label: `${u.userName || ''}${u.userNickName ? `（${u.userNickName}）` : ''}`, value: String(u.id) }))
  const selected = selectedRes?.data || selectedRes || {}
  const selectedUsers = selected.records || selected.rows || selected.list || []
  checkedUserIds.value = selectedUsers.map((u: any) => String(u.id ?? u.userId))
  userAuthOpen.value = true
}

async function saveUserAuth() {
  if (!userAuthRoleId.value) return
  await addRoleUser({ id: userAuthRoleId.value, userIds: checkedUserIds.value.map(id => Number(id)) })
  message.success('用户分配已保存')
  userAuthOpen.value = false
}

onMounted(fetchData)
</script>
