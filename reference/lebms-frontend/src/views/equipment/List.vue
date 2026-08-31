<template>
  <div>
    <el-card class="filter">
      <el-form inline>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" clearable placeholder="全部" style="width: 140px">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option v-for="(v, k) in statusMap" :key="k" :label="v" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="名称 / 编号" clearable style="width: 180px" />
        </el-form-item>
        <el-button type="primary" @click="load">查询</el-button>
      </el-form>
    </el-card>

    <el-row :gutter="16">
      <el-col v-for="e in list" :key="e.id" :xs="12" :sm="8" :md="6" :lg="4">
        <el-card class="eq-card" shadow="hover" @click="$router.push(`/equipment/${e.id}`)">
          <div class="eq-name">{{ e.equipmentName }}</div>
          <div class="eq-no">{{ e.equipmentNo }}</div>
          <div class="eq-lab">{{ e.labName }}</div>
          <el-tag :type="statusType(e.status)" size="small">{{ statusMap[e.status] || e.status }}</el-tag>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="list.length === 0" description="暂无相关设备" />

    <div class="pager">
      <el-pagination background layout="prev, pager, next, total" :total="total"
        :page-size="query.size" v-model:current-page="query.page" @current-change="load" />
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { equipmentApi } from '../../api'

const list = ref([])
const total = ref(0)
const categories = ref([])
const query = reactive({ page: 1, size: 12, categoryId: null, status: '', keyword: '' })

const statusMap = {
  AVAILABLE: '可用',
  RESERVED: '已预约',
  BORROWED: '借用中',
  MAINTENANCE: '维修中',
  DISABLED: '停用'
}

function statusType(s) {
  return { AVAILABLE: 'success', RESERVED: 'warning', BORROWED: 'primary', MAINTENANCE: 'danger', DISABLED: 'info' }[s] || 'info'
}

async function load() {
  const data = await equipmentApi.page(query)
  list.value = data.list
  total.value = data.total
}

onMounted(async () => {
  categories.value = await equipmentApi.categories()
  load()
})
</script>

<style scoped>
.filter {
  margin-bottom: 16px;
}
.eq-card {
  margin-bottom: 16px;
  cursor: pointer;
}
.eq-name {
  font-weight: bold;
  font-size: 15px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.eq-no {
  color: #999;
  font-size: 12px;
  margin: 4px 0;
}
.eq-lab {
  color: #666;
  font-size: 12px;
  margin-bottom: 6px;
}
.pager {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
}
</style>
