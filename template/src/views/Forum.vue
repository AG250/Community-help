<template>
  <div class="grid grid-cols-1 lg:grid-cols-4 gap-8">
    <!-- Sidebar -->
    <div class="lg:col-span-1 space-y-6">
      <button class="w-full py-3 bg-amber-600 hover:bg-amber-700 text-white font-semibold rounded-xl flex justify-center items-center">
        <Edit3 class="w-4 h-4 mr-2" /> 发帖
      </button>

      <div class="card p-4 space-y-2">
        <h3 class="font-bold text-stone-800 mb-3 px-2">板块分类</h3>
        <button class="w-full text-left px-3 py-2 rounded-lg bg-amber-50 text-amber-800 font-medium">全部动态</button>
        <button class="w-full text-left px-3 py-2 rounded-lg hover:bg-stone-50 text-stone-600 font-medium">活动讨论</button>
        <button class="w-full text-left px-3 py-2 rounded-lg hover:bg-stone-50 text-stone-600 font-medium">社区建议</button>
        <button class="w-full text-left px-3 py-2 rounded-lg hover:bg-stone-50 text-stone-600 font-medium">生活互助</button>
        <button class="w-full text-left px-3 py-2 rounded-lg hover:bg-stone-50 text-stone-600 font-medium">闲聊灌水</button>
      </div>

      <div class="card p-5">
        <h3 class="font-bold text-stone-800 mb-4">活跃用户</h3>
        <div class="flex flex-wrap gap-2">
          <div v-for="i in 8" :key="i" class="w-10 h-10 rounded-full bg-stone-200 overflow-hidden">
             <img :src="`https://picsum.photos/seed/user${i}/100/100`" class="w-full h-full object-cover" crossorigin="anonymous"/>
          </div>
        </div>
      </div>
    </div>

    <!-- Main Feed -->
    <div class="lg:col-span-3 space-y-4">
      <!-- Sort Tabs -->
      <div class="flex gap-6 border-b border-stone-200 pb-2">
        <button class="text-amber-600 font-semibold border-b-2 border-amber-600 pb-2 -mb-[9px]">最新发布</button>
        <button class="text-stone-500 hover:text-stone-800 font-medium pb-2">最多回复</button>
        <button class="text-stone-500 hover:text-stone-800 font-medium pb-2">精品精华</button>
      </div>

      <!-- Post List -->
      <div v-for="i in 5" :key="i" class="card p-5 hover:shadow-md transition-shadow cursor-pointer">
        <div class="flex gap-4">
          <img :src="`https://picsum.photos/seed/user_p${i}/100/100`" class="w-12 h-12 rounded-full object-cover shrink-0" crossorigin="anonymous" />
          <div class="flex-grow">
            <div class="flex items-center gap-2 mb-1">
              <span class="font-semibold text-stone-800">李阿姨</span>
              <span class="text-xs text-stone-400">· 3小时前</span>
              <span class="text-xs bg-stone-100 text-stone-600 px-2 py-0.5 rounded ml-auto border border-stone-200">生活互助</span>
            </div>
            <h3 class="text-lg font-bold text-stone-800 mt-2">推荐一家新开的早餐店，味道不错！</h3>
            <p class="text-stone-600 mt-2 text-sm leading-relaxed line-clamp-3">
              今天早上在东门那边发现了一家新开的包子店，他们家的酱肉包特别好吃，而且老板态度很好。推荐大家早上去尝尝。我还看到他们有很多种类的粥...
            </p>
            <div class="mt-4 flex items-center gap-6 text-sm text-stone-400">
              <span class="flex items-center hover:text-amber-600"><ThumbsUp class="w-4 h-4 mr-1"/> 24</span>
              <span class="flex items-center hover:text-amber-600"><MessageSquare class="w-4 h-4 mr-1"/> 12</span>
              <span class="flex items-center ml-auto hover:text-stone-600"><Share2 class="w-4 h-4 mr-1"/> 分享</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Edit3, ThumbsUp, MessageSquare, Share2 } from 'lucide-vue-next';
</script>
