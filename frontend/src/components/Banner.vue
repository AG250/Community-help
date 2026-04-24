<template>
  <div class="page-banner">
    <div class="banner-bg">
      <img :src="bgImage" alt="" />
    </div>
    <div class="banner-overlay"></div>
    <div class="banner-content">
      <h1 class="banner-title">{{ title }}</h1>
      <p class="banner-subtitle">{{ subtitle }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  title: string
  subtitle?: string
  bgImage?: string
}

withDefaults(defineProps<Props>(), {
  subtitle: '',
  bgImage: '/images/background.jpg'
})
</script>

<style lang="scss" scoped>
.page-banner {
  position: relative;
  width: 100%;
  height: 440px;
  overflow: hidden;
  border-radius: 0 0 16px 16px;
}

.banner-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    object-position: center top;
  }
}

.banner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    135deg,
    rgba(255, 140, 66, 0.7) 0%,
    rgba(230, 126, 58, 0.6) 50%,
    rgba(255, 140, 66, 0.5) 100%
  );
}

.banner-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.banner-title {
  font-size: 32px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 1px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  margin-bottom: 8px;
}

.banner-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.92);
  text-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

@media (max-width: 768px) {
  .page-banner {
    height: 160px;
  }

  .banner-title {
    font-size: 24px;
  }

  .banner-subtitle {
    font-size: 14px;
  }
}
</style>
