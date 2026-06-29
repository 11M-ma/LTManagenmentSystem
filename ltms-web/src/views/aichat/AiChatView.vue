<template>
  <div class="ai-chat-wrapper">
    <!-- 左侧会话列表 -->
    <div class="session-sidebar">
      <div class="session-header">
        <el-button type="primary" @click="newChat" style="width: 100%">
          <el-icon><Plus /></el-icon> 新对话
        </el-button>
      </div>
      <div class="session-list">
        <div
          v-for="s in sessions"
          :key="s.session_id"
          :class="['session-item', { active: sessionId === s.session_id }]"
          @click="switchSession(s.session_id)"
        >
          <div class="session-title">{{ s.title || '新对话' }}</div>
          <div class="session-time">{{ formatTime(s.last_time) }}</div>
        </div>
        <el-empty v-if="sessions.length === 0" description="暂无历史对话" :image-size="60" />
      </div>
    </div>

    <!-- 右侧对话区 -->
    <div class="chat-main">
      <div class="chat-messages" ref="msgContainer">
        <div v-if="messages.length === 0" class="chat-welcome">
          <p>您好！我是物流运输管理系统的智能助手。</p>
          <p>您可以向我咨询以下问题：</p>
          <ul>
            <li>如何创建运输任务？</li>
            <li>运输费用如何计算？</li>
            <li>如何查看任务状态？</li>
            <li>如何导出报表？</li>
            <li>车辆和司机如何分配？</li>
          </ul>
        </div>

        <div v-for="(msg, idx) in messages" :key="idx" :class="['message-item', msg.role]">
          <div class="message-avatar">
            <el-icon v-if="msg.role === 'user'"><User /></el-icon>
            <el-icon v-else><Service /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-text">{{ msg.content }}</div>
            <div class="message-time">{{ msg.createTime }}</div>
          </div>
        </div>

        <div v-if="aiTyping" class="message-item assistant">
          <div class="message-avatar"><el-icon><Service /></el-icon></div>
          <div class="message-content"><em>正在输入...</em></div>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="chat-input">
        <el-input
          v-model="inputText"
          type="textarea"
          :rows="3"
          placeholder="输入您的问题... (Enter 发送, Shift+Enter 换行)"
          @keydown="handleKeydown"
        />
        <el-button type="primary" :loading="sending" @click="sendMessage" style="margin-top: 8px">
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { sendChatApi, getChatHistoryApi, getChatSessionsApi } from '@/api/aichat'

function generateId() {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

const sessionId = ref(generateId())
const inputText = ref('')
const sending = ref(false)
const aiTyping = ref(false)
const msgContainer = ref<HTMLElement>()
const messages = reactive<Array<{
  role: string
  content: string
  createTime: string
}>>([])
const sessions = ref<Array<{
  session_id: string
  title: string
  first_time: string
  last_time: string
  msg_count: number
}>>([])

onMounted(() => loadSessions())

async function loadSessions() {
  try {
    sessions.value = await getChatSessionsApi() || []
  } catch { /* */ }
}

function formatTime(time: string) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const isToday = d.toDateString() === now.toDateString()
  if (isToday) {
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

async function switchSession(sid: string) {
  sessionId.value = sid
  messages.length = 0
  try {
    const history = await getChatHistoryApi(sid)
    if (history?.length) {
      messages.push(...history)
    }
    await scrollToBottom()
  } catch { /* */ }
}

function newChat() {
  sessionId.value = generateId()
  messages.length = 0
}

function handleKeydown(e: KeyboardEvent) {
  // Enter 发送（不需要 Shift），Shift+Enter 换行（textarea 默认行为）
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

async function sendMessage() {
  const msg = inputText.value.trim()
  if (!msg) {
    ElMessage.warning('请输入您的问题')
    return
  }

  messages.push({
    role: 'user',
    content: msg,
    createTime: new Date().toLocaleString()
  })
  inputText.value = ''
  await scrollToBottom()

  sending.value = true
  aiTyping.value = true
  try {
    const result = await sendChatApi({ sessionId: sessionId.value, message: msg })
    messages.push({
      role: 'assistant',
      content: result.reply || '抱歉，我没能理解您的问题。',
      createTime: new Date().toLocaleString()
    })
    // 刷新会话列表
    loadSessions()
  } catch {
    messages.push({
      role: 'assistant',
      content: 'AI服务暂时不可用，请稍后再试。',
      createTime: new Date().toLocaleString()
    })
  } finally {
    sending.value = false
    aiTyping.value = false
    await scrollToBottom()
  }
}

async function scrollToBottom() {
  await nextTick()
  if (msgContainer.value) {
    msgContainer.value.scrollTop = msgContainer.value.scrollHeight
  }
}
</script>

<style scoped>
.ai-chat-wrapper {
  display: flex;
  height: calc(100vh - 120px);
  gap: 0;
}

/* 左侧会话列表 */
.session-sidebar {
  width: 240px;
  background: #fff;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.session-header {
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
}

.session-list {
  flex: 1;
  overflow-y: auto;
}

.session-item {
  padding: 12px;
  border-bottom: 1px solid #f2f2f2;
  cursor: pointer;
  transition: background 0.2s;
}

.session-item:hover {
  background: #f5f7fa;
}

.session-item.active {
  background: #ecf5ff;
  border-left: 3px solid #409eff;
}

.session-title {
  font-size: 13px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.session-time {
  font-size: 11px;
  color: #c0c4cc;
}

/* 右侧对话区 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
  min-width: 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.chat-welcome {
  text-align: center;
  color: #909399;
  padding: 40px;
}

.chat-welcome ul {
  text-align: left;
  display: inline-block;
  margin-top: 12px;
}

.message-item {
  display: flex;
  margin-bottom: 16px;
  gap: 10px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 18px;
}

.message-item.assistant .message-avatar {
  background: #67c23a;
}

.message-content {
  max-width: 70%;
}

.message-text {
  padding: 10px 14px;
  border-radius: 8px;
  background: #fff;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.message-item.user .message-text {
  background: #409eff;
  color: #fff;
}

.message-time {
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 4px;
}

.chat-input {
  padding: 16px 20px;
  background: #fff;
  border-top: 1px solid #ebeef5;
}
</style>
