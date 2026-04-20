<template>
  <div class="page-container">
    <el-card class="table-card">
      <template #header>
        <div class="card-header"><span>计划维修任务</span>
          <div class="header-buttons"><el-button type="primary" :icon="Plus" @click="handleAdd">新增</el-button></div>
        </div>
      </template>
      <el-form inline>
        <el-form-item label="飞机号"><el-input v-model="searchForm.aircraftNumber" placeholder="请输入飞机号" clearable /></el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" :loading="loading.query" @click="loadData">查询</el-button>
          <el-button :icon="RefreshRight" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" border>
        <el-table-column prop="aircraftNumber" label="飞机号" />
        <el-table-column prop="workCardNumber" label="工卡号" />
        <el-table-column prop="workCardCommandNumber" label="工卡指令号" />
        <el-table-column prop="uniqueId" label="唯一识别号" />
        <el-table-column prop="taskType" label="任务类型" />
        <el-table-column prop="releaseDate" label="发布日期" />
        <el-table-column prop="deadlineDate" label="截止日期" />
        <el-table-column prop="isCompleted" label="是否完成">
          <template #default="{row}">{{ row.isCompleted === 1 ? '已完成' : '未完成' }}</template>
        </el-table-column>
        <el-table-column prop="actualCompletionTime" label="实际完成时间" />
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
import { Plus, Search, RefreshRight } from '@element-plus/icons-vue'
const tableData = ref([])
const searchForm = reactive({ aircraftNumber: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const form = reactive({})
const dialogVisible = ref(false)
const loading = reactive({
  query: false
})
const loadData = async () => {
  loading.query = true
  try {
    const { data } = await axios.get('/api/maintenance-task/planned/list', { params: { ...pagination, ...searchForm } })
    tableData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
  finally { loading.query = false }
}
const handleAdd = () => { Object.keys(form).forEach(k => form[k] = null); dialogVisible.value = true }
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
</style>