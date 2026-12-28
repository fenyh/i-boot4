<template>
  <a-select
    :value="modelValue"
    :placeholder="placeholder"
    :allow-clear="allowClear"
    :disabled="disabled"
    :options="options"
    @update:value="onUpdate"
  />
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { getDictOptions } from '@/utils/dictionary'

const props = withDefaults(
  defineProps<{
    modelValue?: string | number
    dictType?: string
    placeholder?: string
    allowClear?: boolean
    disabled?: boolean
  }>(),
  {
    placeholder: '请选择',
    allowClear: true,
    disabled: false,
    dictType: ''
  }
)

const emit = defineEmits<{
  (e: 'update:modelValue', v: string | number | undefined): void
  (e: 'change', v: string | number | undefined): void
}>()

const options = ref<{ label: string; value: string }[]>([])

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

function onUpdate(val: string | number | undefined) {
  emit('update:modelValue', val)
  emit('change', val)
}

watch(() => props.dictType, loadOptions)

onMounted(loadOptions)
</script>
