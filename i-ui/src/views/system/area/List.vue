<template>
  <div class="page">
    <a-card title="地区管理">
      <div class="toolbar">
        <a-input-number v-model:value="rootCode" :min="0" placeholder="父级编码，0查一级" />
        <a-button type="primary" @click="loadRoot">查询</a-button>
        <a-button @click="rootCode = 0; loadRoot()">重置</a-button>
        <a-button type="primary" class="push" v-permission="'sys:area:add'" @click="openForm()">新增地区</a-button>
      </div>
      <a-table
        :columns="columns"
        :data-source="data"
        :loading="loading"
        row-key="id"
        :pagination="false"
        :expandable="{ childrenColumnName: 'children', expandedRowKeys }"
        @expand="onExpand"
        @expandedRowsChange="expandedRowKeys = $event"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" v-permission="'sys:area:update'" @click="openForm(record)">编辑</a-button>
              <a-popconfirm title="确认删除?" @confirm="remove(record)"><a-button type="link" danger v-permission="'sys:area:del'">删除</a-button></a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="formOpen" :title="editing ? '编辑地区' : '新增地区'" @ok="submit">
      <a-form layout="vertical" :model="form">
        <a-form-item label="地区名称" required><a-input v-model:value="form.name" /></a-form-item>
        <a-row :gutter="12">
          <a-col :span="12"><a-form-item label="地区编码" required><a-input-number v-model:value="form.code" style="width:100%" /></a-form-item></a-col>
          <a-col :span="12"><a-form-item label="父级编码" required><a-input-number v-model:value="form.parentCode" style="width:100%" /></a-form-item></a-col>
        </a-row>
        <a-form-item label="层级" required><a-input-number v-model:value="form.level" :min="1" style="width:100%" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getArea, getAreaChildren, addArea, updateArea, delArea } from '@/api/system/area'

const loading = ref(false)
const rootCode = ref<number | undefined>(0)
const data = ref<any[]>([])
const expandedRowKeys = ref<Array<string | number>>([])
const formOpen = ref(false)
const editing = ref(false)
const form = reactive<any>({ id: undefined, parentCode: 0, name: '', code: undefined, level: 1 })
const columns = [
  { title: '区域名称', dataIndex: 'name', key: 'name' },
  { title: '区域编码', dataIndex: 'code', key: 'code' },
  { title: '父级编码', dataIndex: 'pCode', key: 'pCode' },
  { title: '层级', dataIndex: 'level', key: 'level' },
  { title: '操作', key: 'action' }
]

async function loadRoot() {
  loading.value = true
  try {
    const r: any = await getArea({ pCode: rootCode.value || 0 })
    const items = r?.data || r || []
    data.value = (Array.isArray(items) ? items : []).map((x: any) => ({ ...x, children: [], childrenLoaded: false }))
    expandedRowKeys.value = []
  } catch (e: any) {
    message.error(e.message || '地区查询失败')
  } finally {
    loading.value = false
  }
}

async function onExpand(expanded: boolean, record: any) {
  if (expanded && !record.childrenLoaded) await loadChildren(record)
}

async function loadChildren(record: any) {
  record.childrenLoaded = true
  try {
    const r: any = await getAreaChildren({ code: record.code })
    const all = r?.data || r || []
    const descendants = (Array.isArray(all) ? all : []).filter((item: any) => String(item.code) !== String(record.code))
    if (!descendants.length) {
      delete record.children
      expandedRowKeys.value = expandedRowKeys.value.filter(key => key !== record.id)
      data.value = [...data.value]
      return
    }
    record.children = toAreaTree(descendants, record.code)
    data.value = [...data.value]
  } catch (e: any) {
    record.childrenLoaded = false
    expandedRowKeys.value = expandedRowKeys.value.filter(key => key !== record.id)
    message.error(e.message || '下级地区查询失败')
  }
}

function toAreaTree(items: any[], rootCode: number | string) {
  const nodes = items.map((item: any) => ({ ...item, children: [] as any[], childrenLoaded: true }))
  const byCode = new Map(nodes.map((item: any) => [String(item.code), item]))
  const roots: any[] = []
  nodes.forEach((item: any) => {
    const parentCode = item.parentCode ?? item.pCode
    const parent = byCode.get(String(parentCode))
    if (String(parentCode) === String(rootCode) || !parent) roots.push(item)
    else parent.children.push(item)
  })
  const clean = (list: any[]) => list
    .sort((a, b) => Number(a.code) - Number(b.code))
    .map(item => {
      if (item.children.length) clean(item.children)
      else delete item.children
      return item
    })
  return clean(roots)
}

function openForm(record?: any) {
  editing.value = !!record
  Object.assign(form, record ? { ...record, parentCode: record.parentCode ?? record.pCode } : { id: undefined, parentCode: rootCode.value || 0, name: '', code: undefined, level: rootCode.value ? 2 : 1 })
  formOpen.value = true
}

async function submit() {
  try {
    if (editing.value) await updateArea(form)
    else await addArea(form)
    message.success('保存成功')
    formOpen.value = false
    await loadRoot()
  } catch (e: any) {
    message.error(e.message || '保存失败')
  }
}

async function remove(record: any) {
  try {
    await delArea({ id: record.id })
    message.success('删除成功')
    await loadRoot()
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

onMounted(loadRoot)
</script>

<style scoped>
.page { padding: 0; }
.toolbar { display: flex; gap: 8px; margin-bottom: 16px; }
.push { margin-left: auto; }
</style>
