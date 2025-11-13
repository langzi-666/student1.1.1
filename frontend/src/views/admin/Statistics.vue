<template>
  <div class="statistics">
    <a-card>
      <template #title><h2>数据统计</h2></template>
      <a-spin :spinning="loading">
        <a-row :gutter="16">
          <a-col :span="6">
            <a-card>
              <a-statistic title="学生总数" :value="statistics.studentCount || 0" />
            </a-card>
          </a-col>
          <a-col :span="6">
            <a-card>
              <a-statistic title="班级总数" :value="statistics.classCount || 0" />
            </a-card>
          </a-col>
          <a-col :span="6">
            <a-card>
              <a-statistic title="课程总数" :value="statistics.courseCount || 0" />
            </a-card>
          </a-col>
          <a-col :span="6">
            <a-card>
              <a-statistic title="通知总数" :value="statistics.noticeCount || 0" />
            </a-card>
          </a-col>
        </a-row>
      </a-spin>
    </a-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getStatistics } from '@/api/statistics'

export default {
  name: 'Statistics',
  setup() {
    const loading = ref(false)
    const statistics = reactive({ studentCount: 0, classCount: 0, courseCount: 0, noticeCount: 0 })
    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getStatistics()
        if (res.code === 200) {
          Object.assign(statistics, res.data)
        }
      } catch (error) {
        message.error('获取统计数据失败')
      } finally {
        loading.value = false
      }
    }
    onMounted(() => { fetchData() })
    return { loading, statistics }
  }
}
</script>

<style scoped>
.statistics { padding: 0; }
</style>

