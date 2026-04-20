<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预测维修任务</span>
          <div class="header-buttons">
            <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
            <el-button type="danger" :disabled="selectedRows.length === 0" :icon="Delete" :loading="loading.delete" @click="handleDelete">删除</el-button>
            <el-button :icon="Upload" :loading="loading.import" @click="handleImport">导入</el-button>
            <el-button :icon="Download" @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>
      <el-form inline>
        <el-form-item label="飞机号"><el-input v-model="searchForm.aircraftNumber" clearable /></el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" :loading="loading.query" @click="loadData">查询</el-button>
          <el-button :icon="RefreshRight" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" @selection-change="handleSelectionChange" border>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="workCardCommandNumber" label="工卡指令号" />
        <el-table-column prop="aircraftModel" label="机型" />
        <el-table-column prop="aircraftNumber" label="飞机号" />
        <el-table-column prop="csairReleaseDate" label="南航发布日期" />
        <el-table-column prop="estimatedManHours" label="预计工时" />
        <el-table-column prop="taskType" label="任务类型" />
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" @change="loadData" style="margin-top:20px" />
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Plus, Delete, Upload, Download, Search, RefreshRight } from '@element-plus/icons-vue'
const tableData = ref([])
const selectedRows = ref([])
const searchForm = reactive({ aircraftNumber: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const loading = reactive({
  query: false,
  delete: false,
  import: false,
  export: false
})
const loadData = async () => {
  loading.query = true
  try {
    const { data } = await axios.get('/api/maintenance-task/predicted/list', { params: { ...pagination, ...searchForm } })
    tableData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
  finally { loading.query = false }
}
const handleAdd = () => { ElMessage.info('新增功能') }

const handleDelete = async () => {
  if (selectedRows.value.length === 0) return
  loading.delete = true
  try {
    if (selectedRows.value.length === 1) {
      await axios.delete(`/api/maintenance-task/predicted/delete/${selectedRows.value[0].id}`)
    } else {
      const ids = selectedRows.value.map(row => row.id)
      await axios.post('/api/maintenance-task/predicted/batch-delete', ids)
    }
    ElMessage.success(`成功删除${selectedRows.value.length}条记录`)
    selectedRows.value = []
    loadData()
  } catch (e) { ElMessage.error('删除失败') }
  finally { loading.delete = false }
}

const handleImport = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.xlsx'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    const formData = new FormData()
    formData.append('file', file)
    loading.import = true
    try {
      await axios.post('/api/maintenance-task/predicted/import', formData)
      ElMessage.success('导入成功')
      loadData()
    } catch (e) { ElMessage.error('导入失败') }
    finally { loading.import = false }
  }
  input.click()
}

const handleExport = () => {
  window.open('/api/maintenance-task/predicted/export?' + new URLSearchParams(searchForm))
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows || []
}
const handleReset = () => {
  searchForm.aircraftNumber = ''
  pagination.page = 1
  loadData()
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
.page-container :deep(.el-card) {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.page-container :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.page-container .el-table {
  flex: 1;
  overflow: auto;
}
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-buttons { display: flex; gap: 10px; }
</style>