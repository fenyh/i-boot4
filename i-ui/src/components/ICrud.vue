<template>
  <a-card :title="title">
    <a-space wrap style="margin-bottom:16px">
      <a-input v-model:value="keyword" allow-clear :placeholder="searchLabel" @press-enter="load(1)" />
      <a-button type="primary" @click="load(1)">查询</a-button>
      <a-button @click="reset">重置</a-button>
      <a-button v-permission="permission + ':add'" @click="open()">新增</a-button>
    </a-space>
    <a-table row-key="id" :columns="columns" :data-source="rows" :loading="loading"
      :pagination="pagination" @change="changePage">
      <template #bodyCell="{ column, record }">
        <a-space v-if="column.key === 'actions'">
          <a-button type="link" v-permission="permission + ':update'" @click="open(record)">编辑</a-button>
          <a-popconfirm title="确认删除？" @confirm="remove(record.id)">
            <a-button type="link" danger v-permission="permission + ':del'">删除</a-button>
          </a-popconfirm>
        </a-space>
      </template>
    </a-table>
    <a-modal v-model:open="visible" :title="draft.id ? '编辑' : '新增'" :confirm-loading="saving"
      destroy-on-close @ok="save">
      <a-form layout="vertical" ref="form" :model="draft">
        <a-form-item v-for="field in fields" :key="field.name" :name="field.name"
          :label="field.label" :rules="[{ required: field.required, message: '请填写' + field.label }]">
          <a-input-number v-if="field.numeric" v-model:value="draft[field.name]" string-mode style="width:100%" />
          <a-input v-else v-model:value="draft[field.name]" :maxlength="field.length" />
        </a-form-item>
      </a-form>
    </a-modal>
  </a-card>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import type { FormInstance } from 'ant-design-vue'
import type { CrudApi, CrudRow, Field } from '@/api/crud'

const props = defineProps<{
  title: string
  permission: string
  api: CrudApi
  fields: Field[]
}>()
const columns = computed(() => [
  ...props.fields.map(f => ({ title: f.label, dataIndex: f.name, key: f.name })),
  { title: '操作', key: 'actions' }
])
const searchLabel = computed(() => '搜索' + props.fields.find(f => !f.numeric)?.label)
const rows = ref<CrudRow[]>([])
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })
const keyword = ref('')
const loading = ref(false)
const visible = ref(false)
const saving = ref(false)
const draft = ref<CrudRow>({})
const form = ref<FormInstance>()

async function load(current: number) {
  loading.value = true
  try {
    const page = await props.api.page({ keyword: keyword.value, pageIndex: current, pageSize: pagination.pageSize })
    rows.value = page.list
    pagination.current = current
    pagination.total = page.size
  } finally {
    loading.value = false
  }
}

function changePage(page: { current: number; pageSize: number }) {
  pagination.pageSize = page.pageSize
  load(page.current)
}

function reset() {
  keyword.value = ''
  load(1)
}

function open(row: CrudRow = {}) {
  draft.value = { ...row }
  visible.value = true
}

async function save() {
  await form.value?.validate()
  saving.value = true
  try {
    const row = draft.value
    if (row.id) await props.api.update(row)
    else await props.api.add(row)
    visible.value = false
    await load(row.id ? pagination.current : 1)
  } finally {
    saving.value = false
  }
}

async function remove(id: string) {
  await props.api.del(id)
  await load(rows.value.length === 1 ? Math.max(1, pagination.current - 1) : pagination.current)
}

onMounted(() => load(1))
</script>
