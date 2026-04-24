<template>
  <div class="space-y-6">
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <div class="flex gap-2 p-1 bg-stone-100 rounded-lg">
        <button class="px-6 py-2 rounded-md bg-white text-amber-700 font-medium shadow-sm">失物寻主</button>
        <button class="px-6 py-2 rounded-md text-stone-500 font-medium hover:text-stone-800">寻物启事</button>
      </div>
      <button class="bg-amber-600 hover:bg-amber-700 text-white px-5 py-2.5 rounded-xl font-medium flex items-center transition-colors">
        <Plus class="w-4 h-4 mr-2" /> 发布新信息
      </button>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mt-6">
      <div v-for="i in 8" :key="i" class="card p-0 overflow-hidden flex flex-col hover:shadow-md transition-shadow">
        <img :src="`https://picsum.photos/seed/item_${i}/400/300`" class="w-full h-48 object-cover object-center" crossorigin="anonymous" />
        <div class="p-4 flex flex-col flex-grow">
          <div class="flex justify-between items-start mb-2">
            <span class="text-xs font-semibold px-2 py-1 bg-emerald-100 text-emerald-800 rounded">我捡到了</span>
            <span class="text-xs text-stone-400">10分钟前</span>
          </div>
          <h3 class="font-bold text-stone-800 mt-1">一串黑色钥匙</h3>
          <p class="text-sm text-stone-500 mt-2 line-clamp-2">在社区中央公园长椅上捡到的，带有大众车标和几个门禁卡。</p>
          <div class="mt-auto pt-4 flex space-x-2">
            <button class="flex-1 bg-amber-50 hover:bg-amber-100 text-amber-700 py-2 rounded-lg text-sm font-medium transition-colors">
              认领此物
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Plus } from 'lucide-vue-next';
</script>
