<template>
  <div style="padding: 24px">
    <a-card :title="isEdit ? '编辑字典类型' : '新增字典类型'">
      <a-form :model="form" :rules="rules" layout="vertical" @finish="onSubmit">
        <a-form-item label="类型编码" name="code">
          <a-input v-model:value="form.code" placeholder="请输入类型编码" :disabled="isEdit" />
        </a-form-item>
        <a-form-item label="类型名称" name="dicName">
          <a-input v-model:value="form.dicName" placeholder="请输入类型名称" />
        </a-form-item>
        <a-form-item label="系统内置" name="isSystem">
          <a-radio-group v-model:value="form.isSystem">
            <a-radio value="1">是</a-radio>
            <a-radio value="0">否</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="状态" name="dicStatus">
          <DictSelect v-model="form.dicStatus" dict-type="sys_status_code" placeholder="请选择状态" />
        </a-form-item>
        <a-form-item label="备注" name="remark">
          <a-textarea v-model:value="form.remark" placeholder="备注" :rows="3" />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" html-type="submit" :loading="loading">提交</a-button>
            <a-button @click="router.back()">返回</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import DictSelect from '@/components/DictSelect.vue'
import { getDicType, addDicType, updateDicType } from '@/api/system/dic'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = computed(() => !!route.query.id)

const form = reactive<any>({
  code: '',
  dicName: '',
  isSystem: '0',
  dicStatus: '1',
  remark: ''
})

const rules = {
  code: [{ required: true, message: '请输入类型编码' }],
  dicName: [{ required: true, message: '请输入类型名称' }],
  isSystem: [{ required: true, message: '请选择是否系统内置' }],
  dicStatus: [{ required: true, message: '请选择状态' }]
}

async function load() {
  if (!route.query.id) return
  try {
    const res: any = await getDicType({ id: route.query.id })
    const data = res.data || res
    Object.assign(form, data)
  } catch (e: any) {
    message.error(e.message || '加载失败')
  }
}

async function onSubmit() {
  loading.value = true
  try {
    if (isEdit.value) {
      await updateDicType({ ...form, id: route.query.id })
      message.success('更新成功')
    } else {
      await addDicType(form)
      message.success('新增成功')
    }
    router.push('/system/dic')
  } catch (e: any) {
    message.error(e.message || '提交失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
