<template>
  <el-container style="height: 100vh">
    <el-header style="background: #1f2937; color: white; display: flex; align-items: center; padding: 0 20px">
      <h1 style="margin: 0; font-size: 20px">能耗监控预警系统</h1>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background: #f3f4f6">
        <el-menu router style="border-right: none">
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/devices">设备管理</el-menu-item>
          <el-menu-item index="/tasks">异常任务</el-menu-item>
          <el-menu-item index="/events">高风险事件</el-menu-item>
          <el-menu-item index="/strategies">节能策略</el-menu-item>
          <el-menu-item index="/statistics">数据统计</el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="background: white; padding: 20px">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}
</style>
