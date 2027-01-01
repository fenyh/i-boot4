<template>
  <a-button type="text" @click="open = true"><RobotOutlined />AI 助手</a-button>
  <a-drawer v-model:open="open" title="AI 助手" width="min(480px, 100vw)" :body-style="{ padding: '16px 20px' }" @close="web = false">
    <template #extra>
      <a-button type="link" :disabled="busy" @click="reset">清空对话和 Key</a-button>
    </template>
    <div class="assistant">
      <div>
        <a-input-password v-model:value="key" autocomplete="off" placeholder="输入模型 API Key，仅本页有效" />
        <div v-if="!web" class="hint">模型会收到当前问题、最近三条后台提问和字段说明，不接收查询结果。</div>
      </div>
      <div ref="thread" class="thread" aria-live="polite">
        <div v-if="!turns.length" class="intro">
          <strong>想查哪些后台数据？</strong>
          <p>按你的查看权限查询后台明细，也可以关联多个模块做分组统计。</p>
          <a-button v-for="example in examples" :key="example" @click="question = example; web = false">{{ example }}</a-button>
        </div>
        <article v-for="(turn, index) in turns" :key="index">
          <div class="question">{{ turn.question }}</div>
          <div class="hint">{{ turn.web ? '互联网搜索' : '后台查询' }}</div>
          <template v-if="turn.answer">
            <div class="text">{{ turn.answer.text }}</div>
            <div v-for="(row, i) in turn.answer.rows" :key="i" class="row">{{ row }}</div>
            <a v-for="url in turn.answer.sources" :key="url" class="row" :href="url" target="_blank" rel="noopener noreferrer">{{ url }}</a>
          </template>
          <a-spin v-else size="small" />
        </article>
      </div>
      <div>
        <a-alert v-if="web" type="warning" show-icon class="search-note"
          message="本条问题将原文发送给模型服务用于联网搜索，不附带历史。请先移除内部系统名、账号和 IP 等信息。" />
        <a-textarea v-model:value="question" :maxlength="500" :auto-size="{ minRows: 2, maxRows: 5 }"
          :placeholder="web ? '只搜索本条问题，不附带历史' : '输入问题，或追问「只看启用的呢？」'"
          @keydown.enter.exact="enter" />
        <div class="actions">
          <a-checkbox v-model:checked="web" :disabled="busy">仅本次搜索互联网</a-checkbox>
          <a-button type="primary" :loading="busy" :disabled="!key.trim() || !question.trim()" @click="send">
            {{ web ? '联网搜索' : '查询后台' }}
          </a-button>
        </div>
      </div>
    </div>
  </a-drawer>
</template>

<script setup lang="ts">
import { nextTick, ref } from 'vue'
import { RobotOutlined } from '@ant-design/icons-vue'
import request from '@/utils/request'

interface Answer { text: string; rows: string[]; sources: string[] }
interface Turn { question: string; web: boolean; answer?: Answer }

const examples = ['目前有多少启用的用户？', '列出今天登录失败的记录', '按部门统计启用用户数，按人数降序', '按月统计登录失败率']
const open = ref(false)
const busy = ref(false)
const key = ref('')
const question = ref('')
const web = ref(false)
const turns = ref<Turn[]>([])
const thread = ref<HTMLElement>()

function reset() {
  turns.value = []
  key.value = question.value = ''
  web.value = false
}

function enter(event: KeyboardEvent) {
  if (event.isComposing) return
  event.preventDefault()
  send()
}

async function scroll() {
  await nextTick()
  if (thread.value) thread.value.scrollTop = thread.value.scrollHeight
}

async function send() {
  if (busy.value || !key.value.trim() || !question.value.trim()) return
  const history = web.value ? [] : turns.value.filter(t => !t.web).slice(-3).map(t => t.question)
  const input = { question: question.value.trim(), web: web.value }
  turns.value.push(input)
  const turn = turns.value[turns.value.length - 1]
  question.value = ''
  web.value = false
  busy.value = true
  scroll()
  try {
    const result = await request.post('/apis/sys/admin/ai/ask', { ...input, history }, {
      headers: { 'X-AI-Key': key.value.trim() }, timeout: 55000
    })
    turn.answer = result.data
  } catch {
    turn.answer = { text: '请求失败，未取得结果。', rows: [], sources: [] }
  } finally {
    busy.value = false
    scroll()
  }
}
</script>

<style scoped>
.assistant { height: 100%; display: flex; flex-direction: column; gap: 16px; }
.thread { flex: 1; overflow-y: auto; overflow-wrap: anywhere; }
.intro { padding-top: 24px; color: #52627a; }
.intro strong { font-size: 18px; color: #172033; }
.intro button { display: block; margin-top: 10px; }
.question { margin: 18px 0 10px auto; width: fit-content; max-width: 90%; background: #e6f4ff; border-radius: 12px 12px 2px; padding: 10px 14px; }
.hint { font-size: 12px; color: #66758b; margin: 6px 0; }
.text { white-space: pre-wrap; line-height: 1.7; }
.row { display: block; padding: 8px 0; border-bottom: 1px solid #edf1f6; }
.search-note { margin-bottom: 10px; }
.actions { display: flex; align-items: center; justify-content: space-between; margin-top: 12px; }
</style>
