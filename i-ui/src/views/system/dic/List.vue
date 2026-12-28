<template>
  <div style="padding: 24px">
    <a-card title="字典管理">
      <a-form layout="inline" :model="query" style="margin-bottom: 16px">
        <a-form-item label="字典类型名称">
          <a-input v-model:value="query.dicName" placeholder="请输入字典类型名称" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="fetchData">查询</a-button>
          <a-button style="margin-left: 8px" @click="reset">重置</a-button>
        </a-form-item>
        <a-form-item style="margin-left: auto">
          <a-button type="primary" v-permission="'sys:dic:type:add'" @click="goAdd">新增</a-button>
        </a-form-item>
      </a-form>
      <a-table :columns="columns" :data-source="data" :pagination="pagination" :loading="loading" row-key="id" @change="onPageChange">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'isSystem'"><DictText dict-type="sys_yes_no" :value="record.isSystem" /></template>
          <template v-else-if="column.key === 'dicStatus'"><DictText dict-type="sys_status_code" :value="record.dicStatus" /></template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" v-permission="'sys:dic:type:update'" @click="goEdit(record)">编辑</a-button>
              <a-button type="link" @click="openData(record)">数据</a-button>
              <a-popconfirm title="确认删除?" @confirm="onDel(record)">
                <a-button type="link" danger v-permission="'sys:dic:type:del'">删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal v-model:open="dataOpen" :title="`${dataType?.dicName || dataType?.code || ''} - 字典数据`" width="760px" :footer="null">
      <div class="data-toolbar"><a-button type="primary" v-permission="'sys:dic:data:add'" @click="openDataForm()">新增数据</a-button></div>
      <a-table :columns="dataColumns" :data-source="dicData" :loading="dataLoading" row-key="id" :pagination="false">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'dicStatus'"><DictText dict-type="sys_status_code" :value="record.dicStatus" /></template>
          <template v-if="column.key === 'action'"><a-space><a-button type="link" v-permission="'sys:dic:data:update'" @click="openDataForm(record)">编辑</a-button><a-popconfirm title="确认删除?" @confirm="removeData(record)"><a-button type="link" v-permission="'sys:dic:data:del'" danger>删除</a-button></a-popconfirm></a-space></template>
        </template>
      </a-table>
    </a-modal>
    <a-modal v-model:open="dataFormOpen" :title="editingData ? '编辑字典数据' : '新增字典数据'" @ok="submitData">
      <a-form layout="vertical" :model="dataForm">
        <a-form-item label="显示名称" required><a-input v-model:value="dataForm.dicName" /></a-form-item>
        <a-form-item label="字典值" required><a-input v-model:value="dataForm.dicValue" /></a-form-item>
        <a-row :gutter="12"><a-col :span="12"><a-form-item label="排序"><a-input-number v-model:value="dataForm.firstSort" style="width:100%" /></a-form-item></a-col><a-col :span="12"><a-form-item label="状态"><a-select v-model:value="dataForm.dicStatus" style="width:100%" :options="[{ label: '启用', value: '1' }, { label: '停用', value: '0' }]" /></a-form-item></a-col></a-row>
        <a-form-item label="备注"><a-textarea v-model:value="dataForm.remark" /></a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { pageDicType, delDicType, oneDicTypeList, addDicData, updateDicData, delDicData } from '@/api/system/dic'
import DictText from '@/components/DictText.vue'

const router = useRouter()
const loading = ref(false)
const data = ref<any[]>([])
const query = reactive<any>({ dicName: '', pageIndex: 1, pageSize: 10 })
const pagination = reactive<any>({ current: 1, pageSize: 10, total: 0, showTotal: (t: number) => `共 ${t} 条` })
const dataOpen = ref(false)
const dataFormOpen = ref(false)
const dataLoading = ref(false)
const dataType = ref<any>()
const dicData = ref<any[]>([])
const editingData = ref(false)
const dataForm = reactive<any>({ id: undefined, dicTypeCode: '', dicName: '', dicValue: '', firstSort: 1, dicStatus: '1', remark: '' })

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id' },
  { title: '类型编码', dataIndex: 'code', key: 'code' },
  { title: '类型名称', dataIndex: 'dicName', key: 'dicName' },
  { title: '系统内置', dataIndex: 'isSystem', key: 'isSystem' },
  { title: '状态', dataIndex: 'dicStatus', key: 'dicStatus' },
  { title: '操作', key: 'action' }
]
const dataColumns = [
  { title: '显示名称', dataIndex: 'dicName', key: 'dicName' },
  { title: '字典值', dataIndex: 'dicValue', key: 'dicValue' },
  { title: '排序', dataIndex: 'firstSort', key: 'firstSort' },
  { title: '状态', dataIndex: 'dicStatus', key: 'dicStatus' },
  { title: '操作', key: 'action' }
]

async function fetchData() {
  loading.value = true
  try {
    const res: any = await pageDicType(query)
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
  query.dicName = ''
  query.pageIndex = 1
  fetchData()
}
function goAdd() {
  router.push('/system/dic/form')
}
function goEdit(record: any) {
  router.push({ path: '/system/dic/form', query: { id: record.id } })
}
async function onDel(record: any) {
  try {
    await delDicType({ id: record.id })
    message.success('删除成功')
    fetchData()
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

async function openData(record: any) {
  dataType.value = record
  dataOpen.value = true
  dataLoading.value = true
  try {
    const res: any = await oneDicTypeList({ dicTypeCode: record.code })
    const value = res?.data || res || []
    dicData.value = Array.isArray(value) ? value : value.list || value.records || []
  } catch (e: any) {
    message.error(e.message || '字典数据查询失败')
  } finally {
    dataLoading.value = false
  }
}

function openDataForm(record?: any) {
  editingData.value = !!record
  Object.assign(dataForm, record || { id: undefined, dicTypeCode: dataType.value?.code || '', dicName: '', dicValue: '', firstSort: 1, dicStatus: '1', remark: '' })
  dataForm.dicTypeCode = dataType.value?.code || dataForm.dicTypeCode
  dataFormOpen.value = true
}

async function submitData() {
  try {
    if (editingData.value) await updateDicData(dataForm)
    else await addDicData(dataForm)
    message.success('保存成功')
    dataFormOpen.value = false
    if (dataType.value) await openData(dataType.value)
  } catch (e: any) {
    message.error(e.message || '保存失败')
  }
}

async function removeData(record: any) {
  try {
    await delDicData({ id: record.id })
    message.success('删除成功')
    if (dataType.value) await openData(dataType.value)
  } catch (e: any) {
    message.error(e.message || '删除失败')
  }
}

onMounted(fetchData)
</script>

<style scoped>
.data-toolbar { margin-bottom: 16px; display: flex; justify-content: flex-end; }
</style>
