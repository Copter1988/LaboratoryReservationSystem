<template>
  <el-card>
    <template #header>我的预约</template>
    <el-table :data="list" border>
      <el-table-column prop="equipmentName" label="设备" />
      <el-table-column prop="equipmentNo" label="编号" width="120" />
      <el-table-column prop="reserveDate" label="预约日期" width="120" />
      <el-table-column label="时间段" width="160">
        <template #default="{ row }">{{ row.startTime }} ~ {{ row.endTime }}</template>
      </el-table-column>
      <el-table-column prop="reason" label="用途" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="rejectReason" label="拒绝原因" show-overflow-tooltip />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING' || row.status === 'APPROVED'"
            link type="danger" @click="cancel(row)">取消</el-button>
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

const statusMap = {
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已拒绝',
  CANCELLED: '已取消',
  COMPLETED: '已完成'
}
const statusType = (s) =>
  ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', CANCELLED: 'info', COMPLETED: 'info' }[s] || 'info')

async function load() {
  list.value = await reservationApi.my()
}

async function cancel(row) {
  await ElMessageBox.confirm('确定取消该预约吗？', '提示', { type: 'warning' })
  await reservationApi.cancel(row.id)
  ElMessage.success('已取消')
  load()
}

onMounted(load)
</script>
