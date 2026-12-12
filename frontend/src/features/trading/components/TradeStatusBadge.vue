 <script setup>
import { computed } from 'vue'

const props = defineProps({
    status: {
        type: String,
        required: true
    }
})

const statuses = {
    PENDING: {
        label: 'Pending',
        className: 'pending'
    },
    ACCEPTED: {
        label: 'Accepted',
        className: 'accepted'
    },
    REJECTED: {
        label: 'Rejected',
        className: 'rejected'
    },
    CANCELLED: {
        label: 'Cancelled',
        className: 'cancelled'
    },
    COMPLETED: {
        label: 'Completed',
        className: 'completed'
    }
}

const current = computed(() =>
    statuses[props.status] || {
        label: 'Unknown',
        className: 'cancelled'
    }
)
</script>

<template>
    <span
        class="trade-status"
        :class="current.className"
    >
        <span class="status-dot"></span>
        {{ $t('tradeLabels.' + current.label) }}
    </span>
</template>

<style scoped>
.trade-status {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    padding: 6px 12px;
    border-radius: 30px;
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
    background: #96621c15;
}

.accepted {
    color: var(--tx-info);
    background: #596f8515;
}

.rejected {
    color: var(--tx-danger);
    background: #b33f3f15;
}

.cancelled {
    color: var(--tx-text-muted);
    background: var(--tx-surface);
}

.completed {
    color: var(--tx-success);
    background: #4d704815;
}
</style>