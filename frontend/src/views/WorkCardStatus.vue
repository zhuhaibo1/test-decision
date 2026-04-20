<template>
  <div class="page-container">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>飞机工卡状态</span>
          <div class="header-buttons">
            <el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button>
            <el-button type="danger" :disabled="selectedRows.length === 0" :icon="Delete" :loading="loading.delete" @click="handleDelete">删除</el-button>
            <el-button :icon="Upload" :loading="loading.import" @click="handleImport">导入</el-button>
            <el-button :icon="Download" @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>
      <el-form inline>
        <el-form-item label="飞机号"><el-input v-model="searchForm.aircraftNumber" placeholder="请输入飞机号" clearable /></el-form-item>
        <el-form-item label="工卡编号"><el-input v-model="searchForm.workCardNumber" placeholder="请输入工卡编号" clearable /></el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" :loading="loading.query" @click="loadData">查询</el-button>
          <el-button :icon="RefreshRight" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" @selection-change="handleSelectionChange" border>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="aircraftNumber" label="飞机号" />
        <el-table-column prop="taskType" label="任务类型" />
        <el-table-column prop="workCardNumber" label="工卡编号" />
        <el-table-column prop="workCardTitle" label="工卡标题" />
        <el-table-column prop="originalFhInterval" label="原始FH间隙" />
        <el-table-column prop="originalFcInterval" label="原始FC间隙" />
        <el-table-column prop="originalDyInterval" label="原始DY间隙" />
        <el-table-column prop="lastCompletionTimeFh" label="上次完成时间FH" />
        <el-table-column prop="lastCompletionTimeFc" label="上次完成时间FC" />
        <el-table-column prop="lastCompletionTimeDy" label="上次完成时间DY" />
        <el-table-column prop="manHours" label="工时" />
        <el-table-column prop="isCompleted" label="是否完成">
          <template #default="{row}">{{ row.isCompleted === 1 ? '已完成' : '未完成' }}</template>
        </el-table-column>
        <el-table-column prop="completionTime" label="完成时间" />
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" 
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" style="margin-top: 20px" />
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
const searchForm = reactive({ aircraftNumber: '', workCardNumber: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const dialogVisible = ref(false)
const form = reactive({})
const loading = reactive({
  query: false,
  delete: false,
  import: false
})
const loadData = async () => {
  loading.query = true
  try {
    const { data } = await axios.get('/api/aircraft-work-card/list', { params: { ...pagination, ...searchForm } })
    tableData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
  finally { loading.query = false }
}
const handleAdd = () => { Object.keys(form).forEach(k => form[k] = null); dialogVisible.value = true }
const handleDelete = async () => {
  if (selectedRows.value.length === 0) return
  loading.delete = true
  try {
    if (selectedRows.value.length === 1) {
      await axios.delete(`/api/aircraft-work-card/delete/${selectedRows.value[0].id}`)
    } else {
      const ids = selectedRows.value.map(row => row.id)
      await axios.post('/api/aircraft-work-card/batch-delete', ids)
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
      await axios.post('/api/aircraft-work-card/import', formData)
      ElMessage.success('导入成功')
      loadData()
    } catch (e) { ElMessage.error('导入失败') }
    finally { loading.import = false }
  }
  input.click()
}
const handleExport = () => { window.open('/api/aircraft-work-card/export') }
const handleSelectionChange = (rows) => { selectedRows.value = rows || [] }
const handleReset = () => {
  searchForm.aircraftNumber = ''
  searchForm.workCardNumber = ''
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
