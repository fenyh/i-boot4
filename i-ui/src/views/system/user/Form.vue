<template>
  <div style="padding: 24px">
    <a-card :title="isEdit ? '编辑用户' : '新增用户'">
      <a-form :model="form" :rules="rules" layout="vertical" @finish="onSubmit">
        <a-form-item label="用户名" name="userName">
          <a-input v-model:value="form.userName" placeholder="请输入用户名" :disabled="isEdit" />
        </a-form-item>
        <a-form-item label="昵称" name="userNickName">
          <a-input v-model:value="form.userNickName" placeholder="请输入昵称" />
        </a-form-item>
        <a-form-item label="部门" name="departmentId">
          <a-select
            v-model:value="form.departmentId"
            placeholder="请选择部门"
            show-search
            :options="deptOptions"
            @change="onDeptChange"
          />
        </a-form-item>
        <a-form-item label="手机号" name="phoneNum">
          <a-input v-model:value="form.phoneNum" placeholder="请输入手机号" />
        </a-form-item>
        <a-form-item label="状态" name="dicStatus">
          <DictSelect v-model="form.dicStatus" dict-type="sys_status_code" placeholder="请选择状态" />
        </a-form-item>
        <a-form-item v-if="!isEdit" label="密码" name="psd">
          <a-input-password v-model:value="form.psd" placeholder="请输入密码" />
        </a-form-item>
        <a-form-item label="角色" name="roles">
          <a-select
            v-model:value="form.roles"
            mode="multiple"
            placeholder="请选择角色"
            :options="roleOptions"
          />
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
import { getUser, addUser, updateUser } from '@/api/system/user'
import { listDept } from '@/api/system/dept'
import { listAllRole } from '@/api/system/role'
import { encryptByRsa } from '@/utils/rsa'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = computed(() => !!route.query.id)

const form = reactive<any>({
  userName: '',
  userNickName: '',
  departmentId: undefined,
  departmentName: '',
  phoneNum: '',
  dicStatus: '1',
  psd: '',
  roles: [],
  remark: ''
})

const deptOptions = ref<any[]>([])
const roleOptions = ref<any[]>([])

const rules = {
  userName: [{ required: true, message: '请输入用户名' }],
  userNickName: [{ required: true, message: '请输入昵称' }],
  departmentId: [{ required: true, message: '请选择部门' }],
  phoneNum: [{ required: true, message: '请输入手机号' }],
  psd: [{ required: true, message: '请输入密码' }]
}

function onDeptChange(val: number, option: any) {
  form.departmentName = option?.label ?? ''
}

async function loadOptions() {
  try {
    const dRes: any = await listDept()
    const dList = dRes?.data || dRes || []
    deptOptions.value = (Array.isArray(dList) ? dList : []).map((d: any) => ({
      label: d.departmentName,
      value: d.id
    }))
  } catch {
    deptOptions.value = []
  }
  try {
    const rRes: any = await listAllRole()
    const rList = rRes?.data || rRes || []
    roleOptions.value = (Array.isArray(rList) ? rList : []).map((r: any) => ({
      label: r.roleName,
      value: r.id
    }))
  } catch {
    roleOptions.value = []
  }
}

async function load() {
  if (!route.query.id) return
  try {
    const res: any = await getUser({ id: route.query.id })
    const data = res.data || res
    Object.assign(form, data)
    form.roles = (data.roles || []).map((r: any) => r.id)
  } catch (e: any) {
    message.error(e.message || '加载失败')
  }
}

async function onSubmit() {
  loading.value = true
  try {
    if (isEdit.value) {
      await updateUser({ ...form, id: route.query.id })
      message.success('更新成功')
    } else {
      const psd = await encryptByRsa(form.psd)
      await addUser({ ...form, psd })
      message.success('新增成功')
    }
    router.push('/system/user')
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
