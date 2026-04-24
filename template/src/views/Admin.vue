<template>
  <div class="space-y-6">
    <!-- Stat Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
      <div class="card p-5 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-blue-50 flex items-center justify-center shrink-0">
          <Users class="w-6 h-6 text-blue-600" />
        </div>
        <div>
          <p class="text-stone-500 text-sm">注册用户总数</p>
          <h3 class="text-2xl font-bold text-stone-800">1,248</h3>
        </div>
      </div>
      <div class="card p-5 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-emerald-50 flex items-center justify-center shrink-0">
          <Heart class="w-6 h-6 text-emerald-600" />
        </div>
        <div>
          <p class="text-stone-500 text-sm">累计志愿活动</p>
          <h3 class="text-2xl font-bold text-stone-800">356</h3>
        </div>
      </div>
      <div class="card p-5 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-amber-50 flex items-center justify-center shrink-0">
          <Star class="w-6 h-6 text-amber-600" />
        </div>
        <div>
          <p class="text-stone-500 text-sm">发放积分总额</p>
          <h3 class="text-2xl font-bold text-stone-800">45,100</h3>
        </div>
      </div>
      <div class="card p-5 flex items-center gap-4">
        <div class="w-12 h-12 rounded-full bg-purple-50 flex items-center justify-center shrink-0">
          <MessageSquare class="w-6 h-6 text-purple-600" />
        </div>
        <div>
          <p class="text-stone-500 text-sm">论坛帖子总数</p>
          <h3 class="text-2xl font-bold text-stone-800">2,890</h3>
        </div>
      </div>
    </div>

    <!-- Main Admin Dashboard Area -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <!-- Activity Approvals -->
      <div class="lg:col-span-2 space-y-4">
        <h3 class="font-bold text-lg text-stone-800">待审批的活动</h3>
        <div class="card p-0 overflow-hidden">
          <table class="min-w-full divide-y divide-stone-200">
            <thead class="bg-stone-50">
              <tr>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">活动名称</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">发起人</th>
                <th class="px-6 py-3 text-left text-xs font-medium text-stone-500 uppercase tracking-wider">时间</th>
                <th class="px-6 py-3 text-right text-xs font-medium text-stone-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-stone-200">
              <tr v-for="i in 4" :key="i">
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-stone-800">周末环保行动 {{i}}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-stone-500">张三</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-stone-500">2026-05-{{10+i}}</td>
                <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                  <button class="text-emerald-600 hover:text-emerald-900 mr-3">通过</button>
                  <button class="text-red-600 hover:text-red-900">驳回</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- Quick Actions & Systems -->
      <div class="space-y-4">
        <h3 class="font-bold text-lg text-stone-800">系统管理</h3>
        <div class="card p-4 space-y-3">
           <button class="w-full flex items-center justify-between p-3 rounded-lg border border-stone-200 hover:bg-stone-50 transition-colors">
             <span class="font-medium text-stone-700">用户管理</span>
             <ChevronRight class="w-4 h-4 text-stone-400" />
           </button>
           <button class="w-full flex items-center justify-between p-3 rounded-lg border border-stone-200 hover:bg-stone-50 transition-colors">
             <span class="font-medium text-stone-700">积分大厅设置</span>
             <ChevronRight class="w-4 h-4 text-stone-400" />
           </button>
           <button class="w-full flex items-center justify-between p-3 rounded-lg border border-stone-200 hover:bg-stone-50 transition-colors">
             <span class="font-medium text-stone-700">论坛版规管理</span>
             <ChevronRight class="w-4 h-4 text-stone-400" />
           </button>
           <button class="w-full flex items-center justify-between p-3 rounded-lg border border-stone-200 hover:bg-stone-50 transition-colors text-amber-700 bg-amber-50 border-amber-100">
             <span class="font-medium">系统数据导出明细</span>
             <Download class="w-4 h-4" />
           </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Users, Heart, Star, MessageSquare, ChevronRight, Download } from 'lucide-vue-next';
</script>
