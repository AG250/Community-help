<template>
  <div class="space-y-6 flex flex-col min-h-0 h-full">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      <div class="flex-1 w-full relative max-w-lg">
        <Search class="w-5 h-5 absolute left-3 top-1/2 -translate-y-1/2 text-stone-400" />
        <input 
          type="text" 
          placeholder="搜索志愿活动..." 
          class="w-full pl-10 pr-4 py-2.5 rounded-xl border border-stone-200 focus:outline-none focus:ring-2 focus:ring-amber-500 focus:border-amber-500 bg-white"
        />
      </div>
      <div class="flex items-center gap-3 w-full md:w-auto overflow-x-auto pb-2 md:pb-0 hide-scrollbar">
        <button class="px-4 py-2 rounded-full border border-amber-600 bg-amber-600 text-white text-sm font-medium whitespace-nowrap">全部</button>
        <button class="px-4 py-2 rounded-full border border-stone-200 bg-white text-stone-600 text-sm font-medium whitespace-nowrap hover:bg-stone-50">社区清洁</button>
        <button class="px-4 py-2 rounded-full border border-stone-200 bg-white text-stone-600 text-sm font-medium whitespace-nowrap hover:bg-stone-50">敬老助残</button>
        <button class="px-4 py-2 rounded-full border border-stone-200 bg-white text-stone-600 text-sm font-medium whitespace-nowrap hover:bg-stone-50">教育辅导</button>
      </div>
      <button class="shrink-0 px-5 py-2.5 bg-stone-800 hover:bg-stone-700 text-white font-medium rounded-xl flex items-center transition-colors">
        <Plus class="w-4 h-4 mr-1.5" /> 发布活动
      </button>
    </div>

    <!-- Active List -->
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-6">
      <div v-for="i in 6" :key="i" class="card p-5 flex flex-col sm:flex-row gap-5 hover:shadow-md transition-shadow">
        <img :src="`https://picsum.photos/seed/activity_${i}/200/200`" class="w-full sm:w-40 sm:h-40 object-cover rounded-xl shrink-0" crossorigin="anonymous" />
        <div class="flex flex-col flex-1">
          <div class="flex justify-between items-start mb-2">
            <span class="text-xs font-semibold px-2 py-1 bg-amber-100 text-amber-800 rounded-md">敬老助残</span>
            <span class="text-amber-600 font-bold text-sm bg-amber-50 px-2 py-1 rounded">+30 积分</span>
          </div>
          <h3 class="font-bold text-lg text-stone-800 mt-1">周末敬老院关怀慰问</h3>
          <p class="text-stone-500 text-sm mt-2 line-clamp-2">带上您的热情，我们一起去敬老院给老人们表演节目，打扫卫生，陪他们聊天。</p>
          <div class="mt-auto pt-4 flex items-center justify-between">
            <div class="flex items-center text-xs text-stone-400 gap-3">
              <span class="flex items-center"><Calendar class="w-3.5 h-3.5 mr-1"/>本周日 14:00</span>
              <span class="flex items-center"><Users class="w-3.5 h-3.5 mr-1"/>8/15 人</span>
            </div>
            <button class="bg-amber-100 hover:bg-amber-200 text-amber-800 px-4 py-1.5 rounded-lg text-sm font-medium transition-colors">
              我要报名
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Search, Calendar, Users, Plus } from 'lucide-vue-next';
</script>

<style scoped>
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
.hide-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>
