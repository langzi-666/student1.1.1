<template>
  <div class="student-notices">
    <a-card>
      <template #title><h2>通知公告</h2></template>
      <a-list :data-source="noticeList" :loading="loading">
        <template #renderItem="{ item }">
          <a-list-item>
            <a-list-item-meta>
              <template #title>
                <a-tag :color="item.type === '紧急' ? 'red' : item.type === '重要' ? 'orange' : 'blue'">{{ item.type }}</a-tag>
                {{ item.title }}
              </template>
              <template #description>
                <div>{{ item.content }}</div>
                <div style="margin-top: 8px; color: #999; font-size: 12px;">
                  发布时间：{{ item.publishTime }}
                </div>
              </template>
            </a-list-item-meta>
          </a-list-item>
        </template>
      </a-list>
    </a-card>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getStudentNotices } from '@/api/notice'

export default {
  name: 'StudentNotices',
  setup() {
    const loading = ref(false)
    const noticeList = ref([])
    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getStudentNotices()
        if (res.code === 200) {
          noticeList.value = res.data
        }
      } catch (error) {
        message.error('获取通知列表失败')
      } finally {
        loading.value = false
      }
    }
    onMounted(() => { fetchData() })
    return { loading, noticeList }
  }
}
</script>

<style scoped>
.student-notices { padding: 0; }
</style>

