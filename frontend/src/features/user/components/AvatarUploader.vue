
<template>

  <div class="avatar-uploader">

    <!-- Avatar preview -->
    <div class="avatar-preview">

      <UserAvatar
        :user="previewUser"
        :size="96"
      />

      <div class="avatar-information">

        <h3>{{ $t('batchProfile.s60') }}</h3>

        <p>
          {{ $t('batchProfile.s61') }}
        </p>

        <span>
          {{ $t('batchProfile.s62') }}
        </span>

      </div>

    </div>

    <!-- Hidden file input -->
    <input
      ref="fileInput"
      type="file"
      accept="image/jpeg,image/png"
      class="hidden-input"
      :disabled="disabled || uploading"
      @change="handleFileChange"
    />

    <!-- Upload area -->
    <div
      class="upload-area"
      :class="{
        'is-dragging': dragging,
        'is-disabled': disabled || uploading
      }"
      :aria-busy="uploading"
      @dragover.prevent="handleDragOver"
      @dragleave.prevent="dragging = false"
      @drop.prevent="handleDrop"
    >

      <CloudUpload
        :size="34"
        class="upload-icon"
      />

      <template v-if="uploading">

        <h4>{{ $t('batchProfile.s63') }}</h4>

        <el-progress
          :percentage="100"
          :indeterminate="true"
          :show-text="false"
          :duration="2"
          class="upload-progress"
        />

        <p>{{ $t('batchProfile.s64') }}</p>

      </template>

      <template v-else>

        <h4>
          {{ $t('batchProfile.s65') }}
        </h4>

        <p>
          {{ $t('batchProfile.s66') }}
        </p>

        <el-button
          type="primary"
          native-type="button"
          :disabled="disabled"
          @click="chooseFile"
        >

          <Upload :size="16" />

          <span>
            {{ modelValue ? 'Replace Photo' : 'Choose Photo' }}
          </span>

        </el-button>

      </template>

    </div>

    <!-- Upload error -->
    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      class="upload-error"
      @close="error = ''"
    />

    <!-- External URL separator -->
    <div class="upload-divider">

      <span>{{ $t('batchProfile.s67') }}</span>

    </div>

    <!-- External image URL -->
    <el-form-item
      :label="$t('batchProfile.s70')"
      prop="avatarUrl"
    >

      <el-input
        :model-value="modelValue"
        placeholder="https://example.com/avatar.jpg"
        maxlength="2048"
        :disabled="disabled || uploading"
        clearable
        @update:model-value="updateUrl"
      >

        <template #prefix>

          <Link :size="16" />

        </template>

      </el-input>

    </el-form-item>

    <!-- Remove picture -->
    <div
      v-if="modelValue"
      class="avatar-actions"
    >

      <el-button
        type="danger"
        text
        native-type="button"
        :disabled="disabled || uploading"
        @click="removeAvatar"
      >

        <Trash2 :size="16" />

        {{ $t('batchProfile.s68') }}

      </el-button>

    </div>

    <!-- Save reminder -->
    <div class="save-note">

      <Info :size="16" />

      <span>
        {{ $t('batchProfile.s69') }}
      </span>

    </div>

  </div>

</template>

<script setup>

import {
  ref,
  computed,
  onBeforeUnmount
} from 'vue'

import {
  CloudUpload,
  Upload,
  Trash2,
  Link,
  Info
} from 'lucide-vue-next'

import { ElMessage } from 'element-plus'

import UserAvatar from './UserAvatar.vue'

import { mediaApi }
  from '@/features/media/api/mediaApi'

import { useAuthStore }
  from '@/features/auth/stores/authStore'

// ========================================
// Component Properties
// ========================================

const props = defineProps({

  modelValue: {
    type: String,
    default: ''
  },

  user: {
    type: Object,
    default: () => ({})
  },

  disabled: {
    type: Boolean,
    default: false
  }

})

const emit = defineEmits([

  'update:modelValue',

  'uploading-change'

])

// ========================================
// Component State
// ========================================

const authStore = useAuthStore()

const fileInput = ref(null)

const uploading = ref(false)

const dragging = ref(false)

const error = ref('')

let disposed = false

