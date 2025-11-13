<template>
  <a-layout class="admin-layout">
    <a-layout-header class="header">
      <div class="header-content">
        <h1 class="title">学生管理系统</h1>
        <div class="user-info">
          <span>欢迎，{{ username }}</span>
          <a-button type="link" @click="handleLogout">退出登录</a-button>
        </div>
      </div>
    </a-layout-header>
    
    <a-layout>
      <a-layout-sider width="200" theme="light">
        <a-menu
          :selectedKeys="selectedKeys"
          mode="inline"
          @click="handleMenuClick"
          @update:selectedKeys="(keys) => selectedKeys = keys"
        >
          <a-menu-item key="/admin/statistics">
            <DashboardOutlined />
            <span>数据统计</span>
          </a-menu-item>
          <a-menu-item key="/admin/students">
            <UserOutlined />
            <span>学生管理</span>
          </a-menu-item>
          <a-menu-item key="/admin/classes">
            <TeamOutlined />
            <span>班级管理</span>
          </a-menu-item>
          <a-menu-item key="/admin/courses">
            <BookOutlined />
            <span>课程管理</span>
          </a-menu-item>
          <a-menu-item key="/admin/grades">
            <TrophyOutlined />
            <span>成绩管理</span>
          </a-menu-item>
          <a-menu-item key="/admin/notices">
            <BellOutlined />
            <span>通知公告</span>
          </a-menu-item>
        </a-menu>
      </a-layout-sider>
      
      <a-layout-content class="content">
        <div class="content-wrapper">
          <router-view v-slot="{ Component }">
            <transition name="page-transition" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import { message } from 'ant-design-vue'
import { UserOutlined, TeamOutlined, DashboardOutlined, BookOutlined, TrophyOutlined, BellOutlined } from '@ant-design/icons-vue'

export default {
  name: 'Admin',
  components: {
    UserOutlined,
    TeamOutlined,
    DashboardOutlined,
    BookOutlined,
    TrophyOutlined,
    BellOutlined
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const store = useStore()
    const selectedKeys = ref([route.path])
    
    watch(() => route.path, (newPath) => {
      selectedKeys.value = [newPath]
    })
    
    const username = computed(() => store.getters.username || '管理员')
    
    const handleMenuClick = ({ key }) => {
      router.push(key)
    }
    
    const handleLogout = () => {
      store.dispatch('logout')
      message.success('已退出登录')
      router.push('/login')
    }
    
    return {
      selectedKeys,
      username,
      handleMenuClick,
      handleLogout
    }
  }
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0;
  height: 64px;
  line-height: 64px;
  box-shadow: var(--shadow-md);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  color: white;
}

.title {
  color: white;
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info span {
  color: white;
  font-weight: 500;
}

.user-info :deep(.ant-btn-link) {
  color: rgba(255, 255, 255, 0.9);
  padding: 0;
}

.user-info :deep(.ant-btn-link:hover) {
  color: white;
}

.content {
  padding: 24px;
  background: var(--bg-tertiary);
  min-height: calc(100vh - 64px);
  transition: var(--transition-base);
}

.content-wrapper {
  background: white;
  padding: 24px;
  min-height: 100%;
  border-radius: var(--border-radius-md);
  box-shadow: var(--shadow-sm);
  transition: var(--transition-base);
}

.content-wrapper:hover {
  box-shadow: var(--shadow-md);
}

:deep(.ant-layout-sider) {
  box-shadow: var(--shadow-sm);
  transition: var(--transition-base);
}

:deep(.ant-menu) {
  border-right: none;
}

:deep(.ant-menu-item) {
  transition: var(--transition-fast);
  border-radius: var(--border-radius-sm);
  margin: 4px 8px;
}

:deep(.ant-menu-item:hover) {
  background-color: var(--bg-hover);
}

:deep(.ant-menu-item-selected) {
  background: var(--gradient-primary);
  color: white;
}

:deep(.ant-menu-item-selected:hover) {
  background: var(--gradient-primary);
  opacity: 0.9;
}

:deep(.ant-menu-item-selected .anticon) {
  color: white;
}

.dashboard,
.students,
.classes {
  min-height: 400px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .header-content {
    padding: 0 16px;
  }
  
  .title {
    font-size: 16px;
  }
  
  .content {
    padding: 16px;
  }
  
  .content-wrapper {
    padding: 16px;
  }
  
  :deep(.ant-layout-sider) {
    position: fixed;
    left: 0;
    top: 64px;
    height: calc(100vh - 64px);
    z-index: 99;
  }
}

@media (max-width: 480px) {
  .header-content {
    padding: 0 12px;
  }
  
  .title {
    font-size: 14px;
  }
  
  .user-info span {
    display: none;
  }
  
  .content {
    padding: 12px;
  }
  
  .content-wrapper {
    padding: 12px;
  }
}
</style>

