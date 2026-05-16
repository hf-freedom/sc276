<template>
  <div>
    <h2 style="margin-bottom: 20px">异常任务管理</h2>
    
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>任务列表</span>
          <el-tag type="warning" v-if="pendingCount > 0">{{ pendingCount }} 个待处理</el-tag>
        </div>
      </template>
      
      <el-table :data="tasks" border v-loading="loading">
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="area" label="所属区域" />
        <el-table-column prop="description" label="异常描述" show-overflow-tooltip min-width="200" />
        <el-table-column prop="consecutiveAbnormalCount" label="连续异常次数" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.consecutiveAbnormalCount >= 3 ? 'danger' : 'warning'" size="small">
              {{ row.consecutiveAbnormalCount }} 次
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="handler" label="处理人" width="100" />
        <el-table-column prop="handleTime" label="处理时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="primary" size="small" @click="updateStatus(row.id, 'PROCESSING', '当前用户')">
              开始处理
            </el-button>
            <el-button v-if="row.status === 'PROCESSING'" type="success" size="small" @click="updateStatus(row.id, 'RESOLVED', '当前用户')">
              完成
            </el-button>
            <span v-if="row.status === 'RESOLVED'" style="color: #909399">—</span>
            <span v-if="row.status === 'ESCALATED'" style="color: #F56C6C">已升级</span>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="tasks.length === 0 && !loading" description="暂无异常任务" style="padding: 40px 0">
        <template #image>
          <el-empty description="暂无异常任务" />
        </template>
        <div style="margin-top: 15px; color: #909399; font-size: 14px">
          <p>💡 提示: 在首页进行能耗上报，当能耗超过阈值时会自动生成异常任务</p>
        </div>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTasks, updateTaskStatus } from '../api'

const tasks = ref([])
const loading = ref(false)
let timer = null

const pendingCount = computed(() => {
  return tasks.value.filter(t => t.status === 'PENDING').length
})

const loadTasks = async () => {
  loading.value = true
  try {
    const res = await getTasks()
    tasks.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const updateStatus = async (id, status, handler) => {
  try {
    await updateTaskStatus(id, status, handler)
    ElMessage.success('状态更新成功')
    loadTasks()
  } catch (e) {
    ElMessage.error('状态更新失败')
  }
}

const getStatusType = (status) => {
  const map = { PENDING: 'warning', PROCESSING: 'primary', RESOLVED: 'success', ESCALATED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待处理', PROCESSING: '处理中', RESOLVED: '已完成', ESCALATED: '已升级' }
  return map[status] || '未知'
}

onMounted(() => {
  loadTasks()
  timer = setInterval(loadTasks, 5000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>
