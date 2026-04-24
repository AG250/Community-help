<template>
  <div class="min-h-screen flex flex-col font-sans bg-[#FDFBF7] text-stone-800">
    <Navbar />
    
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
      </div>
    </div>

    <!-- Main Content -->
    <main class="flex-1 p-6 w-full max-w-7xl mx-auto">
      <router-view />
    </main>

    <footer class="h-12 bg-stone-100 border-t border-stone-200 px-8 flex items-center justify-between text-xs text-stone-500 shrink-0 mt-auto">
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
import { computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import Navbar from '@/components/Navbar.vue';
import { useUserStore } from '@/store/user';

const route = useRoute();
const userStore = useUserStore();

onMounted(async () => {
  await userStore.initUserInfo()
})

const routeTitle = computed(() => {
  switch (route.path) {
    case '/': return '共建温暖美好的社区家园';
    case '/activity': return '志愿活动报名与发布';
    case '/post': return '社区交流论坛';
    case '/lost': return '失物招领中心';
    default: return '温暖社区';
  }
});

const routeDescription = computed(() => {
  switch (route.path) {
    case '/': return '连接你我，共创和谐生活环境。快来参与我们的志愿者活动吧！';
    case '/activity': return '无论是帮助老人还是清洁社区，每一次行动都值得';
    case '/post': return '倾听邻居的声音，分享生活点滴与社区建议';
    case '/lost': return '不小心遗失了物品？或者捡到了东西？在这里发布';
    default: return '连接你我，共创和谐生活环境。';
  }
});
</script>

<style lang="scss">
#app {
  min-height: 100vh;
}
</style>
