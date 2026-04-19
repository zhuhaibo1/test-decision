<template>
  <div class="page-container">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>航班计划</span>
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
        <el-form-item label="航班号">
          <el-input v-model="searchForm.flightNumber" placeholder="请输入航班号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" @selection-change="handleSelectionChange" border>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="carrier" label="营运人" width="100" />
        <el-table-column prop="flightNumber" label="航班号" width="100" />
        <el-table-column prop="flightDate" label="航班日期" width="120" :formatter="(row, col, val) => val ? val.substring(0, 10) : ''" />
        <el-table-column prop="departureAirport" label="起飞机场" width="80" />
        <el-table-column prop="arrivalAirport" label="到达机场" width="80" />
        <el-table-column prop="baseStation" label="运营基地" width="100" />
        <el-table-column prop="aircraftModel" label="排版机型" width="80" />
        <el-table-column prop="plannedDepartureTime" label="计划起飞时间" width="160" />
        <el-table-column prop="plannedArrivalTime" label="计划到达时间" width="160" />
        <el-table-column prop="flightType" label="航班类型" width="80" />
        <el-table-column prop="flightStatus" label="航班状态" width="100" />
        <el-table-column prop="aircraftNumber" label="飞机号" width="100" />
        <el-table-column prop="authorizedAircraftModel" label="能力授权机型" width="100" />
        <el-table-column prop="estimatedDepartureTime" label="预计起飞时间" width="160" />
        <el-table-column prop="estimatedArrivalTime" label="预计到达时间" width="160" />
        <el-table-column prop="actualDepartureTime" label="实际起飞时间" width="160" />
        <el-table-column prop="actualArrivalTime" label="实际到达时间" width="160" />
      </el-table>
      <el-pagination v-model:current-page="pagination.page" v-model:page-size="pagination.size" :total="pagination.total" 
        layout="total, sizes, prev, pager, next, jumper" @change="loadData" style="margin-top: 20px" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑航班' : '新增航班'" width="800px">
      <el-form :model="form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="营运人"><el-input v-model="form.carrier" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="航班号"><el-input v-model="form.flightNumber" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="航班日期"><el-date-picker v-model="form.flightDate" type="date" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="起飞机场"><el-input v-model="form.departureAirport" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到达机场"><el-input v-model="form.arrivalAirport" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="运营基地"><el-input v-model="form.baseStation" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排版机型"><el-input v-model="form.aircraftModel" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划起飞时间"><el-date-picker v-model="form.plannedDepartureTime" type="datetime" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="计划到达时间"><el-date-picker v-model="form.plannedArrivalTime" type="datetime" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="航班类型"><el-input v-model="form.flightType" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="航班状态"><el-input v-model="form.flightStatus" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="飞机号"><el-input v-model="form.aircraftNumber" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="能力授权机型"><el-input v-model="form.authorizedAircraftModel" /></el-form-item>
          </el-col>
        </el-row>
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
const isEdit = ref(false)
const searchForm = reactive({ aircraftNumber: '', flightNumber: '' })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const form = reactive({})

const loadData = async () => {
  try {
    const { data } = await axios.get('/api/flight-schedule/list', { params: { ...pagination, ...searchForm } })
    tableData.value = data.data || []
    pagination.total = data.total || 0
  } catch (e) { ElMessage.error('加载失败') }
}

const handleAdd = () => {
  Object.keys(form).forEach(k => form[k] = null)
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  isEdit.value = true
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    await axios.post('/api/flight-schedule/save', form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('保存失败') }
}

const handleDelete = async () => {
  if (!selectedRow.value) return
  await axios.delete(`/api/flight-schedule/delete/${selectedRow.value.id}`)
  ElMessage.success('删���成功')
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
    await axios.post('/api/flight-schedule/import', formData)
    ElMessage.success('导入成功')
    loadData()
  }
  input.click()
}

const handleExport = async () => {
  window.open('/api/flight-schedule/export?' + new URLSearchParams(searchForm))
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