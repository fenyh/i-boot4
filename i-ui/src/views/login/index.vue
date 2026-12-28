<template>
  <main class="login-page">
    <section class="login-panel" aria-label="i-boot4 管理台登录">
      <header class="login-brand">
        <span class="brand-mark">i4</span>
        <div>
          <h1>i-boot4 管理台</h1>
          <p>欢迎回来，请登录后继续</p>
        </div>
      </header>
      <a-form :model="form" :rules="rules" layout="vertical" class="login-form" @finish="onLogin">
        <a-form-item label="用户名" name="userName">
          <a-input v-model:value="form.userName" placeholder="请输入用户名" allow-clear />
        </a-form-item>
        <a-form-item label="密码" name="psd">
          <a-input-password v-model:value="form.psd" placeholder="请输入密码" allow-clear @keyup.enter="onLogin" />
        </a-form-item>
        <a-form-item label="图形验证码" name="captcha">
          <div class="captcha-row">
            <a-input v-model:value="form.captcha" placeholder="请输入图形验证码" allow-clear />
            <img v-if="captchaBase64" :src="captchaSrc" alt="验证码，点击刷新" title="点击刷新验证码" class="captcha-image" @click="refreshCaptcha" />
            <a-button v-else type="link" :loading="captchaLoading" @click="refreshCaptcha">获取验证码</a-button>
          </div>
        </a-form-item>
        <div class="form-options"><a-checkbox v-model:checked="form.rememberMe">记住我</a-checkbox></div>
        <a-button type="primary" html-type="submit" block :loading="loading">登录</a-button>
      </a-form>
    </section>
  </main>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { useUserStore } from '@/stores/user'
import { getCaptcha } from '@/api/system/auth'
import { encryptByRsa } from '@/utils/rsa'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const captchaLoading = ref(false)
const form = reactive({ userName: '', psd: '', captcha: '', captchaKey: '', rememberMe: false })
const captchaBase64 = ref('')
const captchaSrc = computed(() => captchaBase64.value.startsWith('data:') ? captchaBase64.value : `data:image/png;base64,${captchaBase64.value}`)
const rules = {
  userName: [{ required: true, message: '请输入用户名' }],
  psd: [{ required: true, message: '请输入密码' }],
  captcha: [{ required: true, message: '请输入图形验证码' }]
}

async function refreshCaptcha() {
  captchaLoading.value = true
  try {
    const res: any = await getCaptcha()
    const data = res?.data || res
    captchaBase64.value = data?.captchaBase64 || ''
    form.captchaKey = data?.captchaKey || ''
    form.captcha = ''
  } catch (e: any) {
    message.error(e?.message || '获取验证码失败')
  } finally {
    captchaLoading.value = false
  }
}

async function onLogin() {
  if (!form.captchaKey) {
    message.error('请先获取图形验证码')
    return
  }
  loading.value = true
  try {
    await userStore.login({ ...form, psd: await encryptByRsa(form.psd) })
    message.success('登录成功')
    router.push('/')
  } catch (e: any) {
    message.error(e?.message || '登录失败')
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(refreshCaptcha)
</script>

<style scoped>
.login-page { min-height: 100vh; display: grid; place-items: center; padding: 24px; background: #f4f7fb; }
.login-panel { width: min(100%, 420px); padding: 32px; background: #fff; border: 1px solid #e8edf5; border-radius: 8px; box-shadow: 0 12px 28px rgba(15, 23, 42, 0.1); }
.login-brand { display: flex; align-items: center; gap: 12px; margin-bottom: 28px; }
.brand-mark { width: 36px; height: 36px; display: inline-flex; align-items: center; justify-content: center; border-radius: 8px; background: #1677ff; color: #fff; font-size: 23px; font-weight: 800; }
h1 { margin: 0; color: #172033; font-size: 20px; font-weight: 700; }
p { margin: 3px 0 0; color: #64748b; font-size: 13px; }
.login-form :deep(.ant-form-item) { margin-bottom: 18px; }
.captcha-row { display: flex; align-items: center; gap: 8px; }
.captcha-row :deep(.ant-input-affix-wrapper), .captcha-row :deep(.ant-input) { flex: 1; min-width: 0; }
.captcha-image { width: 112px; height: 32px; object-fit: cover; cursor: pointer; border: 1px solid #d8e0eb; border-radius: 4px; }
.form-options { display: flex; justify-content: flex-start; margin: -2px 0 18px; }
@media (max-width: 480px) { .login-page { padding: 16px; } .login-panel { padding: 24px; } }
</style>
