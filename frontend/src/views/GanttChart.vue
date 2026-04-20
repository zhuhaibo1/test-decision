<template>
  <div class="page-container">
    <el-card>
      <template #header><span>机队生成计划甘特图</span></template>
      <el-form inline>
        <el-form-item label="飞机号"><el-input v-model="searchAircraftNumber" clearable /></el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" :loading="loading.query" @click="loadData">查询</el-button>
          <el-button :icon="RefreshRight" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="gantt-chart">
        <div class="gantt-header">
          <div class="aircraft-col">飞机号</div>
          <div v-for="n in 7" :key="n" class="day-col">Day {{ n }}</div>
        </div>
        <div v-for="item in ganttData" :key="item.aircraftNumber" class="gantt-row">
          <div class="aircraft-col">{{ item.aircraftNumber }}</div>
          <div v-for="n in 7" :key="n" class="day-col">
            <div v-if="isInDay(item, n)" :class="['task-block', item.taskType]"></div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { Search, RefreshRight } from '@element-plus/icons-vue'
const searchAircraftNumber = ref('')
const ganttData = ref([])
const loading = reactive({
  query: false
})
const loadData = async () => {
  loading.query = true
  try {
    const { data } = await axios.get('/api/gantt/data', { params: { aircraftNumber: searchAircraftNumber.value } })
    ganttData.value = data.data || []
  } catch (e) { console.error('加载失败', e) }
  finally { loading.query = false }
}
const isInDay = (item, day) => { return true }
const handleReset = () => {
  searchAircraftNumber.value = ''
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
.gantt-chart { 
  border: 1px solid #ddd; 
  height: 100%;
  overflow: auto;
}
.gantt-header, .gantt-row { display: flex; }
.aircraft-col { width: 100px; padding: 10px; border-right: 1px solid #ddd; background: #f5f5f5; }
.day-col { flex: 1; height: 40px; border-right: 1px solid #ddd; position: relative; }
.task-block { position: absolute; height: 30px; top: 5px; left: 2px; right: 2px; border-radius: 4px; }
.task-block.飞行任务 { background: #409eff; }
.task-block.EOMP任务 { background: #67c23a; }
.task-block.预测任务 { background: #e6a23c; }
.task-block.一类非例行任务 { background: #f56c6c; }
.task-block.二类非例行任务 { background: #909399; }
</style>