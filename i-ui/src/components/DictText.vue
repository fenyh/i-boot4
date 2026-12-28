<template>
  <span>{{ label }}</span>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { getDictOptions } from '@/utils/dictionary'

const props = defineProps<{
  dictType: string
  value?: string | number | null
}>()

const options = ref<{ label: string; value: string }[]>([])

const label = computed(() => {
  if (props.value == null || props.value === '') return ''
  return options.value.find((item) => item.value === String(props.value))?.label || String(props.value)
})

async function loadOptions() {
  if (!props.dictType) {
    options.value = []
    return
  }
  try {
    options.value = await getDictOptions(props.dictType)
  } catch {
    options.value = []
  }
}

watch(() => props.dictType, loadOptions)
onMounted(loadOptions)
</script>
