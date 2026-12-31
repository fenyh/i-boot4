<template>
  <a-card :title="title">
    <a-space wrap style="margin-bottom:16px">
      <a-input v-model:value="keyword" allow-clear :placeholder="searchLabel" @press-enter="load(1)" />
      <DictSelect v-for="field in dictFields" :key="field.name" v-model="filters[field.name]"
        :dict-type="field.dictType" :placeholder="field.label" style="min-width:140px" />
      <a-space v-for="field in rangeFields" :key="field.name" :size="4">
        {{ field.label }}
        <template v-for="bound in bounds" :key="bound.key">
          <a-input-number v-if="field.numeric" v-model:value="filters[field.name + bound.key]"
            string-mode :placeholder="bound.label" style="width:120px" />
          <a-date-picker v-else v-model:value="filters[field.name + bound.key]" :placeholder="bound.label"
            :show-time="field.kind === 'timestamp'"
            :value-format="field.kind === 'timestamp' ? 'YYYY-MM-DD HH:mm:ss' : 'YYYY-MM-DD'" />
        </template>
      </a-space>
      <a-select v-if="lookup" v-model:value="filters[lookup.name]" allow-clear show-search
        option-filter-prop="label" :options="choices" :placeholder="lookup.label" style="min-width:160px" />
      <a-button type="primary" @click="load(1)">查询</a-button>
      <a-button @click="reset">重置</a-button>
      <a-button v-permission="permission + ':add'" @click="open()">新增</a-button>
    </a-space>
    <a-table row-key="id" :columns="columns" :data-source="rows" :loading="loading"
      :pagination="parent ? false : pagination" @change="changePage">
      <template #bodyCell="{ column, record }">
        <a-space v-if="column.key === 'actions'">
          <a-button v-if="detailFields" type="link" @click="showDetails(record.id)">明细</a-button>
          <a-button type="link" v-permission="permission + ':update'" @click="open(record)">编辑</a-button>
          <a-popconfirm title="确认删除？" @confirm="remove(record.id)">
            <a-button type="link" danger v-permission="permission + ':del'">删除</a-button>
          </a-popconfirm>
        </a-space>
        <template v-else-if="column.lookup">{{ choiceLabels.get(record[column.key]) ?? record[column.key] }}</template>
        <CrudFileLink v-else-if="column.upload" :type="column.upload" :value="record[column.key]" />
        <a-tag v-else-if="column.dictType && record[column.key] != null && record[column.key] !== ''">
          <DictText :dict-type="column.dictType" :value="record[column.key]" />
        </a-tag>
        <template v-else-if="column.kind === 'bool'">
          {{ record[column.key] == null ? '—' : record[column.key] ? '是' : '否' }}
        </template>
      </template>
    </a-table>
    <a-modal v-if="detailFields" v-model:open="viewing" title="明细" :footer="null">
      <a-table :data-source="lines" :pagination="false" row-key="id" :scroll="{ x: 'max-content' }">
        <a-table-column v-for="field in detailFields" :key="field.name" :title="field.label" :data-index="field.name">
          <template #default="{ text }">{{ field.kind === 'bool' && text != null ? (text ? '是' : '否') : text }}</template>
        </a-table-column>
      </a-table>
    </a-modal>
    <a-modal v-model:open="visible" :title="draft.id ? '编辑' : '新增'" :confirm-loading="saving"
      :ok-button-props="{ disabled: !!uploading }" destroy-on-close @ok="save">
      <a-form layout="vertical" ref="form" :model="detailFields ? { ...draft, details: lines } : draft">
        <a-form-item v-for="field in fields" :key="field.name" :name="field.name"
          :label="field.label" :rules="[{ required: field.required, message: '请填写' + field.label }]">
          <a-space v-if="field.upload">
            <CrudFileLink :type="field.upload" :value="draft[field.name]" />
            <a-upload :show-upload-list="false" :disabled="!!uploading"
              :accept="field.upload === 'image' ? 'image/*' : undefined"
              :before-upload="(file: File) => upload(field, file)">
              <a-button :loading="uploading === field.name" :disabled="!!uploading">
                {{ draft[field.name] ? '替换' : '上传' }}{{ field.upload === 'image' ? '图片' : '附件' }}
              </a-button>
            </a-upload>
            <a-button v-if="draft[field.name]" type="link" :disabled="!!uploading"
              @click="draft[field.name] = null">移除</a-button>
          </a-space>
          <DictSelect v-else-if="field.dictType" :dict-type="field.dictType" :placeholder="'请选择' + field.label"
            :model-value="draft[field.name] == null ? undefined : String(draft[field.name])"
            @update:model-value="draft[field.name] = $event" />
          <a-tree-select v-else-if="field.parent" v-model:value="draft[field.name]" allow-clear
            placeholder="留空为根节点" :tree-data="parentOptions" tree-default-expand-all />
          <a-select v-else-if="field.lookup" v-model:value="draft[field.name]" :options="choices"
            show-search option-filter-prop="label" allow-clear />
          <CrudInput v-else v-model="draft[field.name]" :field="field" />
        </a-form-item>
        <template v-if="detailFields">
          <a-divider>明细</a-divider>
          <a-space v-for="(line, i) in lines" :key="line.id || i" wrap align="start">
            <a-form-item v-for="field in detailFields" :key="field.name" :label="field.label"
              :name="['details', i, field.name]" :rules="[{ required: field.required, message: '请填写' + field.label }]">
              <CrudInput v-model="line[field.name]" :field="field" />
            </a-form-item>
            <a-button danger type="link" @click="lines.splice(i, 1)">移除</a-button>
          </a-space>
          <div><a-button type="dashed" block @click="lines.push({})">添加明细</a-button></div>
        </template>
      </a-form>
    </a-modal>
  </a-card>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { message, type FormInstance } from 'ant-design-vue'
