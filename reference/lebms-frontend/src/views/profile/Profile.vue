<template>
  <el-row :gutter="16">
    <el-col :span="12">
      <el-card>
        <template #header>个人信息</template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户名">{{ userStore.user?.username }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ userStore.user?.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-col>
    <el-col :span="12">
      <el-card>
        <template #header>修改密码</template>
        <el-form :model="form" label-width="90px">
          <el-form-item label="原密码">
            <el-input v-model="form.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="form.newPassword" type="password" show-password />
          </el-form-item>
          <el-button type="primary" @click="submit">修改</el-button>
        </el-form>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi } from '../../api'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const form = reactive({ oldPassword: '', newPassword: '' })

const roleLabel = computed(() => {
  const map = { STUDENT: '学生', LAB_ADMIN: '实验室管理员', SYS_ADMIN: '系统管理员' }
  return map[userStore.role] || ''
})

async function submit() {
  if (!form.oldPassword || form.newPassword.length < 6) {
    return ElMessage.warning('请填写原密码，且新密码不少于6位')
  }
  await authApi.updatePassword(form)
  ElMessage.success('密码修改成功')
  form.oldPassword = ''
  form.newPassword = ''
}
</script>
