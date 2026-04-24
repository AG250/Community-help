<template>
  <div class="space-y-12">
    <!-- Featured Section -->
    <section>
      <div class="flex justify-between items-end mb-6">
        <div>
          <h2 class="text-2xl font-bold text-stone-800">热门志愿者活动</h2>
          <p class="text-stone-500 mt-1">加入我们，一起传递温暖</p>
        </div>
        <router-link to="/activities" class="text-amber-600 font-medium hover:text-amber-700 flex items-center">
          查看全部 <ChevronRight class="w-4 h-4 ml-1" />
        </router-link>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div v-for="i in 3" :key="i" class="card p-0 overflow-hidden group cursor-pointer hover:shadow-md transition-shadow">
          <img :src="`https://picsum.photos/seed/act${i}/400/250`" class="w-full h-48 object-cover group-hover:scale-105 transition-transform duration-500" alt="Activity object" crossorigin="anonymous" />
          <div class="p-6">
            <div class="flex justify-between items-start">
              <span class="text-xs font-semibold px-2.5 py-1 bg-amber-100 text-amber-800 rounded-full">环境保护</span>
              <span class="text-sm text-stone-500 flex items-center">
                <Users class="w-4 h-4 mr-1"/> 12/20
              </span>
            </div>
            <h3 class="font-bold text-lg mt-3 text-stone-800">周末社区公园清洁活动</h3>
            <p class="text-stone-600 text-sm mt-2 line-clamp-2">一起动手，让我们社区的公园变得更美丽。我们会提供清洁工具和手套。</p>
            <div class="mt-4 pt-4 border-t border-stone-100 flex items-center justify-between text-sm text-stone-500">
              <span class="flex items-center"><Calendar class="w-4 h-4 mr-1.5"/> 本周六 09:00</span>
              <span class="text-amber-600 font-medium">+20 积分</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Two-column sections: Forum & Quick Links -->
    <section class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <div class="lg:col-span-2 space-y-6">
        <div class="flex justify-between items-end mb-2">
          <h2 class="text-2xl font-bold text-stone-800">最新社区动态</h2>
          <router-link to="/forum" class="text-amber-600 font-medium hover:text-amber-700">去论坛</router-link>
        </div>
        <div class="card space-y-4">
          <div v-for="i in 4" :key="i" class="flex gap-4 p-4 rounded-xl hover:bg-stone-50 transition-colors border border-transparent hover:border-stone-100 cursor-pointer">
            <div class="w-10 h-10 rounded-full bg-amber-200 flex items-center justify-center shrink-0">
               <User class="w-6 h-6 text-amber-700" />
            </div>
            <div class="flex-grow">
              <h4 class="font-medium text-stone-800">关于南门路灯不亮的反馈</h4>
              <p class="text-xs text-stone-500 mt-1">张大爷 · 2小时前 · 生活建议</p>
            </div>
            <div class="flex items-center text-stone-400 text-sm">
              <MessageSquare class="w-4 h-4 mr-1" /> 12
            </div>
          </div>
        </div>
      </div>

      <div class="space-y-6">
        <h2 class="text-2xl font-bold text-stone-800">便民服务快捷入口</h2>
        <div class="grid grid-cols-1 gap-4">
          <router-link to="/lost-and-found" class="card bg-amber-50/50 hover:bg-amber-50 border-amber-100 flex items-center p-5 transition-colors">
            <div class="w-12 h-12 bg-amber-100 text-amber-600 rounded-xl flex items-center justify-center mr-4">
              <Search class="w-6 h-6" />
            </div>
            <div>
              <h3 class="font-bold text-stone-800">失物招领</h3>
              <p class="text-sm text-stone-500 mt-0.5">帮物品找到它的主人</p>
            </div>
          </router-link>
          
          <router-link to="/parking" class="card bg-stone-50 hover:bg-stone-100 border-stone-200 flex items-center p-5 transition-colors">
            <div class="w-12 h-12 bg-stone-200 text-stone-600 rounded-xl flex items-center justify-center mr-4">
              <Car class="w-6 h-6" />
            </div>
            <div>
              <h3 class="font-bold text-stone-800">车位租赁</h3>
              <p class="text-sm text-stone-500 mt-0.5">闲置车位互助共享</p>
            </div>
          </router-link>
          
          <router-link to="/activities" class="card bg-orange-50 hover:bg-orange-100 border-orange-200 flex items-center p-5 transition-colors">
            <div class="w-12 h-12 bg-orange-200 text-orange-600 rounded-xl flex items-center justify-center mr-4">
              <Megaphone class="w-6 h-6" />
            </div>
            <div>
              <h3 class="font-bold text-stone-800">发布活动</h3>
              <p class="text-sm text-stone-500 mt-0.5">组织大家一起做好事</p>
            </div>
          </router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ChevronRight, Users, Calendar, MessageSquare, User, Search, Car, Megaphone } from 'lucide-vue-next';
</script>
