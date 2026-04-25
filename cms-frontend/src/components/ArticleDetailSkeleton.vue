<template>
  <div class="article-detail-skeleton">
    <el-skeleton animated>
      <template #default>
        <div class="skeleton-header">
          <el-skeleton-item variant="h1" style="width: 70%;" />
          <div class="skeleton-meta" style="margin-top: 16px;">
            <el-skeleton-item variant="text" style="width: 12%;" />
            <el-skeleton-item variant="text" style="width: 15%; margin-left: 20px;" />
            <el-skeleton-item variant="text" style="width: 10%; margin-left: 20px;" />
            <el-skeleton-item variant="text" style="width: 10%; margin-left: 20px;" />
            <el-skeleton-item variant="text" style="width: 8%; margin-left: 20px;" />
          </div>
          <div class="skeleton-tags" style="margin-top: 16px; padding-bottom: 24px; border-bottom: 1px solid #ebeef5;">
            <el-skeleton-item variant="text" style="width: 8%; display: inline-block;" />
            <el-skeleton-item variant="text" style="width: 6%; display: inline-block; margin-left: 8px;" />
            <el-skeleton-item variant="text" style="width: 7%; display: inline-block; margin-left: 8px;" />
          </div>
        </div>
        <div class="skeleton-content" style="margin-top: 24px;">
          <el-skeleton-item variant="text" style="width: 100%;" />
          <el-skeleton-item variant="text" style="width: 100%; margin-top: 12px;" />
          <el-skeleton-item variant="text" style="width: 100%; margin-top: 12px;" />
          <el-skeleton-item variant="text" style="width: 90%; margin-top: 12px;" />
          <el-skeleton-item variant="text" style="width: 100%; margin-top: 12px;" />
          <el-skeleton-item variant="text" style="width: 100%; margin-top: 12px;" />
          <el-skeleton-item variant="text" style="width: 95%; margin-top: 12px;" />
          <el-skeleton-item variant="text" style="width: 100%; margin-top: 12px;" />
        </div>
      </template>
    </el-skeleton>
  </div>
</template>

<script setup>
</script>

<style scoped>
.article-detail-skeleton {
  width: 100%;
}

.skeleton-meta {
  display: flex;
  align-items: center;
}
</style>
