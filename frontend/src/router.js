import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/a-check/flight' },
  { path: '/a-check/flight', name: 'FlightSchedule', component: () => import('./views/FlightSchedule.vue') },
  { path: '/a-check/fleet', name: 'FleetInitialization', component: () => import('./views/FleetInitialization.vue') },
  { path: '/a-check/generate', name: 'ACheckGenerate', component: () => import('./views/ACheckGenerate.vue') },
  { path: '/plan/flight', name: 'PlanFlightSchedule', component: () => import('./views/FlightSchedule.vue') },
  { path: '/plan/workcard', name: 'WorkCardStatus', component: () => import('./views/WorkCardStatus.vue') },
  { path: '/plan/generate', name: 'PlanGenerate', component: () => import('./views/PlanGenerate.vue') },
  { path: '/task/planned', name: 'PlannedTask', component: () => import('./views/PlannedTask.vue') },
  { path: '/task/predicted', name: 'PredictedTask', component: () => import('./views/PredictedTask.vue') },
  { path: '/task/type1', name: 'Type1Task', component: () => import('./views/Type1Task.vue') },
  { path: '/task/type2', name: 'Type2Task', component: () => import('./views/Type2Task.vue') },
  { path: '/dynamic', name: 'DynamicPlanning', component: () => import('./views/DynamicPlanning.vue') },
  { path: '/gantt', name: 'GanttChart', component: () => import('./views/GanttChart.vue') },
  { path: '/schedule', name: 'MaintenanceSchedule', component: () => import('./views/MaintenanceSchedule.vue') },
  { path: '/completion', name: 'TaskCompletion', component: () => import('./views/TaskCompletion.vue') },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router