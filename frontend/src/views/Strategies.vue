<template>
  <div>
    <h2 style="margin-bottom: 20px">节能策略管理</h2>
    
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>添加策略</span>
      </template>
      <el-form :model="strategyForm" label-width="120px" inline>
        <el-form-item label="策略名称">
          <el-input v-model="strategyForm.name" placeholder="请输入策略名称" />
        </el-form-item>
        <el-form-item label="策略描述">
          <el-input v-model="strategyForm.description" placeholder="请输入策略描述" />
        </el-form-item>
        <el-form-item label="预期节能率 (%)">
          <el-input-number v-model="strategyForm.expectedSavingPercent" :min="0" :max="100" :step="1" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addStrategy">添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>策略列表</span>
          <el-tag type="success" v-if="activeStrategy">当前有 1 个生效策略</el-tag>
        </div>
      </template>
      <el-table :data="strategies" border v-loading="loading">
        <el-table-column prop="name" label="策略名称" />
        <el-table-column prop="description" label="策略描述" show-overflow-tooltip />
        <el-table-column prop="expectedSavingPercent" label="预期节能率 (%)" width="140" align="center">
          <template #default="{ row }">
            {{ row.expectedSavingPercent }}%
          </template>
        </el-table-column>
        <el-table-column prop="actualSavingPercent" label="实际节能率 (%)" width="140" align="center">
          <template #default="{ row }">
            <span v-if="row.isActive && row.actualSavingPercent !== undefined" :style="{ color: row.actualSavingPercent >= row.expectedSavingPercent ? '#67C23A' : '#E6A23C' }">
              {{ row.actualSavingPercent.toFixed(2) }}%
            </span>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="isActive" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isActive ? 'success' : 'info'" size="small">
              {{ row.isActive ? '生效中' : '未生效' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="effectiveTime" label="生效时间" width="180" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button v-if="!row.isActive" type="primary" size="small" @click="activate(row.id)">启用</el-button>
            <el-button v-if="row.isActive" type="success" size="small" @click="showComparison(row)">查看效果</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="strategies.length === 0 && !loading" description="暂无节能策略" style="padding: 40px 0">
        <div style="margin-top: 15px; color: #909399; font-size: 14px">
          <p>💡 提示: 在上方添加新的节能策略</p>
        </div>
      </el-empty>
    </el-card>
    
    <el-dialog v-model="comparisonVisible" title="节能效果对比" width="600px">
      <div v-if="currentComparison" style="padding: 10px 0">
        <el-descriptions border :column="1">
          <el-descriptions-item label="策略名称">
            {{ currentComparison.strategy?.name || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="生效前平均能耗">
            {{ (currentComparison.avgEnergyBefore || 0).toFixed(2) }} kWh
          </el-descriptions-item>
          <el-descriptions-item label="生效后平均能耗">
            {{ (currentComparison.avgEnergyAfter || 0).toFixed(2) }} kWh
          </el-descriptions-item>
          <el-descriptions-item label="预期节能率">
            {{ currentComparison.expectedSavingPercent || 0 }}%
          </el-descriptions-item>
          <el-descriptions-item label="实际节能率">
            <span :style="{ color: (currentComparison.savingPercent || 0) >= (currentComparison.expectedSavingPercent || 0) ? '#67C23A' : '#F56C6C' }">
              {{ (currentComparison.savingPercent || 0).toFixed(2) }}%
            </span>
          </el-descriptions-item>
        </el-descriptions>
        <div ref="comparisonChart" style="height: 300px; margin-top: 20px"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getStrategies, addStrategy as apiAddStrategy, activateStrategy, getStrategyComparison } from '../api'

const strategies = ref([])
const comparisonVisible = ref(false)
const currentComparison = ref(null)
const comparisonChart = ref(null)
const loading = ref(false)
const strategyForm = ref({
  name: '',
  description: '',
  expectedSavingPercent: 10
})

const activeStrategy = computed(() => {
  return strategies.value.find(s => s.isActive)
})

const loadStrategies = async () => {
  loading.value = true
  try {
    const res = await getStrategies()
    strategies.value = res.data || []
  } catch (e) {
    console.error('加载节能策略失败:', e)
    ElMessage.error('加载节能策略失败')
  } finally {
    loading.value = false
  }
}

const addStrategy = async () => {
  if (!strategyForm.value.name?.trim()) {
    ElMessage.warning('请输入策略名称')
    return
  }
  try {
    await apiAddStrategy(strategyForm.value)
    ElMessage.success('策略添加成功')
    loadStrategies()
    strategyForm.value = { name: '', description: '', expectedSavingPercent: 10 }
  } catch (e) {
    console.error('添加策略失败:', e)
    ElMessage.error('添加失败')
  }
}

const activate = async (id) => {
  try {
    await activateStrategy(id)
    ElMessage.success('策略已启用')
    loadStrategies()
  } catch (e) {
    console.error('启用策略失败:', e)
    ElMessage.error('启用失败')
  }
}

const showComparison = async (strategy) => {
  try {
    const res = await getStrategyComparison(strategy.id)
    currentComparison.value = res.data
    comparisonVisible.value = true
    await nextTick()
    if (comparisonChart.value) {
      const chart = echarts.init(comparisonChart.value)
      chart.setOption({
        tooltip: {},
        legend: { data: ['预期节能率', '实际节能率'] },
        xAxis: { type: 'category', data: ['节能效果'] },
        yAxis: { type: 'value', name: '%', max: 100 },
        series: [
          { 
            name: '预期节能率', 
            type: 'bar', 
            data: [res.data?.expectedSavingPercent || 0], 
            color: '#409EFF',
            barWidth: 60
          },
          { 
            name: '实际节能率', 
            type: 'bar', 
            data: [res.data?.savingPercent || 0], 
            color: '#67C23A',
            barWidth: 60
          }
        ]
      })
    }
  } catch (e) {
    console.error('获取对比数据失败:', e)
    ElMessage.error('获取对比数据失败')
  }
}

onMounted(() => {
  loadStrategies()
})
</script>
