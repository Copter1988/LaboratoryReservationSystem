<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">LEBMS</div>
      <div class="sub">实验室设备预约与借用平台</div>
      <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item index="/equipment">
          <el-icon><Search /></el-icon><span>设备查询</span>
        </el-menu-item>
        <el-menu-item index="/reservation">
          <el-icon><Calendar /></el-icon><span>我的预约</span>
        </el-menu-item>
        <el-menu-item index="/borrow">
          <el-icon><Box /></el-icon><span>我的借用</span>
        </el-menu-item>
        <template v-if="userStore.isAdmin">
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataAnalysis /></el-icon><span>数据统计</span>
          </el-menu-item>
          <el-menu-item index="/admin/equipment">
            <el-icon><Setting /></el-icon><span>设备管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/reservation">
            <el-icon><Checked /></el-icon><span>预约审核</span>
          </el-menu-item>
          <el-menu-item index="/admin/borrow">
            <el-icon><Switch /></el-icon><span>借用管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/maintenance">
            <el-icon><Tools /></el-icon><span>维修管理</span>
          </el-menu-item>
        </template>
        <template v-if="userStore.isSysAdmin">
          <el-menu-item index="/admin/user">
            <el-icon><User /></el-icon><span>用户管理</span>
          </el-menu-item>
        </template>
        <el-menu-item index="/profile">
          <el-icon><UserFilled /></el-icon><span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="spacer"></div>
        <el-tag size="small" type="info" class="role-tag">{{ roleLabel }}</el-tag>
        <span class="name">{{ userStore.user?.realName || userStore.user?.username }}</span>
        <el-button link type="primary" @click="logout">退出登录</el-button>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const router = useRouter()

const roleLabel = computed(() => {
  const map = { STUDENT: '学生', LAB_ADMIN: '实验室管理员', SYS_ADMIN: '系统管理员' }
  return map[userStore.role] || ''
})

function logout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background-color: #304156;
}
.logo {
  color: #fff;
  font-size: 20px;
  font-weight: bold;
  text-align: center;
  padding-top: 16px;
}
.sub {
  color: #8a97a8;
  font-size: 12px;
  text-align: center;
  padding: 4px 0 12px;
}
.header {
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid #eee;
}
.spacer {
  flex: 1;
}
.role-tag {
  margin-right: 4px;
}
.name {
  color: #333;
}
.main {
  background: #f5f7fa;
}
</style>
