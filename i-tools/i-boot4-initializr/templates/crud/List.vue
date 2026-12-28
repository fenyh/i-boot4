<template>
  <ICrud title="{{title}}" permission="biz:{{key}}" :api="api" :fields="fields" />
</template>

<script setup lang="ts">
import ICrud from '@/components/ICrud.vue'
import { api } from '@/api/business/{{name}}'

const fields = {{fields}}
</script>
