<template>
  <el-container class="main-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon class="logo-icon"><HomeFilled /></el-icon>
        <span>维修决策系统</span>
      </div>
      <el-menu :default-active="$route.path" router background-color="#2c4a7c" text-color="#fff" active-text-color="#fff">
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>A检计划管理</span>
          </template>
          <el-menu-item index="/a-check/flight">
            <el-icon><Document /></el-icon>
            <span>航班计划</span>
          </el-menu-item>
          <el-menu-item index="/a-check/fleet">
            <el-icon><Collection /></el-icon>
            <span>机队初始化</span>
          </el-menu-item>
          <el-menu-item index="/a-check/generate">
            <el-icon><Setting /></el-icon>
            <span>A检计划生成</span>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="2">
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>计划维修需求管理</span>
          </template>
          <el-menu-item index="/plan/flight">
            <el-icon><Document /></el-icon>
            <span>航班计划</span>
          </el-menu-item>
          <el-menu-item index="/plan/workcard">
            <el-icon><Tickets /></el-icon>
            <span>飞机工卡状态</span>
          </el-menu-item>
          <el-menu-item index="/plan/generate">
            <el-icon><Setting /></el-icon>
            <span>计划维修方案生成</span>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="3">
          <template #title>
            <el-icon><List /></el-icon>
            <span>机队维修任务管理</span>
          </template>
          <el-menu-item index="/task/planned">
            <el-icon><Calendar /></el-icon>
            <span>计划维修任务</span>
          </el-menu-item>
          <el-menu-item index="/task/predicted">
            <el-icon><View /></el-icon>
            <span>预测维修任务</span>
          </el-menu-item>
          <el-menu-item index="/task/type1">
            <el-icon><Warning /></el-icon>
            <span>一类非例行任务</span>
          </el-menu-item>
          <el-menu-item index="/task/type2">
            <el-icon><WarningFilled /></el-icon>
            <span>二类非例行任务</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/dynamic">
          <el-icon><DataAnalysis /></el-icon>
          <span>机队生产方案动态规划</span>
        </el-menu-item>
        <el-sub-menu index="5">
          <template #title>
            <el-icon><PieChart /></el-icon>
            <span>机队维修方案展示</span>
          </template>
          <el-menu-item index="/gantt">
            <el-icon><Histogram /></el-icon>
            <span>机队生成计划甘特图</span>
          </el-menu-item>
          <el-menu-item index="/schedule">
            <el-icon><Timer /></el-icon>
            <span>机队维修计划调度</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/completion">
          <el-icon><CircleCheck /></el-icon>
          <span>完成任务记录</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="tabs-container">
          <div
            v-for="tab in tabs"
            :key="tab.path"
            :class="['tab-item', { active: tab.path === $route.path }]"
            @click="switchTab(tab.path)"
          >
            <span class="tab-title">{{ tab.title }}</span>
            <span class="tab-close" @click.stop="closeTab(tab.path)">×</span>
          </div>
        </div>
      </el-header>
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const titleMap = {
  '/a-check/flight': '航班计划',
  '/a-check/fleet': '机队初始化',
  '/a-check/generate': 'A检计划生成',
  '/plan/flight': '航班计划',
  '/plan/workcard': '飞机工卡状态',
  '/plan/generate': '计划维修方案生成',
  '/task/planned': '计划维修任务',
  '/task/predicted': '预测维修任务',
  '/task/type1': '一类非例行任务',
  '/task/type2': '二类非例行任务',
  '/dynamic': '机队生产方案动态规划',
  '/gantt': '机队生成计划甘特图',
  '/schedule': '机队维修计划调度',
  '/completion': '完成任务记录'
}

const tabs = ref([])

watch(() => route.path, (newPath) => {
  if (newPath === '/') return
  const exists = tabs.value.find(tab => tab.path === newPath)
  if (!exists) {
    const title = titleMap[newPath] || '未知页面'
    tabs.value.push({ path: newPath, title })
  }
}, { immediate: true })

