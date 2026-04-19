<template>
  <div class="page-container">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>机队初始化</span>
          <div class="header-buttons">
            <el-button type="primary" @click="handleAdd">新增</el-button>
            <el-button type="danger" :disabled="!selectedRow" @click="handleDelete">删除</el-button>
            <el-button @click="handleImport">导入</el-button>
            <el-button @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>
      <el-form inline>
        <el-form-item label="飞机号">
          <el-input v-model="searchForm.aircraftNumber" placeholder="请输入飞机号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" @selection-change="handleSelectionChange" border>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="aircraftNumber" label="飞机号" />
        <el-table-column prop="lastACheckFlightHours" label="上次A检经过时间(小时)" />
        <el-table-column prop="lastFlightHours" label="上次飞行时间">
          <template #default="{ row }">
            {{ row.lastFlightHours ? new Date(row.lastFlightHours).toLocaleString() : '' }}
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" 
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" style="margin-top: 20px" />
    </el-card>
    <el-dialog v-model="dialogVisible" title="机队初始化" width="500px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="飞机号">
          <el-input v-model="form.aircraftNumber" />
        </el-form-item>
        <el-form-item label="上次A检经过时间(小时)">
          <el-input-number v-model="form.lastACheckFlightHours" :step="0.1" />
        </el-form-item>
        <el-form-item label="上次飞行时间">
          <el-date-picker v-model="form.lastFlightHours" type="datetime" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const selectedRow = ref(null)
const dialogVisible = ref(false)
const searchForm = reactive({ aircraftNumber: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const form = reactive({})

const loadData = async () => {
  try {
    const { data } = await axios.get('/api/fleet-initialization/list', { params: { ...pagination, ...searchForm } })
    tableData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
}

const handleAdd = () => {
  Object.keys(form).forEach(k => form[k] = null)
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    await axios.post('/api/fleet-initialization/save', form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('保存失败') }
}

const handleDelete = async () => {
  if (!selectedRow.value) return
  await axios.delete(`/api/fleet-initialization/delete/${selectedRow.value.id}`)
  ElMessage.success('删除成功')
  loadData()
}

const handleImport = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.xlsx'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    const formData = new FormData()
    formData.append('file', file)
    await axios.post('/api/fleet-initialization/import', formData)
    ElMessage.success('导入成功')
    loadData()
  }
  input.click()
}

const handleExport = () => {
  window.open('/api/fleet-initialization/export')
}

const handleSelectionChange = (rows) => {
  selectedRow.value = rows[0] || null
}

onMounted(() => { loadData() })
</script>

<style scoped>
.page-container { 
  padding: 20px; 
  height: 100%;
  box-sizing: border-box;
  overflow: hidden;
}
.table-card { 
  background: #fff; 
  border-radius: 8px; 
  height: 100%;
  display: flex;
  flex-direction: column;
}
.table-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.table-card .el-table {
  flex: 1;
  overflow: auto;
}
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-buttons { display: flex; gap: 10px; }
</style>