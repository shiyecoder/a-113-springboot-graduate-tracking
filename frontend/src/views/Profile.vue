<template>
  <!-- 个人信息页面 -->
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 左侧：头像区域 -->
      <el-col :span="8">
        <el-card header="我的头像">
          <div class="avatar-section">
            <el-avatar :size="120" :src="userInfo.avatar || ''" class="profile-avatar">
              <el-icon :size="50"><UserFilled /></el-icon>
            </el-avatar>
            <el-upload
              class="avatar-upload"
              action="/api/file/upload"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
              accept="image/*"
            >
              <el-button type="primary" style="margin-top: 15px;">
                <el-icon><Upload /></el-icon> 更换头像
              </el-button>
            </el-upload>
          </div>
          <el-descriptions :column="1" class="user-desc" style="margin-top: 20px;">
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ userInfo.roleName }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatTime(userInfo.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧：信息编辑和密码修改 -->
      <el-col :span="16">
        <!-- 基本信息编辑 -->
        <el-card header="基本信息">
          <el-form :model="infoForm" :rules="infoRules" ref="infoFormRef" label-width="90px">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateInfo" :loading="infoLoading">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 修改密码 -->
        <el-card header="修改密码" style="margin-top: 20px;">
          <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="90px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePassword" :loading="pwdLoading">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Upload } from '@element-plus/icons-vue'
import request from '../utils/request'
import { formatTime } from '../utils/timeFormat'
import { useUserStore } from '../store/user'

const userStore = useUserStore()

// 用户信息
const userInfo = ref({})

// 上传请求头
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + localStorage.getItem('token')
}))

// 基本信息表单
const infoFormRef = ref(null)
const infoLoading = ref(false)
const infoForm = reactive({
  realName: '',
  phone: '',
  email: ''
})
const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

// 密码修改表单
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 确认密码校验
const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

/** 加载当前用户信息 */
const loadUserInfo = async () => {
  const res = await request.get('/api/user/info')
  if (res.code === 200) {
    userInfo.value = res.data || {}
    // 同步到编辑表单
    infoForm.realName = userInfo.value.realName || ''
    infoForm.phone = userInfo.value.phone || ''
    infoForm.email = userInfo.value.email || ''
  }
}

/** 头像上传前校验 */
const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB')
    return false
  }
  return true
}

/** 头像上传成功回调 */
const handleAvatarSuccess = async (response) => {
  if (response.code === 200) {
    const avatarUrl = response.data
    // 调用后端保存头像
    const res = await request.post('/api/user/avatar', { avatar: avatarUrl })
    if (res.code === 200) {
      ElMessage.success('头像更新成功')
      // 刷新用户信息
      userInfo.value.avatar = avatarUrl
      await userStore.refreshUser()
    }
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

/** 保存基本信息 */
const handleUpdateInfo = async () => {
  if (!infoFormRef.value) return
  await infoFormRef.value.validate()
  infoLoading.value = true
  try {
    const res = await request.put('/api/user', {
      id: userInfo.value.id,
      realName: infoForm.realName,
      phone: infoForm.phone,
      email: infoForm.email
    })
    if (res.code === 200) {
      ElMessage.success('信息修改成功')
      // 刷新Store中的用户信息
      await userStore.refreshUser()
      loadUserInfo()
    }
  } finally {
    infoLoading.value = false
  }
}

/** 修改密码 */
const handleUpdatePassword = async () => {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate()
  pwdLoading.value = true
  try {
    const res = await request.put('/api/user/password', {
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    if (res.code === 200) {
      ElMessage.success('密码修改成功')
      // 清空表单
      pwdForm.oldPassword = ''
      pwdForm.newPassword = ''
      pwdForm.confirmPassword = ''
    }
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.profile-avatar {
  border: 2px solid #e4e7ed;
}
.avatar-upload {
  text-align: center;
}
.user-desc {
  margin-top: 20px;
}
</style>
