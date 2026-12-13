<template>
  <div class="admin-dashboard">

    <AdminPageHeader
      :title="$t('admin.dashboard')"
      :description="$t('admin.dashboardPage.description')"
    >
      <template #actions>
        <el-button
          :loading="admin.loading"
          @click="admin.fetchDashboard()"
        >
          <RefreshCw :size="16" style="margin-right: 8px" />
          {{ $t('admin.refresh') }}
        </el-button>
      </template>
    </AdminPageHeader>

    <section class="admin-welcome">

      <div class="admin-eyebrow">
        TetraXchange · {{ $t('admin.administration') }}
      </div>

      <h2>
        {{ $t('admin.dashboardPage.welcome', {
          name: auth.username || $t('admin.administrator')
        }) }}
      </h2>

      <p>
        {{ $t('admin.dashboardPage.welcomeDescription') }}
      </p>

    </section>

    <el-alert
      v-if="admin.error"
      class="admin-error"
      type="error"
      :title="admin.error"
      show-icon
      :closable="false"
    />

    <el-skeleton
      :loading="admin.loading && !admin.dashboard"
      animated
      :rows="8"
    >
      <template #default>

        <section class="admin-stat-grid">

          <AdminStatCard
            v-for="card in statCards"
            :key="card.label"
            :label="$t(card.label)"
            :value="card.value"
            :icon="card.icon"
          />

        </section>

        <section class="admin-panel">
          <router-link :to="{ name: 'admin-auctions' }">
            {{ $i18n.locale === 'zh-CN' ? '待审核拍卖申请' : 'Pending auction requests' }}:
            <strong>{{ metric('auctionRequests', 'pendingRequests') ?? '—' }}</strong>
          </router-link>
        </section>
        <div class="admin-two-column">

          <section class="admin-panel">

            <h2>
              {{ $t('admin.dashboardPage.accountOverview') }}
            </h2>

            <template v-if="sectionAvailable('accounts')">

              <div
                v-for="item in accountMetrics"
                :key="item.key"
                class="admin-chart-row"
              >
                <div class="admin-chart-label">

                  <span>{{ $t(item.label) }}</span>

                  <strong>
                    {{ metric('accounts', item.key) ?? '—' }}
                  </strong>

                </div>

                <el-progress
                  v-if="metric('accounts', item.key) != null"
                  :percentage="accountPercentage(item.key)"
                  :show-text="false"
                  :stroke-width="8"
                />
              </div>

            </template>

            <AdminEmptyState
              v-else
              :title="$t('admin.unavailable')"
            />

          </section>

          <section class="admin-panel">

            <h2>{{ $t('admin.services') }}</h2>

            <template v-if="sectionAvailable('services')">

              <div
                v-for="service in serviceList.slice(0, 6)"
                :key="service.serviceName || service.name"
                class="admin-metric-row"
              >
                <span>
                  {{ service.serviceName || service.name }}
                </span>

                <AdminStatusBadge
                  :status="service.status"
                />
              </div>

              <router-link
                :to="{ name: 'admin-services' }"
                style="display: inline-block; margin-top: 16px"
              >
                {{ $t('admin.dashboardPage.viewServices') }}
              </router-link>

            </template>

            <AdminEmptyState
              v-else
              :title="$t('admin.unavailable')"
            />

          </section>

        </div>

        <div class="admin-two-column">

          <section class="admin-panel">

            <h2>
              {{ $t('admin.dashboardPage.orderOverview') }}
            </h2>

            <template v-if="sectionAvailable('orders')">

              <div
                v-for="item in orderStatuses"
                :key="item.status"
                class="admin-metric-row"
              >
                <AdminStatusBadge
                  :status="item.status"
                />

                <strong>{{ item.count }}</strong>
              </div>

              <AdminEmptyState
                v-if="!orderStatuses.length"
              />

            </template>

            <AdminEmptyState
              v-else
              :title="$t('admin.unavailable')"
            />

          </section>

          <section class="admin-panel">

            <h2>
              {{ $t('admin.dashboardPage.moderationOverview') }}
            </h2>

            <div
              v-for="item in moderationMetrics"
              :key="item.label"
              class="admin-metric-row"
            >
              <span>{{ $t(item.label) }}</span>
              <strong>{{ item.value ?? '—' }}</strong>
            </div>

          </section>

        </div>

        <section class="admin-stat-grid">

          <AdminStatCard
            :label="$t('admin.dashboardPage.openDisputes')"
            :value="metric('disputes', 'openDisputes')"
            :icon="Scale"
          />

          <AdminStatCard
            :label="$t('admin.dashboardPage.publishedAnnouncements')"
            :value="metric('announcements', 'publishedAnnouncements')"
            :icon="Megaphone"
          />

          <AdminStatCard
            :label="$t('admin.dashboardPage.registeredServices')"
            :value="registeredServices"
            :icon="Server"
          />

          <AdminStatCard
            :label="$t('admin.dashboardPage.availableServices')"
            :value="availableServices"
            :icon="Activity"
          />

        </section>

        <el-alert
          v-if="admin.dashboard?.partial"
          type="info"
          :title="$t('admin.dashboardPage.partialData')"
          :closable="false"
          show-icon
        />

        <p
          v-if="admin.lastUpdated"
          class="admin-stat-description"
          style="margin-top: 16px"
        >
          {{ $t('admin.lastUpdated') }}:
          {{ $d(new Date(admin.lastUpdated), 'long') }}
        </p>

      </template>
    </el-skeleton>

  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'

