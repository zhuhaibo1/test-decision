<template>
  <div class="page-container">
    <el-card>
      <template #header><span>机队维修计划调度</span></template>
      <el-form inline>
        <el-form-item label="飞机号"><el-input v-model="searchAircraftNumber" clearable /></el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" :loading="loading.query" @click="loadData">查询</el-button>
          <el-button :icon="RefreshRight" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border>
        <el-table-column prop="aircraftNumber" label="飞机号" />
        <el-table-column prop="windowStartTime" label="可维修窗口开始时间" />
        <el-table-column prop="windowEndTime" label="可维修窗口结束时间" />
        <el-table-column prop="estimatedManHours" label="预计工时" />
        <el-table-column prop="maintenanceBase" label="维修基地" />
        <el-table-column prop="workCardNumber" label="工卡号" />
        <el-table-column prop="workCardCommandNumber" label="工卡指令号" />
        <el-table-column prop="releaseDate" label="发布日期" />
        <el-table-column prop="deadlineDate" label="截止日期" />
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
import { Search, RefreshRight } from '@element-plus/icons-vue'
const searchAircraftNumber = ref('')
const tableData = ref([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const loading = reactive({
  query: false
})
const loadData = async () => {
  loading.query = true
  try {
    const { data } = await axios.get('/api/gantt/schedule/list', { params: { ...pagination, aircraftNumber: searchAircraftNumber.value } })
    tableData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
  finally { loading.query = false }
}
const handleReset = () => {
  searchAircraftNumber.value = ''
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
</style>