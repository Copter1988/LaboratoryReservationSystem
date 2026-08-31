<template>
  <el-card>
    <template #header>待审核预约</template>
    <el-table :data="list" border>
      <el-table-column prop="username" label="预约人" width="100" />
      <el-table-column prop="equipmentName" label="设备" />
      <el-table-column prop="equipmentNo" label="编号" width="120" />
      <el-table-column prop="reserveDate" label="日期" width="120" />
      <el-table-column label="时间段" width="160">
        <template #default="{ row }">{{ row.startTime }} ~ {{ row.endTime }}</template>
      </el-table-column>
      <el-table-column prop="reason" label="用途" show-overflow-tooltip />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="success" @click="audit(row, true)">通过</el-button>
          <el-button link type="danger" @click="audit(row, false)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reservationApi } from '../../api'

const list = ref([])

async function load() {
  list.value = await reservationApi.pending()
}

async function audit(row, approved) {
  let rejectReason = null
  if (!approved) {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝预约', { inputType: 'textarea' })
    rejectReason = value
  }
  await reservationApi.audit(row.id, { approved, rejectReason })
  ElMessage.success(approved ? '已通过' : '已拒绝')
  load()
}

onMounted(load)
</script>
