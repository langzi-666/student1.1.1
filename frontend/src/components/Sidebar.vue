<template>
  <a-layout-sider
    :collapsed="collapsed"
    :width="200"
    :theme="theme"
    class="sidebar"
    :collapsible="collapsible"
    @collapse="handleCollapse"
  >
    <slot>
      <a-menu
        :selectedKeys="selectedKeys"
        :mode="mode"
        :theme="theme"
        @click="handleMenuClick"
        @update:selectedKeys="(keys) => selectedKeys = keys"
      >
        <slot name="menu">
          <!-- 默认菜单项 -->
        </slot>
      </a-menu>
    </slot>
  </a-layout-sider>
</template>

<script>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

export default {
  name: 'Sidebar',
  props: {
    collapsed: {
      type: Boolean,
      default: false
    },
    theme: {
      type: String,
      default: 'light',
      validator: (value) => ['light', 'dark'].includes(value)
    },
    mode: {
      type: String,
      default: 'inline',
      validator: (value) => ['inline', 'vertical', 'horizontal'].includes(value)
    },
    collapsible: {
      type: Boolean,
      default: true
    }
  },
  emits: ['collapse', 'menu-click'],
  setup(props, { emit }) {
    const route = useRoute()
    const router = useRouter()
    const selectedKeys = ref([route.name])
    
    watch(() => route.name, (newName) => {
      selectedKeys.value = [newName]
    })
    
    const handleCollapse = (collapsed) => {
      emit('collapse', collapsed)
    }
    
    const handleMenuClick = ({ key }) => {
      emit('menu-click', { key })
      // 如果有路由名称，自动跳转
      if (key && typeof key === 'string' && key.startsWith('/')) {
        router.push(key)
      }
    }
    
    return {
      selectedKeys,
      handleCollapse,
      handleMenuClick
    }
  }
}
</script>

<style scoped>
.sidebar {
  position: fixed;
  left: 0;
  top: 64px;
  bottom: 0;
  overflow: auto;
  box-shadow: 2px 0 8px 0 rgba(29, 35, 41, 0.05);
}
</style>

