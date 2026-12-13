
<template>
  <div class="admin-products-page">

    <AdminPageHeader
      :title="$t('admin.products')"
      :description="$t('admin.management.productsDescription')"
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
          v-model="filters.keyword"
          :placeholder="$t('admin.management.productSearch')"
          clearable
          @keyup.enter="search"
        >
          <template #prefix>
            <Search :size="16" />
          </template>
        </el-input>

        <el-input
          v-model="filters.category"
          :placeholder="$t('admin.fields.category')"
          clearable
          @keyup.enter="search"
        />

        <el-select
          v-model="filters.status"
          :placeholder="$t('admin.management.allStatuses')"
          clearable
        >
          <el-option
            :label="$t('admin.status.ACTIVE')"
            value="ACTIVE"
          />

          <el-option
            :label="$t('admin.status.RESTRICTED')"
            value="RESTRICTED"
          />
        </el-select>

        <el-button type="primary" @click="search">
          {{ $t('admin.search') }}
        </el-button>

        <el-button @click="reset">
          {{ $t('admin.reset') }}
        </el-button>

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

        <template #price="{ value }">
          <span class="admin-price">
            {{ value == null ? '—' : $n(Number(value), 'currency') }}
          </span>
        </template>

        <template #listingStatus="{ value }">
          <AdminStatusBadge :status="value" />
        </template>

        <template #actions="{ row }">

          <el-button
            link
            type="primary"
            @click="openDetail(row.id)"
          >
            {{ $t('admin.details') }}
          </el-button>

          <el-button
            v-if="row.listingStatus === 'ACTIVE'"
            link
            type="danger"
            :disabled="actionLoading"
            @click="restrict(row.id)"
          >
            {{ $t('admin.management.restrict') }}
          </el-button>

          <el-button
            v-else-if="row.listingStatus === 'RESTRICTED'"
            link
            type="success"
            :disabled="actionLoading"
            @click="restore(row.id)"
          >
            {{ $t('admin.management.restore') }}
          </el-button>

        </template>

      </AdminDataTable>

    </section>

    <AdminDetailDialog
      v-model="detailOpen"
      :title="$t('admin.management.productDetails')"
      :record="detailRecord"
      :fields="detailFields"
      :loading="detailLoading"
    >

      <template #listingStatus="{ value }">
        <AdminStatusBadge :status="value" />
      </template>

      <template #price="{ value }">
        {{ value == null ? '—' : $n(Number(value), 'currency') }}
      </template>

    </AdminDetailDialog>

  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { Search } from 'lucide-vue-next'

import { adminManagementApi as api } from '../api/adminManagementApi'
import { useManagementPage } from '../composables/useManagementPage'

import AdminPageHeader from '../components/AdminPageHeader.vue'
import AdminDataTable from '../components/AdminDataTable.vue'
import AdminDetailDialog from '../components/AdminDetailDialog.vue'
import AdminStatusBadge from '../components/AdminStatusBadge.vue'

const { t } = useI18n()

const {
  rows, total, page, size, loading, error, filters,
  detailOpen, detailLoading, detailRecord, actionLoading,
  load, search, reset, changePage, changeSize,
  openDetail, executeAction
} = useManagementPage(
  {
    list: api.getProducts,
    detail: api.getProduct
  },
  {
    keyword: '',
    category: '',
    status: ''
  }
)

const columns = computed(() => [
  { key: 'id', label: 'ID', width: 75 },
  { key: 'name', label: t('admin.fields.productName'), minWidth: 180 },
  { key: 'sellerId', label: t('admin.fields.sellerId'), width: 100 },
  { key: 'category', label: t('admin.fields.category'), minWidth: 130 },
  { key: 'price', label: t('admin.fields.price'), width: 115 },
  { key: 'stock', label: t('admin.fields.stock'), width: 90 },
  { key: 'listingStatus', label: t('admin.fields.status'), width: 125 },
  { key: 'actions', label: t('admin.actions'), width: 175, fixed: 'right' }
])

const detailFields = computed(() => [
  ...columns.value.filter(column => column.key !== 'actions'),
  {
    key: 'description',
    label: t('admin.fields.description')
  },
  {
    key: 'imageId',
    label: t('admin.fields.imageId')
  }
])

function restrict(id) {
  return executeAction(
    id,
    api.restrictProduct,
    t('admin.management.restrict')
  )
}

function restore(id) {
  return executeAction(
    id,
    api.restoreProduct,
    t('admin.management.restore')
  )
}
</script>