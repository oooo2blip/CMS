<template>
  <div class="public-layout">
    <PublicHeader />
    <main class="main-content">
      <slot></slot>
    </main>
    <PublicFooter />
  </div>
</template>

<script setup>
import PublicHeader from './PublicHeader.vue'
import PublicFooter from './PublicFooter.vue'
</script>

<style scoped>
.public-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
  background: #f5f7fa;
}
</style>
