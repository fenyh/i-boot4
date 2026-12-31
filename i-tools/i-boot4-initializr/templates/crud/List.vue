<template>
  <ICrud title="{{title}}" permission="biz:{{key}}" :api="api" :fields="fields"{{#detail}} :detail-fields="detailFields"{{/detail}} />
</template>

<script setup lang="ts">
import type { Field } from '@/api/crud'
import ICrud from '@/components/ICrud.vue'
import { api } from '@/api/business/{{name}}'

const fields: Field[] = {{fields}}{{#detail}}
const detailFields: Field[] = {{lineFields}}{{/detail}}
</script>
