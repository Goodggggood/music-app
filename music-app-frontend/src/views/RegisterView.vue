<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api/auth'
import { showToast } from 'vant'

const router = useRouter()

const phone = ref('')
const password = ref('')
const nickname = ref('')
const loading = ref(false)
const showPass = ref(false)

const onSubmit = async () => {
  if (!nickname.value.trim() || !phone.value.trim() || !password.value.trim()) {
    showToast('请填写完整信息')
    return
  }
  loading.value = true
  try {
    await authApi.register({
      phone: phone.value.trim(),
      password: password.value.trim(),
      nickname: nickname.value.trim()
    })
    showToast({ message: '注册成功', icon: 'success' })
    router.push('/login')
  } catch (error: any) {
    showToast(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-bg" />

    <div class="auth-shell">
      <!-- 品牌区 -->
      <div class="brand-area">
        <div class="brand-mark">MA</div>
        <div>
          <h1 class="brand-name">MusicApp</h1>
          <p class="brand-tagline">在线音乐平台</p>
        </div>
      </div>

      <!-- 表单卡片 -->
      <div class="form-card">
        <div class="form-header">
          <span class="eyebrow">免费注册</span>
          <h2>创建账号</h2>
        </div>

        <div class="field-list">
          <label class="field-label">
            <span>昵称</span>
            <input
              v-model="nickname"
              class="field-input"
              type="text"
              placeholder="请输入你的昵称"
              maxlength="20"
            />
          </label>
          <label class="field-label">
            <span>手机号</span>
            <input
              v-model="phone"
              class="field-input"
              type="tel"
              placeholder="请输入手机号"
              maxlength="11"
            />
          </label>
          <label class="field-label">
            <span>密码</span>
            <div class="input-row">
              <input
                v-model="password"
                class="field-input"
                :type="showPass ? 'text' : 'password'"
                placeholder="请输入密码（6位以上）"
              />
              <button class="toggle-pass" type="button" @click="showPass = !showPass">
                {{ showPass ? '隐藏' : '显示' }}
              </button>
            </div>
          </label>
        </div>

        <button
          class="submit-btn"
          type="submit"
          :disabled="loading"
          @click="onSubmit"
        >
          <svg v-if="!loading" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><line x1="19" y1="8" x2="19" y2="14"/><line x1="22" y1="11" x2="16" y2="11"/>
          </svg>
          {{ loading ? '注册中...' : '立即注册' }}
        </button>

        <div class="form-footer">
          <span class="muted">已有账号？</span>
          <button class="link-btn" type="button" @click="router.push('/login')">立即登录</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 32px 20px;
  background:
    radial-gradient(circle at 82% 0%, rgba(213, 22, 31, 0.07), transparent 36%),
    linear-gradient(180deg, #fff 0%, #f8f8f8 100%);
}

.auth-bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.auth-shell {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 460px;
}

.brand-area {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 32px;
}

.brand-mark {
  display: grid;
  width: 52px;
  height: 52px;
  place-items: center;
  border-radius: var(--radius);
  background: linear-gradient(135deg, #090909 0%, var(--primary) 100%);
  color: #fff;
  font-weight: 800;
  font-size: 16px;
  letter-spacing: 0.5px;
  flex-shrink: 0;
}

.brand-name {
  font-size: 22px;
  font-weight: 900;
  color: var(--ink);
  line-height: 1.2;
  margin-bottom: 2px;
}

.brand-tagline {
  font-size: 13px;
  color: var(--muted);
}

.form-card {
  border: 1px solid rgba(8, 8, 8, 0.07);
  border-radius: var(--radius);
  background: var(--surface);
  box-shadow: var(--shadow);
  padding: 32px 28px;
}

.form-header {
  margin-bottom: 24px;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  min-height: 24px;
  padding: 0 10px;
  border: 1px solid rgba(213, 22, 31, 0.16);
  border-radius: var(--radius-sm);
  background: var(--primary-light);
  color: var(--primary);
  font-size: 12px;
  font-weight: 700;
  margin-bottom: 10px;
}

.form-header h2 {
  font-size: 26px;
  font-weight: 900;
  color: var(--ink);
  line-height: 1.15;
}

.field-list {
  display: grid;
  gap: 16px;
  margin-bottom: 22px;
}

.field-label {
  display: grid;
  gap: 7px;
}

.field-label > span {
  font-size: 13px;
  font-weight: 700;
  color: var(--ink);
}

.field-input {
  width: 100%;
  min-height: 44px;
  padding: 10px 14px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface);
  color: var(--ink);
  font-size: 14px;
  outline: none;
  transition: border-color 0.18s, box-shadow 0.18s;
}

.field-input::placeholder {
  color: var(--muted);
}

.field-input:focus {
  border-color: rgba(213, 22, 31, 0.45);
  box-shadow: 0 0 0 3px rgba(213, 22, 31, 0.1);
}

.input-row {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
}

.toggle-pass {
  min-height: 44px;
  padding: 0 14px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface-2);
  color: var(--muted);
  font-size: 13px;
  white-space: nowrap;
  transition: background 0.15s, color 0.15s;
}

.toggle-pass:hover {
  background: var(--line);
  color: var(--ink);
}

.submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  min-height: 46px;
  background: var(--primary-gradient);
  color: #fff;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
  box-shadow: var(--primary-shadow);
  transition: opacity 0.18s, transform 0.15s;
  margin-bottom: 18px;
}

.submit-btn:hover:not(:disabled) {
  opacity: 0.92;
  transform: translateY(-1px);
}

.submit-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.form-footer {
  text-align: center;
  font-size: 13px;
}

.muted {
  color: var(--muted);
}

.link-btn {
  background: none;
  border: none;
  color: var(--primary);
  font-size: 13px;
  font-weight: 600;
  margin-left: 4px;
  cursor: pointer;
  transition: opacity 0.15s;
}

.link-btn:hover {
  opacity: 0.75;
}
</style>
