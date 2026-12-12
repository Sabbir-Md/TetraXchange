
<template>

  <div class="edit-profile">

    <!-- ========================================
         Back Navigation
    ========================================= -->

    <router-link
      :to="{ name: 'my-profile' }"
      class="back-link"
    >

      <ArrowLeft :size="16" />

      <span>Back to My Profile</span>

    </router-link>

    <!-- ========================================
         Page Heading
    ========================================= -->

    <div class="page-heading">

      <h2>Edit Profile</h2>

      <p>
        Update your personal information and
        marketplace identity.
      </p>

    </div>

    <!-- ========================================
         Error Notification
    ========================================= -->

    <el-alert
      v-if="accountStore.error"
      :title="accountStore.error"
      type="error"
      :closable="true"
      show-icon
      class="error-alert"
      @close="accountStore.clearError()"
    />

    <!-- ========================================
         Loading State
    ========================================= -->

    <el-skeleton
      v-if="accountStore.loading"
      :rows="8"
      animated
    />

    <!-- ========================================
         Profile Form
    ========================================= -->

    <ProfileForm
      v-else-if="accountStore.profile"
      :profile="accountStore.profile"
      :saving="accountStore.saving || usernameChanging"
      @save="saveProfile"
      @cancel="cancelEdit"
      @dirty-change="handleDirtyChange"
      @uploading-change="handleAvatarUploadingChange"
    />

    <!-- ========================================
         Empty or Failed Loading State
    ========================================= -->

    <el-result
      v-else
      icon="warning"
      title="Profile unavailable"
      sub-title="Please load your profile before editing."
    >

      <template #extra>

        <el-button
          type="primary"
          :disabled="operationInProgress"
          @click="accountStore.fetchProfile()"
        >

          Try Again

        </el-button>

      </template>

    </el-result>

    <!-- ========================================
         Account Identity / Username Management
    ========================================= -->

    <ChangeUsername
      v-if="accountStore.profile || usernameChanging"
      :disabled="
        isDirty ||
        accountStore.saving ||
        accountStore.loading ||
        avatarUploading
      "
      @busy-change="handleUsernameBusyChange"
      @updated="handleUsernameUpdated"
    />

    <!-- ========================================
         Avatar Upload Warning
    ========================================= -->

    <div
      v-if="avatarUploading"
      class="username-hint"
      role="status"
    >

      <LoaderCircle
        :size="16"
        class="loading-icon"
      />

      <span>
        Your profile picture is uploading.
        Please wait until the upload is complete
        before changing your username.
      </span>

    </div>

    <!-- ========================================
         Unsaved Profile Changes Warning
    ========================================= -->

    <div
      v-else-if="isDirty"
      class="username-hint"
      role="status"
    >

      <Info :size="16" />

      <span>
        Save or reset your profile changes before
        changing your username.
      </span>

    </div>

  </div>

</template>

<script setup>

import {
  ref,
  computed,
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

import {
  ArrowLeft,
  Info,
  LoaderCircle
} from 'lucide-vue-next'

import ProfileForm from '../components/ProfileForm.vue'

import ChangeUsername
  from '../components/ChangeUsername.vue'

import { useAccountStore }
  from '../stores/accountStore'

// ========================================
// Router and Stores
// ========================================

const router = useRouter()

const accountStore = useAccountStore()

// ========================================
// Page State
// ========================================

const isDirty = ref(false)

const usernameChanging = ref(false)

const avatarUploading = ref(false)

// ========================================
// Combined Operation State
// ========================================

const operationInProgress = computed(() =>

  accountStore.saving ||

  usernameChanging.value ||

  avatarUploading.value

)

// ========================================
// Track Unsaved Profile Changes
// ========================================

function handleDirtyChange(value) {

  isDirty.value = value

}

// ========================================
// Track Username Update Status
// ========================================

function handleUsernameBusyChange(value) {

  usernameChanging.value = value

}

// ========================================
// Track Avatar Upload Status
// ========================================

function handleAvatarUploadingChange(value) {

  avatarUploading.value = value

}

// ========================================
// Handle Successful Username Update
// ========================================

function handleUsernameUpdated() {

  // ChangeUsername.vue already refreshes
  // the authenticated user's profile.
  //
  // Username changes are managed separately
  // from the editable personal information.

  // Do not reset isDirty here.
  // ProfileForm remains responsible for
  // reporting unsaved profile changes.

}

// ========================================
// Save Profile
// ========================================

async function saveProfile(request) {

  // Prevent simultaneous profile updates,
  // username changes and image uploads.

  if (

    operationInProgress.value ||

    accountStore.loading

  ) {

    return

  }

  try {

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

  } catch (error) {

    ElMessage.error(
      error.message ||
      'Unable to update profile'
    )

  }

}

// ========================================
// Cancel Profile Editing
// ========================================

function cancelEdit() {

  if (operationInProgress.value) {

    ElMessage.warning(
      'Please wait until the current operation is complete'
    )

    return

  }

  // The route guard handles confirmation
  // when unsaved profile changes exist.

  router.push({
    name: 'my-profile'
  })

}

// ========================================
// Prevent Accidental Navigation
// ========================================

onBeforeRouteLeave(async () => {

  // Prevent navigation during an active upload.

  if (avatarUploading.value) {

    ElMessage.warning(
      'Please wait until your profile picture finishes uploading'
    )

    return false

  }

  // Prevent navigation during profile saving
  // or username modification.

  if (

    accountStore.saving ||

    usernameChanging.value

  ) {

    ElMessage.warning(
      'Please wait until your changes are saved'
    )

    return false

  }

  // Allow navigation when no unsaved changes exist.

  if (!isDirty.value) {

    return true

  }

  // Confirm before discarding unsaved changes.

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

    // Recheck in case an operation started
    // while the confirmation dialog was open.

    return !operationInProgress.value

  } catch {

    return false

  }

})

// ========================================
// Protect Against Browser Refresh or Closing
// ========================================

function handleBeforeUnload(event) {

  if (

    isDirty.value ||

    operationInProgress.value

  ) {

    event.preventDefault()

    event.returnValue = ''

  }

}

// ========================================
// Initialize Page
// ========================================

onMounted(() => {

  accountStore.fetchProfile()

  window.addEventListener(
    'beforeunload',
    handleBeforeUnload
  )

})

// ========================================
// Cleanup
// ========================================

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
   Username Editing and Upload Hints
========================================== */

.username-hint {

  display: flex;

  align-items: flex-start;

  gap: 10px;

  margin-top: 12px;

  padding: 14px 16px;

  background: var(--tx-surface-raised);

  border: 1px solid var(--tx-border);

  border-radius: var(--tx-radius-md);

  color: var(--tx-text-muted);

  font-size: 13px;

  line-height: 1.6;

}

.username-hint svg {

  flex-shrink: 0;

  margin-top: 2px;

  color: var(--tx-action);

}

.username-hint span {

  min-width: 0;

}

/* ==========================================
   Upload Loading Animation
========================================== */

.loading-icon {

  animation: profile-spin 1s linear infinite;

}

@keyframes profile-spin {

  from {

    transform: rotate(0deg);

  }

  to {

    transform: rotate(360deg);

  }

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

  .username-hint {

    padding: 12px;

    font-size: 12px;

  }

}

@media (max-width: 380px) {

  .page-heading h2 {

    font-size: 22px;

  }

  .username-hint {

    gap: 8px;

  }

}

/* ==========================================
   Reduced Motion Accessibility
========================================== */

@media (prefers-reduced-motion: reduce) {

  .loading-icon {

    animation: none;

  }

}

</style>
