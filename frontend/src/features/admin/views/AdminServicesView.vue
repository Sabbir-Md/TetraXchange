
<template>
  <div class="admin-services-page">

    <AdminPageHeader
      :title="$t('admin.services')"
      :description="$t('admin.servicesPage.description')"
    >
      <template #actions>

        <el-button
          type="primary"
          :loading="loading"
          @click="loadServices"
        >
          <RefreshCw :size="16" class="admin-button-icon" />
          {{ $t('admin.servicesPage.refreshHealth') }}
        </el-button>

      </template>
    </AdminPageHeader>

    <section class="admin-stat-grid">

      <AdminStatCard
        :label="$t('admin.servicesPage.totalServices')"
        :value="hasData ? services.length : null"
        :icon="Layers"
      />

      <AdminStatCard
        :label="$t('admin.servicesPage.registeredServices')"
        :value="hasData && !discoveryUnavailable ? registeredServices : null"
        :icon="Server"
      />

      <AdminStatCard
        :label="$t('admin.servicesPage.availableServices')"
        :value="hasData && !discoveryUnavailable ? availableServices : null"
        :icon="Activity"
      />

      <AdminStatCard
        :label="$t('admin.servicesPage.unavailableServices')"
        :value="hasData && !discoveryUnavailable ? unavailableServices : null"
        :icon="AlertTriangle"
      />

    </section>

    <el-alert
      class="admin-form-notice"
      type="info"
      :title="$t('admin.servicesPage.healthNotice')"
      :closable="false"
      show-icon
    />

    <el-alert
      v-if="discoveryUnavailable"
      class="admin-form-notice"
      type="warning"
      :title="$t('admin.servicesPage.discoveryNotice')"
      :closable="false"
      show-icon
    />

    <el-alert
      v-if="error"
      class="admin-error"
      type="error"
      :title="error"
      :closable="false"
      show-icon
    />

    <section class="admin-panel">

      <div class="admin-toolbar">

        <el-input
          v-model="keyword"
          :placeholder="$t('admin.servicesPage.serviceName')"
          clearable
        >
          <template #prefix>
            <Search :size="16" />
          </template>
        </el-input>

        <el-select
          v-model="statusFilter"
          :placeholder="$t('admin.management.allStatuses')"
          clearable
        >
          <el-option
            v-for="status in statuses"
            :key="status"
            :label="$t(`admin.status.${status}`)"
            :value="status"
          />
        </el-select>

        <span class="admin-service-timestamp">
          {{ $t('admin.lastUpdated') }}:
          {{ formatDate(lastUpdated) }}
        </span>

      </div>

      <el-table
        v-loading="loading"
        :data="filteredServices"
        row-key="serviceName"
        style="width: 100%"
      >

        <el-table-column
          :label="$t('admin.servicesPage.serviceName')"
          min-width="190"
        >
          <template #default="{ row }">

            <div class="admin-service-name">
              <Server :size="17" />
              <span>{{ row.serviceName }}</span>
            </div>

          </template>
        </el-table-column>

        <el-table-column
          :label="$t('admin.servicesPage.registeredInstances')"
          min-width="135"
        >
          <template #default="{ row }">
            {{ row.registeredCount ?? '—' }}
          </template>
        </el-table-column>

        <el-table-column
          :label="$t('admin.servicesPage.healthyInstances')"
          min-width="135"
        >
          <template #default="{ row }">
            {{ row.healthyCount ?? '—' }}
          </template>
        </el-table-column>

        <el-table-column
          :label="$t('admin.servicesPage.healthStatus')"
          min-width="180"
        >
          <template #default="{ row }">
            <AdminStatusBadge :status="row.status" />
          </template>
        </el-table-column>

        <el-table-column
          :label="$t('admin.servicesPage.lastChecked')"
          min-width="180"
        >
          <template #default="{ row }">
            {{ formatDate(row.checkedAt) }}
          </template>
        </el-table-column>

        <el-table-column
          :label="$t('admin.actions')"
          width="100"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="inspectService(row)"
            >
              {{ $t('admin.details') }}
            </el-button>
          </template>
        </el-table-column>

        <template #empty>
          <AdminEmptyState />
        </template>

      </el-table>

    </section>

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.servicesPage.serviceDetails')"
      :record="selectedService"
      :fields="detailFields"
    >

      <template #status="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #checkedAt="{ value }">
        {{ formatDate(value) }}
      </template>

    </AdminDetailDialog>

  </div>
