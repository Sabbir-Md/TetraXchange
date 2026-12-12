
<template>
  <span class="status-badge" :class="status.toLowerCase()">
    <span class="status-dot"></span>
    {{ labels[status] ? $t('order.status.' + status.toLowerCase()) : status }}
  </span>
</template>

<script setup>
defineProps({
  status: {
    type: String,
    required: true
  }
})

const labels = {
  PENDING: 'Pending',
  PROCESSING: 'Processing',
  SHIPPED: 'Shipped',
  COMPLETED: 'Completed',
  CANCELLED: 'Cancelled'
}
</script>

<style scoped>
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: currentColor;
}

.pending {
  color: var(--tx-warning);
  background: #f5e8d1;
}

.processing {
  color: var(--tx-action);
  background: #f5e1d7;
}

.shipped {
  color: var(--tx-info);
  background: #e4ebf1;
}

.completed {
  color: var(--tx-success);
  background: #e5eddf;
}

.cancelled {
  color: var(--tx-danger);
  background: #f5dddd;
}
</style>