// 初始化时，如果没有任何标签，默认打开航班计划页面
onMounted(() => {
  if (tabs.value.length === 0 && route.path === '/') {
    router.push('/a-check/flight')
  }
})

const switchTab = (path) => {
  if (path !== route.path) {
    router.push(path)
  }
}

const closeTab = (path) => {
  const index = tabs.value.findIndex(tab => tab.path === path)
  if (index > -1) {
    tabs.value.splice(index, 1)
    if (route.path === path && tabs.value.length > 0) {
      router.push(tabs.value[tabs.value.length - 1].path)
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body, html {
  height: 100%;
  font-family: "Microsoft YaHei", Arial, sans-serif;
}
#app {
  height: 100%;
}
.main-container {
  height: 100%;
}
.sidebar {
  background: #2c4a7c;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  gap: 8px;
}
.logo-icon {
  font-size: 20px;
}
.el-menu {
  border: none;
  background: #2c4a7c !important;
}
.el-menu-item, .el-sub-menu__title {
  font-size: 14px;
  height: 50px;
  line-height: 50px;
  color: #fff !important;
}
.el-menu-item:hover, .el-sub-menu__title:hover {
  background: #3d5a8c !important;
}
.el-menu-item.is-active {
  background: #e6f2ff !important;
  color: #2c4a7c !important;
}
.el-sub-menu .el-menu-item {
  background: #2c4a7c !important;
  padding-left: 50px !important;
}
.el-sub-menu .el-menu-item:hover {
  background: #3d5a8c !important;
}
.el-sub-menu .el-menu-item.is-active {
  background: #e6f2ff !important;
  color: #2c4a7c !important;
}
.el-sub-menu.is-opened .el-sub-menu__title {
  background: #5a9a6e !important;
}
.el-menu-item .el-icon, .el-sub-menu__title .el-icon {
  margin-right: 8px;
  font-size: 16px;
}
.el-sub-menu .el-menu-item .el-icon {
  margin-right: 6px;
  font-size: 14px;
}
.header {
  background: #1e3a5f;
  color: #fff;
  display: flex;
  align-items: flex-end;
  padding: 0;
  height: 50px;
  line-height: 40px;
}
.tabs-container {
  display: flex;
  height: 40px;
  padding-left: 10px;
  gap: 2px;
  overflow-x: auto;
  overflow-y: hidden;
  flex-wrap: nowrap;
  scrollbar-width: thin;
  scrollbar-color: #3d5a7e #1e3a5f;
}
.tabs-container::-webkit-scrollbar {
  height: 4px;
}
.tabs-container::-webkit-scrollbar-track {
  background: #1e3a5f;
}
.tabs-container::-webkit-scrollbar-thumb {
  background: #3d5a7e;
  border-radius: 2px;
}
.tab-item {
  display: flex;
  align-items: center;
  padding: 0 12px;
  background: #2c4a6e;
  color: #fff;
  cursor: pointer;
  font-size: 13px;
  border-radius: 4px 4px 0 0;
  transition: all 0.3s;
  user-select: none;
  white-space: nowrap;
  flex-shrink: 0;
  max-width: 120px;
  min-width: 80px;
}
.tab-item:hover {
  background: #3d5a7e;
}
.tab-item.active {
  background: #fff;
  color: #333;
}
.tab-title {
  margin-right: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.tab-close {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  font-size: 16px;
  line-height: 1;
}
.tab-close:hover {
  background: rgba(255,255,255,0.3);
}
.tab-item.active .tab-close:hover {
  background: #ddd;
}
.content {
  background: #f0f5fa;
  padding: 0;
  height: calc(100vh - 50px);
  overflow: hidden;
}

/* 表格表头样式 - 文字不换行，不显示省略号 */
.el-table th.el-table__cell > .cell {
  white-space: nowrap;
  overflow: visible;
}

/* 表格单元格样式 - 文字不换行，不显示省略号 */
.el-table td.el-table__cell > .cell {
  white-space: nowrap;
  overflow: visible;
}

/* 表格内容区域允许横向滚动 */
.el-table .el-table__body-wrapper {
  overflow-x: auto;
}

</style>