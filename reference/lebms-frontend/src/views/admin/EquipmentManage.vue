<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索名称 / 编号" clearable style="width: 220px" @keyup.enter="load" />
        <el-button type="primary" @click="load">搜索</el-button>
        <div class="spacer"></div>
        <el-button type="primary" @click="openAdd">新增设备</el-button>
      </div>

      <el-table :data="list" border>
        <el-table-column prop="equipmentNo" label="编号" width="110" />
        <el-table-column prop="equipmentName" label="名称" />
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column prop="labName" label="实验室" width="140" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-dropdown @command="(s) => changeStatus(row, s)">
              <el-tag :type="statusType(row.status)" size="small" style="cursor: pointer">
                {{ statusMap[row.status] }}
              </el-tag>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="(v, k) in statusMap" :key="k" :command="k">{{ v }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="prev, pager, next, total" :total="total"
          :page-size="size" v-model:current-page="page" @current-change="load" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑设备' : '新增设备'" width="540px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="设备编号"><el-input v-model="form.equipmentNo" /></el-form-item>
        <el-form-item label="设备名称"><el-input v-model="form.equipmentName" /></el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.categoryId" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="实验室">
          <el-select v-model="form.laboratoryId" style="width: 100%">
            <el-option v-for="l in labs" :key="l.id" :label="l.labName" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌"><el-input v-model="form.brand" /></el-form-item>
        <el-form-item label="型号"><el-input v-model="form.model" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { equipmentApi } from '../../api'

const list = ref([])
const total = ref(0)
const page = ref(1)
const size = 10
const keyword = ref('')
const categories = ref([])
const labs = ref([])
const dialogVisible = ref(false)
const form = reactive({
  id: null, equipmentNo: '', equipmentName: '', categoryId: null,
  laboratoryId: null, brand: '', model: '', description: ''
})

const statusMap = {
  AVAILABLE: '可用', RESERVED: '已预约', BORROWED: '借用中', MAINTENANCE: '维修中', DISABLED: '停用'
}
const statusType = (s) =>
  ({ AVAILABLE: 'success', RESERVED: 'warning', BORROWED: 'primary', MAINTENANCE: 'danger', DISABLED: 'info' }[s] || 'info')

async function load() {
  const data = await equipmentApi.page({ page: page.value, size, keyword: keyword.value })
  list.value = data.list
  total.value = data.total
}

function openAdd() {
  Object.assign(form, { id: null, equipmentNo: '', equipmentName: '', categoryId: null, laboratoryId: null, brand: '', model: '', description: '' })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, row)
  dialogVisible.value = true
}

async function save() {
  if (form.id) {
    await equipmentApi.update(form.id, form)
  } else {
    await equipmentApi.add(form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除设备「${row.equipmentName}」吗？`, '提示', { type: 'warning' })
  await equipmentApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

async function changeStatus(row, s) {
  await equipmentApi.updateStatus(row.id, s)
  ElMessage.success('状态已更新')
  load()
}

onMounted(async () => {
  categories.value = await equipmentApi.categories()
  labs.value = await equipmentApi.labs()
  load()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
}
.spacer {
  flex: 1;
}
.pager {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}
</style>
