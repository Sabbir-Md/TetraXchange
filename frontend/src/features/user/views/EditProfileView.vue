
<template>
  <div class="edit-profile">

    <!-- Back navigation -->
    <router-link
      :to="{ name: 'my-profile' }"
      class="back-link"
    >
      <ArrowLeft :size="16" />
      <span>Back to My Profile</span>
    </router-link>

    <!-- Page heading -->
    <div class="page-heading">

      <h2>Edit Profile</h2>

      <p>
        Update your personal information and marketplace identity.
      </p>

    </div>

    <!-- Error notification -->
    <el-alert
      v-if="accountStore.error"
      :title="accountStore.error"
      type="error"
      :closable="true"
      show-icon
      class="error-alert"
      @close="accountStore.clearError()"
    />

    <!-- Loading state -->
    <el-skeleton
      v-if="accountStore.loading"
      :rows="8"
      animated
    />

    <!-- Profile form -->
    <ProfileForm
      v-else-if="accountStore.profile"
      :profile="accountStore.profile"
      :saving="accountStore.saving"
      @save="saveProfile"
      @cancel="cancelEdit"
      @dirty-change="handleDirtyChange"
    />

    <!-- Empty or failed loading state -->
    <el-result
      v-else
      icon="warning"
      title="Profile unavailable"
      sub-title="Please load your profile before editing."
    >
      <template #extra>

        <el-button
          type="primary"
          @click="accountStore.fetchProfile()"
        >
          Try Again
        </el-button>

      </template>
    </el-result>

  </div>
</template>

<script setup>
import {
  ref,
  onMounted,
  onBeforeUnmount
} from 'vue'

import {
  useRouter,
  onBeforeRouteLeave
} from 'vue-router'

import {
  ElMessage,
  ElMessageBox
} from 'element-plus'

import { ArrowLeft } from 'lucide-vue-next'

import ProfileForm from '../components/ProfileForm.vue'
import { useAccountStore } from '../stores/accountStore'

const router = useRouter()
const accountStore = useAccountStore()

const isDirty = ref(false)

// Track unsaved changes
function handleDirtyChange(value) {
  isDirty.value = value
}

// Save profile
async function saveProfile(request) {

  if (accountStore.saving) return

  const success =
    await accountStore.updateProfile(request)

  if (success) {

    isDirty.value = false

    ElMessage.success(
      'Profile updated successfully'
    )

    await router.push({
      name: 'my-profile'
    })

  } else {

    ElMessage.error(
      accountStore.error ||
      'Unable to update profile'
    )

  }
}

// Cancel editing
function cancelEdit() {

  router.push({
    name: 'my-profile'
  })

}

// Prevent accidental navigation
onBeforeRouteLeave(async () => {

  if (accountStore.saving) {
    ElMessage.warning(
      'Please wait until your profile is saved'
    )

    return false
  }

  if (!isDirty.value) {
    return true
  }

  try {

    await ElMessageBox.confirm(
      'You have unsaved changes. Are you sure you want to leave this page?',
      'Unsaved Changes',
      {
        confirmButtonText: 'Discard Changes',
        cancelButtonText: 'Continue Editing',
        type: 'warning',
        distinguishCancelAndClose: true
      }
    )

    return true

  } catch {

    return false

  }
})

// Protect against browser refresh or closing
function handleBeforeUnload(event) {

  if (isDirty.value || accountStore.saving) {
    event.preventDefault()
    event.returnValue = ''
  }

}

// Initialize page
onMounted(() => {

  accountStore.fetchProfile()

  window.addEventListener(
    'beforeunload',
    handleBeforeUnload
  )

})

// Remove event listener
onBeforeUnmount(() => {

  window.removeEventListener(
    'beforeunload',
    handleBeforeUnload
  )

})
</script>

<style scoped>
/* ==========================================
   Edit Profile
   Warm Neutrals & Earthy
========================================== */

.edit-profile {
  width: 100%;
  min-width: 0;
  color: var(--tx-text-primary);
}

/* ==========================================
   Back Navigation
========================================== */

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 8px;

  color: var(--tx-action);
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;

  margin-bottom: 24px;

  transition: color var(--tx-transition);
}

.back-link:hover {
  color: var(--tx-action-hover);
}

.back-link:focus-visible {
  outline: 2px solid var(--tx-action);
  outline-offset: 4px;
  border-radius: var(--tx-radius-sm);
}

.back-link svg {
  flex-shrink: 0;
}

/* ==========================================
   Page Heading
========================================== */

.page-heading {
  margin-bottom: 24px;
}

.page-heading h2 {
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 28px;
  font-weight: 600;

  margin: 0 0 12px;
}

.page-heading p {
  color: var(--tx-text-muted);
  font-size: 14px;
  line-height: 1.6;

  margin: 0;
}

/* ==========================================
   Error Notification
========================================== */

.error-alert {
  margin-bottom: 24px;
  border-radius: var(--tx-radius-md);
}

/* ==========================================
   Loading State
========================================== */

:deep(.el-skeleton) {
  --el-skeleton-color: var(--tx-surface);
  --el-skeleton-to-color: var(--tx-surface-hover);

  padding: 28px;

  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-sm);
}

/* ==========================================
   Empty and Failed Loading States
========================================== */

:deep(.el-result) {
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-sm);

  padding: 40px 24px;
}

:deep(.el-result__title p) {
  color: var(--tx-text-primary);
  font-weight: 600;
}

:deep(.el-result__subtitle p) {
  color: var(--tx-text-muted);
  line-height: 1.6;
}

:deep(.el-result__icon .icon-warning) {
  color: var(--tx-warning);
}

/* ==========================================
   Responsive Design
========================================== */

@media (max-width: 600px) {

  .back-link {
    margin-bottom: 20px;
  }

  .page-heading {
    margin-bottom: 20px;
  }

  .page-heading h2 {
    font-size: 24px;
  }

  .page-heading p {
    font-size: 13px;
  }

  :deep(.el-skeleton) {
    padding: 20px;
  }

  :deep(.el-result) {
    padding: 28px 16px;
  }

}
</style>
