
<template>

  <el-form
    ref="formRef"
    :model="form"
    :rules="rules"
    :disabled="saving"
    label-position="top"
    @submit.prevent="submitForm"
  >

    <!-- ========================================
         Profile Picture
    ========================================= -->

    <section class="form-card">

      <div class="section-heading">

        <Image :size="21" />

        <h2>{{ $t('batchProfile.s35') }}</h2>

      </div>

      <AvatarUploader
        v-model="form.avatarUrl"
        :user="{
          firstName: form.firstName,
          lastName: form.lastName,
          username: profile.username
        }"
        :disabled="saving"
        @uploading-change="handleUploadingChange"
      />

    </section>

    <!-- ========================================
         Personal Information
    ========================================= -->

    <section class="form-card">

      <div class="section-heading">

        <UserRound :size="21" />

        <h2>{{ $t('batchProfile.s36') }}</h2>

      </div>

      <div class="form-grid">

        <!-- First name -->
        <el-form-item
          :label="$t('batchProfile.s12')"
          prop="firstName"
        >

          <el-input
            v-model="form.firstName"
            maxlength="50"
            :placeholder="$t('batchProfile.s42')"
          />

        </el-form-item>

        <!-- Last name -->
        <el-form-item
          :label="$t('batchProfile.s13')"
          prop="lastName"
        >

          <el-input
            v-model="form.lastName"
            maxlength="50"
            :placeholder="$t('batchProfile.s43')"
          />

        </el-form-item>

        <!-- Username -->
        <el-form-item :label="$t('batchProfile.s44')">

          <el-input
            :model-value="profile.username"
            disabled
          />

          <span class="field-hint">
            {{ $t('batchProfile.s37') }}
          </span>

        </el-form-item>

        <!-- Email address -->
        <el-form-item :label="$t('batchProfile.s45')">

          <el-input
            :model-value="profile.email"
            disabled
          />

        </el-form-item>

      </div>

      <!-- Phone number -->
      <el-form-item
        :label="$t('batchProfile.s46')"
        prop="phoneNumber"
      >

        <el-input
          v-model="form.phoneNumber"
          :placeholder="$t('batchProfile.s47')"
          maxlength="20"
          clearable
        />

      </el-form-item>

      <!-- Biography -->
      <el-form-item
        :label="$t('batchProfile.s48')"
        prop="bio"
      >

        <el-input
          v-model="form.bio"
          type="textarea"
          :rows="5"
          maxlength="500"
          show-word-limit
          :placeholder="$t('batchProfile.s17')"
        />

      </el-form-item>

      <el-divider />

      <!-- ========================================
           Upload Status
      ========================================= -->

      <div
        v-if="avatarUploading"
        class="upload-status"
        role="status"
      >

        <LoaderCircle
          :size="17"
          class="loading-icon"
        />

        <span>
          {{ $t('batchProfile.s38') }}
        </span>

      </div>

      <!-- ========================================
           Form Actions
      ========================================= -->

      <div class="form-actions">

        <!-- Reset -->
        <el-button
          native-type="button"
          :disabled="
            saving ||
            avatarUploading ||
            validating ||
            !hasChanges
          "
          @click="resetForm"
        >

          <RotateCcw :size="15" />

          <span>{{ $t('batchProfile.s39') }}</span>

        </el-button>

        <!-- Cancel -->
        <el-button
          native-type="button"
          :disabled="
            saving ||
            avatarUploading ||
            validating
          "
          @click="cancelForm"
        >

          {{ $t('batchProfile.s40') }}

        </el-button>

        <!-- Save Changes -->
        <el-button
          type="primary"
          native-type="submit"
          :loading="saving || validating"
          :disabled="
            !hasChanges ||
            saving ||
            avatarUploading ||
            validating
          "
        >

          <Save
            v-if="!saving && !validating"
            :size="16"
          />

          <span>{{ $t('batchProfile.s41') }}</span>

        </el-button>

      </div>

    </section>

  </el-form>

</template>

<script setup>

import {
  reactive,
  ref,
  computed,
  watch
} from 'vue'

import {
  Image,
  UserRound,
  RotateCcw,
  Save,
  LoaderCircle
} from 'lucide-vue-next'

import AvatarUploader from './AvatarUploader.vue'

// ==========================================
// Component Properties
// ==========================================

const props = defineProps({

  profile: {
    type: Object,
    required: true
  },

  saving: {
    type: Boolean,
    default: false
  }

})

// ==========================================
// Component Events
// ==========================================

const emit = defineEmits([

  'save',

  'cancel',

  'dirty-change',

  'uploading-change'

])

// ==========================================
// Component State
// ==========================================

const formRef = ref(null)

const avatarUploading = ref(false)

const validating = ref(false)

// ==========================================
// Supported Internal Media URLs
// ==========================================

