
<template>
  <div class="profile-page">

    <router-link
      to="/admin/users"
      class="back-link"
    >
      {{ $t('batchProfile.s25') }}
    </router-link>

    <!-- Loading state -->
    <div v-if="loading" class="state-card">
      <el-skeleton :rows="6" animated />
    </div>

    <!-- Error state -->
    <div v-else-if="error" class="state-card">
      <el-result
        icon="error"
        :title="$t('batchProfile.s31')"
        :sub-title="error"
      >
        <template #extra>
          <el-button
            type="primary"
            @click="loadProfile"
          >
            {{ $t('batchProfile.s21') }}
          </el-button>
        </template>
      </el-result>
    </div>

    <!-- User profile -->
    <template v-else-if="user">

      <section class="profile-card">

        <div class="profile-cover">
          <span>{{ $t('batchProfile.s26') }}</span>
        </div>

        <div class="profile-content">

          <div class="profile-heading">

            <UserAvatar
              :user="user"
              :size="112"
              class="profile-avatar"
            />

            <div class="identity">

              <h1>
                {{ user.firstName }}
                {{ user.lastName }}
              </h1>

              <p class="username">
                @{{ user.username }}
              </p>

              <el-tag type="info" effect="plain">
                {{ $t('batchProfile.s27') }}
              </el-tag>

            </div>

          </div>

          <el-divider />

          <section class="about-section">
            <h2>{{ $t('batchProfile.s28') }}</h2>

            <p>
              {{ user.bio || 'No biography provided.' }}
            </p>
          </section>

        </div>

      </section>

      <!-- Profile sections -->
      <section class="activity-card">

        <el-tabs v-model="activeTab">

          <el-tab-pane
            :label="$t('batchProfile.s32')"
            name="reviews"
          >
            <ReviewSection
              v-if="user && activeTab === 'reviews'"
              :key="user.id"
              :seller-id="user.id"
              :title="$t('batchProfile.s33')"
              class="profile-reviews"
            />
          </el-tab-pane>
            <h3>{{ $t('batchProfile.s29') }}</h3>

            <p class="muted">
              {{ $t('batchProfile.s30') }}
            </p>

          <el-tab-pane
            :label="$t('batchProfile.s34')"
            name="listings"
          >
            <el-empty
              description="Product Service integration pending"
            />
          </el-tab-pane>

          <el-tab-pane
            :label="$t('batchProfile.s32')"
            name="reviews"
          >
            <el-empty
              description="Review functionality coming later"
            />
          </el-tab-pane>

        </el-tabs>

      </section>

    </template>

  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'

import UserAvatar from '../components/UserAvatar.vue'
import { useUser } from '../composables/useUser'
import ReviewSection from '@/features/review/components/ReviewSection.vue'

const route = useRoute()

const activeTab = ref('overview')

const {
  user,
  loading,
  error,
  fetchUser
} = useUser()

function loadProfile() {
  activeTab.value = 'overview'
  return fetchUser(route.params.id)
}

watch(
  () => route.params.id,
  loadProfile,
  { immediate: true }
)
</script>

<style scoped>
/* ==========================================
   Public User Profile
   Warm Neutrals & Earthy
========================================== */

.profile-page {
  max-width: 1100px;
  margin: auto;
  padding: 40px 24px 60px;
  color: var(--tx-text-primary);
}

/* Back navigation */

.back-link {
  display: inline-block;
  margin-bottom: 24px;

  color: var(--tx-action);
  font-size: 14px;
  font-weight: 500;

  transition: color var(--tx-transition);
}

.back-link:hover {
  color: var(--tx-action-hover);
}

/* Shared cards */

.profile-card,
.activity-card,
.state-card {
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
  height: 240px;
  position: relative;
  padding: 30px;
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

  background-size: 32px 32px;
  pointer-events: none;
}

.profile-cover span {
  position: relative;

  color: var(--tx-text-primary);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 4px;
}

/* ==========================================
   Profile Identity
========================================== */

.profile-content {
  padding: 0 32px 32px;
}

.profile-heading {
  display: flex;
  align-items: center;
  gap: 24px;
  position: relative;
}

.profile-avatar {
  position: relative;
  margin-top: -45px;

  border: 5px solid var(--tx-surface-white);
  box-shadow: var(--tx-shadow-md);

  flex-shrink: 0;
}

.identity {
  min-width: 0;
  padding-top: 24px;
}

.identity h1 {
  margin: 0 0 8px;

  color: var(--tx-text-primary);
  font-size: 32px;
  font-weight: 700;

  overflow-wrap: anywhere;
}

.username {
  color: var(--tx-action);
  font-size: 15px;
  font-weight: 500;

  margin: 0 0 12px;
}

/* Marketplace member tag */

.identity :deep(.el-tag) {
  background: var(--tx-accent-soft);
  border-color: var(--tx-accent-border);
  color: var(--tx-accent-hover);

  border-radius: var(--tx-radius-full);
  font-weight: 500;
}

/* ==========================================
   About Section
========================================== */

.about-section h2 {
  color: var(--tx-text-primary);
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 12px;
}

.about-section p {
  color: var(--tx-text-muted);
  line-height: 1.8;

  overflow-wrap: anywhere;
  white-space: pre-wrap;
}

/* ==========================================
   Activity Card
========================================== */

.activity-card {
  margin-top: 24px;
  padding: 24px 32px;
}

.activity-card h3 {
  color: var(--tx-text-primary);
  font-size: 17px;
  font-weight: 600;
}

.muted {
  color: var(--tx-text-muted);
  line-height: 1.7;
}

/* Element Plus tabs */

:deep(.el-tabs__item) {
  color: var(--tx-text-muted);
  font-weight: 500;

  transition: color var(--tx-transition);
}

:deep(.el-tabs__item.is-active),
:deep(.el-tabs__item:hover) {
  color: var(--tx-action);
}

:deep(.el-tabs__item.is-active) {
  font-weight: 600;
}

:deep(.el-tabs__active-bar) {
  background: var(--tx-action);
}

:deep(.el-tabs__nav-wrap::after) {
  background: var(--tx-border);
}

:deep(.el-divider) {
  border-color: var(--tx-border);
}

/* ==========================================
   Loading and Empty States
========================================== */

.state-card {
  padding: 32px;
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
  .profile-page {
    padding: 24px 16px;
  }

  .profile-cover {
    height: 180px;
    padding: 20px;
  }

  .profile-cover span {
    font-size: 10px;
    letter-spacing: 2px;
  }

  .profile-heading {
    flex-direction: column;
    align-items: flex-start;
    gap: 0;
  }

  .identity h1 {
    font-size: 26px;
  }

  .profile-content,
  .activity-card {
    padding-left: 20px;
    padding-right: 20px;
  }

  .state-card {
    padding: 20px;
  }
}

/* ==========================================
   Seller Reviews
========================================== */

.profile-reviews {
  padding: 24px 0 8px;
}

@media (max-width: 600px) {
  .profile-reviews {
    padding: 16px 0 4px;
  }
}
</style>
