<template>
  <div>
    <el-row :gutter="16">
      <el-col v-for="c in cards" :key="c.label" :span="4">
        <el-card class="stat-card">
          <div class="num" :style="{ color: c.color }">{{ c.value }}</div>
          <div class="label">{{ c.label }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-alert type="info" :closable="false" show-icon style="margin-top: 16px"
      title="待审核预约与借用中设备可通过左侧「预约审核」「借用管理」菜单处理" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '../../api'

const data = ref(null)

onMounted(async () => {
  data.value = await adminApi.dashboard()
})

const cards = computed(() => {
  const eq = data.value?.equipment || {}
  return [
    { label: '设备总数', value: eq.total ?? 0, color: '#409eff' },
    { label: '可用', value: eq.available ?? 0, color: '#67c23a' },
    { label: '已预约', value: eq.reserved ?? 0, color: '#e6a23c' },
    { label: '借用中', value: eq.borrowed ?? 0, color: '#409eff' },
    { label: '维修中', value: eq.maintenance ?? 0, color: '#f56c6c' },
    { label: '停用', value: eq.disabled ?? 0, color: '#909399' },
    { label: '待审核预约', value: data.value?.pendingReservation ?? 0, color: '#e6a23c' },
    { label: '借用中记录', value: data.value?.activeBorrow ?? 0, color: '#409eff' },
    { label: '用户总数', value: data.value?.userTotal ?? 0, color: '#909399' }
  ]
})
</script>

<style scoped>
.stat-card {
  margin-bottom: 16px;
  text-align: center;
}
.num {
  font-size: 28px;
  font-weight: bold;
}
.label {
  color: #666;
  font-size: 13px;
  margin-top: 6px;
}
</style>