const MEDIA_AVATAR_PATTERN =
  /^\/api\/media\/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\.(jpg|png)$/

// ==========================================
// Editable Profile Fields
// ==========================================

function editableProfile(profile) {

  return {

    firstName: profile.firstName || '',

    lastName: profile.lastName || '',

    phoneNumber: profile.phoneNumber || '',

    bio: profile.bio || '',

    avatarUrl: profile.avatarUrl || ''

  }

}

// Initialize form using the saved profile.

const form = reactive(

  editableProfile(props.profile)

)

// ==========================================
// Avatar Upload State
// ==========================================

function handleUploadingChange(value) {

  avatarUploading.value = value

  // Notify EditProfileView.vue so that
  // navigation and username editing can
  // be disabled during image uploads.

  emit('uploading-change', value)

}

// ==========================================
// Avatar URL Validation
// ==========================================

function validAvatar(value) {

  // Empty value is allowed.
  // It removes the existing profile picture.

  if (value === null || value === undefined) {

    return true

  }

  if (typeof value !== 'string') {

    return false

  }

  const address = value.trim()

  if (!address) {

    return true

  }

  // Match the database column length.

  if (address.length > 2048) {

    return false

  }

  // Accept internally uploaded media images.
  //
  // Example:
  // /api/media/xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx.jpg

  if (MEDIA_AVATAR_PATTERN.test(address)) {

    return true

  }

  // Accept external HTTP and HTTPS image URLs.

  try {

    const url = new URL(address)

    return (

      /^https?:\/\//i.test(address) &&

      (
        url.protocol === 'https:' ||
        url.protocol === 'http:'
      ) &&

      Boolean(url.hostname) &&

      !url.username &&

      !url.password

    )

  } catch {

    return false

  }

}

// ==========================================
// Unsaved Changes Detection
// ==========================================

const hasChanges = computed(() =>

  JSON.stringify(form) !==

  JSON.stringify(editableProfile(props.profile))

)

// ==========================================
// Name Validation
// ==========================================

function validateName(rule, value, callback) {

  const name = (value || '').trim()

  if (!name) {

    callback(new Error(
      'Name is required'
    ))

    return

  }

  if (name.length > 50) {

    callback(new Error(
      'Name cannot exceed 50 characters'
    ))

    return

  }

  // Reject control characters.

  if (/[\u0000-\u001F\u007F-\u009F]/.test(name)) {

    callback(new Error(
      'Name contains invalid characters'
    ))

    return

  }

  callback()

}

// ==========================================
// Phone Number Validation
// ==========================================

function validatePhone(rule, value, callback) {

  const phone = (value || '').trim()

  // Phone number is optional.

  if (!phone) {

    callback()

    return

  }

  const digits = phone.replace(/\D/g, '')

  const valid =

    /^[+0-9()\-\s]{5,20}$/.test(phone) &&

    digits.length >= 5 &&

    digits.length <= 15

  if (!valid) {

    callback(new Error(
      'Enter a valid phone number'
    ))

    return

  }

  callback()

}

// ==========================================
// Form Validation Rules
// ==========================================

const rules = {

  // First name
  firstName: [

    {

      required: true,

      validator: validateName,

      trigger: 'blur'

    }

  ],

  // Last name
  lastName: [

    {

      required: true,

      validator: validateName,

      trigger: 'blur'

    }

  ],

  // Phone number
  phoneNumber: [

    {

      validator: validatePhone,

      trigger: 'blur'

    }

  ],

  // Avatar URL
  avatarUrl: [

    {

      validator: (_, value, callback) => {

        if (!validAvatar(value)) {

          callback(new Error(
            'Upload a photo or enter a valid HTTP or HTTPS image URL without credentials'
          ))

          return

        }

        callback()

      },

      trigger: 'blur'

    }

  ],

  // Biography
  bio: [

    {

      max: 500,

      message: 'Biography cannot exceed 500 characters',

      trigger: 'blur'

    }

  ]

}

// ==========================================
// Synchronize Form With Saved Profile
// ==========================================

function synchronizeForm() {

  Object.assign(

    form,

    editableProfile(props.profile)

  )

  formRef.value?.clearValidate()

}

// ==========================================
// Reset Form
// ==========================================

function resetForm() {

  if (

    props.saving ||

    avatarUploading.value ||

    validating.value

  ) {

    return

  }

  synchronizeForm()

}

// ==========================================
// Cancel Form
// ==========================================

function cancelForm() {

  if (

    props.saving ||

    avatarUploading.value ||

    validating.value

  ) {

    return

  }

  emit('cancel')

}

// ==========================================
// Synchronize Saved Profile Changes
// ==========================================

watch(

  () => props.profile,

  synchronizeForm

)

// ==========================================
// Clear Avatar Validation Error
// ==========================================

