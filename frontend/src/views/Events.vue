<template>
  <div>
    <h2 style="margin-bottom: 20px">高风险事件管理</h2>
    
    <el-card>
      <el-table :data="events" border>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="area" label="所属区域" />
        <el-table-column prop="description" label="事件描述" show-overflow-tooltip />
        <el-table-column prop="level" label="风险等级">
          <template #default="{ row }">
            <el-tag :type="row.level === 'CRITICAL' ? 'danger' : 'warning'">{{ row.level === 'CRITICAL' ? '危急' : '高' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status === 'ACTIVE'" type="success" size="small" @click="updateStatus(row.id, 'RESOLVED')">处理完成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getEvents, updateEventStatus } from '../api'

const events = ref([])

const loadEvents = async () => {
  try {
    const res = await getEvents()
    events.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const updateStatus = async (id, status) => {
  try {
    await updateEventStatus(id, status)
    ElMessage.success('状态更新成功')
    loadEvents()
  } catch (e) {
    ElMessage.error('状态更新失败')
  }
}

const getStatusType = (status) => {
  const map = { ACTIVE: 'danger', RESOLVED: 'success', CLOSED: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { ACTIVE: '进行中', RESOLVED: '已解决', CLOSED: '已关闭' }
  return map[status] || '未知'
}

onMounted(() => {
  loadEvents()
  setInterval(loadEvents, 5000)
})
</script>
