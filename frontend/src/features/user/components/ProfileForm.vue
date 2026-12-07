
<template>
  <el-form
    ref="formRef"
    :model="form"
    :rules="rules"
    :disabled="saving"
    label-position="top"
    @submit.prevent="submitForm"
  >

    <!-- Profile picture -->
    <section class="form-card">

      <div class="section-heading">
        <Image :size="21" />
        <h2>Profile Picture</h2>
      </div>

      <div class="avatar-preview">

        <UserAvatar
          :user="avatarPreview"
          :size="88"
        />

        <div>
          <h3>Profile avatar</h3>

          <p class="muted">
            Use an image URL for now.
          </p>

          <p class="muted">
            Direct image uploading will be available later.
          </p>
        </div>

      </div>

        <el-form-item
          label="Avatar URL"
          prop="avatarUrl"
        >
          <el-input
            v-model="form.avatarUrl"
            placeholder="https://example.com/avatar.jpg"
            maxlength="2048"
            clearable
          />
        </el-form-item>

    </section>

    <!-- Personal information -->
    <section class="form-card">

      <div class="section-heading">
        <UserRound :size="21" />
        <h2>Personal Information</h2>
      </div>

      <div class="form-grid">

        <el-form-item
          label="First name"
          prop="firstName"
        >
          <el-input
            v-model="form.firstName"
            maxlength="50"
            placeholder="Enter first name"
          />
        </el-form-item>

        <el-form-item
          label="Last name"
          prop="lastName"
        >
          <el-input
            v-model="form.lastName"
            maxlength="50"
            placeholder="Enter last name"
          />
        </el-form-item>

        <el-form-item label="Username">
          <el-input
            :model-value="profile.username"
            disabled
          />
        </el-form-item>

        <el-form-item label="Email address">
          <el-input
            :model-value="profile.email"
            disabled
          />
        </el-form-item>

      </div>

      <el-form-item
        label="Phone number"
        prop="phoneNumber"
      >
        <el-input
          v-model="form.phoneNumber"
          placeholder="Enter phone number"
          maxlength="20"
          clearable
        />
      </el-form-item>

      <el-form-item
        label="Biography"
        prop="bio"
      >
        <el-input
          v-model="form.bio"
          type="textarea"
          :rows="5"
          maxlength="500"
          show-word-limit
          placeholder="Tell us about yourself..."
        />
      </el-form-item>

      <el-divider />

      <!-- Form actions -->
      <div class="form-actions">

        <el-button
          native-type="button"
          :disabled="saving || !hasChanges"
          @click="resetForm"
        >
          <RotateCcw :size="15" />
          <span>Reset</span>
        </el-button>

        <el-button
          native-type="button"
          :disabled="saving"
          @click="emit('cancel')"
        >
          Cancel
        </el-button>

        <el-button
          type="primary"
          native-type="submit"
          :loading="saving"
          :disabled="!hasChanges || saving"
        >
          <Save
            v-if="!saving"
            :size="16"
          />

          <span>Save Changes</span>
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
  Save
} from 'lucide-vue-next'

import UserAvatar from './UserAvatar.vue'

// ==========================================
// Component properties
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

const emit = defineEmits([
  'save',
  'cancel',
  'dirty-change'
])

const formRef = ref(null)

// ==========================================
// Editable profile fields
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

const form = reactive(
  editableProfile(props.profile)
)

// ==========================================
// Avatar URL validation
// ==========================================

