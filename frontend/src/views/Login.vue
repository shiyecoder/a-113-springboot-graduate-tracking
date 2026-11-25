<template>
  <div class="login-page">
    <div class="bg-layer"></div>
    <div class="overlay"></div>
    <!-- 顶部校名 -->
    <header class="top-bar">
      <svg class="school-emblem" viewBox="0 0 32 32" fill="none">
        <path d="M16 2L2 10v4l14 8 14-8v-4L16 2z" fill="rgba(255,255,255,0.9)"/>
        <path d="M6 14v8l10 6 10-6v-8L16 20 6 14z" fill="rgba(255,255,255,0.6)"/>
      </svg>
      <span class="school-name">宁波大学 科学技术学院</span>
    </header>

    <!-- 登录卡片 -->
    <main class="card-wrap">
      <div class="glass-card">
        <h2 class="card-title">毕业生信息跟踪与服务平台</h2>
        <div class="divider-line"></div>
        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <div class="input-group">
              <label class="input-label">账号</label>
              <el-input v-model="loginForm.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
            </div>
          </el-form-item>
          <el-form-item prop="password">
            <div class="input-group">
              <label class="input-label">密码</label>
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" :prefix-icon="Lock" show-password />
            </div>
          </el-form-item>
          <el-form-item>
            <button class="submit-btn" type="button" :disabled="loading" @click="handleLogin">
              <span v-if="!loading">登 录</span>
              <span v-else class="loading-dots">登录中<i>.</i><i>.</i><i>.</i></span>
            </button>
          </el-form-item>
        </el-form>
        <p class="goto-register">
          还没有账号？
          <router-link to="/register" class="link">立即注册</router-link>
        </p>
      </div>
    </main>

    <!-- 底部版权 -->
    <footer class="bottom-bar">
      <span>© 2026 宁波大学科学技术学院 毕业生服务中心</span>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../store/user'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({ username: '', password: '' })

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await request.post('/api/auth/login', loginForm)
      if (res.code === 200) {
        userStore.setToken(res.data.token)
        userStore.setUser(res.data.user)
        ElMessage.success('登录成功')
        router.push('/')
      } else {
        ElMessage.error(res.message)
      }
    } catch (e) {
      ElMessage.error('登录失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
/* ===== 全屏背景 ===== */
.login-page {
  position: relative;
  height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}
.bg-layer {
  position: absolute;
  inset: 0;
  background: url('/campus-bg.svg') center/cover no-repeat;
  z-index: 0;
}
.overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(170deg, rgba(8,18,38,0.35) 0%, rgba(14,32,60,0.55) 100%);
  z-index: 1;
}

/* ===== 顶部 ===== */
.top-bar {
  position: relative;
  z-index: 10;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 28px 40px;
}
.school-emblem {
  width: 28px;
  height: 28px;
}
.school-name {
  font-size: 16px;
  color: rgba(255,255,255,0.85);
  letter-spacing: 2px;
  font-weight: 500;
}

/* ===== 卡片容器 ===== */
.card-wrap {
  position: relative;
  z-index: 10;
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.glass-card {
  width: 100%;
  max-width: 420px;
  padding: 44px 40px 36px;
  background: rgba(255,255,255,0.08);
  backdrop-filter: blur(24px) saturate(1.2);
  -webkit-backdrop-filter: blur(24px) saturate(1.2);
  border: 1px solid rgba(255,255,255,0.12);
  border-radius: 16px;
  box-shadow: 0 8px 48px rgba(0,0,0,0.3), inset 0 1px 0 rgba(255,255,255,0.1);
}

/* ===== 标题 ===== */
.card-title {
  text-align: center;
  font-size: 22px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 6px;
  letter-spacing: 1px;
}
.divider-line {
  width: 48px;
  height: 3px;
  margin: 12px auto 32px;
  border-radius: 2px;
  background: linear-gradient(90deg, #4a90d9, #6bb8ff);
}

/* ===== 表单 ===== */
.input-group {
  width: 100%;
}
.input-label {
  display: block;
  font-size: 13px;
  color: rgba(255,255,255,0.65);
  margin-bottom: 6px;
  letter-spacing: 1px;
}
:deep(.el-input__wrapper) {
  background: rgba(255,255,255,0.07);
  border: 1px solid rgba(255,255,255,0.15);
  border-radius: 8px;
  box-shadow: none !important;
  transition: border-color 0.3s, background 0.3s;
}
:deep(.el-input__wrapper:hover) {
  border-color: rgba(255,255,255,0.3);
}
:deep(.el-input__wrapper.is-focus) {
  border-color: #4a90d9;
  background: rgba(255,255,255,0.1);
}
:deep(.el-input__inner) {
  color: #fff;
  caret-color: #4a90d9;
}
:deep(.el-input__inner::placeholder) {
  color: rgba(255,255,255,0.3);
}
:deep(.el-input__prefix .el-icon) {
  color: rgba(255,255,255,0.45);
}
:deep(.el-form-item) {
  margin-bottom: 22px;
}
:deep(.el-form-item__error) {
  color: #f09898;
}

/* ===== 登录按钮 ===== */
.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 8px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 4px;
  color: #fff;
  cursor: pointer;
  background: linear-gradient(135deg, #1a3c6e, #2d5fa0);
  box-shadow: 0 4px 16px rgba(26,60,110,0.4);
  transition: transform 0.2s, box-shadow 0.2s;
}
.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 24px rgba(26,60,110,0.55);
}
.submit-btn:active {
  transform: translateY(0);
}
.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}
.loading-dots i {
  animation: blink 1.4s infinite;
  font-style: normal;
}
.loading-dots i:nth-child(2) { animation-delay: 0.2s; }
.loading-dots i:nth-child(3) { animation-delay: 0.4s; }
@keyframes blink {
  0%, 20% { opacity: 0; }
  50% { opacity: 1; }
  100% { opacity: 0; }
}

/* ===== 底部链接 ===== */
.goto-register {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
  color: rgba(255,255,255,0.5);
}
.goto-register .link {
  color: #6bb8ff;
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s;
}
.goto-register .link:hover {
  color: #8ecbff;
}

/* ===== 底部版权 ===== */
.bottom-bar {
  position: relative;
  z-index: 10;
  text-align: center;
  padding: 20px;
  font-size: 12px;
  color: rgba(255,255,255,0.3);
  letter-spacing: 1px;
}
</style>
