<template>
  <div>
    <h2 style="margin-bottom: 20px">设备管理</h2>
    
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>添加设备</span>
      </template>
      <el-form :model="deviceForm" label-width="100px" inline>
        <el-form-item label="设备名称">
          <el-input v-model="deviceForm.name" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="设备类型">
          <el-input v-model="deviceForm.type" placeholder="如: 空调、照明" />
        </el-form-item>
        <el-form-item label="所属区域">
          <el-input v-model="deviceForm.area" placeholder="如: A区、B区" />
        </el-form-item>
        <el-form-item label="阈值">
          <el-input-number v-model="deviceForm.threshold" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="关键设备">
          <el-switch v-model="deviceForm.isCritical" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addDevice">添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>峰谷规则配置</span>
      </template>
      <el-form :model="peakValleyForm" label-width="120px" style="max-width: 800px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设备类型">
              <el-input v-model="peakValleyForm.deviceType" placeholder="如: 空调、照明" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">高峰时段</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="开始时间">
              <el-time-picker v-model="peakValleyForm.peakStartTime" value-format="HH:mm" placeholder="选择开始时间" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束时间">
              <el-time-picker v-model="peakValleyForm.peakEndTime" value-format="HH:mm" placeholder="选择结束时间" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="高峰阈值">
              <el-input-number v-model="peakValleyForm.peakThreshold" :min="0" :step="1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">平峰时段</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="平峰阈值">
              <el-input-number v-model="peakValleyForm.normalThreshold" :min="0" :step="1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">低谷时段</el-divider>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="开始时间">
              <el-time-picker v-model="peakValleyForm.valleyStartTime" value-format="HH:mm" placeholder="选择开始时间" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束时间">
              <el-time-picker v-model="peakValleyForm.valleyEndTime" value-format="HH:mm" placeholder="选择结束时间" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="低谷阈值">
              <el-input-number v-model="peakValleyForm.valleyThreshold" :min="0" :step="1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item>
          <el-button type="primary" @click="addPeakValleyRule">添加峰谷规则</el-button>
          <el-button @click="resetPeakValleyForm">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="peakValleyRules" border style="margin-top: 20px">
        <el-table-column prop="deviceType" label="设备类型" />
        <el-table-column label="高峰时段">
          <template #default="{ row }">
            {{ row.peakStartTime }} - {{ row.peakEndTime }}
          </template>
        </el-table-column>
        <el-table-column prop="peakThreshold" label="高峰阈值" />
        <el-table-column label="低谷时段">
          <template #default="{ row }">
            {{ row.valleyStartTime }} - {{ row.valleyEndTime }}
          </template>
        </el-table-column>
        <el-table-column prop="valleyThreshold" label="低谷阈值" />
        <el-table-column prop="normalThreshold" label="平峰阈值" />
      </el-table>
    </el-card>
    
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>设备列表</span>
      </template>
      <el-table :data="devices" border>
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="type" label="设备类型" />
        <el-table-column prop="area" label="所属区域" />
        <el-table-column prop="threshold" label="阈值 (kWh)" />
        <el-table-column prop="isCritical" label="关键设备">
          <template #default="{ row }">
            <el-tag :type="row.isCritical ? 'danger' : 'info'">{{ row.isCritical ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-select v-model="row.newStatus" placeholder="修改状态" size="small" style="width: 120px" @change="(s) => changeStatus(row.id, s)">
              <el-option label="正常" value="NORMAL" />
              <el-option label="维修中" value="MAINTENANCE" />
              <el-option label="离线" value="OFFLINE" />
              <el-option label="受限" value="LIMITED" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-card style="margin-top: 20px">
      <template #header>
        <span>区域配置</span>
      </template>
      <el-table :data="areaConfigs" border>
        <el-table-column prop="name" label="区域名称" />
        <el-table-column prop="totalEnergyLimit" label="能耗限制 (kWh)" />
        <el-table-column prop="currentTotalEnergy" label="当前能耗 (kWh)" />
        <el-table-column prop="isLimited" label="是否受限">
          <template #default="{ row }">
            <el-tag :type="row.isLimited ? 'danger' : 'success'">{{ row.isLimited ? '是' : '否' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="releaseLimit(row.name)" v-if="row.isLimited">解除限制</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDevices, addDevice as apiAddDevice, updateDeviceStatus, getAreaConfigs, releaseAreaLimit, getPeakValleyRules, addPeakValleyRule as apiAddPeakValleyRule } from '../api'

const devices = ref([])
const areaConfigs = ref([])
const peakValleyRules = ref([])
const deviceForm = ref({
  name: '',
  type: '',
  area: '',
  threshold: 50,
  isCritical: false
})

const peakValleyForm = ref({
  deviceType: '',
  peakStartTime: '09:00',
  peakEndTime: '17:00',
  peakThreshold: 100,
  valleyStartTime: '22:00',
  valleyEndTime: '06:00',
  valleyThreshold: 30,
  normalThreshold: 60
})

const loadDevices = async () => {
  try {
    const res = await getDevices()
    devices.value = res.data.map(d => ({ ...d, newStatus: '' }))
  } catch (e) {
    console.error(e)
  }
}

const loadAreaConfigs = async () => {
  try {
    const res = await getAreaConfigs()
    areaConfigs.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadPeakValleyRules = async () => {
  try {
    const res = await getPeakValleyRules()
    peakValleyRules.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const addDevice = async () => {
  if (!deviceForm.value.name || !deviceForm.value.type || !deviceForm.value.area) {
    ElMessage.warning('请填写完整信息')
    return
  }
  try {
    await apiAddDevice(deviceForm.value)
    ElMessage.success('添加成功')
    loadDevices()
    deviceForm.value = { name: '', type: '', area: '', threshold: 50, isCritical: false }
  } catch (e) {
    ElMessage.error('添加失败')
  }
}

const addPeakValleyRule = async () => {
  if (!peakValleyForm.value.deviceType) {
    ElMessage.warning('请填写设备类型')
    return
  }
  try {
    await apiAddPeakValleyRule(peakValleyForm.value)
    ElMessage.success('峰谷规则添加成功')
    loadPeakValleyRules()
    resetPeakValleyForm()
  } catch (e) {
    ElMessage.error('峰谷规则添加失败')
  }
}

const resetPeakValleyForm = () => {
  peakValleyForm.value = {
    deviceType: '',
    peakStartTime: '09:00',
    peakEndTime: '17:00',
    peakThreshold: 100,
    valleyStartTime: '22:00',
    valleyEndTime: '06:00',
    valleyThreshold: 30,
    normalThreshold: 60
  }
}

const changeStatus = async (id, status) => {
  try {
    await updateDeviceStatus(id, status)
    ElMessage.success('状态更新成功')
    loadDevices()
  } catch (e) {
    ElMessage.error('状态更新失败')
  }
}

const releaseLimit = async (name) => {
  try {
    await releaseAreaLimit(name)
    ElMessage.success('限制已解除')
    loadAreaConfigs()
    loadDevices()
  } catch (e) {
    ElMessage.error('解除失败')
  }
}

const getStatusType = (status) => {
  const map = { NORMAL: 'success', MAINTENANCE: 'warning', OFFLINE: 'info', LIMITED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { NORMAL: '正常', MAINTENANCE: '维修中', OFFLINE: '离线', LIMITED: '受限' }
  return map[status] || '未知'
}

onMounted(() => {
  loadDevices()
  loadAreaConfigs()
  loadPeakValleyRules()
})
</script>
