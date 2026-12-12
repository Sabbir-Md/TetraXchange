
<template>
  <div class="my-profile">

    <!-- Loading state -->
    <el-skeleton
      v-if="accountStore.loading"
      :rows="8"
      animated
    />

    <!-- Error state -->
    <el-result
      v-else-if="accountStore.error"
      icon="error"
      :title="$t('batchAccount.s52')"
      :sub-title="accountStore.error"
    >
      <template #extra>
        <el-button
          type="primary"
          @click="accountStore.fetchProfile()"
        >
          {{ $t('batchAccount.s46') }}
        </el-button>
      </template>
    </el-result>

    <!-- Profile content -->
    <template v-else-if="profile">

      <!-- Profile header -->
      <section class="profile-card">

        <div class="profile-cover">
          <span>{{ $t('batchAccount.s47') }}</span>
        </div>

        <div class="profile-heading">

          <UserAvatar
            :user="profile"
            :size="100"
            class="avatar"
          />

          <div class="identity">
            <h2>{{ accountStore.fullName }}</h2>
            <p>@{{ profile.username }}</p>
          </div>

          <router-link
            :to="{ name: 'edit-profile' }"
            class="edit-button"
          >
            <Pencil :size="16" />
            <span>{{ $t('batchAccount.s48') }}</span>
          </router-link>

        </div>

      </section>

      <!-- Personal information -->
      <section class="information-card">

        <div class="section-heading">
          <UserRound :size="21" />
          <h2>{{ $t('batchAccount.s49') }}</h2>
        </div>

        <div class="information-grid">

          <div
            v-for="field in fields"
            :key="field.label"
            class="information-field"
          >
            <div class="field-label">
              <component
                :is="field.icon"
                :size="15"
              />

              <span>{{ field.label }}</span>
            </div>

            <p>
              {{ field.value || 'Not provided' }}
            </p>
          </div>

        </div>

        <el-divider />

        <div class="information-field">

          <div class="field-label">
            <FileText :size="15" />
            <span>{{ $t('batchAccount.s50') }}</span>
          </div>

          <p class="biography">
            {{ profile.bio || 'No biography provided.' }}
          </p>

        </div>

      </section>

    </template>

    <!-- Empty state -->
    <el-empty
      v-else
      description="No profile information available"
    >
      <el-button
        type="primary"
        @click="accountStore.fetchProfile()"
      >
        {{ $t('batchAccount.s51') }}
      </el-button>
    </el-empty>

  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'

import {
  Pencil,
  UserRound,
  AtSign,
  Mail,
  Phone,
  FileText
} from 'lucide-vue-next'

import UserAvatar from '../components/UserAvatar.vue'
import { useAccountStore } from '../stores/accountStore'

const accountStore = useAccountStore()

const profile = computed(() => accountStore.profile)

const fields = computed(() => {
  const user = profile.value || {}

  return [
    {
      label: 'First name',
      value: user.firstName,
      icon: UserRound
    },
    {
      label: 'Last name',
      value: user.lastName,
      icon: UserRound
    },
    {
      label: 'Username',
      value: user.username,
      icon: AtSign
    },
    {
      label: 'Email address',
      value: user.email,
      icon: Mail
    },
    {
      label: 'Phone number',
      value: user.phoneNumber,
      icon: Phone
    }
  ]
})

onMounted(() => {
  accountStore.fetchProfile()
})
</script>

<style scoped>
/* ==========================================
   My Profile
   Warm Neutrals & Earthy
========================================== */

.my-profile {
  display: flex;
  flex-direction: column;
  gap: 24px;
  min-width: 0;

  color: var(--tx-text-primary);
}

/* Shared cards */

.profile-card,
.information-card {
  background: var(--tx-surface-white);
  border: 1px solid var(--tx-border);
  border-radius: var(--tx-radius-lg);
  box-shadow: var(--tx-shadow-sm);
  overflow: hidden;
}

/* ==========================================
   Profile Cover
========================================== */

