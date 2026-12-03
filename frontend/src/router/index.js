
import {
  createRouter,
  createWebHashHistory
} from 'vue-router'

import MainLayout from '@/layouts/MainLayout.vue'
import AccountLayout from '@/layouts/AccountLayout.vue'

const routes = [

  // Temporary homepage redirect
  {
    path: '/',
    redirect: '/admin/users'
  },

  // Admin routes
  {
    path: '/admin/users',
    name: 'user-management',

    component: () =>
      import(
        '@/features/user/views/UserManagementView.vue'
      ),

    meta: {
      title: 'User Management'
    }
  },

  // Marketplace routes
  {
    path: '/',
    component: MainLayout,

    children: [

      // Public user profile
      {
        path: 'users/:id',
        name: 'user-profile',

        component: () =>
          import(
            '@/features/user/views/UserProfileView.vue'
          ),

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

        children: [

          // My Profile
          {
            path: 'profile',
            name: 'my-profile',

            component: () =>
              import(
                '@/features/user/views/MyProfileView.vue'
              ),

            meta: {
              title: 'My Profile'
            }
          },

          // Edit Profile
          {
            path: 'profile/edit',
            name: 'edit-profile',

            component: () =>
              import(
                '@/features/user/views/EditProfileView.vue'
              ),

            meta: {
              title: 'Edit Profile'
            }
          }

        ]
      }

    ]
  }

]

const router = createRouter({

  history: createWebHashHistory(),

  routes,

  scrollBehavior(to, from, savedPosition) {

    if (savedPosition) {
      return savedPosition
    }

    return {
      top: 0
    }

  }

})

// Dynamic browser tab title
router.afterEach((to, from, failure) => {

  if (failure) return

  document.title = to.meta.title
    ? `${to.meta.title} | TetraXchange`
    : 'TetraXchange'

})

export default router
