<template>
  <a-card :title="history ? '定时任务执行记录' : '定时任务'">
    <a-form layout="inline" style="margin-bottom: 16px" @finish="fetchData(1)">
      <a-form-item>
        <a-input v-model:value="name" placeholder="完整任务名称" allow-clear />
      </a-form-item>
      <a-form-item>
        <a-select v-model:value="status" placeholder="执行状态" allow-clear style="width: 130px">
          <a-select-option value="RUNNING">运行中</a-select-option>
          <a-select-option value="SUCCESS">成功</a-select-option>
          <a-select-option value="FAIL">失败</a-select-option>
        </a-select>
      </a-form-item>
      <a-space>
        <a-button type="primary" html-type="submit">查询</a-button>
        <a-button @click="fetchData(page.current)">刷新</a-button>
      </a-space>
    </a-form>
    <p v-if="!history">停用只取消后续自动调度，不中断正在运行的任务。停用期间仍可执行一次。</p>
    <a-table row-key="id" :data-source="rows" :loading="loading" :pagination="page"
      :scroll="{ x: 1150 }" @change="p => fetchData(p.current, p.pageSize)">
      <a-table-column title="任务名称" data-index="jobName" />
      <a-table-column title="描述" data-index="jobDesc" />
      <a-table-column title="Cron" data-index="jobCron" />
      <a-table-column v-if="history" title="触发方式" data-index="remark" />
      <a-table-column v-else title="调度">
        <template #default="{ record }">
          <a-tag :color="record.dicStatus === '1' ? 'green' : 'default'">{{ record.dicStatus === '1' ? '已启用' : '已停用' }}</a-tag>
        </template>
      </a-table-column>
      <a-table-column title="执行状态">
        <template #default="{ record }">
          <DictText v-if="record.jobStatus" dict-type="sys_job_status" :value="record.jobStatus" />
          <span v-else>未执行</span>
        </template>
      </a-table-column>
      <a-table-column title="开始时间" data-index="jobStarTime" />
      <a-table-column v-if="history" title="结束时间" data-index="jobEndTime" />
      <a-table-column title="耗时 (ms)" data-index="jobTimeConsuming" />
      <a-table-column title="失败原因" data-index="jobMessage" />
      <a-table-column v-if="!history" title="操作" fixed="right" :width="265">
        <template #default="{ record }">
          <a-space>
            <a-button v-permission="'sys:job:configure'" size="small" @click="edit(record)">配置</a-button>
            <a-button v-permission="'sys:job:changeStatus'" size="small" @click="toggle(record)">
              {{ record.dicStatus === '1' ? '停用' : '启用' }}
            </a-button>
            <a-button v-permission="'sys:job:start'" size="small" :disabled="record.jobStatus === 'RUNNING'" @click="run(record)">执行一次</a-button>
            <router-link v-permission="'sys:job:record:page'" :to="{ path: '/system/job-record', query: { jobName: record.jobName } }">记录</router-link>
          </a-space>
        </template>
      </a-table-column>
    </a-table>
    <a-modal v-model:open="open" title="配置定时任务" @ok="save">
      <a-form layout="vertical">
        <a-form-item label="任务名称">{{ form.jobName }}</a-form-item>
        <a-form-item label="任务描述"><a-input v-model:value="form.jobDesc" :maxlength="255" /></a-form-item>
        <a-form-item label="Cron 表达式" extra="秒 分 时 日 月 周，按服务器时区执行。每 5 分钟：0 */5 * * * *">
          <a-input v-model:value="form.jobCron" :maxlength="255" />
        </a-form-item>
        <a-form-item label="执行参数" extra="由任务处理器解析，请勿填写凭证">
          <a-textarea v-model:value="form.jobParam" :maxlength="1024" />
        </a-form-item>
        <a-button @click="preview">预览最近三次执行时间</a-button>
        <div v-for="time in times" :key="time">{{ time }}</div>
      </a-form>
    </a-modal>
  </a-card>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { pageJob, pageJobRecord, startJob, changeJobStatus, configureJob, previewJob } from '@/api/system/job'
import DictText from '@/components/DictText.vue'

const route = useRoute()
const history = ref(false)
const name = ref('')
const status = ref<string>()
const times = ref<string[]>([])
const loading = ref(false)
const rows = ref<any[]>([])
const page = reactive({ current: 1, pageSize: 10, total: 0 })
const open = ref(false)
const form = reactive({ jobName: '', jobDesc: '', jobCron: '', jobParam: '' })

watch(() => route.fullPath, () => {
  if (!['JobList', 'JobRecordList'].includes(String(route.name))) return
  status.value = undefined
  history.value = route.name === 'JobRecordList'
  name.value = String(route.query.jobName || '')
  fetchData(1)
}, { immediate: true })

async function fetchData(current: number, size = page.pageSize) {
  loading.value = true
  try {
    const query = history.value ? pageJobRecord : pageJob
    const { data } = await query({ jobName: name.value, jobStatus: status.value, pageIndex: current, pageSize: size })
    rows.value = data.list
    Object.assign(page, { current, pageSize: size, total: data.size })
  } finally {
    loading.value = false
  }
}

function edit({ jobName, jobDesc, jobCron, jobParam }: typeof form) {
  Object.assign(form, { jobName, jobDesc, jobCron, jobParam })
  times.value = []
  open.value = true
}

watch(() => form.jobCron, () => { times.value = [] })

async function preview() {
  const result = await previewJob(form)
  times.value = result.data
}

async function save() {
  await configureJob(form)
  open.value = false
  message.success('配置已保存')
  await fetchData(page.current)
}

async function run({ jobName }: typeof form) {
  await startJob({ jobName })
  message.success('已提交，刷新或查看记录获取结果')
  await fetchData(page.current)
}

async function toggle({ jobName, dicStatus }: { jobName: string; dicStatus: string }) {
  await changeJobStatus({ jobName, dicStatus: dicStatus === '1' ? '0' : '1' })
  await fetchData(page.current)
}
</script>
