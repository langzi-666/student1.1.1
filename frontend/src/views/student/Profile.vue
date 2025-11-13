<template>
  <div class="profile">
    <a-card>
      <template #title>
        <h2>个人信息</h2>
      </template>
      
      <a-spin :spinning="loading">
        <a-descriptions :column="2" bordered v-if="studentInfo">
          <a-descriptions-item label="学号">
            {{ studentInfo.studentNo }}
          </a-descriptions-item>
          <a-descriptions-item label="姓名">
            {{ studentInfo.name }}
          </a-descriptions-item>
          <a-descriptions-item label="班级">
            {{ studentInfo.className || '未分配' }}
          </a-descriptions-item>
          <a-descriptions-item label="性别">
            <a-tag :color="studentInfo.gender === '男' ? 'blue' : 'pink'">
              {{ studentInfo.gender || '未知' }}
            </a-tag>
          </a-descriptions-item>
          <a-descriptions-item label="年龄">
            {{ studentInfo.age || '未知' }}
          </a-descriptions-item>
          <a-descriptions-item label="联系电话">
            {{ studentInfo.phone || '未填写' }}
          </a-descriptions-item>
          <a-descriptions-item label="电子邮箱" :span="2">
            {{ studentInfo.email || '未填写' }}
          </a-descriptions-item>
          <a-descriptions-item label="家庭住址" :span="2">
            {{ studentInfo.address || '未填写' }}
          </a-descriptions-item>
          <a-descriptions-item label="入学日期">
            {{ studentInfo.enrollmentDate || '未填写' }}
          </a-descriptions-item>
          <a-descriptions-item label="状态">
            <a-tag :color="studentInfo.status === 1 ? 'green' : 'red'">
              {{ studentInfo.status === 1 ? '正常' : '已删除' }}
            </a-tag>
          </a-descriptions-item>
        </a-descriptions>
        
        <a-empty v-else description="暂无个人信息" />
      </a-spin>
    </a-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { message } from 'ant-design-vue'
import { getStudentProfile } from '@/api/student'

export default {
  name: 'Profile',
  setup() {
    const store = useStore()
    const loading = ref(false)
    const studentInfo = ref(null)
    
    const loadProfile = async () => {
      const userId = store.getters.userId
      if (!userId) {
        message.error('用户ID不存在，请重新登录')
        return
      }
      
      loading.value = true
      try {
        const response = await getStudentProfile(userId)
        if (response.code === 200) {
          studentInfo.value = response.data
          // 如果后端返回了班级信息，使用班级名称
          if (response.data.classEntity && response.data.classEntity.className) {
            studentInfo.value.className = response.data.classEntity.className
          } else if (response.data.classId) {
            // 如果只有classId，可以显示班级ID或"未分配"
            // 这里简化处理，显示"班级ID: xxx"或"未分配"
            studentInfo.value.className = response.data.classId ? `班级ID: ${response.data.classId}` : '未分配'
          }
        } else {
          message.error(response.message || '获取个人信息失败')
        }
      } catch (error) {
        console.error('获取个人信息失败:', error)
        message.error('获取个人信息失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
    
    onMounted(() => {
      loadProfile()
    })
    
    return {
      loading,
      studentInfo
    }
  }
}
</script>

<style scoped>
.profile {
  padding: 0;
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.profile :deep(.ant-descriptions) {
  margin-top: 20px;
}

.profile :deep(.ant-descriptions-item-label) {
  font-weight: 500;
  width: 150px;
  background-color: var(--bg-secondary);
}

.profile :deep(.ant-descriptions-item-content) {
  transition: var(--transition-fast);
}

.profile :deep(.ant-descriptions-bordered .ant-descriptions-item-content) {
  padding: 12px 16px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .profile :deep(.ant-descriptions-item-label) {
    width: 120px;
  }
}

@media (max-width: 480px) {
  .profile :deep(.ant-descriptions) {
    margin-top: 12px;
  }
  
  .profile :deep(.ant-descriptions-item-label) {
    width: 100px;
    font-size: 12px;
  }
  
  .profile :deep(.ant-descriptions-item-content) {
    font-size: 12px;
  }
}
</style>
