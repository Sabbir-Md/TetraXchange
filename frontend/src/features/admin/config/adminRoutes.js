
const adminRoutes = {

  path: '/admin',

  component: () =>
    import('../layouts/AdminLayout.vue'),

  redirect: {
    name: 'admin-dashboard'
  },

  meta: {
    requiresAuth: true,
    requiresAdmin: true
  },

  children: [

    {
      path: 'dashboard',
      name: 'admin-dashboard',
      component: () =>
        import('../views/AdminDashboardView.vue'),
      meta: {
        title: 'Dashboard',
        titleKey: 'admin.dashboard'
      }
    },

    {
      path: 'users',
      name: 'user-management',
      component: () =>
        import('../views/AdminUsersView.vue'),
      meta: {
        title: 'User Management',
        titleKey: 'admin.users'
      }
    },

    {
      path: 'products',
      name: 'admin-products',
      component: () =>
        import('../views/AdminProductsView.vue'),
      meta: {
        title: 'Product Management',
        titleKey: 'admin.products'
      }
    },

    {
      path: 'orders',
      name: 'admin-orders',
      component: () =>
        import('../views/AdminOrdersView.vue'),
      meta: {
        title: 'Order Management',
        titleKey: 'admin.orders'
      }
    },

    {
      path: 'auctions',
      name: 'admin-auctions',
      component: () =>
        import('../views/AdminAuctionsView.vue'),
      meta: {
        title: 'Auction Management',
        titleKey: 'admin.auctions'
      }
    },

    {
      path: 'moderation',
      name: 'admin-moderation',
      component: () =>
        import('../views/AdminModerationView.vue'),
      meta: {
        title: 'Moderation',
        titleKey: 'admin.moderation'
      }
    },

    {
      path: 'disputes',
      name: 'admin-disputes',
      component: () =>
        import('../views/AdminDisputesView.vue'),
      meta: {
        title: 'Dispute Management',
        titleKey: 'admin.disputes'
      }
    },

    {
      path: 'announcements',
      name: 'admin-announcements',
      component: () =>
        import('../views/AdminAnnouncementsView.vue'),
      meta: {
        title: 'Announcements',
        titleKey: 'admin.announcements'
      }
    },

    {
      path: 'audit-logs',
      name: 'admin-audit-logs',
      component: () =>
        import('../views/AdminAuditLogsView.vue'),
      meta: {
        title: 'Audit Logs',
        titleKey: 'admin.auditLogs'
      }
    },

    {
      path: 'services',
      name: 'admin-services',
      component: () =>
        import('../views/AdminServicesView.vue'),
      meta: {
        title: 'Service Health',
        titleKey: 'admin.services'
      }
    },

    {
      path: 'settings',
      name: 'admin-settings',
      component: () =>
        import('../views/AdminSettingsView.vue'),
      meta: {
        title: 'System Settings',
        titleKey: 'admin.settings'
      }
    }

  ]
}

export default adminRoutes