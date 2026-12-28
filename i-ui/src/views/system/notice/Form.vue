<template>
  <div style="padding: 24px">
    <a-card :title="isEdit ? '编辑通知公告' : '新增通知公告'">
      <a-form :model="form" :rules="rules" layout="vertical" @finish="onSubmit">
        <a-form-item label="标题" name="title">
          <a-input v-model:value="form.title" placeholder="请输入标题" />
        </a-form-item>
        <a-form-item label="公告类型" name="dicNotice">
          <DictSelect v-model="form.dicNotice" dict-type="sys_notice_type" placeholder="请选择公告类型" />
        </a-form-item>
        <a-form-item label="状态" name="dicStatus">
          <DictSelect v-model="form.dicStatus" dict-type="sys_status_code" placeholder="请选择状态" />
        </a-form-item>
        <a-form-item label="内容" name="noticeContent">
          <a-textarea v-model:value="form.noticeContent" placeholder="请输入内容" :rows="6" />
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
import { getNotice, addNotice, updateNotice } from '@/api/system/notice'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = computed(() => !!route.query.id)

const form = reactive<any>({
  title: '',
  dicNotice: '',
  dicStatus: '1',
  noticeContent: '',
  remark: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题' }],
  dicNotice: [{ required: true, message: '请选择公告类型' }],
  dicStatus: [{ required: true, message: '请选择状态' }]
}

async function load() {
  if (!route.query.id) return
  try {
    const res: any = await getNotice({ id: route.query.id })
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
      await updateNotice({ ...form, id: route.query.id })
      message.success('更新成功')
    } else {
      await addNotice(form)
      message.success('新增成功')
    }
    router.push('/system/notice')
  } catch (e: any) {
    message.error(e.message || '提交失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>
