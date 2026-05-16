<template>
  <div>
    <h2 style="margin-bottom: 20px">数据统计</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #409EFF; font-weight: bold">
              {{ totalEnergy.toFixed(2) }}
            </div>
            <div style="color: #909399; margin-top: 10px">总能耗 (kWh)</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #E6A23C; font-weight: bold">
              {{ abnormalCount }}
            </div>
            <div style="color: #909399; margin-top: 10px">异常记录数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #F56C6C; font-weight: bold">
              {{ activeTasks }}
            </div>
            <div style="color: #909399; margin-top: 10px">待处理任务</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 24px; color: #C0392B; font-weight: bold">
              {{ highRiskEvents }}
            </div>
            <div style="color: #909399; margin-top: 10px">高风险事件</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>日能耗统计</span>
          <el-button type="primary" size="small" @click="triggerDailyCalculation">
            触发日计算
          </el-button>
        </div>
      </template>
      <div v-if="dailyStatsList.length > 0">
        <el-table :data="dailyStatsList" border size="small">
          <el-table-column prop="date" label="日期" width="120" />
          <el-table-column prop="totalEnergy" label="总能耗 (kWh)" align="right">
            <template #default="{ row }">
              {{ row.totalEnergy.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column prop="recordCount" label="记录数" align="center" width="100" />
          <el-table-column prop="abnormalCount" label="异常数" align="center" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.abnormalCount > 0" type="warning" size="small">
                {{ row.abnormalCount }}
              </el-tag>
              <span v-else style="color: #909399">0</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <el-empty v-else description="暂无日能耗数据" style="padding: 30px 0">
        <div style="margin-top: 15px; color: #909399; font-size: 14px">
          <p>💡 提示: 日能耗数据由定时任务每日0点计算，或点击上方按钮手动触发</p>
        </div>
      </el-empty>
    </el-card>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>周能耗趋势</span>
          <el-button type="primary" size="small" @click="triggerWeeklyCalculation">
            触发周计算
          </el-button>
        </div>
      </template>
      <div v-if="trendData.length > 0" ref="trendChart" style="height: 350px"></div>
      <el-empty v-else description="暂无周趋势数据" style="padding: 30px 0">
        <div style="margin-top: 15px; color: #909399; font-size: 14px">
          <p>💡 提示: 周趋势数据由定时任务每周一计算，或点击上方按钮手动触发</p>
        </div>
      </el-empty>
    </el-card>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>异常设备排名</span>
          <el-button type="primary" size="small" @click="triggerRankingCalculation">
            刷新排名
          </el-button>
        </div>
      </template>
      <el-table :data="abnormalRanking" border v-if="abnormalRanking.length > 0">
        <el-table-column type="index" label="排名" width="80" align="center">
          <template #default="{ $index }">
            <el-tag v-if="$index === 0" type="danger" size="small">🥇 1</el-tag>
            <el-tag v-else-if="$index === 1" type="warning" size="small">🥈 2</el-tag>
            <el-tag v-else-if="$index === 2" type="info" size="small">🥉 3</el-tag>
            <span v-else>{{ $index + 1 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="area" label="所属区域" />
        <el-table-column prop="abnormalCount" label="异常次数" align="center" width="120">
          <template #default="{ row }">
            <el-tag :type="row.abnormalCount >= 5 ? 'danger' : row.abnormalCount >= 3 ? 'warning' : 'info'" size="small">
              {{ row.abnormalCount }} 次
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无异常排名数据" style="padding: 30px 0">
        <div style="margin-top: 15px; color: #909399; font-size: 14px">
          <p>💡 提示: 异常排名每日1点计算，或点击上方按钮手动刷新</p>
          <p>在首页上报异常能耗后，再刷新排名查看效果</p>
        </div>
      </el-empty>
    </el-card>

    <el-card>
      <template #header>
        <span>能耗按设备类型分布</span>
      </template>
      <div v-if="typeChartData.length > 0" ref="typeChart" style="height: 350px"></div>
      <el-empty v-else description="暂无设备类型数据" style="padding: 30px 0">
        <div style="margin-top: 15px; color: #909399; font-size: 14px">
          <p>💡 提示: 请先在首页上报能耗数据</p>
        </div>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import { getStatistics, getAggregatedData } from '../api'

const totalEnergy = ref(0)
const abnormalCount = ref(0)
const activeTasks = ref(0)
const highRiskEvents = ref(0)
const abnormalRanking = ref([])
const dailyStats = ref({})
const weeklyTrend = ref({})
const aggregatedData = ref({})
const trendChart = ref(null)
const typeChart = ref(null)
const chartInstances = ref({})
let refreshTimer = null

const dailyStatsList = computed(() => {
  if (!dailyStats.value || Object.keys(dailyStats.value).length === 0) {
    return []
  }
  return Object.entries(dailyStats.value).map(([date, data]) => {
    const dataArray = Array.isArray(data) ? data : []
    const totalEnergy = dataArray.reduce((sum, item) => sum + (item.energy || 0), 0)
    const abnormalCount = dataArray.filter(item => item.isAbnormal).length
    return {
      date,
      totalEnergy,
      recordCount: dataArray.length,
      abnormalCount
    }
  }).sort((a, b) => b.date.localeCompare(a.date))
})

const trendData = computed(() => {
  if (!weeklyTrend.value || !weeklyTrend.value.all) {
    return []
  }
  return weeklyTrend.value.all
})

const typeChartData = computed(() => {
  if (!aggregatedData.value || !aggregatedData.value.byType) {
    return []
  }
  return Object.entries(aggregatedData.value.byType).map(([type, energy]) => ({
    type,
    energy
  }))
})

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    totalEnergy.value = res.data?.totalEnergy || 0
    abnormalCount.value = res.data?.abnormalCount || 0
    activeTasks.value = res.data?.activeTasks || 0
    highRiskEvents.value = res.data?.highRiskEvents || 0
    abnormalRanking.value = res.data?.abnormalRanking || []
    dailyStats.value = res.data?.dailyStats || {}
    weeklyTrend.value = res.data?.weeklyTrend || {}
    
    await nextTick()
    renderTrendChart()
  } catch (e) {
    console.error('加载统计数据失败:', e)
  }
}

const loadAggregatedData = async () => {
  try {
    const res = await getAggregatedData()
    aggregatedData.value = res.data || {}
    await nextTick()
    renderTypeChart()
  } catch (e) {
    console.error('加载聚合数据失败:', e)
  }
}

const renderTrendChart = () => {
  if (!trendChart.value) return
  
  if (!chartInstances.value.trend) {
    chartInstances.value.trend = echarts.init(trendChart.value)
  }
  
  const chart = chartInstances.value.trend
  
  if (trendData.value.length > 0) {
    const labels = trendData.value.map((_, i) => `第${i + 1}天`)
    chart.setOption({
      tooltip: { 
        trigger: 'axis',
        formatter: '{b}: {c} kWh'
      },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { 
        type: 'category', 
        data: labels,
        axisLabel: { rotate: 0 }
      },
      yAxis: { 
        type: 'value', 
        name: 'kWh'
      },
      series: [{
        name: '能耗',
        data: trendData.value,
        type: 'line',
        smooth: true,
        areaStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        lineStyle: { color: '#409EFF', width: 3 },
        itemStyle: { color: '#409EFF' },
        emphasis: { focus: 'series' }
      }]
    })
  } else {
    chart.setOption({
      title: { 
        text: '暂无周趋势数据\n请先上报能耗数据', 
        left: 'center', 
        top: 'center',
        textStyle: { color: '#909399', fontSize: 16 }
      },
      xAxis: { show: false },
      yAxis: { show: false },
      series: []
    })
  }
}

const renderTypeChart = () => {
  if (!typeChart.value) return
  
  if (!chartInstances.value.type) {
    chartInstances.value.type = echarts.init(typeChart.value)
  }
  
  const chart = chartInstances.value.type
  
  if (typeChartData.value.length > 0) {
    const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#00CED1']
    chart.setOption({
      tooltip: { 
        trigger: 'item',
        formatter: '{b}: {c} kWh ({d}%)'
      },
      legend: { 
        orient: 'vertical', 
        left: 'left',
        top: 'center'
      },
      series: [{
        name: '能耗分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['60%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}: {c} kWh' },
        emphasis: {
          label: { show: true, fontSize: 16, fontWeight: 'bold' },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        data: typeChartData.value.map((item, index) => ({
          value: item.energy,
          name: item.type,
          itemStyle: { color: colors[index % colors.length] }
        }))
      }]
    })
  } else {
    chart.setOption({
      title: { 
        text: '暂无设备类型数据\n请先上报能耗', 
        left: 'center', 
        top: 'center',
        textStyle: { color: '#909399', fontSize: 16 }
      },
      legend: { show: false },
      series: []
    })
  }
}

const triggerDailyCalculation = () => {
  loadStatistics()
  loadAggregatedData()
}

const triggerWeeklyCalculation = () => {
  loadStatistics()
}

const triggerRankingCalculation = async () => {
  await loadStatistics()
}

onMounted(() => {
  loadStatistics()
  loadAggregatedData()
  
  refreshTimer = setInterval(() => {
    loadStatistics()
    loadAggregatedData()
  }, 10000)
  
  window.addEventListener('resize', () => {
    Object.values(chartInstances.value).forEach(chart => {
      if (chart && chart.resize) chart.resize()
    })
  })
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
  Object.values(chartInstances.value).forEach(chart => {
    if (chart && chart.dispose) chart.dispose()
  })
})
</script>
