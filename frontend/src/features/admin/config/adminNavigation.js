
import {
  LayoutDashboard,
  Users,
  Package,
  ShoppingBag,
  Gavel,
  ShieldCheck,
  Scale,
  Megaphone,
  ClipboardList,
  Activity,
  Settings
} from 'lucide-vue-next'

export const adminNavigation = [

  {
    label: 'admin.overview',

    items: [
      {
        label: 'admin.dashboard',
        name: 'admin-dashboard',
        icon: LayoutDashboard
      }
    ]
  },

  {
    label: 'admin.marketplace',

    items: [
      {
        label: 'admin.users',
        name: 'user-management',
        icon: Users
      },
      {
        label: 'admin.products',
        name: 'admin-products',
        icon: Package
      },
      {
        label: 'admin.orders',
        name: 'admin-orders',
        icon: ShoppingBag
      },
      {
        label: 'admin.auctions',
        name: 'admin-auctions',
        icon: Gavel
      }
    ]
  },

  {
    label: 'admin.trustSafety',

    items: [
      {
        label: 'admin.moderation',
        name: 'admin-moderation',
        icon: ShieldCheck
      },
      {
        label: 'admin.disputes',
        name: 'admin-disputes',
        icon: Scale
      },
      {
        label: 'admin.announcements',
        name: 'admin-announcements',
        icon: Megaphone
      }
    ]
  },

  {
    label: 'admin.system',

    items: [
      {
        label: 'admin.auditLogs',
        name: 'admin-audit-logs',
        icon: ClipboardList
      },
      {
        label: 'admin.services',
        name: 'admin-services',
        icon: Activity
      },
      {
        label: 'admin.settings',
        name: 'admin-settings',
        icon: Settings
      }
    ]
  }

]

export default adminNavigation
