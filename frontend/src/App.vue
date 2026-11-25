<template>
  <router-view />
</template>

<script setup>
// 根组件
</script>

<style>
/* 全局样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  font-family: 'Microsoft YaHei', 'PingFang SC', 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
/* 专业商业化配色 - 深蓝色系 */
:root {
  --primary-color: #1a3c6e;
  --primary-light: #2d5fa0;
  --primary-lighter: #4a7bc7;
  --accent-color: #2196F3;
  --success-color: #4CAF50;
  --warning-color: #FF9800;
  --danger-color: #F44336;
  --bg-color: #f0f2f5;
  --sidebar-bg: #1a3c6e;
  --sidebar-text: #b8c7dc;
  --sidebar-active: #2d5fa0;
  --header-bg: #ffffff;
  --card-bg: #ffffff;
  --text-primary: #303133;
  --text-regular: #606266;
  --text-secondary: #909399;
  --border-color: #dcdfe6;
}

/* 毕业生顶部导航下拉菜单全局样式 */
.grad-submenu-popper {
  background-color: #fff !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 6px !important;
  box-shadow: 0 4px 16px rgba(0,0,0,0.12) !important;
}
.grad-submenu-popper .el-menu {
  background-color: #fff !important;
  border: none !important;
}
.grad-submenu-popper .el-menu-item {
  color: #303133 !important;
  background-color: #fff !important;
  height: 42px !important;
  line-height: 42px !important;
}
.grad-submenu-popper .el-menu-item:hover {
  background-color: #f0f5ff !important;
  color: #1a3c6e !important;
}
.grad-submenu-popper .el-menu-item.is-active {
  background-color: #e8f0fe !important;
  color: #1a3c6e !important;
  font-weight: 600;
}
</style>