watch(

  () => form.avatarUrl,

  value => {

    if (validAvatar(value)) {

      formRef.value?.clearValidate('avatarUrl')

    }

  }

)

// ==========================================
// Notify Parent About Unsaved Changes
// ==========================================

watch(

  hasChanges,

  value => emit('dirty-change', value),

  {

    immediate: true,

    flush: 'sync'

  }

)

// ==========================================
// Validate and Submit Profile
// ==========================================

async function submitForm() {

  // Prevent invalid or simultaneous submissions.

  if (

    !formRef.value ||

    props.saving ||

    avatarUploading.value ||

    validating.value ||

    !hasChanges.value

  ) {

    return

  }

  validating.value = true

  try {

    // Validate all registered form fields.

    const valid = await formRef.value

      .validate()

      .catch(() => false)

    if (

      !valid ||

      props.saving ||

      avatarUploading.value ||

      !hasChanges.value

    ) {

      return

    }

    // Submit editable fields only.
    //
    // Username is managed separately through
    // Identity Service.
    //
    // An empty avatarUrl removes the existing
    // profile picture from the user profile.

    emit('save', {

      firstName: form.firstName.trim(),

      lastName: form.lastName.trim(),

      phoneNumber: form.phoneNumber.trim(),

      bio: form.bio.trim(),

      avatarUrl: form.avatarUrl.trim()

    })

  } finally {

    validating.value = false

  }

}

</script>

<style scoped>

/* ==========================================
   Profile Form
   Warm Neutrals & Earthy
========================================== */

.form-card {
  background: var(--tx-surface-white);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);

  box-shadow: var(--tx-shadow-sm);

  padding: 28px;
  margin-bottom: 24px;

  min-width: 0;
}

.form-card:last-child {
  margin-bottom: 0;
}

/* ==========================================
   Section Heading
========================================== */

.section-heading {
  display: flex;
  align-items: center;
  gap: 10px;

  margin-bottom: 24px;
}

.section-heading svg {
  color: var(--tx-action);

  flex-shrink: 0;
}

.section-heading h2 {
  color: var(--tx-text-primary);

  font-size: 20px;
  font-weight: 600;

  margin: 0;
}

/* ==========================================
   Form Layout
========================================== */

.form-grid {
  display: grid;

  grid-template-columns:
    repeat(2, minmax(0, 1fr));

  gap: 0 24px;
}

:deep(.el-form-item) {
  margin-bottom: 24px;
}

:deep(.el-form-item__label) {
  color: var(--tx-text-primary);

  font-size: 13px;
  font-weight: 500;
}

/* Required field indicator */

:deep(.el-form-item.is-required
  .el-form-item__label::before) {

  color: var(--tx-danger);

}

/* ==========================================
   Field Hint
========================================== */

.field-hint {
  display: block;

  width: 100%;

  margin-top: 6px;

  color: var(--tx-text-muted);

  font-size: 11px;
  line-height: 1.6;
}

/* ==========================================
   Element Plus Inputs
========================================== */

:deep(.el-input__wrapper),
:deep(.el-textarea__inner) {

  background: var(--tx-input-background);

  border-radius: var(--tx-radius-md);

  box-shadow:
    0 0 0 1px var(--tx-border) inset;

  transition:
    box-shadow var(--tx-transition),
    background var(--tx-transition);

}

:deep(.el-input__wrapper) {
  min-height: 42px;

  padding: 1px 12px;
}

:deep(.el-input__inner),
:deep(.el-textarea__inner) {

  color: var(--tx-text-primary);

  font-family: var(--tx-font-body);
  font-size: 14px;

}

/* ==========================================
   Placeholder Text
========================================== */

:deep(.el-input__inner::placeholder),
:deep(.el-textarea__inner::placeholder) {

  color: var(--tx-text-muted);

  opacity: 1;

}

/* ==========================================
   Hover State
========================================== */

:deep(.el-input__wrapper:hover),
:deep(.el-textarea__inner:hover) {

  box-shadow:
    0 0 0 1px var(--tx-primary) inset;

}

/* ==========================================
   Focus State
========================================== */

:deep(.el-input__wrapper.is-focus),
:deep(.el-textarea__inner:focus) {

  box-shadow:
    0 0 0 1px var(--tx-action) inset;

}

/* ==========================================
   Textarea
========================================== */

:deep(.el-textarea__inner) {
  padding: 12px;

  line-height: 1.7;

  resize: vertical;
}

:deep(.el-textarea .el-input__count) {

  background: var(--tx-input-background);

  color: var(--tx-text-muted);

  font-size: 11px;

  border-radius: var(--tx-radius-sm);

}

:deep(.el-input__count-inner) {
  background: transparent;

  color: var(--tx-text-muted);
}

/* ==========================================
   Disabled Fields
========================================== */

