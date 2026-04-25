<template>
  <footer class="footer">
    <div class="footer-inner">
      <p>© 2024 CMS博客系统 - Powered by Spring Boot3 & Vue3</p>
      <p>技术栈：Spring Boot3 + SQLite + MyBatis-Plus + Vue3 + Element Plus</p>
    </div>
  </footer>
</template>

<script setup>
</script>

<style scoped>
.footer {
  background: #303133;
  color: rgba(255, 255, 255, 0.8);
  padding: 32px 0;
}

.footer-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  text-align: center;
}

.footer-inner p {
  margin: 0 0 8px 0;
  font-size: 14px;
}

.footer-inner p:last-child {
  margin-bottom: 0;
  color: rgba(255, 255, 255, 0.6);
}
</style>
