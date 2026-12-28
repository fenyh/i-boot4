<template>
  <div style="padding: 24px">
    <a-card :title="isEdit ? '编辑菜单管理' : '新增菜单管理'">
      <a-form :model="form" :rules="rules" layout="vertical" @finish="onSubmit">
        <a-form-item label="菜单名称" name="menuName">
          <a-input v-model:value="form.menuName" placeholder="请输入菜单名称" />
        </a-form-item>
        <a-form-item label="父级菜单" name="parentId">
          <a-tree-select
            v-model:value="form.parentId"
            style="width: 100%"
            placeholder="请选择父级（顶级为0）"
            tree-default-expand-all
            allow-clear
            :tree-data="menuOptions"
          />
        </a-form-item>
        <a-form-item label="菜单类型" name="dicType">
          <a-radio-group v-model:value="form.dicType">
            <a-radio value="C">目录</a-radio>
            <a-radio value="M">菜单</a-radio>
            <a-radio value="B">按钮</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="权限标识" name="permissionMark">
          <a-input v-model:value="form.permissionMark" placeholder="如 system:user:list" />
        </a-form-item>
        <a-form-item label="组件路径" name="modulePath">
          <a-input v-model:value="form.modulePath" placeholder="如 system/user/List" />
        </a-form-item>
        <a-form-item label="图标" name="pic">
          <a-input v-model:value="form.pic" placeholder="图标" />
        </a-form-item>
        <a-form-item label="排序" name="firstSort">
          <a-input-number v-model:value="form.firstSort" :min="0" style="width: 100%" />
        </a-form-item>
        <a-form-item label="状态" name="dicStatus">
          <DictSelect v-model="form.dicStatus" dict-type="sys_status_code" placeholder="请选择状态" />
        </a-form-item>
        <a-form-item label="是否显示" name="dicShow">
          <a-radio-group v-model:value="form.dicShow">
            <a-radio value="1">显示</a-radio>
            <a-radio value="0">隐藏</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="是否外链" name="dicOuter">
          <a-radio-group v-model:value="form.dicOuter">
            <a-radio value="1">是</a-radio>
            <a-radio value="0">否</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item label="外链地址" name="outerUrl">
          <a-input v-model:value="form.outerUrl" placeholder="跳转外链URL" />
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
import { getMenu, addMenu, updateMenu } from '@/api/system/menu'
import { listMenu } from '@/api/system/menu'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isEdit = computed(() => !!route.query.id)

const form = reactive<any>({
  menuName: '',
  parentId: 0,
  dicType: 'M',
  permissionMark: '',
  modulePath: '',
  pic: '',
  firstSort: 0,
  dicStatus: '1',
  dicShow: '1',
  dicOuter: '0',
  outerUrl: '',
  remark: ''
})
const menuOptions = ref<any[]>([])

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称' }],
  dicType: [{ required: true, message: '请选择菜单类型' }],
  dicStatus: [{ required: true, message: '请选择状态' }],
  dicShow: [{ required: true, message: '请选择是否显示' }],
  dicOuter: [{ required: true, message: '请选择是否外链' }]
}

async function loadOptions() {
  try {
    const res: any = await listMenu({})
    const list = res?.data || res || []
    const menus = (Array.isArray(list) ? list : list.records || list.rows || list.list || [])
      .filter((menu: any) => menu.dicType !== 'B' && String(menu.id) !== String(route.query.id))
    menuOptions.value = [{ title: '顶级菜单', value: 0, key: 0, children: toTreeOptions(menus) }]
  } catch {
    menuOptions.value = []
  }
}

function toTreeOptions(list: any[]) {
  const nodes = list.map((menu: any) => ({
    title: menu.menuName,
    value: menu.id,
    key: menu.id,
    parentId: menu.parentId ?? menu.pId ?? 0,
    children: [] as any[]
  }))
  const byId = new Map(nodes.map((node) => [String(node.value), node]))
  const roots: any[] = []

  nodes.forEach((node) => {
    const parent = byId.get(String(node.parentId))
    if (parent && parent !== node) parent.children.push(node)
    else roots.push(node)
  })

  const clean = (items: any[]): any[] => items.map((item) => {
    if (item.children.length) item.children = clean(item.children)
    else delete item.children
    delete item.parentId
    return item
  })
  return clean(roots)
}

async function load() {
  if (!route.query.id) return
  try {
    const res: any = await getMenu({ id: route.query.id })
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
      await updateMenu({ ...form, id: route.query.id })
      message.success('更新成功')
    } else {
      await addMenu(form)
      message.success('新增成功')
    }
    router.push('/system/menu')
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
