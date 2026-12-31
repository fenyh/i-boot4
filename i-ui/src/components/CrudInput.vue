<template>
  <a-radio-group v-if="field.kind === 'bool'" v-model:value="value">
    <a-radio :value="true">是</a-radio>
    <a-radio :value="false">否</a-radio>
    <a-radio v-if="!field.required" :value="null">未设置</a-radio>
  </a-radio-group>
  <a-date-picker v-else-if="field.kind" v-model:value="value"
    :show-time="field.kind === 'timestamp'"
    :value-format="field.kind === 'timestamp' ? 'YYYY-MM-DD HH:mm:ss' : 'YYYY-MM-DD'" />
  <a-input-number v-else-if="field.numeric" v-model:value="value" string-mode style="width:100%" />
  <a-input v-else v-model:value="value" :maxlength="field.length" />
</template>

<script setup lang="ts">
import type { Field } from '@/api/crud'

defineProps<{ field: Field }>()
const value = defineModel()
</script>
