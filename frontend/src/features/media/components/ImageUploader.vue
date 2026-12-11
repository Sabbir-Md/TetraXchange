<template>
  <div class="image-uploader">

    <input
      ref="fileInput"
      type="file"
      accept="image/jpeg,image/png"
      hidden
      :disabled="disabled || uploading"
      @change="handleFileSelection"
    />

    <!-- Existing image -->
    <div
      v-if="imageUrl && !imageFailed"
      class="image-preview"
    >

      <img
        :src="imageUrl"
        alt="Uploaded product image"
        @error="imageFailed = true"
      />

      <div class="preview-actions">

        <el-button
          :disabled="disabled || uploading"
          :loading="uploading"
          @click="openFilePicker"
        >
          Replace Image
        </el-button>

        <el-button
          type="danger"
          plain
          :disabled="disabled || uploading"
          @click="removeImage"
        >
          <Trash2 :size="16" />
        </el-button>

      </div>

    </div>

    <!-- Upload area -->
    <div
      v-else
      class="upload-area"
      :class="{
        dragging: isDragging,
        disabled: disabled || uploading
      }"
      @dragover.prevent="handleDragOver"
      @dragleave.prevent="isDragging = false"
      @drop.prevent="handleDrop"
    >

      <div class="upload-icon">
        <ImagePlus :size="32" :stroke-width="1.5" />
      </div>

      <h3>Upload a product image</h3>

      <p>Choose a file or drag and drop it here.</p>

      <el-button
        type="primary"
        :disabled="disabled || uploading"
        :loading="uploading"
        @click="openFilePicker"
      >
        {{ uploading ? 'Uploading...' : 'Choose Image' }}
      </el-button>

      <small>JPEG or PNG · Maximum 5 MB</small>

    </div>

    <!-- Upload status -->
    <div v-if="uploading" class="upload-progress">

      <el-progress
        :percentage="100"
        :indeterminate="true"
        :show-text="false"
      />

      <span>Uploading and processing your image...</span>

    </div>

    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      :closable="false"
    />

    <el-alert
      v-if="imageFailed"
      title="The existing image could not be loaded. You can upload a replacement."
      type="warning"
      show-icon
      :closable="false"
    />

    <p
      v-if="modelValue && !uploading && !imageFailed"
      class="upload-success"
    >
      <CheckCircle :size="16" />
      Image attached successfully
    </p>

  </div>
</template>

<script setup>
import {
  ref,
  computed,
  watch,
  onBeforeUnmount
} from 'vue'

import {
  ImagePlus,
  Trash2,
  CheckCircle
} from 'lucide-vue-next'

import { mediaApi } from '../api/mediaApi'
import { useAuthStore } from '@/features/auth/stores/authStore'

const props = defineProps({

  modelValue: {
    type: String,
    default: null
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

const authStore = useAuthStore()

const fileInput = ref(null)
const uploading = ref(false)
const isDragging = ref(false)
const error = ref(null)
const imageFailed = ref(false)

let requestVersion = 0

const imageUrl = computed(() =>
  mediaApi.getImageUrl(props.modelValue)
)

watch(imageUrl, () => {
  imageFailed.value = false
})

function openFilePicker() {

  if (props.disabled || uploading.value) return

  fileInput.value?.click()

}

async function handleFileSelection(event) {

  const file = event.target.files?.[0]

  event.target.value = ''

  if (file) {
    await uploadFile(file)
  }

}

function handleDragOver() {

  if (!props.disabled && !uploading.value) {
    isDragging.value = true
  }

}

async function handleDrop(event) {

  isDragging.value = false

  if (props.disabled || uploading.value) return

  const file = event.dataTransfer.files?.[0]

  if (file) {
    await uploadFile(file)
  }

}

async function uploadFile(file) {

  if (props.disabled || uploading.value) return

  error.value = null

  if (!authStore.isAuthenticated) {

    error.value = 'Please sign in before uploading an image.'

    return

  }

  const version = ++requestVersion
  const sessionVersion = authStore.sessionVersion

  uploading.value = true

  emit('uploading-change', true)

  try {

    const result = await mediaApi.uploadImage(file)

    if (
      version !== requestVersion ||
      sessionVersion !== authStore.sessionVersion ||
      !authStore.isAuthenticated
    ) {
      return
    }

    imageFailed.value = false

    emit('update:modelValue', result.id)

  } catch (err) {

    if (
      version !== requestVersion ||
      sessionVersion !== authStore.sessionVersion
    ) {
      return
    }

    error.value = err.message || 'Image upload failed'

  } finally {

    if (version === requestVersion) {

      uploading.value = false

      emit('uploading-change', false)

    }

  }

}

function removeImage() {

  if (props.disabled || uploading.value) return

  error.value = null
  imageFailed.value = false

  emit('update:modelValue', null)

}

onBeforeUnmount(() => {
  requestVersion++
})
</script>

<style scoped>
.image-uploader {
  display: flex;
  flex-direction: column;
  gap: 14px;
  width: 100%;
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  min-height: 260px;
  padding: 28px;
  border: 2px dashed var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface-white);
  text-align: center;
  transition: border-color 0.2s, background 0.2s;
}

.upload-area.dragging {
  border-color: var(--tx-accent);
  background: var(--tx-surface);
}

.upload-area.disabled {
  opacity: 0.7;
}

.upload-icon {
  display: grid;
  place-items: center;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--tx-surface);
  color: var(--tx-accent);
}

.upload-area h3 {
  margin: 0;
  color: var(--tx-text-primary);
  font-family: var(--tx-font-heading);
  font-size: 20px;
}

.upload-area p {
  margin: 0;
  color: var(--tx-text-muted);
  font-size: 13px;
}

.upload-area small {
  color: var(--tx-text-muted);
  font-size: 12px;
}

.image-preview {
  position: relative;
  display: grid;
  place-items: center;
  min-height: 240px;
  overflow: hidden;
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  background: var(--tx-surface);
}

.image-preview img {
  display: block;
  width: 100%;
  max-height: 360px;
  object-fit: contain;
}

.preview-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
  width: 100%;
  padding: 14px;
  background: var(--tx-surface-white);
}

.preview-actions :deep(.el-button) {
  margin: 0;
}

.upload-progress {
  display: flex;
  flex-direction: column;
  gap: 10px;
  color: var(--tx-text-muted);
  font-size: 12px;
}

.upload-success {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  color: var(--tx-success);
  font-size: 13px;
}
</style>