// ========================================
// Avatar URL Validation
// ========================================

const MEDIA_AVATAR_PATTERN =
  /^\/api\/media\/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\.(jpg|png)$/

function validAvatar(value) {

  if (!value || !value.trim()) {
    return true
  }

  const address = value.trim()

  if (address.length > 2048) {
    return false
  }

  // Accept uploaded TetraXchange images.

  if (MEDIA_AVATAR_PATTERN.test(address)) {
    return true
  }

  // Accept valid external HTTP/HTTPS images.

  try {

    const url = new URL(address)

    return (

      /^https?:\/\//i.test(address) &&

      (
        url.protocol === 'http:' ||
        url.protocol === 'https:'
      ) &&

      Boolean(url.hostname) &&

      !url.username &&

      !url.password

    )

  } catch {

    return false

  }

}

// ========================================
// Live Avatar Preview
// ========================================

const previewUser = computed(() => ({

  ...props.user,

  avatarUrl: validAvatar(props.modelValue)

    ? props.modelValue.trim()

    : null

}))

// ========================================
// File Selection
// ========================================

function chooseFile() {

  if (props.disabled || uploading.value) {
    return
  }

  fileInput.value?.click()

}

function handleFileChange(event) {

  const file = event.target.files?.[0]

  // Allow the same file to be selected again.

  event.target.value = ''

  if (!file) return

  uploadAvatar(file)

}

// ========================================
// Drag and Drop
// ========================================

function handleDragOver() {

  if (props.disabled || uploading.value) {
    return
  }

  dragging.value = true

}

function handleDrop(event) {

  dragging.value = false

  if (props.disabled || uploading.value) {
    return
  }

  const file = event.dataTransfer?.files?.[0]

  if (!file) return

  uploadAvatar(file)

}

// ========================================
// Upload State
// ========================================

function setUploading(value) {

  uploading.value = value

  emit('uploading-change', value)

}

// ========================================
// Upload Profile Picture
// ========================================

async function uploadAvatar(file) {

  if (
    disposed ||
    props.disabled ||
    uploading.value
  ) {

    return

  }

  error.value = ''

  if (!authStore.isAuthenticated) {

    error.value = 'Please sign in first'

    return

  }

  const sessionVersion =
    authStore.sessionVersion

  const isCurrent = () =>

    !disposed &&

    authStore.isAuthenticated &&

    sessionVersion === authStore.sessionVersion

  try {

    // Reuse existing media validation.

    mediaApi.validateImage(file)

    setUploading(true)

    // Upload through service-media.

    const result =
      await mediaApi.uploadImage(file)

    if (!isCurrent()) return

    // Convert the image ID into a gateway URL.

    const avatarUrl =
      mediaApi.getImageUrl(result.id)

    if (!avatarUrl) {

      throw new Error(
        'Invalid uploaded image URL'
      )

    }

    // Update the parent profile form.

    emit('update:modelValue', avatarUrl)

    ElMessage.success(
      'Photo uploaded. Save your changes to update your profile.'
    )

  } catch (exception) {

    if (!isCurrent()) return

    error.value =
      exception.message ||
      'Unable to upload profile picture'

  } finally {

    if (!disposed) {

      setUploading(false)

    }

  }

}

// ========================================
// External Image URL
// ========================================

function updateUrl(value) {

  if (props.disabled || uploading.value) {
    return
  }

  error.value = ''

  emit('update:modelValue', value || '')

}

// ========================================
// Remove Avatar
// ========================================

function removeAvatar() {

  if (props.disabled || uploading.value) {
    return
  }

  error.value = ''

  emit('update:modelValue', '')

}

// ========================================
// Cleanup
// ========================================

onBeforeUnmount(() => {

  disposed = true

  emit('uploading-change', false)

})

</script>

<style scoped>

/* ========================================
   Avatar Uploader
======================================== */

.avatar-uploader {
  width: 100%;
  min-width: 0;
}

.hidden-input {
  display: none;
}

/* ========================================
   Avatar Preview
======================================== */

.avatar-preview {
  display: flex;
  align-items: center;
  gap: 24px;

  padding: 20px;
  margin-bottom: 24px;

  background: var(--tx-surface-raised);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md);
}

