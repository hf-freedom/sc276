<template>
  <div>
    <h2 style="margin-bottom: 20px">系统概览</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #409EFF; font-weight: bold">{{ totalEnergy.toFixed(2) }}</div>
            <div style="color: #909399; margin-top: 10px">总能耗 (kWh)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #E6A23C; font-weight: bold">{{ abnormalCount }}</div>
            <div style="color: #909399; margin-top: 10px">异常记录数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #F56C6C; font-weight: bold">{{ activeTasks }}</div>
            <div style="color: #909399; margin-top: 10px">待处理任务</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #C0392B; font-weight: bold">{{ highRiskEvents }}</div>
            <div style="color: #909399; margin-top: 10px">高风险事件</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>按区域能耗统计</span>
          </template>
          <div ref="areaChart" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>按设备类型能耗统计</span>
          </template>
          <div ref="typeChart" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>能耗上报</span>
      </template>
      <el-form :model="reportForm" label-width="100px" style="max-width: 600px">
        <el-form-item label="选择设备">
          <el-select 
            v-model="reportForm.deviceId" 
            placeholder="请选择设备" 
            style="width: 100%"
            @change="onDeviceChange"
          >
            <el-option 
              v-for="device in devices" 
              :key="device.id" 
              :label="`${device.name} (${device.area})`" 
              :value="device.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="selectedDevice" label="设备信息">
          <div style="background: #f5f7fa; padding: 12px; border-radius: 4px">
            <div>设备类型: {{ selectedDevice.type }}</div>
            <div>设备阈值: {{ selectedDevice.threshold }} kWh</div>
            <div v-if="currentRule" style="margin-top: 8px">
              <el-tag type="warning" size="small">当前时段: {{ currentPeriod }} (阈值: {{ currentPeriodThreshold }} kWh)</el-tag>
              <div style="margin-top: 8px; color: #606266; font-size: 13px">
                💡 提示: 输入能耗大于 {{ currentPeriodThreshold }} kWh 将触发异常并生成排查任务
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="能耗 (kWh)">
          <el-input-number 
            v-model="reportForm.energy" 
            :min="0" 
            :step="1" 
            style="width: 100%" 
          />
          <div v-if="selectedDevice && reportForm.energy > currentPeriodThreshold" style="margin-top: 8px">
            <el-tag type="danger" size="small">⚠️ 当前值将触发异常告警!</el-tag>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitReport">上报</el-button>
          <el-button @click="testAbnormalReport" v-if="selectedDevice">测试异常上报</el-button>
        </el-form-item>
      </el-form>
      
      <el-alert 
        v-if="lastReportResult"
        :title="lastReportResult.title"
        :type="lastReportResult.type"
        :description="lastReportResult.description"
        style="margin-top: 15px"
        show-icon
        closable
        @close="lastReportResult = null"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getDevices, reportEnergy, getAggregatedData, getStatistics, getPeakValleyRules } from '../api'

const totalEnergy = ref(0)
const abnormalCount = ref(0)
const activeTasks = ref(0)
const highRiskEvents = ref(0)
const devices = ref([])
const peakValleyRules = ref([])
const areaChart = ref(null)
const typeChart = ref(null)
const reportForm = ref({
  deviceId: '',
  energy: 0
})
const lastReportResult = ref(null)

const selectedDevice = computed(() => {
  if (!reportForm.value.deviceId) return null
  return devices.value.find(d => d.id === reportForm.value.deviceId)
})

const currentRule = computed(() => {
  if (!selectedDevice.value) return null
  return peakValleyRules.value.find(r => r.deviceType === selectedDevice.value.type)
})

const currentPeriod = computed(() => {
  if (!currentRule.value) return '平峰'
  const now = new Date()
  const hour = now.getHours()
  const minute = now.getMinutes()
  const currentTime = `${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}`
  
  if (isTimeInRange(currentTime, currentRule.value.peakStartTime, currentRule.value.peakEndTime)) {
    return '高峰'
  } else if (isTimeInRange(currentTime, currentRule.value.valleyStartTime, currentRule.value.valleyEndTime)) {
    return '低谷'
  }
  return '平峰'
})

