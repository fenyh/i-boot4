<template>
  <a-card :title="title">
    <a-alert type="info" show-icon :message="notice" />
    <a-form layout="inline" class="toolbar" @finish="search">
      <a-form-item label="资源地址">
        <a-input v-model:value="query.apiUri" allow-clear />
      </a-form-item>
      <a-button type="primary" html-type="submit">查询</a-button>
      <a-button @click="reset">重置</a-button>
      <a-button v-permission="permission + ':add'" type="primary" class="push" @click="open()">新增</a-button>
    </a-form>
    <a-table :columns="columns" :data-source="rows" :loading="loading" row-key="id"
      :pagination="pagination" @change="change">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">{{ record.dicStatus === '1' ? '启用' : '停用' }}</template>
        <a-space v-if="column.key === 'action'">
          <a-button v-permission="permission + ':update'" type="link" @click="open(record)">编辑</a-button>
          <a-popconfirm title="确认删除此规则？" @confirm="remove(record.id)">
            <a-button v-permission="permission + ':del'" type="link" danger>删除</a-button>
          </a-popconfirm>
        </a-space>
      </template>
    </a-table>
    <a-modal v-model:open="visible" :title="form.id ? '编辑规则' : '新增规则'" destroy-on-close
      ok-text="保存" cancel-text="取消" @ok="submit">
      <a-form ref="editor" layout="vertical" :model="form">
        <slot :form="form" />
        <a-form-item label="状态">
          <a-radio-group v-model:value="form.dicStatus" :options="statuses" />
        </a-form-item>
        <a-form-item label="提示语">
          <a-input v-model:value="form.message" :maxlength="255" />
        </a-form-item>
      </a-form>
    </a-modal>
  </a-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { message, type FormInstance, type TableColumnsType } from 'ant-design-vue'

type Rule = { id?: string, apiUri: string, dicStatus: string, message: string, [key: string]: any }
type Request = (data: any) => Promise<any>
const props = defineProps<{
  title: string
  notice: string
  permission: string
  defaults: Rule
  fields: TableColumnsType
  page: Request
  add: Request
  update: Request
  del: Request
}>()

const statuses = [{ label: '启用', value: '1' }, { label: '停用', value: '0' }]
const columns = [...props.fields, { title: '状态', key: 'status' }, { title: '操作', key: 'action' }]
const query = reactive({ apiUri: '' })
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })
const rows = ref<Rule[]>([])
const loading = ref(false)
const visible = ref(false)
const editor = ref<FormInstance>()
const form = ref<Rule>({ ...props.defaults })

async function fetchData() {
  loading.value = true
  try {
    const { data } = await props.page({
      apiUri: query.apiUri.trim() || undefined, pageIndex: pagination.current, pageSize: pagination.pageSize
    })
    rows.value = data.list
    pagination.total = data.size
  } finally {
    loading.value = false
  }
}

function change(page: { current: number, pageSize: number }) {
  pagination.current = page.current
  pagination.pageSize = page.pageSize
  fetchData()
}

function search() {
  pagination.current = 1
  fetchData()
}

function reset() {
  query.apiUri = ''
  search()
}

function open(record?: Rule) {
  form.value = { ...props.defaults }
  if (record) {
    form.value.id = record.id
    for (const key of Object.keys(props.defaults)) form.value[key] = record[key] ?? props.defaults[key]
  }
  visible.value = true
}

async function submit() {
  try {
    await editor.value!.validate()
  } catch {
    return
  }
  const save = form.value.id ? props.update : props.add
  const { data } = await save(form.value)
  if (!data) return message.error('规则未保存')
  visible.value = false
  message.success('已保存，重启各 API 实例后生效')
  await fetchData()
}

async function remove(id: string) {
  const { data } = await props.del({ id })
  if (!data) return message.error('规则未删除')
  message.success('已删除，重启各 API 实例后生效')
  if (rows.value.length === 1 && pagination.current > 1) pagination.current--
  await fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.toolbar { margin: 16px 0; gap: 8px; }
.push { margin-left: auto; }
</style>
