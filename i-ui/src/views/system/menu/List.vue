<template>
  <div style="padding: 24px">
    <a-card title="菜单管理">
      <a-form layout="inline" :model="query" style="margin-bottom: 16px">
        <a-form-item label="菜单名称">
          <a-input v-model:value="query.menuName" placeholder="请输入菜单名称" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="fetchData">查询</a-button>
          <a-button style="margin-left: 8px" @click="reset">重置</a-button>
        </a-form-item>
        <a-form-item style="margin-left: auto">
          <a-button type="primary" v-permission="'sys:menu:add'" @click="goAdd">新增</a-button>
        </a-form-item>
      </a-form>
      <a-table :columns="columns" :data-source="data" :loading="loading" row-key="id" :pagination="false">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'dicType'"><DictText dict-type="sys_menu_type" :value="record.dicType" /></template>
          <template v-else-if="column.key === 'dicStatus'"><DictText dict-type="sys_status_code" :value="record.dicStatus" /></template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" v-permission="'sys:menu:update'" @click="goEdit(record)">编辑</a-button>
              <a-popconfirm title="确认删除?" @confirm="onDel(record)">
                <a-button type="link" danger v-permission="'sys:menu:del'">删除</a-button>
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
import { listMenu, delMenu } from '@/api/system/menu'
import DictText from '@/components/DictText.vue'

const router = useRouter()
const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ menuName: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '菜单名称', dataIndex: 'menuName', key: 'menuName' },
  { title: '权限标识', dataIndex: 'permissionMark', key: 'permissionMark' },
  { title: '类型', dataIndex: 'dicType', key: 'dicType' },
  { title: '组件路径', dataIndex: 'modulePath', key: 'modulePath' },
  { title: '状态', dataIndex: 'dicStatus', key: 'dicStatus' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const res: any = await listMenu(query)
    const list = res?.data || res || []
    const flat = Array.isArray(list) ? list : (list.records || list.rows || list.list || [])
    data.value = toTree(flat)
  } catch (e: any) {
    message.error(e.message || '查询失败')
  } finally {
    loading.value = false
  }
}

function toTree(list: any[]) {
  const nodes = list.map(item => ({ ...item, children: [] as any[] }))
  const map = new Map(nodes.map(item => [String(item.id), item]))
  const roots: any[] = []
  nodes.forEach(item => {
    const parent = map.get(String(item.parentId ?? item.pId ?? 0))
    if (parent && parent.id !== item.id) parent.children.push(item)
    else roots.push(item)
  })
  const sort = (items: any[]) => items.sort((a, b) => (a.firstSort || 0) - (b.firstSort || 0)).map(item => { if (!item.children.length) delete item.children; else sort(item.children); return item })
  return sort(roots)
}
function reset() {
  query.menuName = ''
  fetchData()
}
function goAdd() {
  router.push('/system/menu/form')
}
function goEdit(record: any) {
  router.push({ path: '/system/menu/form', query: { id: record.id } })
}
async function onDel(record: any) {
  try {
    await delMenu({ id: record.id })
    message.success('删除成功')
    fetchData()
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

onMounted(fetchData)
</script>
