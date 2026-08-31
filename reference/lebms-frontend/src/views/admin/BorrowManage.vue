<template>
  <el-row :gutter="16">
    <el-col :span="12">
      <el-card>
        <template #header>已通过 · 待借出</template>
        <el-table :data="approved" border>
          <el-table-column prop="username" label="预约人" width="90" />
          <el-table-column prop="equipmentName" label="设备" />
          <el-table-column label="时间段" width="150">
            <template #default="{ row }">{{ row.reserveDate }} {{ row.startTime }}</template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ row }">
              <el-button link type="primary" @click="borrow(row)">借出</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>

    <el-col :span="12">
      <el-card>
        <template #header>借用中 · 待归还</template>
        <el-table :data="borrowed" border>
          <el-table-column prop="username" label="借用人" width="90" />
          <el-table-column prop="equipmentName" label="设备" />
          <el-table-column prop="borrowTime" label="借出时间" width="160" />
          <el-table-column label="操作" width="90">
            <template #default="{ row }">
              <el-button link type="warning" @click="returnEquipment(row)">归还</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>

  <el-dialog v-model="borrowVisible" title="办理借出" width="420px">
    <el-form label-width="90px">
      <el-form-item label="预计归还">
        <el-date-picker v-model="expectedReturnTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="borrowVisible = false">取消</el-button>
      <el-button type="primary" @click="doBorrow">确认借出</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="returnVisible" title="办理归还" width="420px">
    <el-form label-width="90px">
      <el-form-item label="设备状态">
        <el-radio-group v-model="damaged">
          <el-radio :value="false">正常</el-radio>
          <el-radio :value="true">损坏</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="damaged" label="故障描述">
        <el-input v-model="faultDescription" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="returnVisible = false">取消</el-button>
      <el-button type="primary" @click="doReturn">确认归还</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { reservationApi, borrowApi } from '../../api'

const approved = ref([])
const borrowed = ref([])
const borrowVisible = ref(false)
const returnVisible = ref(false)
const currentReservation = ref(null)
const currentBorrow = ref(null)
const expectedReturnTime = ref('')
const damaged = ref(false)
const faultDescription = ref('')

async function load() {
  approved.value = await reservationApi.approved()
  borrowed.value = (await borrowApi.all()).filter((b) => b.status === 'BORROWED')
}

function borrow(row) {
  currentReservation.value = row
  expectedReturnTime.value = ''
  borrowVisible.value = true
}

async function doBorrow() {
  await borrowApi.borrow({ reservationId: currentReservation.value.id, expectedReturnTime: expectedReturnTime.value })
  ElMessage.success('借出成功')
  borrowVisible.value = false
  load()
}

function returnEquipment(row) {
  currentBorrow.value = row
  damaged.value = false
  faultDescription.value = ''
  returnVisible.value = true
}

async function doReturn() {
  await borrowApi.return(currentBorrow.value.id, { damaged: damaged.value, faultDescription: faultDescription.value })
  ElMessage.success('归还完成')
  returnVisible.value = false
  load()
}

onMounted(load)
</script>
