<template>
  <el-card>
    <template #header>维修记录</template>
    <el-table :data="list" border>
      <el-table-column prop="equipmentName" label="设备" />
      <el-table-column prop="equipmentNo" label="编号" width="120" />
      <el-table-column prop="faultDescription" label="故障描述" show-overflow-tooltip />
      <el-table-column prop="startTime" label="报修时间" width="170" />
      <el-table-column prop="maintenanceResult" label="维修结果" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status !== 'DONE'" link type="primary" @click="finish(row)">完成维修</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { maintenanceApi } from '../../api'

const list = ref([])

const statusMap = { PENDING: '待维修', IN_PROGRESS: '维修中', DONE: '已完成' }
const statusType = (s) => ({ PENDING: 'warning', IN_PROGRESS: 'primary', DONE: 'success' }[s] || 'info')

async function load() {
  list.value = await maintenanceApi.list()
}

async function finish(row) {
  const { value } = await ElMessageBox.prompt('请输入维修结果', '完成维修', { inputType: 'textarea' })
  await maintenanceApi.finish(row.id, value)
  ElMessage.success('维修完成，设备已恢复可用')
  load()
}

onMounted(load)
</script>
