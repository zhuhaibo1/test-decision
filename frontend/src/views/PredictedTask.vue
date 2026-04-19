<template>
  <div class="page-container">
    <el-card>
      <template #header><div class="card-header"><span>预测维修任务</span>
        <el-button type="primary" @click="handleAdd">新增</el-button></div></template>
      <el-form inline><el-form-item label="飞机号"><el-input v-model="searchForm.aircraftNumber" clearable /></el-form-item>
        <el-form-item><el-button type="primary" @click="loadData">查询</el-button></el-form-item></el-form>
      <el-table :data="tableData" border>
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
const tableData = ref([])
const searchForm = reactive({ aircraftNumber: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const loadData = async () => {
  try {
    const { data } = await axios.get('/api/maintenance-task/predicted/list', { params: { ...pagination, ...searchForm } })
    tableData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
}
const handleAdd = () => { ElMessage.info('新增功能') }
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