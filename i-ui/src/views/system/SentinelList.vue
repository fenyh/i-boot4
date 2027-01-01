<template>
  <RuleList title="热点及熔断配置" permission="sys:sentinel" :fields="fields" :defaults="defaults"
    :page="pageSentinel" :add="addSentinel" :update="updateSentinel" :del="delSentinel"
    notice="保存只写入数据库。API 需启用热点缓存或接入外呼拦截器，再重启各 API 实例使规则生效。">
    <template #default="{ form }">
      <a-form-item label="规则类型">
        <a-radio-group v-model:value="form.dicType" :options="types" />
      </a-form-item>
      <a-form-item :label="form.dicType === 'HOT' ? '接口 URI（含上下文路径）' : '外呼完整 URL'"
        name="apiUri" :rules="[{ required: true, whitespace: true }]">
        <a-input v-model:value.trim="form.apiUri" :maxlength="255" />
      </a-form-item>
      <a-form-item label="阈值" name="count" required>
        <a-input-number v-model:value="form.count" :min="1" :precision="0" />
      </a-form-item>
      <template v-if="form.dicType === 'HOT'">
        <a-form-item label="时间窗口（秒）" name="durationInSec" required>
          <a-input-number v-model:value="form.durationInSec" :min="1" :precision="0" />
        </a-form-item>
        <a-form-item label="按登录令牌区分缓存">
          <a-switch v-model:checked="form.useLoginToken" :checked-value="1" :un-checked-value="0" />
        </a-form-item>
      </template>
      <a-form-item v-else label="限流策略">
        <a-radio-group v-model:value="form.grade" :options="grades" />
      </a-form-item>
    </template>
  </RuleList>
</template>

<script setup lang="ts">
import { pageSentinel, addSentinel, updateSentinel, delSentinel } from '@/api/system/rules'
import RuleList from './RuleList.vue'

const defaults = { apiUri: '', count: 10, durationInSec: 1, dicStatus: '1', grade: 1, dicType: 'HOT', useLoginToken: 0, message: '' }
const types = [{ label: '热点缓存', value: 'HOT' }, { label: '外呼限流', value: 'OUT' }]
const grades = [{ label: 'QPS', value: 1 }, { label: '线程数', value: 0 }]
const fields = [
  { title: '资源地址', dataIndex: 'apiUri' },
  { title: '类型', dataIndex: 'dicType', customRender: ({ text }: { text: string }) => text === 'HOT' ? '热点缓存' : '外呼限流' },
  { title: '阈值', dataIndex: 'count' },
  { title: '窗口（秒）', dataIndex: 'durationInSec', customRender: ({ record }: any) => record.dicType === 'HOT' ? record.durationInSec : '—' }
]
</script>
