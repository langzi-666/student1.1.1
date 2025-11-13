<template>
  <a-layout class="layout">
    <Header />
    <a-layout>
      <Sidebar
        :collapsed="sidebarCollapsed"
        :theme="sidebarTheme"
        @collapse="handleSidebarCollapse"
      >
        <template #menu>
          <slot name="menu">
            <!-- 默认菜单项 -->
          </slot>
        </template>
      </Sidebar>
      <a-layout-content class="content" :style="{ marginLeft: sidebarCollapsed ? '80px' : '200px' }">
        <div class="content-wrapper">
          <slot>
            <!-- 页面内容 -->
          </slot>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script>
import { computed } from 'vue'
import { useStore } from 'vuex'
import Header from './Header.vue'
import Sidebar from './Sidebar.vue'

export default {
  name: 'Layout',
  components: {
    Header,
    Sidebar
  },
  props: {
    sidebarTheme: {
      type: String,
      default: 'light',
      validator: (value) => ['light', 'dark'].includes(value)
    }
  },
  setup(props, { emit }) {
    const store = useStore()
    
    const sidebarCollapsed = computed(() => store.state.app.sidebarCollapsed)
    
    const handleSidebarCollapse = (collapsed) => {
      store.dispatch('setSidebarCollapsed', collapsed)
    }
    
    return {
      sidebarCollapsed,
      handleSidebarCollapse
    }
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.content {
  margin-top: 64px;
  padding: 24px;
  background: #f0f2f5;
  min-height: calc(100vh - 64px);
  transition: margin-left 0.2s;
}

.content-wrapper {
  background: white;
  padding: 24px;
  min-height: 100%;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>