import {
  Users,
  Package,
  ShoppingCart,
  Gavel,
  Scale,
  Megaphone,
  Server,
  Activity,
  RefreshCw
} from 'lucide-vue-next'

import { useAdminStore } from '../stores/adminStore'
import { useAuthStore } from '@/features/auth/stores/authStore'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminStatCard from '../components/AdminStatCard.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'
import AdminEmptyState from '../components/AdminEmptyState.vue'

const admin = useAdminStore()
const auth = useAuthStore()

function sectionAvailable(section) {

  return admin.dashboard?.[section]?.available === true
}

function metric(section, key) {

  if (!sectionAvailable(section)) return null

  return admin.dashboard[section]?.data?.[key] ?? null
}

const statCards = computed(() => [
  {
    label: 'admin.dashboardPage.totalAccounts',
    value: metric('accounts', 'totalAccounts'),
    icon: Users
  },
  {
    label: 'admin.dashboardPage.activeProducts',
    value: metric('products', 'activeProducts'),
    icon: Package
  },
  {
    label: 'admin.dashboardPage.totalOrders',
    value: metric('orders', 'totalOrders'),
    icon: ShoppingCart
  },
  {
    label: 'admin.dashboardPage.totalAuctions',
    value: metric('auctions', 'totalAuctions'),
    icon: Gavel
  }
])

const accountMetrics = [
  {
    key: 'activeAccounts',
    label: 'admin.dashboardPage.activeAccounts'
  },
  {
    key: 'suspendedAccounts',
    label: 'admin.dashboardPage.suspendedAccounts'
  },
  {
    key: 'buyers',
    label: 'admin.dashboardPage.buyers'
  },
  {
    key: 'sellers',
    label: 'admin.dashboardPage.sellers'
  }
]

function accountPercentage(key) {

  const total = Number(
    metric('accounts', 'totalAccounts')
  )

  const count = Number(
    metric('accounts', key)
  )

  if (!total || !Number.isFinite(count)) return 0

  return Math.max(
    0,
    Math.min(100, Math.round(count / total * 100))
  )
}

const serviceList = computed(() => {

  const data = admin.dashboard?.services?.data

  return Array.isArray(data) ? data.map(service => ({ ...service, status: service.availabilityStatus ?? service.status })) : []
})

const registeredServices = computed(() => {

  if (!sectionAvailable('services')) return null

  if (serviceList.value.some(
    service => service.status === 'DISCOVERY_UNAVAILABLE'
  )) return null

  return serviceList.value.filter(service =>
    [
      'AVAILABLE',
      'PARTIALLY_AVAILABLE',
      'REGISTERED_UNHEALTHY'
    ].includes(service.status)
  ).length
})

const availableServices = computed(() => {

  if (!sectionAvailable('services')) return null

  if (serviceList.value.some(
    service => service.status === 'DISCOVERY_UNAVAILABLE'
  )) return null

  return serviceList.value.filter(
    service => service.status === 'AVAILABLE'
  ).length
})

const orderStatuses = computed(() => {

  const data = metric('orders', 'byStatus')

  if (Array.isArray(data)) {

    return data.map(item => ({
      status: item.status || item.STATUS,
      count: item.count ?? item.total ?? item.COUNT ?? '—'
    }))
  }

  if (data && typeof data === 'object') {

    return Object.entries(data).map(([status, count]) => ({
      status,
      count
    }))
  }

  return []
})

const moderationMetrics = computed(() => [
  {
    label: 'admin.dashboardPage.pendingReports',
    value: metric('moderation', 'pending')
  },
  {
    label: 'admin.dashboardPage.underReview',
    value: metric('moderation', 'underReview')
  },
  {
    label: 'admin.dashboardPage.resolved',
    value: metric('moderation', 'resolved')
  }
])

onMounted(() => {
  admin.fetchDashboard()
})
</script>