import { uploadFile } from '@/api/system/file'
import CrudInput from './CrudInput.vue'
import CrudFileLink from './CrudFileLink.vue'
import DictSelect from './DictSelect.vue'
import DictText from './DictText.vue'
import type { CrudApi, CrudRow, Field } from '@/api/crud'

const props = defineProps<{
  title: string
  permission: string
  api: CrudApi
  fields: Field[]
  detailFields?: Field[]
}>()
const columns = computed(() => [
  ...props.fields.filter(f => !f.parent).map(f => ({ lookup: f.lookup, title: f.label, dataIndex: f.name, key: f.name, kind: f.kind, upload: f.upload, dictType: f.dictType })),
  { title: '操作', key: 'actions' }
])
const parent = computed(() => props.fields.find(f => f.parent))
const lookup = computed(() => props.fields.find(f => f.lookup))
const lines = ref<CrudRow[]>([])
const choices = ref<{ value: string; label: string }[]>([])
const choiceLabels = computed(() => new Map(choices.value.map(c => [c.value, c.label])))
const parents = ref<CrudRow[]>([])
const dictFields = computed(() => props.fields.filter(f => f.dictType))
const rangeFields = computed(() => props.fields.filter(f => f.range))
const bounds = [{ key: 'Start', label: '起始值' }, { key: 'End', label: '结束值' }]
const uploading = ref('')
const filters = ref<Record<string, string | number | undefined>>({})
const search = computed(() => props.fields.find(f => !f.upload && !f.dictType && !f.numeric && !f.kind)!)
const searchLabel = computed(() => '搜索' + search.value.label)
const rows = ref<CrudRow[]>([])
const pagination = reactive({ current: 1, pageSize: 10, total: 0 })
const keyword = ref('')
const loading = ref(false)
const viewing = ref(false)
const visible = ref(false)
const saving = ref(false)
const draft = ref<CrudRow>({})
const form = ref<FormInstance>()

type NodeRow = CrudRow & { children?: NodeRow[] }

function tree(list: CrudRow[]) {
  const key = parent.value!.name
  const nodes = new Map(list.map(item => [item.id!, { ...item } as NodeRow]))
  const roots: NodeRow[] = []
  for (const node of nodes.values()) {
    const owner = nodes.get(String(node[key]))
    if (owner) (owner.children ??= []).push(node)
    else roots.push(node)
  }
  return roots
}

const parentOptions = computed(() => {
  const options = (items: NodeRow[]): object[] => items.filter(item => item.id !== draft.value.id).map(item => ({
    value: item.id, title: item[search.value.name], children: options(item.children || [])
  }))
  return parent.value ? options(tree(parents.value)) : []
})

async function load(current: number) {
  loading.value = true
  try {
    const page = await props.api.page({ ...filters.value, keyword: keyword.value, pageIndex: current, pageSize: pagination.pageSize })
    if (lookup.value) choices.value = await props.api.choices()
    rows.value = parent.value ? tree(page.list) : page.list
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
  filters.value = {}
  keyword.value = ''
  load(1)
}

async function showDetails(id: string) {
  lines.value = await props.api.details(id)
  viewing.value = true
}

async function open(row: CrudRow = {}) {
  if (parent.value) parents.value = await props.api.parents()
  if (props.detailFields) lines.value = row.id ? await props.api.details(row.id) : []
  draft.value = { ...row }
  if (parent.value) delete draft.value.children
  visible.value = true
}

function upload(field: Field, file: File) {
  if (field.upload === 'image' && !file.type.startsWith('image/')) {
    message.error('请选择图片文件')
    return false
  }
  const row = draft.value
  const body = new FormData()
  body.append('file', file)
  uploading.value = field.name
  uploadFile(body).then(({ data }) => {
    if (data?.url) row[field.name] = data.url
    else message.error('上传结果缺少文件地址')
  }).catch(() => {
    // 请求拦截器已提示上传失败，保留原文件。
  }).finally(() => { uploading.value = '' })
  return false
}

async function save() {
  await form.value?.validate()
  saving.value = true
  try {
    const row = props.detailFields ? { ...draft.value, details: lines.value } : draft.value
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
