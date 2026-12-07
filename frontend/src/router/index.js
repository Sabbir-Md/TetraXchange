import {
  createRouter,
  createWebHashHistory
} from 'vue-router'

import MainLayout from '@/layouts/MainLayout.vue'
import AccountLayout from '@/layouts/AccountLayout.vue'

import { useAuthStore } from '@/features/auth/stores/authStore'
import { useAccountStore } from '@/features/user/stores/accountStore'

// ========================================
// Application Routes
// ========================================

const routes = [

  // Authentication routes
  {
    path: '/login',
    name: 'login',

    component: () =>
      import('@/features/auth/views/LoginView.vue'),

    meta: {
      title: 'Sign In',
      guestOnly: true
    }
  },

  {
    path: '/register',
    name: 'register',

    component: () =>
      import('@/features/auth/views/RegisterView.vue'),

    meta: {
      title: 'Create Account',
      guestOnly: true
    }
  },

  // Profile onboarding
  {
    path: '/account/create',
    name: 'create-profile',

    component: () =>
      import('@/features/user/views/CreateProfileView.vue'),

    meta: {
      title: 'Complete Profile',
      requiresAuth: true
    }
  },

  // Administrator routes
  {
    path: '/admin/users',
    name: 'user-management',

    component: () =>
      import('@/features/user/views/UserManagementView.vue'),

    meta: {
      title: 'User Management',
      requiresAuth: true,
      requiresProfile: true,
      requiresAdmin: true
    }
  },

  // Marketplace routes
  {
    path: '/',
    component: MainLayout,

    children: [

      // Temporary homepage destination
      {
        path: '',
        redirect: {
          name: 'my-profile'
        }
      },

      // Public user profile
      {
        path: 'users/:id',
        name: 'user-profile',

        component: () =>
          import('@/features/user/views/UserProfileView.vue'),

        meta: {
          title: 'User Profile'
        }
      },

      // Account routes
      {
        path: 'account',
        component: AccountLayout,

        redirect: {
          name: 'my-profile'
        },

        meta: {
          requiresAuth: true,
          requiresProfile: true
        },

        children: [

          // My Profile
          {
            path: 'profile',
            name: 'my-profile',

            component: () =>
              import('@/features/user/views/MyProfileView.vue'),

            meta: {
              title: 'My Profile'
            }
          },

          // Edit Profile
          {
            path: 'profile/edit',
            name: 'edit-profile',

            component: () =>
              import('@/features/user/views/EditProfileView.vue'),

            meta: {
              title: 'Edit Profile'
            }
          }

        ]
      }

    ]
  },

  // Unknown routes
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }

]

// ========================================
// Router Configuration
// ========================================

const router = createRouter({

  history: createWebHashHistory(),

  routes,

  scrollBehavior(to, from, savedPosition) {

    return savedPosition || {
      top: 0
    }

  }

})

// ========================================
// Authentication and Authorization Guard
// ========================================

router.beforeEach(async to => {

  const authStore = useAuthStore()
  const accountStore = useAccountStore()

  // Handle explicit sign-out navigation
  if (
    to.name === 'login' &&
    to.query.signout === '1'
  ) {

    authStore.logout()
    accountStore.clearProfile()

    return {
      name: 'login',
      replace: true
    }

  }

  // Check session expiration
  if (
    authStore.session &&
    authStore.session.expiresAt <= Date.now()
  ) {

    authStore.logout()
    accountStore.clearProfile()

  }

  // Synchronize account ownership
  accountStore.synchronizeSession()

  const authenticated =
    authStore.isAuthenticated

  // Protect authenticated routes
  if (
    to.meta.requiresAuth &&
    !authenticated
  ) {

    return {
      name: 'login'
    }

  }

  // Prevent authenticated users from
  // accessing login and registration
  if (
    to.meta.guestOnly &&
    authenticated
  ) {

    return {
      name: 'my-profile'
    }

  }

  // Restrict administrator interface
  if (
    to.meta.requiresAdmin &&
    !authStore.isAdmin
  ) {

    return {
      name: 'my-profile'
    }

  }

  // Check profile availability
  if (
    authenticated &&
    (
      to.meta.requiresProfile ||
      to.name === 'create-profile'
    )
  ) {

    const sessionVersion =
      authStore.sessionVersion

    if (!accountStore.hasProfile) {

      await accountStore.fetchProfile()

    }

    // Check whether authentication changed
    // while the profile request was running
    if (
      !authStore.isAuthenticated ||
      authStore.sessionVersion !== sessionVersion
    ) {

      if (!authStore.isAuthenticated) {

        return {
          name: 'login'
        }

      }

      return {
        name: 'my-profile'
      }

    }

    // Handle invalid authentication
    if (
      accountStore.errorStatus === 401 ||
      accountStore.errorStatus === 403
    ) {

      authStore.logout()
      accountStore.clearProfile()

      return {
        name: 'login'
      }

    }

    // Redirect users without profiles
    if (
      accountStore.profileMissing &&
      to.name !== 'create-profile'
    ) {

      return {
        name: 'create-profile'
      }

    }

    // Prevent duplicate profile creation
    if (
      accountStore.hasProfile &&
      to.name === 'create-profile'
    ) {

      return {
        name: 'my-profile'
      }

    }

    // Do not treat network failures as
    // missing profiles
    if (
      !accountStore.hasProfile &&
      !accountStore.profileMissing
    ) {

      if (to.name === 'my-profile') {
        return true
      }

      return {
        name: 'my-profile'
      }

    }

  }

  return true

})

// ========================================
// Dynamic Browser Tab Title
// ========================================

router.afterEach((to, from, failure) => {

  if (failure) return

  document.title = to.meta.title
    ? `${to.meta.title} | TetraXchange`
    : 'TetraXchange'

})

export default router