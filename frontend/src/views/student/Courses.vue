<template>
  <div class="student-courses">
    <a-card>
      <template #title><h2>课程列表</h2></template>
      <a-table :columns="columns" :data-source="courseList" :loading="loading" :pagination="false" row-key="id" />
    </a-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getStudentCourses } from '@/api/course'

export default {
  name: 'StudentCourses',
  setup() {
    const loading = ref(false)
    const courseList = ref([])
    const columns = [
      { title: '课程编号', dataIndex: 'courseNo', key: 'courseNo' },
      { title: '课程名称', dataIndex: 'courseName', key: 'courseName' },
      { title: '授课教师', dataIndex: 'teacher', key: 'teacher' },
      { title: '学分', dataIndex: 'credit', key: 'credit' },
      { title: '学时', dataIndex: 'classHours', key: 'classHours' },
      { title: '学期', dataIndex: 'semester', key: 'semester' }
    ]
    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getStudentCourses()
        if (res.code === 200) {
          courseList.value = res.data
        }
      } catch (error) {
        message.error('获取课程列表失败')
      } finally {
        loading.value = false
      }
    }
    onMounted(() => { fetchData() })
    return { loading, courseList, columns }
  }
}
</script>

<style scoped>
.student-courses { padding: 0; }
</style>

