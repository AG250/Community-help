<template>
  <div class="min-h-screen flex flex-col font-sans bg-[#FDFBF7] text-stone-800">
    <header class="h-16 bg-white border-b border-stone-200 flex items-center justify-between px-8 z-10 shrink-0 sticky top-0">
      <router-link to="/" class="flex-shrink-0 flex items-center gap-2">
        <div class="w-8 h-8 bg-amber-600 rounded flex items-center justify-center text-white font-bold tracking-normal">C</div>
        <span class="text-xl font-semibold tracking-tight text-stone-900">和睦里社区服务</span>
      </router-link>
      <nav class="hidden md:flex gap-8 text-sm font-medium text-stone-600">
        <router-link to="/" class="nav-link" active-class="nav-link-active">首页</router-link>
        <router-link to="/activities" class="nav-link" active-class="nav-link-active">志愿者活动</router-link>
        <router-link to="/forum" class="nav-link" active-class="nav-link-active">社区论坛</router-link>
        <router-link to="/lost-and-found" class="nav-link" active-class="nav-link-active">失物招领</router-link>
        <router-link to="/parking" class="nav-link" active-class="nav-link-active">车位租赁</router-link>
        <router-link to="/admin" class="nav-link" active-class="nav-link-active">管理后台</router-link>
      </nav>
      <div class="flex items-center gap-4">
        <div class="text-right">
          <p class="text-xs text-stone-400">欢迎您，张志愿者</p>
          <p class="text-sm font-bold text-amber-700">我的积分: 1,250</p>
        </div>
        <div class="w-10 h-10 rounded-full bg-stone-200 border border-stone-300 overflow-hidden flex items-center justify-center">
          <User class="w-5 h-5 text-stone-400" />
        </div>
      </div>
    </header>

    <!-- Global shared hero banner -->
    <div class="w-full relative h-[220px] shrink-0 bg-stone-800">
      <div class="absolute inset-0 bg-gradient-to-r from-stone-900/60 to-transparent z-10"></div>
      <img
        src="https://picsum.photos/seed/warmcommunity1234/1920/600"
        alt="Community Banner"
        referrerPolicy="no-referrer"
        class="w-full h-full object-cover relative z-0"
      />
      <div class="absolute inset-0 z-20 flex flex-col justify-center px-12">
        <h1 class="text-4xl font-bold text-white mb-2 tracking-tight">
          {{ routeTitle }}
        </h1>
        <p class="text-amber-50 max-w-lg leading-relaxed">
          {{ routeDescription }}
        </p>
        <div class="mt-6 flex gap-3 h-10">
          <div class="flex bg-white rounded-md shadow-lg p-1 w-[400px]">
             <input type="text" placeholder="搜索活动、帖子或资源..." class="flex-1 px-4 py-1 outline-none text-sm text-stone-800 bg-transparent">
             <button class="bg-amber-600 text-white px-6 rounded font-medium text-sm hover:bg-amber-700 transition">快速搜索</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <main class="flex-1 p-6 w-full max-w-7xl mx-auto">
      <router-view />
    </main>

    <footer class="h-10 bg-stone-100 border-t border-stone-200 px-8 flex items-center justify-between text-[11px] text-stone-500 shrink-0 mt-auto">
      <div class="flex gap-4">
        <span>社区热线: 010-8888-6666</span>
        <span>紧急求助: 110/120</span>
      </div>
      <div class="flex gap-6">
        <span class="flex items-center gap-1"><span class="w-1.5 h-1.5 bg-green-500 rounded-full"></span> 系统运行正常</span>
        <span>&copy; 2026 和睦里社区服务 技术支持</span>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import { HeartHandshake, User, Star } from 'lucide-vue-next';

const route = useRoute();

const routeTitle = computed(() => {
  switch (route.path) {
    case '/': return '共建温暖美好的社区家园';
    case '/activities': return '志愿活动报名与发布';
    case '/forum': return '社区交流论坛';
    case '/lost-and-found': return '失物招领中心';
    case '/parking': return '共享停车位租赁';
    case '/admin': return '社区管理后台';
    default: return '温暖社区';
  }
});

const routeDescription = computed(() => {
  switch (route.path) {
    case '/': return '连接你我，共创和谐生活环境。快来参与我们的志愿者活动吧！';
    case '/activities': return '无论是帮助老人还是清洁社区，每一次行动都值得';
    case '/forum': return '倾听邻居的声音，分享生活点滴与社区建议';
    case '/lost-and-found': return '不小心遗失了物品？或者捡到了东西？在这里发布';
    case '/parking': return '合理利用闲置资源，解决小区停车难题';
    case '/admin': return '管理用户、统计活动数据，一切尽在掌握';
    default: return '连接你我，共创和谐生活环境。';
  }
});
</script>

<style>
@reference "tailwindcss";

.nav-link {
  @apply hover:text-amber-700 py-5 transition-colors;
}
.nav-link-active {
  @apply text-amber-700 border-b-2 border-amber-700 pb-5 pt-5;
}
</style>