const currentPeriodThreshold = computed(() => {
  if (!currentRule.value) return selectedDevice.value?.threshold || 0
  const period = currentPeriod.value
  if (period === '高峰') return currentRule.value.peakThreshold
  if (period === '低谷') return currentRule.value.valleyThreshold
  return currentRule.value.normalThreshold
})

function isTimeInRange(current, start, end) {
  const currentMinutes = timeToMinutes(current)
  const startMinutes = timeToMinutes(start)
  const endMinutes = timeToMinutes(end)
  if (startMinutes < endMinutes) {
    return currentMinutes >= startMinutes && currentMinutes < endMinutes
  } else {
    return currentMinutes >= startMinutes || currentMinutes < endMinutes
  }
}

function timeToMinutes(time) {
  const [h, m] = time.split(':').map(Number)
  return h * 60 + m
}

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    totalEnergy.value = res.data.totalEnergy || 0
    abnormalCount.value = res.data.abnormalCount || 0
    activeTasks.value = res.data.activeTasks || 0
    highRiskEvents.value = res.data.highRiskEvents || 0
  } catch (e) {
    console.error(e)
  }
}

const loadDevices = async () => {
  try {
    const res = await getDevices()
    devices.value = res.data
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

const loadAggregatedData = async () => {
  try {
    const res = await getAggregatedData()
    const byArea = res.data.byArea || {}
    const byType = res.data.byType || {}
    
    if (areaChart.value) {
      const chart = echarts.init(areaChart.value)
      chart.setOption({
        tooltip: {},
        xAxis: {
          type: 'category',
          data: Object.keys(byArea)
        },
        yAxis: {
          type: 'value',
          name: 'kWh'
        },
        series: [{
          data: Object.values(byArea),
          type: 'bar',
          color: '#409EFF'
        }]
      })
    }
    
    if (typeChart.value) {
      const chart = echarts.init(typeChart.value)
      chart.setOption({
        tooltip: {},
        xAxis: {
          type: 'category',
          data: Object.keys(byType)
        },
        yAxis: {
          type: 'value',
          name: 'kWh'
        },
        series: [{
          data: Object.values(byType),
          type: 'bar',
          color: '#67C23A'
        }]
      })
    }
  } catch (e) {
    console.error(e)
  }
}

const onDeviceChange = () => {
  lastReportResult.value = null
}

const submitReport = async () => {
  if (!reportForm.value.deviceId) {
    ElMessage.warning('请选择设备')
    return
  }
  try {
    const res = await reportEnergy(reportForm.value)
    const isAbnormal = res.data.isAbnormal
    
    lastReportResult.value = {
      title: isAbnormal ? '异常能耗上报成功' : '正常能耗上报成功',
      type: isAbnormal ? 'warning' : 'success',
      description: isAbnormal 
        ? `已自动生成异常排查任务! 上报值: ${res.data.energy} kWh, 时段类型: ${res.data.periodType}`
        : `能耗值: ${res.data.energy} kWh, 时段类型: ${res.data.periodType}`
    }
    
    ElMessage.success('上报成功')
    loadStatistics()
    loadAggregatedData()
    reportForm.value.energy = 0
  } catch (e) {
    ElMessage.error('上报失败')
  }
}

const testAbnormalReport = async () => {
  if (!reportForm.value.deviceId) {
    ElMessage.warning('请先选择设备')
    return
  }
  reportForm.value.energy = currentPeriodThreshold.value + 10
  await submitReport()
}

onMounted(() => {
  loadStatistics()
  loadDevices()
  loadPeakValleyRules()
  loadAggregatedData()
  
  setInterval(() => {
    loadStatistics()
    loadAggregatedData()
  }, 5000)
})
</script>
