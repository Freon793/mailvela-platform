<script setup lang="ts">
import { onMounted, ref } from 'vue'

interface CurrentUser {
  id: number
  username: string
}

const username = ref('')
const password = ref('')
const currentUser = ref<CurrentUser | null>(null)
const busy = ref(true)
const message = ref('')
const authUrl = '/api/v1/auth'

onMounted(async () => {
  try {
    const response = await fetch(authUrl + '/me')
    if (response.ok) currentUser.value = await response.json()
    else if (response.status !== 401) message.value = '无法读取会话，请检查 Java 服务。'
  } catch {
    message.value = '连接失败，请检查开发代理与 Java 服务。'
  } finally {
    busy.value = false
  }
})

async function login() {
  busy.value = true
  message.value = ''
  try {
    const response = await fetch(authUrl + '/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value.trim(), password: password.value }),
    })
    if (!response.ok) {
      message.value = response.status === 401 ? '用户名或密码错误' : '登录失败，请检查服务和数据库连接。'
      return
    }
    currentUser.value = await response.json()
    password.value = ''
  } catch {
    message.value = '连接失败，请检查开发代理与 Java 服务。'
  } finally {
    busy.value = false
  }
}

async function logout() {
  busy.value = true
  message.value = ''
  try {
    const response = await fetch(authUrl + '/logout', {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: '{}',
    })
    if (response.ok) currentUser.value = null
    else message.value = '退出失败，请重试。'
  } catch {
    message.value = '连接失败，请重试。'
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <main>
    <section>
      <header><img src="/mailvela-logo.svg" alt="" width="40" height="40">MailVela</header>
      <template v-if="currentUser">
        <h1>登录成功</h1>
        <p>当前用户 · {{ currentUser.username }}</p>
        <button type="button" :disabled="busy" @click="logout">退出登录</button>
      </template>
      <form v-else @submit.prevent="login">
        <h1>登录工作台</h1>
        <label>用户名<input v-model="username" autocomplete="username" required maxlength="64"></label>
        <label>密码<input v-model="password" type="password" autocomplete="current-password" required></label>
        <button :disabled="busy">{{ busy ? '连接中…' : '登录' }}</button>
      </form>
      <p v-if="message" role="alert">{{ message }}</p>
    </section>
  </main>
</template>

<style>
* { box-sizing: border-box; }
body { margin: 0; color: #182e43; background: #eff5f7; font-family: 'Plus Jakarta Sans', 'Microsoft YaHei', sans-serif; }
main { min-height: 100dvh; display: grid; place-items: center; padding: 24px; }
section { width: min(100%, 390px); background: white; padding: 36px; border: 1px solid #d3dfe6; border-radius: 16px; }
header { display: flex; align-items: center; gap: 12px; color: #165470; font-size: 22px; font-weight: 700; }
h1 { font-size: 26px; margin: 32px 0 24px; }
label { display: block; margin: 16px 0; font-size: 14px; }
input, button { width: 100%; font: inherit; border-radius: 6px; padding: 11px 12px; }
input { display: block; margin-top: 6px; border: 1px solid #aebec9; }
button { border: 0; background: #175c76; color: white; font-weight: 600; cursor: pointer; margin-top: 8px; }
button:disabled { opacity: .65; }
[role=alert] { color: #9c302d; }
</style>
