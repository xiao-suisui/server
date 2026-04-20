<template>
  <div class="screen-wrap">
    <iframe class="screen-frame" src="/screen.html" title="数据可视化大屏" />
    <a class="manage-link" href="/manage">进入后台管理</a>
  </div>
</template>

<style scoped>
.screen-wrap {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

.screen-frame {
  width: 100%;
  height: 100%;
  border: none;
}

.manage-link {
  position: absolute;
  right: 16px;
  top: 12px;
  z-index: 10;
  color: #ffffff;
  background: rgba(10, 20, 40, 0.75);
  border: 1px solid rgba(0, 255, 255, 0.45);
  border-radius: 6px;
  padding: 6px 10px;
  text-decoration: none;
  font-size: 12px;
}
</style>