.profile-cover {
  position: relative;
  height: 180px;
  padding: 24px;
  overflow: hidden;

  background: var(--tx-gradient-cover);
}

.profile-cover::before {
  content: '';
  position: absolute;
  inset: 0;

  background-image:
    linear-gradient(
      rgba(89, 70, 56, 0.06) 1px,
      transparent 1px
    ),
    linear-gradient(
      90deg,
      rgba(89, 70, 56, 0.06) 1px,
      transparent 1px
    );

  background-size: 30px 30px;
  pointer-events: none;
}

.profile-cover span {
  position: relative;

  color: var(--tx-text-primary);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 3px;
}

/* ==========================================
   Profile Identity
========================================== */

.profile-heading {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;

  padding: 0 28px 28px;
}

.avatar {
  position: relative;
  margin-top: -32px;

  border: 4px solid var(--tx-surface-white);
  box-shadow: var(--tx-shadow-md);

  flex-shrink: 0;
}

.identity {
  flex: 1;
  min-width: 0;
  padding-top: 16px;

  overflow-wrap: anywhere;
}

.identity h2 {
  color: var(--tx-text-primary);
  font-size: 24px;
  font-weight: 700;

  margin: 0 0 8px;
}

.identity p {
  color: var(--tx-action);
  font-size: 14px;
  font-weight: 500;

  margin: 0;
}

/* ==========================================
   Edit Profile Button
========================================== */

.edit-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;

  background: var(--tx-action);
  color: var(--tx-on-action);

  padding: 11px 18px;

  border: 1px solid var(--tx-action);
  border-radius: var(--tx-radius-md);

  font-size: 14px;
  font-weight: 600;
  text-decoration: none;

  transition:
    background var(--tx-transition),
    border-color var(--tx-transition),
    box-shadow var(--tx-transition);
}

.edit-button:hover {
  background: var(--tx-action-hover);
  border-color: var(--tx-action-hover);
  color: var(--tx-on-action);

  box-shadow: var(--tx-shadow-sm);
}

.edit-button:active {
  background: var(--tx-action-active);
  border-color: var(--tx-action-active);
}

/* ==========================================
   Personal Information
========================================== */

.information-card {
  padding: 28px;
}

.section-heading {
  display: flex;
  align-items: center;
  gap: 10px;

  margin-bottom: 28px;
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

.information-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 28px 24px;
}

.information-field {
  min-width: 0;
}

.field-label {
  display: flex;
  align-items: center;
  gap: 8px;

  color: var(--tx-text-muted);
  font-size: 13px;
  font-weight: 500;
}

.field-label svg {
  color: var(--tx-accent-hover);
  flex-shrink: 0;
}

.information-field p {
  color: var(--tx-text-primary);
  font-size: 14px;
  line-height: 1.7;

  margin: 10px 0 0;

  overflow-wrap: anywhere;
}

.biography {
  white-space: pre-wrap;
  line-height: 1.8;
}

/* ==========================================
   Element Plus Overrides
========================================== */

:deep(.el-divider) {
  border-color: var(--tx-border);
}

:deep(.el-skeleton) {
  --el-skeleton-color: var(--tx-surface);
  --el-skeleton-to-color: var(--tx-surface-hover);
}

:deep(.el-empty__description p) {
  color: var(--tx-text-muted);
}

:deep(.el-result__title p) {
  color: var(--tx-text-primary);
}

:deep(.el-result__subtitle p) {
  color: var(--tx-text-muted);
}

/* ==========================================
   Responsive Design
========================================== */

@media (max-width: 600px) {

  .profile-cover {
    height: 140px;
    padding: 20px;
  }

  .profile-cover span {
    font-size: 10px;
    letter-spacing: 2px;
  }

  .profile-heading {
    padding: 0 20px 20px;
  }

  .identity h2 {
    font-size: 21px;
  }

  .information-card {
    padding: 20px;
  }

  .information-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .edit-button {
    width: 100%;
  }

}
</style>
