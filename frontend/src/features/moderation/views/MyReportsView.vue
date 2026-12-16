<template>
  <section class="my-reports">
    <header class="reports-header">
      <div>
        <h1>{{ copy.title }}</h1>
        <p>{{ copy.subtitle }}</p>
      </div>
      <el-button :loading="loading" @click="load">{{ copy.refresh }}</el-button>
    </header>

    <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon />
    <div v-loading="loading" class="report-list" :aria-busy="loading">
      <el-empty v-if="!loading && !error && !records.length" :description="copy.empty" />
      <article v-for="report in records" :key="report.id" class="report-card">
        <div class="report-top">
          <div>
            <small>{{ copy.report }} #{{ report.id }} · {{ formatDate(report.createdAt) }}</small>
            <h3>{{ label(report.targetType) }} #{{ report.targetId }} · {{ label(report.category) }}</h3>
          </div>
          <el-tag :type="statusType(report.status)" effect="light">{{ label(report.status) }}</el-tag>
        </div>
        <p class="report-description">{{ report.description }}</p>
        <div class="decision-block">
          <strong>{{ copy.decision }}</strong>
          <p>{{ report.resolution || (['RESOLVED','DISMISSED'].includes(report.status) ? copy.noDecision : copy.awaiting) }}</p>
          <small v-if="['RESOLVED','DISMISSED'].includes(report.status)">{{ copy.updated }} {{ formatDate(report.updatedAt) }}</small>
        </div>
      </article>
    </div>
    <el-pagination v-if="total > pageSize" v-model:current-page="page" :page-size="pageSize" :total="total" layout="prev, pager, next" @current-change="load" />
  </section>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/features/auth/stores/authStore'
import { moderationApi } from '../api/moderationApi'

const auth = useAuthStore()
const { locale } = useI18n()
const chinese = computed(() => locale.value.startsWith('zh'))
const copy = computed(() => chinese.value ? {
  title: '我的举报', subtitle: '查看您提交的举报及审核结果。', refresh: '刷新', empty: '暂无举报',
  report: '举报', decision: '审核结果', awaiting: '管理员尚未完成审核。', noDecision: '此举报已关闭。', updated: '更新时间'
} : {
  title: 'My Reports', subtitle: 'Track the reports you submitted and their moderation outcomes.', refresh: 'Refresh', empty: 'You have not submitted any reports.',
  report: 'Report', decision: 'Moderation decision', awaiting: 'A moderator has not completed the review yet.', noDecision: 'This report is closed.', updated: 'Updated'
})
const labels = {
  PENDING: ['Pending','待审核'], UNDER_REVIEW: ['Under review','审核中'], RESOLVED: ['Resolved','已处理'], DISMISSED: ['Dismissed','已驳回'],
  USER: ['User','用户'], PRODUCT: ['Product','商品'], REVIEW: ['Review','评价'], ACTIVITY: ['Activity','活动'],
  SCAM: ['Scam','诈骗'], PROHIBITED_ITEM: ['Prohibited item','违禁商品'], MISLEADING_LISTING: ['Misleading listing','误导性商品信息'],
  HARASSMENT: ['Harassment','骚扰'], SPAM: ['Spam','垃圾信息'], INAPPROPRIATE_CONTENT: ['Inappropriate content','不当内容'], OTHER: ['Other','其他']
}
const label = value => labels[value]?.[chinese.value ? 1 : 0] || value || '—'
const statusType = value => ({ PENDING: 'warning', UNDER_REVIEW: 'info', RESOLVED: 'success', DISMISSED: 'info' }[value] || 'info')
const formatDate = value => value ? String(value).replace('T', ' ').slice(0, 19) : '—'
const records = ref([]), total = ref(0), page = ref(1), pageSize = 20, loading = ref(false), error = ref('')
let active = true, request = 0
async function load() {
  if (!active || !auth.isAuthenticated) return
  const version = ++request, session = auth.sessionVersion
  const current = () => active && version === request && session === auth.sessionVersion
  loading.value = true
  error.value = ''
  try {
    const data = await moderationApi.getMyReports(page.value, pageSize)
    if (!current()) return
    records.value = Array.isArray(data?.records) ? data.records : []
    total.value = Number(data?.total) || 0
  } catch (err) {
    if (current()) { records.value = []; total.value = 0; error.value = err.message }
  } finally { if (current()) loading.value = false }
}
watch(() => auth.sessionVersion, () => { records.value = []; total.value = 0; page.value = 1; request++; loading.value = false; load() })
onMounted(load)
onBeforeUnmount(() => { active = false; request++ })
</script>

<style scoped>
.my-reports { min-width: 0; color: var(--tx-text); }
.reports-header, .report-top { display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; flex-wrap: wrap; }
.reports-header { margin-bottom: 20px; }
.reports-header h1 { margin: 0 0 6px; }
.reports-header p, small { color: var(--tx-text-muted); }
.report-list { min-height: 120px; display: grid; gap: 14px; margin: 12px 0 20px; }
.report-card { background: var(--tx-surface-white); border: 1px solid var(--tx-border); border-radius: var(--tx-radius-lg); padding: 20px; min-width: 0; }
.report-card h3 { margin: 7px 0 0; overflow-wrap: anywhere; }
.report-description, .decision-block p { white-space: pre-wrap; overflow-wrap: anywhere; line-height: 1.6; margin: 12px 0; }
.decision-block { border-top: 1px solid var(--tx-border); padding-top: 14px; }
.decision-block p { margin: 6px 0; }
</style>