:deep(.el-input.is-disabled .el-input__wrapper),
:deep(.el-textarea.is-disabled .el-textarea__inner) {

  background: var(--tx-surface-raised);

  box-shadow:
    0 0 0 1px var(--tx-border) inset;

  cursor: not-allowed;

}

:deep(.el-input.is-disabled .el-input__inner),
:deep(.el-textarea.is-disabled .el-textarea__inner) {

  color: var(--tx-text-muted);

  -webkit-text-fill-color: var(--tx-text-muted);

  cursor: not-allowed;

}

/* ==========================================
   Validation States
========================================== */

:deep(.el-form-item.is-error .el-input__wrapper),
:deep(.el-form-item.is-error .el-textarea__inner),
:deep(.el-form-item.is-error .el-input__wrapper.is-focus),
:deep(.el-form-item.is-error .el-textarea__inner:focus) {

  box-shadow:
    0 0 0 1px var(--tx-danger) inset;

}

:deep(.el-form-item__error) {

  color: var(--tx-danger);

  font-size: 12px;
  line-height: 1.4;

}

/* ==========================================
   Divider
========================================== */

:deep(.el-divider) {
  border-color: var(--tx-border);
}

/* ==========================================
   Upload Status
========================================== */

.upload-status {
  display: flex;
  align-items: flex-start;
  gap: 10px;

  padding: 14px 16px;
  margin-bottom: 20px;

  background: var(--tx-surface-raised);

  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-md);

  color: var(--tx-action);

  font-size: 13px;
  line-height: 1.6;
}

.upload-status svg {
  flex-shrink: 0;

  margin-top: 2px;
}

.loading-icon {
  animation: avatar-spin 1s linear infinite;
}

@keyframes avatar-spin {

  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }

}

/* ==========================================
   Form Actions
========================================== */

.form-actions {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;

  gap: 12px;

  margin-top: 24px;
}

.form-actions .el-button {

  margin-left: 0;

  min-height: 42px;

  padding: 10px 18px;

  border-radius: var(--tx-radius-md);

  font-family: var(--tx-font-body);
  font-size: 13px;
  font-weight: 600;

}

.form-actions .el-button svg {

  margin-right: 6px;

  flex-shrink: 0;

}

/* ==========================================
   Reset and Cancel Buttons
========================================== */

.form-actions .el-button:not(.el-button--primary) {

  --el-button-bg-color: var(--tx-surface-white);
  --el-button-border-color: var(--tx-border);
  --el-button-text-color: var(--tx-text-primary);

  --el-button-hover-bg-color: var(--tx-surface-hover);
  --el-button-hover-border-color: var(--tx-primary);
  --el-button-hover-text-color: var(--tx-action);

  --el-button-active-bg-color: var(--tx-surface);
  --el-button-active-border-color: var(--tx-action);
  --el-button-active-text-color: var(--tx-action);

  --el-button-disabled-bg-color: var(--tx-surface-raised);
  --el-button-disabled-border-color: var(--tx-border);
  --el-button-disabled-text-color: var(--tx-text-muted);

}

/* ==========================================
   Save Changes Button
========================================== */

.form-actions .el-button--primary {

  --el-button-bg-color: var(--tx-action);
  --el-button-border-color: var(--tx-action);
  --el-button-text-color: var(--tx-on-action);

  --el-button-hover-bg-color: var(--tx-action-hover);
  --el-button-hover-border-color: var(--tx-action-hover);
  --el-button-hover-text-color: var(--tx-on-action);

  --el-button-active-bg-color: var(--tx-action-active);
  --el-button-active-border-color: var(--tx-action-active);
  --el-button-active-text-color: var(--tx-on-action);

  --el-button-disabled-bg-color: var(--tx-surface);
  --el-button-disabled-border-color: var(--tx-border);
  --el-button-disabled-text-color: var(--tx-text-muted);

}

/* ==========================================
   Keyboard Accessibility
========================================== */

.form-actions .el-button:focus-visible {

  outline: 2px solid var(--tx-action);

  outline-offset: 3px;

}

/* ==========================================
   Responsive Design
========================================== */

@media (max-width: 600px) {

  .form-grid {

    grid-template-columns: 1fr;

  }

  .form-card {

    padding: 20px;

    margin-bottom: 20px;

  }

  .section-heading h2 {

    font-size: 18px;

  }

  .form-actions {

    justify-content: flex-start;

  }

  .form-actions .el-button {

    flex: 1;

  }

  .form-actions .el-button--primary {

    flex-basis: 100%;

  }

  .upload-status {

    padding: 12px;

    font-size: 12px;

  }

}

@media (max-width: 380px) {

  .form-card {

    padding: 16px;

  }

  .section-heading {

    gap: 8px;

  }

  .form-actions {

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