<template>
  <div v-if="equipment">
    <el-card>
      <el-descriptions title="设备详情" :column="2" border>
        <el-descriptions-item label="设备名称">{{ equipment.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="设备编号">{{ equipment.equipmentNo }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ equipment.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="所属实验室">{{ equipment.labName }}</el-descriptions-item>
        <el-descriptions-item label="品牌">{{ equipment.brand || '-' }}</el-descriptions-item>
        <el-descriptions-item label="型号">{{ equipment.model || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(equipment.status)">{{ statusMap[equipment.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ equipment.description || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="reserve-card" v-if="equipment.status === 'AVAILABLE'">
      <template #header>预约该设备</template>
      <el-form label-width="90px">
        <el-form-item label="预约日期">
          <el-date-picker v-model="form.reserveDate" type="date" value-format="YYYY-MM-DD"
            placeholder="选择日期" :disabled-date="disabledDate" />
        </el-form-item>
        <el-form-item label="时间段">
          <el-time-picker v-model="timeRange" is-range format="HH:mm:ss" value-format="HH:mm:ss"
            range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" />
        </el-form-item>
        <el-form-item label="用途说明">
          <el-input v-model="form.reason" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
        <el-button type="primary" @click="submit">提交预约</el-button>
      </el-form>
    </el-card>

    <el-alert v-else class="reserve-card" title="该设备当前不可预约" type="warning" :closable="false" show-icon />
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { equipmentApi, reservationApi } from '../../api'

const route = useRoute()
const router = useRouter()
const equipment = ref(null)
const timeRange = ref([])
const form = reactive({ reserveDate: '', reason: '' })

const statusMap = {
  AVAILABLE: '可用',
  RESERVED: '已预约',
  BORROWED: '借用中',
  MAINTENANCE: '维修中',
  DISABLED: '停用'
}
const statusType = (s) =>
  ({ AVAILABLE: 'success', RESERVED: 'warning', BORROWED: 'primary', MAINTENANCE: 'danger', DISABLED: 'info' }[s] || 'info')

const disabledDate = (d) => d.getTime() < Date.now() - 24 * 3600 * 1000

onMounted(async () => {
  equipment.value = await equipmentApi.get(route.params.id)
})

async function submit() {
  if (!form.reserveDate) return ElMessage.warning('请选择预约日期')
  if (!timeRange.value || timeRange.value.length !== 2) return ElMessage.warning('请选择时间段')
  await reservationApi.create({
    equipmentId: equipment.value.id,
    reserveDate: form.reserveDate,
    startTime: timeRange.value[0],
    endTime: timeRange.value[1],
    reason: form.reason
  })
  ElMessage.success('预约提交成功，待审核')
  router.push('/reservation')
}
</script>

<style scoped>
.reserve-card {
  margin-top: 16px;
}
</style>
