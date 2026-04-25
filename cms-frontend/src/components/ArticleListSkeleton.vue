<template>
  <div class="article-list-skeleton">
    <div v-for="i in count" :key="i" class="skeleton-item">
      <el-skeleton animated>
        <template #default>
          <div class="skeleton-content">
            <el-skeleton-item variant="h3" style="width: 60%;" />
            <el-skeleton-item variant="text" style="width: 100%; margin-top: 16px;" />
            <el-skeleton-item variant="text" style="width: 100%; margin-top: 8px;" />
            <div class="skeleton-meta" style="margin-top: 16px;">
              <el-skeleton-item variant="text" style="width: 15%;" />
              <el-skeleton-item variant="text" style="width: 15%; margin-left: 20px;" />
              <el-skeleton-item variant="text" style="width: 10%; margin-left: 20px;" />
              <el-skeleton-item variant="text" style="width: 10%; margin-left: 20px;" />
            </div>
          </div>
        </template>
      </el-skeleton>
    </div>
  </div>
</template>

<script setup>
defineProps({
  count: {
    type: Number,
    default: 5
  }
})
</script>

<style scoped>
.article-list-skeleton {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.skeleton-content {
  width: 100%;
}

.skeleton-meta {
  display: flex;
  align-items: center;
}
</style>
