<template>
  <div class="page-container">
    <el-card class="settings-card">
      <template #header><span>A检计划生成设置</span></template>
      <el-form :model="settings" label-width="150px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="任务提前发布时间(天)">
              <el-input-number v-model="settings.taskReleaseAdvanceDays" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="平均日飞行小时">
              <el-input-number v-model="settings.avgDailyFlightHours" :step="0.1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="平均日飞行循环">
              <el-input-number v-model="settings.avgDailyFlightCycles" :step="0.1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="A检间隔">
              <el-input-number v-model="settings.aCheckInterval" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="仿真周期(天)">
              <el-input-number v-model="settings.simulationPeriod" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="仿真年限">
              <el-input-number v-model="settings.simulationYears" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item>
          <el-button type="primary" :loading="loading.save" @click="saveSettings">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card class="result-card">
      <template #header><span>生成结果</span></template>
      <el-form inline>
        <el-form-item label="飞机号">
          <el-input v-model="searchAircraftNumber" placeholder="请输入飞机号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" :loading="loading.query" @click="loadGenerated">查询</el-button>
          <el-button :icon="RefreshRight" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="generatedData" border>
        <el-table-column prop="aircraftNumber" label="飞机号" />
        <el-table-column prop="advanceReleaseDate" label="提前发布日期" />
        <el-table-column prop="plannedExecutionDate" label="计划执行日期" />
        <el-table-column prop="workCardNumber" label="工卡编号" />
        <el-table-column prop="totalManHours" label="总工时" />
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" 
        layout="total, sizes, prev, pager, next, jumper" @change="loadGenerated" style="margin-top: 20px" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Search, RefreshRight } from '@element-plus/icons-vue'

const settings = reactive({})
const searchAircraftNumber = ref('')
const generatedData = ref([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const loading = reactive({
  query: false,
  save: false
})

const loadSettings = async () => {
  try {
    const { data } = await axios.get('/api/a-check-plan/settings')
    Object.assign(settings, data.data || {})
  } catch (e) { ElMessage.error('加载失败') }
}

const saveSettings = async () => {
  loading.save = true
  try {
    await axios.post('/api/a-check-plan/settings/save', settings)
    ElMessage.success('保存成功')
  } catch (e) { ElMessage.error('保存失败') }
  finally { loading.save = false }
}

const loadGenerated = async () => {
  loading.query = true
  try {
    const { data } = await axios.get('/api/a-check-plan/generated/import-and-query', { params: { page: pagination.page, size: pagination.size, aircraftNumber: searchAircraftNumber.value } })
    generatedData.value = data.data || []
    pagination.total = data.total || 0
    ElMessage.success('查询成功')
  } catch (e) { ElMessage.error('查询失败') }
  finally { loading.query = false }
}

const handleReset = () => {
  searchAircraftNumber.value = ''
  pagination.page = 1
  loadGenerated()
}

onMounted(() => { loadSettings(); loadGenerated() })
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
.result-card { 
  background: #fff; 
  border-radius: 8px; 
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}
.result-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.result-card .el-table {
  flex: 1;
  overflow: auto;
}
</style>