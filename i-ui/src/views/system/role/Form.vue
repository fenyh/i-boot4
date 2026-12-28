<template>
  <div style="padding: 24px">
    <a-card :title="isEdit ? '编辑角色管理' : '新增角色管理'">
      <a-form :model="form" :rules="rules" layout="vertical" @finish="onSubmit">
        <a-form-item label="角色名称" name="roleName">
          <a-input v-model:value="form.roleName" placeholder="请输入角色名称" />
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
import { getRole, addRole, updateRole } from '@/api/system/role'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const form = reactive<any>({ roleName: '', dicStatus: '1', remark: '' })
const isEdit = computed(() => !!route.query.id)

const rules = {
  roleName: [{ required: true, message: '请输入角色名称' }]
}

async function load() {
  if (!route.query.id) return
  try {
    const res: any = await getRole({ id: route.query.id })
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
      await updateRole({ ...form, id: route.query.id })
      message.success('更新成功')
    } else {
      await addRole(form)
      message.success('新增成功')
    }
    router.push('/system/role')
  } catch (e: any) {
    message.error(e.message || '提交失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
