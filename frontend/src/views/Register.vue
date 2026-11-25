<template>
  <div class="register-page">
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

    <!-- 注册卡片 -->
    <main class="card-wrap">
      <div class="glass-card">
        <h2 class="card-title">用户注册</h2>
        <p class="card-subtitle">选择身份并填写信息，开启您的服务之旅</p>
        <div class="divider-line"></div>

        <!-- 角色选择 -->
        <div class="role-tabs">
          <button
            class="role-tab"
            :class="{ active: registerForm.roleId === 4 }"
            type="button"
            @click="registerForm.roleId = 4"
          >
            <svg viewBox="0 0 24 24" class="role-icon"><path d="M12 12c2.7 0 4.8-2.1 4.8-4.8S14.7 2.4 12 2.4 7.2 4.5 7.2 7.2 9.3 12 12 12zm0 2.4c-3.2 0-9.6 1.6-9.6 4.8v2.4h19.2v-2.4c0-3.2-6.4-4.8-9.6-4.8z" fill="currentColor"/></svg>
            <span>毕业生</span>
          </button>
          <button
            class="role-tab"
            :class="{ active: registerForm.roleId === 5 }"
            type="button"
            @click="registerForm.roleId = 5"
          >
            <svg viewBox="0 0 24 24" class="role-icon"><path d="M12 7V3H2v18h20V7H12zM6 19H4v-2h2v2zm0-4H4v-2h2v2zm0-4H4V9h2v2zm0-4H4V5h2v2zm4 12H8v-2h2v2zm0-4H8v-2h2v2zm0-4H8V9h2v2zm0-4H8V5h2v2zm10 12h-8v-2h2v-2h-2v-2h2v-2h-2V9h8v10zm-2-8h-2v2h2v-2zm0 4h-2v2h2v-2z" fill="currentColor"/></svg>
            <span>用人单位</span>
          </button>
        </div>

        <!-- 注册表单 -->
        <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" @keyup.enter="handleRegister">
          <div class="form-row">
            <el-form-item prop="username" class="half">
              <div class="input-group">
                <label class="input-label">用户名</label>
                <el-input v-model="registerForm.username" placeholder="3-20个字符" :prefix-icon="User" clearable />
              </div>
            </el-form-item>
            <el-form-item prop="realName" class="half">
              <div class="input-group">
                <label class="input-label">{{ registerForm.roleId === 5 ? '联系人' : '真实姓名' }}</label>
                <el-input v-model="registerForm.realName" :placeholder="registerForm.roleId === 5 ? '联系人姓名' : '真实姓名'" :prefix-icon="Postcard" clearable />
              </div>
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item prop="phone" class="half">
              <div class="input-group">
                <label class="input-label">手机号</label>
                <el-input v-model="registerForm.phone" placeholder="11位手机号" :prefix-icon="Phone" clearable />
              </div>
            </el-form-item>
            <el-form-item prop="email" class="half">
              <div class="input-group">
                <label class="input-label">邮箱</label>
                <el-input v-model="registerForm.email" placeholder="常用邮箱" :prefix-icon="Message" clearable />
              </div>
            </el-form-item>
          </div>
          <div class="form-row">
            <el-form-item prop="password" class="half">
              <div class="input-group">
                <label class="input-label">密码</label>
                <el-input v-model="registerForm.password" type="password" placeholder="6-20位密码" :prefix-icon="Lock" show-password />
              </div>
            </el-form-item>
            <el-form-item prop="confirmPassword" class="half">
              <div class="input-group">
                <label class="input-label">确认密码</label>
                <el-input v-model="registerForm.confirmPassword" type="password" placeholder="再次输入密码" :prefix-icon="Lock" show-password />
              </div>
            </el-form-item>
          </div>
          <el-form-item>
            <button class="submit-btn" type="button" :disabled="loading" @click="handleRegister">
              <span v-if="!loading">注 册</span>
              <span v-else class="loading-dots">提交中<i>.</i><i>.</i><i>.</i></span>
            </button>
          </el-form-item>
        </el-form>

        <p class="goto-login">
          已有账号？
          <router-link to="/login" class="link">返回登录</router-link>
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
import { User, Lock, Phone, Message, Postcard } from '@element-plus/icons-vue'
import request from '../utils/request'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: '',
  roleId: 4,
  status: 0
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validatePhone = (rule, value, callback) => {
  if (value && !/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { validator: validatePhone, trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const handleRegister = () => {
  registerFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const { confirmPassword, ...submitData } = registerForm
      const res = await request.post('/api/auth/register', submitData)
      if (res.code === 200) {
        ElMessage.success('注册成功，请等待管理员审核')
        router.push('/login')
      } else {
        ElMessage.error(res.message)
      }
    } catch (e) {
      ElMessage.error('注册失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
/* ===== 全屏背景 ===== */
.register-page {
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
  padding: 10px 20px;
  overflow-y: auto;
}
.glass-card {
  width: 100%;
  max-width: 560px;
  padding: 36px 40px 28px;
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
  margin: 0;
  letter-spacing: 1px;
}
.card-subtitle {
  text-align: center;
  font-size: 13px;
  color: rgba(255,255,255,0.45);
  margin: 6px 0 0;
}
.divider-line {
  width: 48px;
  height: 3px;
  margin: 14px auto 24px;
  border-radius: 2px;
  background: linear-gradient(90deg, #4a90d9, #6bb8ff);
}

/* ===== 角色选择 ===== */
.role-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 22px;
}
.role-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 0;
  border: 1px solid rgba(255,255,255,0.15);
  border-radius: 10px;
  background: rgba(255,255,255,0.04);
  color: rgba(255,255,255,0.55);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.25s;
}
.role-tab:hover {
  border-color: rgba(255,255,255,0.3);
  color: rgba(255,255,255,0.8);
}
.role-tab.active {
  border-color: #4a90d9;
  background: rgba(74,144,217,0.12);
  color: #6bb8ff;
}
.role-icon {
  width: 20px;
  height: 20px;
}

/* ===== 表单 ===== */
.form-row {
  display: flex;
  gap: 16px;
}
.half {
  flex: 1;
  min-width: 0;
}
.input-group {
  width: 100%;
}
.input-label {
  display: block;
  font-size: 12px;
  color: rgba(255,255,255,0.55);
  margin-bottom: 4px;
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
  font-size: 13px;
}
:deep(.el-input__inner::placeholder) {
  color: rgba(255,255,255,0.25);
}
:deep(.el-input__prefix .el-icon) {
  color: rgba(255,255,255,0.4);
}
:deep(.el-form-item) {
  margin-bottom: 18px;
}
:deep(.el-form-item__error) {
  color: #f09898;
}

/* ===== 注册按钮 ===== */
.submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 4px;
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
.goto-login {
  text-align: center;
  margin-top: 16px;
  font-size: 13px;
  color: rgba(255,255,255,0.5);
}
.goto-login .link {
  color: #6bb8ff;
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s;
}
.goto-login .link:hover {
  color: #8ecbff;
}

/* ===== 底部版权 ===== */
.bottom-bar {
  position: relative;
  z-index: 10;
  text-align: center;
  padding: 16px;
  font-size: 12px;
  color: rgba(255,255,255,0.3);
  letter-spacing: 1px;
}
</style>
