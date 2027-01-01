<template>
  <RuleList title="流控配置" permission="sys:rate:limit" :fields="fields" :defaults="defaults"
    :page="pageRateLimit" :add="addRateLimit" :update="updateRateLimit" :del="delRateLimit"
    notice="保存只写入数据库。请重启各 API 实例使规则生效。全局限流需要 API 使用 Redis。">
    <template #default="{ form }">
      <a-form-item label="接口 URI（含上下文路径）" name="apiUri" :rules="[{ required: true, whitespace: true }]">
        <a-input v-model:value.trim="form.apiUri" :maxlength="64" placeholder="/apis/app/orders" />
      </a-form-item>
      <a-form-item label="限流次数" name="limitForPeriod" required>
        <a-input-number v-model:value="form.limitForPeriod" :min="1" :precision="0" />
      </a-form-item>
      <a-form-item label="时间窗口（秒）" name="limitRefreshPeriod" required>
        <a-input-number v-model:value="form.limitRefreshPeriod" :min="1" :precision="0" />
      </a-form-item>
      <a-form-item label="限流范围" name="dicLimit" required>
        <a-radio-group v-model:value="form.dicLimit" :options="scopes" />
      </a-form-item>
    </template>
  </RuleList>
</template>

<script setup lang="ts">
import { pageRateLimit, addRateLimit, updateRateLimit, delRateLimit } from '@/api/system/rules'
import RuleList from './RuleList.vue'

const defaults = { apiUri: '', limitForPeriod: 10, limitRefreshPeriod: 1, dicLimit: '1', dicStatus: '1', message: '' }
const scopes = [{ label: '单机', value: '1' }, { label: '全局（Redis）', value: '2' }]
const fields = [
  { title: '接口 URI', dataIndex: 'apiUri' },
  { title: '限流次数', dataIndex: 'limitForPeriod' },
  { title: '窗口（秒）', dataIndex: 'limitRefreshPeriod' },
  { title: '范围', dataIndex: 'dicLimit', customRender: ({ text }: { text: string }) => text === '2' ? '全局' : '单机' }
]
</script>
