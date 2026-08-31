<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <h2 class="title">实验室设备预约与借用管理平台</h2>
      <p class="subtitle">Laboratory Equipment Reservation & Borrowing Platform</p>
      <el-form :model="form" :rules="rules" ref="formRef" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" show-password :prefix-icon="Lock" @keyup.enter="onSubmit" />
        </el-form-item>
        <el-button type="primary" class="submit" :loading="loading" @click="onSubmit">登录</el-button>
        <div class="link">还没有账号？<router-link to="/register">立即注册</router-link></div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push(userStore.isAdmin ? '/admin/dashboard' : '/equipment')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f6feb 0%, #304156 100%);
}
.login-card {
  width: 400px;
  padding: 8px 16px;
}
.title {
  text-align: center;
  margin: 8px 0 4px;
}
.subtitle {
  text-align: center;
  color: #999;
  font-size: 12px;
  margin-bottom: 20px;
}
.submit {
  width: 100%;
}
.link {
  margin-top: 12px;
  text-align: center;
  font-size: 13px;
  color: #666;
}
</style>
