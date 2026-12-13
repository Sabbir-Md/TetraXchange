
<template>
  <div class="admin-orders-page">

    <AdminPageHeader
      :title="$t('admin.orders')"
      :description="$t('admin.management.ordersDescription')"
    >
      <template #actions>
        <el-button :loading="loading" @click="load">
          {{ $t('admin.refresh') }}
        </el-button>
      </template>
    </AdminPageHeader>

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
          v-model="filters.status"
          :placeholder="$t('admin.fields.status')"
          clearable
          @keyup.enter="search"
        />

        <el-button type="primary" @click="search">
          {{ $t('admin.search') }}
        </el-button>

        <el-button @click="reset">
          {{ $t('admin.reset') }}
        </el-button>

        <span class="admin-cod-label">
          <Truck :size="17" />
          {{ $t('admin.cod') }}
        </span>

      </div>

      <AdminDataTable
        :rows="rows"
        :columns="columns"
        :loading="loading"
        :page="page"
        :size="size"
        :total="total"
        @page-change="changePage"
        @size-change="changeSize"
      >

        <template #status="{ value }">
          <AdminStatusBadge :status="value" />
        </template>

        <template #totalPrice="{ value }">
          <span class="admin-price">
            {{ value == null ? '—' : $n(Number(value), 'currency') }}
          </span>
        </template>

        <template #actions="{ row }">
          <el-button
            link
            type="primary"
            @click="openDetail(row.id)"
          >
            {{ $t('admin.details') }}
          </el-button>
        </template>

      </AdminDataTable>

    </section>

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.management.orderDetails')"
      :record="detailRecord"
      :fields="detailFields"
      :loading="detailLoading"
    >

      <template #status="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #totalPrice="{ value }">
        {{ value == null ? '—' : $n(Number(value), 'currency') }}
      </template>

    </AdminDetailDialog>

  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { Truck } from 'lucide-vue-next'

import { adminManagementApi as api } from '../api/adminManagementApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'

const { t } = useI18n()

const {
  rows, total, page, size, loading, error, filters,
  detailOpen, detailLoading, detailRecord,
  load, search, reset, changePage, changeSize,
  openDetail
} = useManagementPage(
  {
    list: api.getOrders,
    detail: api.getOrder
  },
  {
    status: ''
  }
)

const columns = computed(() => [
  { key: 'id', label: 'ID', width: 80 },
  { key: 'productId', label: t('admin.fields.productId'), width: 110 },
  { key: 'buyerId', label: t('admin.fields.buyerId'), width: 100 },
  { key: 'sellerId', label: t('admin.fields.sellerId'), width: 100 },
  { key: 'totalPrice', label: t('admin.fields.totalPrice'), minWidth: 120 },
  { key: 'status', label: t('admin.fields.status'), minWidth: 130 },
  { key: 'createdAt', label: t('admin.fields.createdAt'), minWidth: 175 },
  { key: 'actions', label: t('admin.actions'), width: 100, fixed: 'right' }
])

const detailFields = computed(() => [
  ...columns.value.filter(column => column.key !== 'actions'),
  {
    key: 'tradeId',
    label: t('admin.fields.tradeId')
  },
  {
    key: 'updatedAt',
    label: t('admin.fields.updatedAt')
  }
])
</script>