</template>

<script setup>
import {
  ref,
  computed,
  onMounted,
  onBeforeUnmount
} from 'vue'

import { useI18n } from 'vue-i18n'

import {
  Layers,
  Server,
  Activity,
  AlertTriangle,
  RefreshCw,
  Search
} from 'lucide-vue-next'

import adminApi from '../api/adminApi'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminStatCard from '../components/AdminStatCard.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const { t, locale } = useI18n()

const services = ref([])
const loading = ref(false)
const error = ref('')
const hasData = ref(false)

const keyword = ref('')
const statusFilter = ref('')
const lastUpdated = ref(null)

const detailOpen = ref(false)
const selectedService = ref(null)

let requestVersion = 0

const statuses = [
  'AVAILABLE',
  'PARTIALLY_AVAILABLE',
  'REGISTERED_UNHEALTHY',
  'NOT_REGISTERED',
  'DISCOVERY_UNAVAILABLE'
]

const discoveryUnavailable = computed(() =>
  services.value.some(
    service => service.status === 'DISCOVERY_UNAVAILABLE'
  )
)

const registeredServices = computed(() =>
  services.value.filter(
    service => Number(service.registeredCount) > 0
  ).length
)

const availableServices = computed(() =>
  services.value.filter(service =>
    [
      'AVAILABLE',
      'PARTIALLY_AVAILABLE'
    ].includes(service.status)
  ).length
)

const unavailableServices = computed(() =>
  services.value.filter(service =>
    [
      'NOT_REGISTERED',
      'REGISTERED_UNHEALTHY'
    ].includes(service.status)
  ).length
)

const filteredServices = computed(() => {

  const search = keyword.value.trim().toLowerCase()

  return services.value.filter(service => {

    const matchesKeyword =
      !search ||
      service.serviceName.toLowerCase().includes(search)

    const matchesStatus =
      !statusFilter.value ||
      service.status === statusFilter.value

    return matchesKeyword && matchesStatus
  })
})

const detailFields = computed(() => [
  {
    key: 'serviceName',
    label: t('admin.servicesPage.serviceName')
  },
  {
    key: 'registeredCount',
    label: t('admin.servicesPage.registeredInstances')
  },
  {
    key: 'healthyCount',
    label: t('admin.servicesPage.healthyInstances')
  },
  {
    key: 'status',
    label: t('admin.servicesPage.healthStatus')
  },
  {
    key: 'checkedAt',
    label: t('admin.servicesPage.lastChecked')
  },
  {
    key: 'description',
    label: t('admin.servicesPage.descriptionLabel')
  }
])


function normalizeService(service) {

  const status =
    service.availabilityStatus ??
    service.status ??
    'UNKNOWN'

  const unknown =
    status === 'DISCOVERY_UNAVAILABLE'

  return {

    serviceName: String(
      service.serviceName ??
      service.name ??
      '—'
    ),

    registeredCount: unknown
      ? null
      : service.registeredInstanceCount ??
        service.registeredCount ??
        service.registeredInstances ??
        null,

    healthyCount: unknown
      ? null
      : service.healthyInstanceCount ??
        service.healthyCount ??
        service.healthyInstances ??
        null,

    status,

    checkedAt:
      service.lastCheckedAt ??
      service.checkedAt ??
      service.lastChecked ??
      service.timestamp ??
      null,

    description:
      service.probeNote ??
      service.description ??
      service.message ??
      '—'
  }
}

async function loadServices() {

  const version = ++requestVersion

  loading.value = true
  error.value = ''

  try {

    const result = await adminApi.services()

    if (version !== requestVersion) return

    if (!Array.isArray(result)) {
      throw new Error(t('admin.requestFailed'))
    }

    services.value = result.map(normalizeService)

    hasData.value = true
    lastUpdated.value = new Date().toISOString()

  } catch (err) {

    if (version !== requestVersion) return

    services.value = []
    hasData.value = false
    lastUpdated.value = null

    error.value =
      err.message || t('admin.requestFailed')

  } finally {

    if (version === requestVersion) {
      loading.value = false
    }
  }
}

function inspectService(service) {

  selectedService.value = service
  detailOpen.value = true
}

function formatDate(value) {

  if (!value) return '—'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return String(value)
  }

  return new Intl.DateTimeFormat(locale.value, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  }).format(date)
}

onMounted(loadServices)

onBeforeUnmount(() => {
  requestVersion++
})
</script>