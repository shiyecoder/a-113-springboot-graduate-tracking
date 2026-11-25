<template>
  <!-- 毕业生顶部导航布局 -->
  <div v-if="isGraduate" class="graduate-layout">
    <!-- 顶部导航 -->
    <header class="grad-header">
      <div class="grad-header-inner">
        <!-- Logo -->
        <div class="grad-logo" @click="$router.push('/home')">
          <el-icon :size="22" color="#fff"><School /></el-icon>
          <span class="grad-logo-text">宁大科院 · 毕业生服务</span>
        </div>
        <!-- 水平菜单 -->
        <el-menu
          :default-active="currentPath"
          mode="horizontal"
          background-color="transparent"
          text-color="rgba(255,255,255,0.75)"
          active-text-color="#ffffff"
          router
          class="grad-menu"
        >
          <template v-for="menu in filteredMenus" :key="menu.id">
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path" popper-class="grad-submenu-popper">
              <template #title>
                <el-icon><component :is="menu.icon" /></el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in filterChildren(menu.children)"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="child.icon" /></el-icon>
                <span>{{ child.name }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="menu.path">
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
        <!-- 用户区域 -->
        <div class="grad-user">
          <el-dropdown @command="handleCommand">
            <div class="grad-user-info">
              <el-avatar :size="30" :src="avatarUrl">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="grad-user-name">{{ userStore.user?.realName || '用户' }}</span>
              <el-icon color="rgba(255,255,255,0.6)"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    <!-- 页面内容 -->
    <main class="grad-main">
      <router-view />
    </main>
  </div>

  <!-- 管理后台侧边栏布局（管理员 / 用人单位） -->
  <el-container v-else class="layout-container">
    <!-- 左侧菜单栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <!-- 系统Logo和标题 -->
      <div class="logo-area">
        <el-icon :size="24" color="#fff"><School /></el-icon>
        <span v-show="!isCollapse" class="logo-title">毕业生服务平台</span>
      </div>
      <!-- 动态菜单 -->
      <el-scrollbar>
        <el-menu
          :default-active="currentPath"
          :collapse="isCollapse"
          background-color="#1a3c6e"
          text-color="#b8c7dc"
          active-text-color="#ffffff"
          router
          :collapse-transition="false"
        >
          <template v-for="menu in filteredMenus" :key="menu.id">
            <!-- 有子菜单的父级菜单 -->
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path">
              <template #title>
                <el-icon><component :is="menu.icon" /></el-icon>
                <span>{{ menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in filterChildren(menu.children)"
                :key="child.id"
                :index="child.path"
              >
                <el-icon><component :is="child.icon" /></el-icon>
                <span>{{ child.name }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 没有子菜单的菜单项 -->
            <el-menu-item v-else :index="menu.path">
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <!-- 右侧内容区域 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <!-- 折叠菜单按钮 -->
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="20">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <!-- 面包屑 -->
          <span class="page-title">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <!-- 用户头像和信息 -->
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl">
                <el-icon :size="20"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.user?.realName || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区域 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const isCollapse = ref(false)

/** 是否为毕业生角色 */
const isGraduate = computed(() => userStore.user?.roleId === 4)

/** 当前路由路径 */
const currentPath = computed(() => route.path)

/** 当前页面标题 */
const currentTitle = computed(() => route.meta.title || '首页')

/** 用户头像URL */
const avatarUrl = computed(() => {
    if (userStore.user?.avatar) {
        return userStore.user.avatar
    }
    return ''
})

/**
 * 过滤菜单 - 隐藏菜单管理选项
 * 需求：在菜单管理和分配菜单中隐藏菜单管理选项
 */
const filteredMenus = computed(() => {
    return userStore.menus.filter(menu => {
        // 菜单管理对应的path
        if (menu.name === '菜单管理') return false
        return menu.visible !== 0
    })
})

/** 过滤子菜单 */
const filterChildren = (children) => {
    return children.filter(child => {
        if (child.name === '菜单管理') return false
        return child.visible !== 0
    })
}

/** 下拉菜单命令处理 */
const handleCommand = (command) => {
    if (command === 'profile') {
        router.push('/profile')
    } else if (command === 'logout') {
        userStore.logout()
        router.push('/login')
    }
}

/** 初始化加载菜单 */
onMounted(() => {
    userStore.fetchMenus()
})

/** 监听用户变化，重新加载菜单 */
watch(() => userStore.user, () => {
    if (userStore.user) {
        userStore.fetchMenus()
    }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.layout-aside {
  background-color: #1a3c6e;
  transition: width 0.3s;
  overflow: hidden;
}
.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  background-color: #143058;
  gap: 8px;
}
.logo-title {
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  white-space: nowrap;
}
.layout-header {
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  padding: 0 20px;
  height: 60px;
  z-index: 10;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  cursor: pointer;
  color: #303133;
}
.collapse-btn:hover {
  color: #1a3c6e;
}
.page-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}
.header-right {
  display: flex;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
}
.user-info:hover {
  background-color: #f5f7fa;
}
.user-name {
  color: #303133;
  font-size: 14px;
}
.layout-main {
  background-color: #f0f2f5;
  padding: 16px;
  overflow-y: auto;
}
/* 菜单样式覆盖 */
:deep(.el-menu) {
  border-right: none;
}
:deep(.el-sub-menu__title:hover),
:deep(.el-menu-item:hover) {
  background-color: #234b81 !important;
}
:deep(.el-menu-item.is-active) {
  background-color: #2d5fa0 !important;
  color: #ffffff !important;
}

/* ===== 毕业生顶部导航布局 ===== */
.graduate-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}
.grad-header {
  background: linear-gradient(135deg, #1a3c6e 0%, #2d5fa0 100%);
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
  z-index: 100;
  flex-shrink: 0;
}
.grad-header-inner {
  display: flex;
  align-items: center;
  height: 60px;
  padding: 0 24px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}
.grad-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  margin-right: 32px;
  flex-shrink: 0;
}
.grad-logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
  letter-spacing: 1px;
}
.grad-menu {
  flex: 1;
  border-bottom: none !important;
  height: 60px;
}
.grad-menu :deep(.el-menu-item),
.grad-menu :deep(.el-sub-menu__title) {
  height: 60px;
  line-height: 60px;
  border-bottom: 2px solid transparent !important;
  transition: all 0.2s;
}
.grad-menu :deep(.el-menu-item:hover),
.grad-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255,255,255,0.1) !important;
}
.grad-menu :deep(.el-menu-item.is-active) {
  background-color: rgba(255,255,255,0.12) !important;
  border-bottom: 2px solid #fff !important;
}
.grad-user {
  flex-shrink: 0;
  margin-left: 16px;
}
.grad-user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 6px;
  transition: background 0.2s;
}
.grad-user-info:hover {
  background: rgba(255,255,255,0.1);
}
.grad-user-name {
  color: rgba(255,255,255,0.9);
  font-size: 14px;
}
.grad-main {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}
</style>