.avatar-information {
  min-width: 0;
}

.avatar-information h3 {
  margin: 0 0 8px;

  color: var(--tx-text-primary);

  font-size: 16px;
  font-weight: 600;
}

.avatar-information p {
  margin: 0 0 6px;

  color: var(--tx-text-muted);

  font-size: 13px;
  line-height: 1.6;
}

.avatar-information span {
  color: var(--tx-text-muted);

  font-size: 12px;
}

/* ========================================
   Upload Area
======================================== */

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

  min-height: 190px;

  padding: 28px 20px;

  background: var(--tx-surface-raised);

  border: 2px dashed var(--tx-border);
  border-radius: var(--tx-radius-lg);

  text-align: center;

  transition:
    background var(--tx-transition),
    border-color var(--tx-transition);
}

.upload-area:not(.is-disabled):hover,
.upload-area.is-dragging {
  background: var(--tx-surface);

  border-color: var(--tx-action);
}

.upload-area.is-disabled {
  opacity: 0.75;

  cursor: not-allowed;
}

.upload-icon {
  color: var(--tx-action);

  margin-bottom: 14px;
}

.upload-area h4 {
  margin: 0 0 8px;

  color: var(--tx-text-primary);

  font-size: 15px;
  font-weight: 600;
}

.upload-area p {
  margin: 0 0 18px;

  color: var(--tx-text-muted);

  font-size: 13px;
  line-height: 1.6;
}

/* ========================================
   Upload Button
======================================== */

.upload-area .el-button {
  min-height: 42px;

  padding: 10px 20px;

  border-radius: var(--tx-radius-md);

  font-size: 13px;
  font-weight: 600;

  --el-button-bg-color: var(--tx-action);
  --el-button-border-color: var(--tx-action);
  --el-button-text-color: var(--tx-on-action);

  --el-button-hover-bg-color: var(--tx-action-hover);
  --el-button-hover-border-color: var(--tx-action-hover);

  --el-button-active-bg-color: var(--tx-action-active);
  --el-button-active-border-color: var(--tx-action-active);
}

.upload-area .el-button svg {
  margin-right: 8px;
}

.upload-progress {
  width: 100%;
  max-width: 260px;

  margin: 10px 0 18px;
}

:deep(.el-progress-bar__inner) {
  background: var(--tx-action);
}

/* ========================================
   Error Notification
======================================== */

.upload-error {
  margin-top: 16px;

  border-radius: var(--tx-radius-md);
}

/* ========================================
   Divider
======================================== */

.upload-divider {
  display: flex;
  align-items: center;
  gap: 14px;

  margin: 24px 0;

  color: var(--tx-text-muted);

  font-size: 11px;
  font-weight: 600;

  letter-spacing: 1px;
}

.upload-divider::before,
.upload-divider::after {
  content: '';

  flex: 1;

  height: 1px;

  background: var(--tx-border);
}

/* ========================================
   External URL
======================================== */

:deep(.el-input__prefix) {
  color: var(--tx-text-muted);
}

/* ========================================
   Avatar Actions
======================================== */

.avatar-actions {
  display: flex;
  align-items: center;

  margin: -8px 0 16px;
}

.avatar-actions .el-button {
  padding-left: 0;

  font-size: 13px;

  --el-button-text-color: var(--tx-danger);
}

.avatar-actions .el-button svg {
  margin-right: 8px;
}

/* ========================================
   Save Reminder
======================================== */

.save-note {
  display: flex;
  align-items: flex-start;
  gap: 10px;

  padding: 14px;

  background: var(--tx-surface);

  border-radius: var(--tx-radius-md);

  color: var(--tx-action);

  font-size: 12px;
  line-height: 1.6;
}

.save-note svg {
  flex-shrink: 0;

  margin-top: 2px;
}

/* ========================================
   Responsive Design
======================================== */

@media (max-width: 600px) {

  .avatar-preview {
    gap: 16px;

    padding: 16px;
  }

  .upload-area {
    padding: 24px 14px;
  }

}

@media (max-width: 380px) {

  .avatar-preview {
    flex-direction: column;
    align-items: flex-start;
  }

}

</style>