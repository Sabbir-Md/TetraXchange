
<template>
  <div class="admin-data-table">

    <el-table
      v-loading="loading"
      :data="rows"
      row-key="id"
      style="width: 100%"
    >
      <el-table-column
        v-for="column in columns"
        :key="column.key"
        :prop="column.key"
        :label="column.label"
        :width="column.width"
        :min-width="column.minWidth || 110"
        :fixed="column.fixed"
        show-overflow-tooltip
      >
        <template #default="{ row }">

          <slot
            :name="column.key"
            :row="row"
            :value="row[column.key]"
          >
            {{ row[column.key] ?? '—' }}
          </slot>

        </template>
      </el-table-column>

      <template #empty>
        <AdminEmptyState />
      </template>

    </el-table>

    <div class="admin-pagination">

      <el-pagination
        background
        :current-page="page"
        :page-size="size"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @current-change="$emit('page-change', $event)"
        @size-change="$emit('size-change', $event)"
      />

    </div>

  </div>
</template>

<script setup>
import AdminEmptyState from './AdminEmptyState.vue'

defineProps({
  rows: {
    type: Array,
    default: () => []
  },

  columns: {
    type: Array,
    default: () => []
  },

  loading: {
    type: Boolean,
    default: false
  },

  page: {
    type: Number,
    default: 1
  },

  size: {
    type: Number,
    default: 20
  },

  total: {
    type: Number,
    default: 0
  }
})

defineEmits([
  'page-change',
  'size-change'
])
</script>
