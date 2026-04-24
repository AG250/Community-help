<template>
  <div class="space-y-6">
    <div class="bg-orange-50 border border-orange-200 rounded-2xl p-6 flex flex-col md:flex-row justify-between items-center gap-6">
      <div>
        <h2 class="text-xl font-bold text-orange-800">有闲置的停车位？</h2>
        <p class="text-orange-700 mt-2">分享给社区有需要的邻居，提高资源利用率。</p>
      </div>
      <button class="shrink-0 bg-orange-600 hover:bg-orange-700 text-white px-6 py-3 rounded-xl font-medium shadow-sm transition-colors flex items-center">
        <Car class="w-5 h-5 mr-2" /> 发布车位出租
      </button>
    </div>

    <div class="flex justify-between items-center mt-8 mb-4">
      <h3 class="text-xl font-bold text-stone-800">最新可租车位</h3>
      <div class="flex items-center gap-2">
        <span class="text-sm text-stone-500">排序:</span>
        <select class="text-sm border-stone-200 bg-white rounded-md py-1 px-2 focus:ring-amber-500 focus:border-amber-500">
          <option>最新发布</option>
          <option>价格最低</option>
          <option>距离最近</option>
        </select>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="i in 6" :key="i" class="card p-5 hover:border-amber-300 transition-colors cursor-pointer group">
        <div class="flex justify-between items-start">
          <div class="w-12 h-12 bg-amber-100 text-amber-700 rounded-xl flex items-center justify-center font-bold text-xl">
             P
          </div>
          <div class="text-right">
            <span class="text-2xl font-bold text-amber-600">300<span class="text-sm font-normal text-stone-500">元/月</span></span>
          </div>
        </div>
        <h4 class="font-bold text-lg text-stone-800 mt-4 group-hover:text-amber-700 transition-colors">地下车库 B区 102号</h4>
        <div class="mt-4 space-y-2 text-sm text-stone-600">
          <p class="flex items-center"><Clock class="w-4 h-4 mr-2 text-stone-400" /> 租期：3个月起</p>
          <p class="flex items-center"><User class="w-4 h-4 mr-2 text-stone-400" /> 业主：王先生 (信誉极好)</p>
        </div>
        <div class="mt-6">
          <button class="w-full bg-stone-100 hover:bg-stone-200 text-stone-800 font-medium py-2 rounded-lg transition-colors">
            联系业主
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Car, Clock, User } from 'lucide-vue-next';
</script>
