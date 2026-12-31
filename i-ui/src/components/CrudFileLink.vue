<template>
  <span v-if="!url">—</span>
  <a-image v-else-if="type === 'image'" :src="url" :width="64" :height="48" style="object-fit:cover" />
  <a v-else :href="url" target="_blank" rel="noopener noreferrer" download>下载附件</a>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{ type: 'image' | 'attachment'; value: unknown }>()
const url = computed(() => typeof props.value === 'string' && /^(https?:\/\/|\/(?!\/))/i.test(props.value)
  ? props.value : '')
</script>