function validAvatar(value) {

  if (!value || !value.trim()) {
    return true
  }

  const address = value.trim()

  if (address.length > 2048) {
    return false
  }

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
// Live avatar preview
// ==========================================

const avatarPreview = computed(() => ({

  firstName: form.firstName,

  lastName: form.lastName,

  avatarUrl: validAvatar(form.avatarUrl)
    ? form.avatarUrl.trim()
    : null

}))

// ==========================================
// Unsaved changes detection
// ==========================================

const hasChanges = computed(() =>

  JSON.stringify(form) !==
  JSON.stringify(editableProfile(props.profile))

)

// ==========================================
// Name validation
// ==========================================

function validateName(rule, value, callback) {

  const name = (value || '').trim()

  if (!name) {

    callback(new Error('Name is required'))

    return

  }

  if (name.length > 50) {

    callback(new Error(
      'Name cannot exceed 50 characters'
    ))

    return

  }

  if (/[\u0000-\u001F\u007F-\u009F]/.test(name)) {

    callback(new Error(
      'Name contains invalid characters'
    ))

    return

  }

  callback()

}

// ==========================================
// Phone number validation
// ==========================================

function validatePhone(rule, value, callback) {

  const phone = (value || '').trim()

  // Phone number is optional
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
// Form validation rules
// ==========================================

const rules = {

  firstName: [
    {
      required: true,
      validator: validateName,
      trigger: 'blur'
    }
  ],

  lastName: [
    {
      required: true,
      validator: validateName,
      trigger: 'blur'
    }
  ],

  phoneNumber: [
    {
      validator: validatePhone,
      trigger: 'blur'
    }
  ],

  avatarUrl: [
    {
      validator: (_, value, callback) => {

        if (!validAvatar(value)) {

          callback(new Error(
            'Enter a valid HTTP or HTTPS URL without credentials'
          ))

          return

        }

        callback()

      },

      trigger: 'blur'
    }
  ],

  bio: [
    {
      max: 500,
      message: 'Biography cannot exceed 500 characters',
      trigger: 'blur'
    }
  ]

}

// ==========================================
// Reset form to saved profile
// ==========================================

function resetForm() {

  Object.assign(
    form,
    editableProfile(props.profile)
  )

  formRef.value?.clearValidate()

}

// ==========================================
// Synchronize saved profile changes
// ==========================================

watch(
  () => props.profile,
  resetForm
)

// ==========================================
// Notify parent about unsaved changes
// ==========================================

watch(

  hasChanges,

  value => emit('dirty-change', value),

  {
    immediate: true
  }

)

// ==========================================
// Validate and submit profile
// ==========================================

async function submitForm() {

  if (

    !formRef.value ||

    props.saving ||

    !hasChanges.value

  ) {

    return

  }

  const valid = await formRef.value
    .validate()
    .catch(() => false)

  if (!valid) return

  // Submit editable fields only
  emit('save', {

    firstName: form.firstName.trim(),

    lastName: form.lastName.trim(),

    phoneNumber: form.phoneNumber.trim(),

    bio: form.bio.trim(),

    avatarUrl: form.avatarUrl.trim()

  })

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
   Avatar Preview
========================================== */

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

.avatar-preview > div {
  min-width: 0;
}

.avatar-preview h3 {
  color: var(--tx-text-primary);
  font-size: 16px;
  font-weight: 600;

  margin: 0 0 8px;
}

.muted {
  color: var(--tx-text-muted);
  font-size: 13px;
  line-height: 1.6;

  margin: 4px 0;
}

/* ==========================================
   Form Layout
========================================== */

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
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

/* Placeholder text */

:deep(.el-input__inner::placeholder),
:deep(.el-textarea__inner::placeholder) {
  color: var(--tx-text-muted);
  opacity: 1;
}

/* Hover state */

:deep(.el-input__wrapper:hover),
:deep(.el-textarea__inner:hover) {
  box-shadow:
    0 0 0 1px var(--tx-primary) inset;
}

/* Focus state */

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

/* Reset and Cancel buttons */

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

/* Save Changes button */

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

  .avatar-preview {
    gap: 16px;
    padding: 16px;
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

}

@media (max-width: 380px) {

  .avatar-preview {
    flex-direction: column;
    align-items: flex-start;
  }

  .form-card {
    padding: 16px;
  }

}
</style>
