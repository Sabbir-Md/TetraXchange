
<template>
  <el-dialog align-center append-to-body
    :model-value="modelValue"
    :title="title"
    width="min(680px, 92vw)"
    destroy-on-close
    @update:model-value="$emit('update:modelValue', $event)"
  >

    <div v-loading="loading">

      <el-descriptions
        v-if="record"
        :column="1"
        border
      >
        <el-descriptions-item
          v-for="field in fields"
          :key="field.key"
          :label="field.label"
        >

          <slot
            :name="field.key"
            :value="record[field.key]"
            :record="record"
          >
            {{ record[field.key] ?? '—' }}
          </slot>

        </el-descriptions-item>
      </el-descriptions>

      <AdminEmptyState
        v-else-if="!loading"
      />

    </div>

    <template #footer>

      <slot name="actions" />

      <el-button
        @click="$emit('update:modelValue', false)"
      >
        {{ $t('admin.close') }}
      </el-button>

    </template>

  </el-dialog>
</template>

<script setup>
import AdminEmptyState from './AdminEmptyState.vue'

defineProps({
  modelValue: Boolean,

  title: {
    type: String,
    default: ''
  },

  record: {
    type: Object,
    default: null
  },

  fields: {
    type: Array,
    default: () => []
  },

  loading: Boolean
})

defineEmits(['update:modelValue'])
</script>
