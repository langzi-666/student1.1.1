<template>
  <div class="student-grades">
    <a-card>
      <template #title><h2>我的成绩</h2></template>
      <a-table :columns="columns" :data-source="gradeList" :loading="loading" :pagination="false" row-key="id" />
    </a-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getStudentGrades } from '@/api/grade'
import { useStore } from 'vuex'

export default {
  name: 'StudentGrades',
  setup() {
    const store = useStore()
    const loading = ref(false)
    const gradeList = ref([])
    const columns = [
      { title: '课程ID', dataIndex: 'courseId', key: 'courseId' },
      { title: '成绩', dataIndex: 'score', key: 'score' },
      { title: '考试类型', dataIndex: 'examType', key: 'examType' },
      { title: '考试日期', dataIndex: 'examDate', key: 'examDate' },
      { title: '备注', dataIndex: 'remark', key: 'remark' }
    ]
    const fetchData = async () => {
      loading.value = true
      try {
        // 这里需要从store或token中获取学生ID，暂时使用1作为示例
        const studentId = 1 // 实际应该从store或token中获取
        const res = await getStudentGrades(studentId)
        if (res.code === 200) {
          gradeList.value = res.data
        }
      } catch (error) {
        message.error('获取成绩列表失败')
      } finally {
        loading.value = false
      }
    }
    onMounted(() => { fetchData() })
    return { loading, gradeList, columns }
  }
}
</script>

<style scoped>
.student-grades { padding: 0; }
</style>

