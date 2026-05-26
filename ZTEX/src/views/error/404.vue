<template>
  <section class="panel-card empty-state">
    <h2>404</h2>
    <p>页面不存在，可能已经被移动，或者当前路由尚未接入。</p>
    <el-button type="primary" style="margin-top: 20px;" @click="$router.push('/dashboard')">
      返回首页
    </el-button>
  </section>
</template>

<script>
export default {
  name: 'NotFoundPage'
}
</script>
