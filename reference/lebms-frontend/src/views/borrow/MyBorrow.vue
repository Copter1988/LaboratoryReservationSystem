<template>
  <el-card>
    <template #header>我的借用记录</template>
    <el-table :data="list" border>
      <el-table-column prop="equipmentName" label="设备" />
      <el-table-column prop="equipmentNo" label="编号" width="120" />
      <el-table-column prop="borrowTime" label="借出时间" width="180" />
      <el-table-column prop="expectedReturnTime" label="预计归还" width="180" />
      <el-table-column prop="actualReturnTime" label="实际归还" width="180" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusMap[row.status] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { borrowApi } from '../../api'

const list = ref([])

const statusMap = { BORROWED: '借用中', RETURNED: '已归还', OVERDUE: '已逾期' }
const statusType = (s) => ({ BORROWED: 'primary', RETURNED: 'success', OVERDUE: 'danger' }[s] || 'info')

onMounted(async () => {
  list.value = await borrowApi.my()
})
</script>
