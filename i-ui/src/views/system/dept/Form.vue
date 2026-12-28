<template>
  <div style="padding: 24px">
    <a-card :title="isEdit ? '编辑部门管理' : '新增部门管理'">
      <a-form :model="form" :rules="rules" layout="vertical" @finish="onSubmit">
        <a-form-item label="部门名称" name="departmentName">
          <a-input v-model:value="form.departmentName" placeholder="请输入部门名称" />
        </a-form-item>
        <a-form-item label="上级部门" name="parentId">
          <a-select v-model:value="form.parentId" placeholder="请选择上级部门（顶级为0）" :options="deptOptions" />
        </a-form-item>
        <a-form-item label="负责人" name="departmentHeadName">
          <a-input v-model:value="form.departmentHeadName" placeholder="请输入负责人" />
        </a-form-item>
        <a-form-item label="联系电话" name="departmentHeadPhone">
          <a-input v-model:value="form.departmentHeadPhone" placeholder="请输入联系电话" />
        </a-form-item>
        <a-form-item label="邮箱" name="departmentHeadMail">
          <a-input v-model:value="form.departmentHeadMail" placeholder="请输入邮箱" />
        </a-form-item>
        <a-form-item label="排序" name="firstSort">
          <a-input-number v-model:value="form.firstSort" :min="0" style="width: 100%" />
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
import { getDept, addDept, updateDept } from '@/api/system/dept'
import { listDept } from '@/api/system/dept'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = computed(() => !!route.query.id)

const form = reactive<any>({
  departmentName: '',
  parentId: 0,
  departmentHeadName: '',
  departmentHeadPhone: '',
  departmentHeadMail: '',
  firstSort: 0,
  dicStatus: '1',
  remark: ''
})
const deptOptions = ref<any[]>([])

const rules = {
  departmentName: [{ required: true, message: '请输入部门名称' }],
  departmentHeadName: [{ required: true, message: '请输入负责人' }],
  departmentHeadPhone: [{ required: true, message: '请输入联系电话' }],
  departmentHeadMail: [{ required: true, message: '请输入邮箱' }]
}

async function loadOptions() {
  try {
    const res: any = await listDept()
    const list = res?.data || res || []
    deptOptions.value = (Array.isArray(list) ? list : []).map((d: any) => ({
      label: d.departmentName,
      value: d.id
    }))
  } catch {
    deptOptions.value = []
  }
}

async function load() {
  if (!route.query.id) return
  try {
    const res: any = await getDept({ id: route.query.id })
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
      await updateDept({ ...form, id: route.query.id })
      message.success('更新成功')
    } else {
      await addDept(form)
      message.success('新增成功')
    }
    router.push('/system/dept')
  } catch (e: any) {
    message.error(e.message || '提交失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOptions()
  load()
})
</script>
