<template>
  <div class="page-container">
    <el-card class="settings-card">
      <template #header><span>动态规划设置</span></template>
      <el-form :model="settings" label-position="top">
        <el-row :gutter="30">
          <el-col :span="6">
            <el-form-item label="提取安排维修任务时间(天)">
              <el-input-number v-model="settings.arrangeMaintenanceDays" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="最小可维修窗口时间(小时)">
              <el-input-number v-model="settings.minMaintenanceWindowHours" :step="0.5" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="总任务工时/窗口时间长度">
              <el-input-number v-model="settings.totalTaskHoursPerWindow" :step="0.1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="窗口可执行任务数量上限">
              <el-input-number v-model="settings.maxExecutableTasks" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item style="margin-top: 10px;">
          <el-button type="primary" :loading="loading.save" @click="saveSettings">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card class="flight-card">
      <template #header>
        <div class="card-header">
          <span>航班信息</span>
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
        <el-form-item label="航班日期"><el-date-picker v-model="searchForm.flightDate" type="date" /></el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" :loading="loading.query" @click="loadFlight">查询</el-button>
          <el-button :icon="RefreshRight" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="flightData" @selection-change="handleSelectionChange" border>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="flightNumber" label="航班号" />
        <el-table-column prop="flightDate" label="航班日期" />
        <el-table-column prop="departureAirport" label="起飞机场" />
        <el-table-column prop="arrivalAirport" label="到达机场" />
        <el-table-column prop="baseStation" label="运营基地" />
        <el-table-column prop="aircraftNumber" label="飞机号" />
        <el-table-column prop="plannedDepartureTime" label="计划起飞时间" />
        <el-table-column prop="plannedArrivalTime" label="计划到达时间" />
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" @change="loadFlight" style="margin-top:20px" />
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Plus, Delete, Upload, Download, Search, RefreshRight } from '@element-plus/icons-vue'
const settings = reactive({})
const selectedRows = ref([])
const searchForm = reactive({ aircraftNumber: '', flightDate: '' })
const flightData = ref([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const loading = reactive({
  query: false,
  save: false,
  delete: false,
  import: false,
  export: false
})
const loadSettings = async () => {
  try {
    const { data } = await axios.get('/api/dynamic-planning/settings')
    Object.assign(settings, data.data || {})
  } catch (e) { ElMessage.error('加载失败') }
}
const saveSettings = async () => {
  loading.save = true
  try {
    await axios.post('/api/dynamic-planning/settings/save', settings)
    ElMessage.success('保存成功')
  } catch (e) { ElMessage.error('保存失败') }
  finally { loading.save = false }
}
const loadFlight = async () => {
  loading.query = true
  try {
    const { data } = await axios.get('/api/dynamic-planning/flight/list', { params: { ...pagination, ...searchForm } })
    flightData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
  finally { loading.query = false }
}
const handleReset = () => {
  searchForm.aircraftNumber = ''
  searchForm.flightDate = ''
  pagination.page = 1
  loadFlight()
}

const handleAdd = () => { ElMessage.info('新增功能') }

const handleDelete = async () => {
  if (selectedRows.value.length === 0) return
  loading.delete = true
  try {
    if (selectedRows.value.length === 1) {
      // 单条删除
      await axios.delete(`/api/dynamic-planning/flight/delete/${selectedRows.value[0].id}`)
    } else {
      // 批量删除
      const ids = selectedRows.value.map(row => row.id)
      await axios.post('/api/dynamic-planning/flight/batch-delete', ids)
    }
    ElMessage.success(`成功删除${selectedRows.value.length}条记录`)
    selectedRows.value = []
    loadFlight()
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
      await axios.post('/api/dynamic-planning/flight/import', formData)
      ElMessage.success('导入成功')
      loadFlight()
    } catch (e) { ElMessage.error('导入失败') }
    finally { loading.import = false }
  }
  input.click()
}

const handleExport = () => {
  window.open('/api/dynamic-planning/flight/export?' + new URLSearchParams(searchForm))
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows || []
}

onMounted(() => { loadSettings(); loadFlight() })
</script>
<style scoped>
.page-container { 
  padding: 20px; 
  display: flex; 
  flex-direction: column; 
  gap: 20px; 
  height: 100%;
  box-sizing: border-box;
  overflow: hidden;
}
.settings-card { 
  background: #fff; 
  border-radius: 8px; 
  flex-shrink: 0;
}
.flight-card { 
  background: #fff; 
  border-radius: 8px; 
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}
.flight-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.flight-card .el-table {
  flex: 1;
  overflow: auto;
}
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-buttons { display: flex; gap: 10px; }
</style>