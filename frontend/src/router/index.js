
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

  // ========================================
  // Marketplace Routes
  // ========================================

  {
    path: '/',
    component: MainLayout,

    children: [

      {
        path: 'notifications',
        name: 'notifications',
        component: () => import('@/features/notification/views/NotificationsView.vue'),
        meta: { title: 'Notifications', requiresAuth: true, requiresProfile: true, requiresMarketplaceUser: true }
      },

      // Marketplace homepage
      {
        path: '',
        name: 'home',

        component: () =>
          import('@/views/HomeView.vue'),

        meta: {
          title: 'Marketplace'
        }
      },

      // Product catalog
      {
        path: 'products',
        name: 'product-catalog',

        component: () =>
          import('@/features/product/views/ProductCatalogView.vue'),

        meta: {
          title: 'Explore Marketplace'
        }
      },

      // Public product details
      {
        path: 'products/:id',
        name: 'product-details',

        component: () =>
          import('@/features/product/views/ProductDetailsView.vue'),

        meta: {
          title: 'Product Details'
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
      // Daily Auction
          {
            path: 'auction',
            name: 'live-auction',

            component: () =>
              import('@/features/auction/views/AuctionView.vue'),

            meta: {
              title: 'Live Auction'
            }
          },

      {
        path: 'messages',
        name: 'my-messages',
        component: () => import('@/features/chat/views/ChatView.vue'),
        meta: { title: 'Messages', requiresAuth: true, requiresProfile: true, requiresMarketplaceUser: true }
      },

      // Tetra Intelligence
      {
        path: 'ai',
        name: 'ai-studio',

        component: () =>
          import('@/features/ai/views/AiStudioView.vue'),

        meta: {
          title: 'Tetra Intelligence',
          requiresAuth: true,
          requiresProfile: true
        }
      },


            // ========================================
      // Trading Service Routes
      // ========================================

      {
        path: 'trades',
        name: 'my-trades',

        component: () =>
          import('@/features/trading/views/TradesView.vue'),

        meta: {
          title: 'My Trades',
          requiresAuth: true,
          requiresProfile: true,
          requiresSeller: true
        }
      },

      // ========================================
      // Order Service Routes
      // ========================================

      // Buyer purchases and seller sales
      {
        path: 'orders',
        name: 'my-orders',

        component: () =>
          import('@/features/order/views/OrdersView.vue'),

        meta: {
          title: 'My Orders',
          requiresAuth: true,
          requiresProfile: true,
          requiresMarketplaceUser: true
        }
      },

      // Compatibility redirect
      {
        path: 'account/orders',

        redirect: to => ({
          name: 'my-orders',
          query: to.query
        })
      },


      // ========================================
        // Review Service Routes
        // ========================================

        {
          path: 'reviews',
          name: 'my-reviews',

          component: () =>
            import('@/features/review/views/MyReviewsView.vue'),

          meta: {
            title: 'My Reviews',
            requiresAuth: true,
            requiresProfile: true,
            requiresMarketplaceUser: true
          }
        },

      // ========================================
      // Seller Routes
      // ========================================

      // My Listings
      {
        path: 'seller/listings',
        name: 'my-listings',

        component: () =>
          import('@/features/product/views/MyListingsView.vue'),

        meta: {
          title: 'My Listings',
          requiresAuth: true,
          requiresProfile: true,
          requiresSeller: true
        }
      },

      // Create Product
      {
        path: 'seller/listings/create',
        name: 'create-product',

        component: () =>
          import('@/features/product/views/CreateProductView.vue'),

        meta: {
          title: 'Create Listing',
          requiresAuth: true,
          requiresProfile: true,
          requiresSeller: true
        }
      },

      // Edit Product
      {
        path: 'seller/listings/:id/edit',
        name: 'edit-product',

        component: () =>
          import('@/features/product/views/EditProductView.vue'),

        meta: {
          title: 'Edit Listing',
          requiresAuth: true,
          requiresProfile: true,
          requiresSeller: true
        }
      },

      // ========================================
      // Account Routes
      // ========================================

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

          {
            path: 'addresses',
            name: 'delivery-addresses',
            component: () => import('@/features/user/views/DeliveryAddressesView.vue'),
            meta: { title: 'Delivery Addresses' }
          },

          { path: 'preferences', name: 'account-preferences', component: () => import('@/features/user/views/PreferencesView.vue'), meta: { title: 'Preferences' } },
          { path: 'security', name: 'account-security', component: () => import('@/features/user/views/SecurityView.vue'), meta: { title: 'Security' } },
          { path: 'notifications', name: 'account-notifications', component: () => import('@/features/notification/views/NotificationsView.vue'), meta: { title: 'Notifications', requiresMarketplaceUser: true } },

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
      name: 'login',

      query: {
        redirect: to.fullPath
      }
    }

  }

  // Prevent authenticated users from
  // accessing login and registration
  if (
    to.meta.guestOnly &&
    authenticated
  ) {

    return {
      name: authStore.isAdmin
        ? 'user-management'
        : 'home'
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

  // Restrict seller-only marketplace routes
  if (
    to.meta.requiresSeller &&
    !authStore.isSeller
  ) {

    return {
      name: 'my-profile'
    }

  }

  // Restrict buyer and seller marketplace routes
  if (
    to.meta.requiresMarketplaceUser &&
    !['BUYER', 'SELLER'].includes(authStore.role)
  ) {

    return {
      name: authStore.isAdmin
        ? 'user-management'
        : 'home'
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
          name: 'login',

          query: {
            redirect: to.fullPath
          }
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