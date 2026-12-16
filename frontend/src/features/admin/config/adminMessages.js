
export const adminMessages = {

  // ==================================================
  // English
  // ==================================================

  en: {
    admin: {

      // General

      console: 'Administration Console',
      administration: 'Administration',
      administrator: 'Administrator',
      session: 'Administrator session',
      marketplace: 'Marketplace',
      toggleSidebar: 'Toggle sidebar',
      signOut: 'Sign out',
      cod: 'Cash on Delivery',

      refresh: 'Refresh',
      search: 'Search',
      reset: 'Reset',
      actions: 'Actions',
      details: 'Details',
      cancel: 'Cancel',
      confirm: 'Confirm',
      save: 'Save',
      create: 'Create',
      close: 'Close',
      edit: 'Edit',
      submit: 'Submit',
      back: 'Back',
      loading: 'Loading...',
      retry: 'Retry',
      viewAll: 'View all',
      all: 'All',
      yes: 'Yes',
      no: 'No',
      unknown: 'Unknown',
      unavailable: 'Unavailable',

      noData: 'No records found',
      noDataDescription: 'No matching records are available.',
      lastUpdated: 'Last updated',

      reason: 'Reason',
      reasonDescription: 'Enter a reason for this administrative action. It will be recorded in the audit log.',
      invalidReason: 'Please enter a reason between 1 and 400 characters.',
      operationSuccess: 'Operation completed successfully.',
      requestFailed: 'Unable to complete the request.',
      requiredField: 'This field is required.',
      invalidInput: 'Please check your input.',
      confirmOperation: 'Are you sure you want to perform this operation?',
      permissionDenied: 'You do not have permission to perform this operation.',

      // Navigation

      overview: 'Overview',
      trustSafety: 'Trust & Safety',
      system: 'System',

      dashboard: 'Dashboard',
      users: 'User Management',
      products: 'Product Management',
      orders: 'Order Management',
      auctions: 'Auction Management',
      moderation: 'Moderation',
      disputes: 'Dispute Management',
      announcements: 'Announcements',
      auditLogs: 'Audit Logs',
      services: 'Service Health',
      settings: 'System Settings',

      // Dashboard

      dashboardPage: {
        description: 'Monitor marketplace operations and system performance.',
        welcome: 'Welcome, {name}',
        welcomeDescription: 'Manage a more sustainable marketplace.',

        totalAccounts: 'Total accounts',
        activeProducts: 'Active listings',
        totalOrders: 'Total orders',
        totalAuctions: 'Total auctions',

        activeAccounts: 'Active accounts',
        suspendedAccounts: 'Suspended accounts',
        buyers: 'Buyers',
        sellers: 'Sellers',
        administrators: 'Administrators',

        accountOverview: 'Account overview',
        orderOverview: 'Order overview',
        moderationOverview: 'Moderation overview',
        productOverview: 'Product overview',
        auctionOverview: 'Auction overview',

        pendingReports: 'Pending reports',
        underReview: 'Under review',
        resolved: 'Resolved',

        openDisputes: 'Open disputes',
        publishedAnnouncements: 'Published announcements',

        registeredServices: 'Registered services',
        availableServices: 'Available services',

        liveData: 'Live service data',
        partialData: 'Some statistics are currently unavailable or not integrated.',
        viewServices: 'View all services'
      },

      // Marketplace Management

      management: {
        usersDescription: 'Manage marketplace accounts and access permissions.',
        productsDescription: 'Monitor marketplace listings and enforce listing policies.',
        ordersDescription: 'Monitor marketplace orders and cash-on-delivery fulfillment.',
        auctionsDescription: 'Monitor auction activity, participation and bidding outcomes.',

        userSearch: 'Username or email',
        productSearch: 'Search products',

        allRoles: 'All roles',
        allStatuses: 'All statuses',
        allCategories: 'All categories',

        suspend: 'Suspend',
        activate: 'Activate',
        restrict: 'Restrict',
        restore: 'Restore',

        userDetails: 'Account details',
        productDetails: 'Product details',
        orderDetails: 'Order details',
        auctionDetails: 'Auction details'
      },

      // Moderation

      moderationPage: {
        description: 'Review marketplace reports and enforce community standards.',

        totalReports: 'Total reports',
        pendingReports: 'Pending reports',
        underReview: 'Under review',
        resolvedReports: 'Resolved reports',
        dismissedReports: 'Dismissed reports',

        reportDetails: 'Report details',
        reportHistory: 'Report history',

        assign: 'Assign to me',
        assigned: 'Assigned successfully',
        startReview: 'Start review',
        updateStatus: 'Update status',
        makeDecision: 'Make decision',
        submitDecision: 'Submit decision',

        resolution: 'Resolution',
        resolutionPlaceholder: 'Enter the resolution of this report.',
        adminNotes: 'Administrator notes',
        notesPlaceholder: 'Enter additional review notes.',

        resolve: 'Resolve',
        dismiss: 'Dismiss',

        allCategories: 'All categories',
        allStatuses: 'All statuses',

        noHistory: 'No moderation history available.',
        decisionSuccess: 'Moderation decision submitted successfully.',
        confirmAssignment: 'Assign this report to your administrator account?',
        confirmDismissal: 'Dismiss this report after review?'
      },

      // Dispute Management

      disputesPage: {
        description: 'Manage marketplace disputes and document their resolutions.',

        totalDisputes: 'Total disputes',
        openDisputes: 'Open disputes',
        underReview: 'Under review',
        resolvedDisputes: 'Resolved disputes',

        createDispute: 'Create dispute',
        disputeDetails: 'Dispute details',

        orderId: 'Order ID',
        subject: 'Subject',
        descriptionLabel: 'Description',

        subjectPlaceholder: 'Enter the dispute subject.',
        descriptionPlaceholder: 'Describe the dispute in detail.',

        startReview: 'Start review',
        resolve: 'Resolve dispute',

        resolution: 'Resolution',
        resolutionPlaceholder: 'Describe how the dispute was resolved.',

        createSuccess: 'Dispute created successfully.',
        reviewSuccess: 'Dispute is now under review.',
        resolveSuccess: 'Dispute resolved successfully.',

        confirmReview: 'Start reviewing this dispute?',
        confirmResolve: 'Confirm the resolution of this dispute?',

        orderNotice: 'Resolving a dispute does not automatically modify the associated order or issue a refund.'
      },

      // Announcements

      announcementsPage: {
        description: 'Communicate important marketplace updates to selected users.',

        totalAnnouncements: 'Total announcements',
        publishedAnnouncements: 'Published announcements',

        createAnnouncement: 'Create announcement',
        announcementDetails: 'Announcement details',

        title: 'Announcement title',
        message: 'Message',
        recipients: 'Recipients',
        recipientUserIds: 'Recipient user IDs',

        titlePlaceholder: 'Enter the announcement title.',
        messagePlaceholder: 'Write your announcement.',
        recipientsPlaceholder: 'Enter user IDs separated by commas.',

        recipientHelp: 'Enter 1–100 valid user profile IDs, not identity account IDs.',

        recipientCount: 'Recipient count',
        deliveredCount: 'Notifications created',

        publish: 'Publish announcement',
        confirmPublish: 'Publish this announcement to the selected recipients?',

        publishSuccess: 'Announcement request completed.',
        invalidRecipients: 'Enter between 1 and 100 valid, positive user IDs.',

        deliveryNotice: 'Created notifications do not guarantee that recipients have read the announcement.',
        partialDelivery: 'Some notifications could not be confirmed.',
        unconfirmedDelivery: 'Notification delivery could not be confirmed.'
      },

      // Audit Logs

      auditLogsPage: {
        description: 'Review recorded administrative actions and maintain accountability.',

        logDetails: 'Audit log details',
        administratorId: 'Administrator ID',
        administratorIdentityId: 'Administrator identity ID',
        administratorUserId: 'Administrator user ID',

        actionType: 'Action type',
        targetService: 'Target service',
        targetType: 'Target type',
        targetId: 'Target ID',

        actionDescription: 'Action description',
        result: 'Result',
        timestamp: 'Timestamp',

        allActions: 'All actions',
        allResults: 'All results',

        readOnlyNotice: 'Audit logs are read-only administrative records.'
      },

      // Service Health

      servicesPage: {
        description: 'Monitor microservice registration and application health.',

        totalServices: 'Monitored services',
        registeredServices: 'Registered services',
        availableServices: 'Available services',
        unavailableServices: 'Unavailable services',

        serviceName: 'Service name',
        registeredInstances: 'Registered instances',
        healthyInstances: 'Healthy instances',

        healthStatus: 'Health status',
        lastChecked: 'Last checked',
        descriptionLabel: 'Description',

        serviceDetails: 'Service details',
        refreshHealth: 'Refresh service health',

        available: 'Available',
        partiallyAvailable: 'Partially available',
        registeredUnhealthy: 'Health unconfirmed',
        notRegistered: 'Not registered',
        discoveryUnavailable: 'Discovery unavailable',

        healthNotice: 'Service health is based on service discovery and application health checks.',
        discoveryNotice: 'Service discovery is currently unavailable. Registration and health counts cannot be confirmed.'
      },

      // System Settings

      settingsPage: {
        description: 'Manage administrative platform settings and preferences.',

        generalSettings: 'General settings',
        platformSettings: 'Platform settings',
        paymentSettings: 'Payment settings',

        platformName: 'Platform name',
        platformNameDescription: 'The platform name stored in administrative settings.',

        supportEmail: 'Support email',
        supportEmailDescription: 'The configured marketplace support email address.',

        adminNotice: 'Administrator notice',
        adminNoticeDescription: 'An internal notice stored in administrative settings.',

        paymentMethod: 'Payment method',
        paymentMethodDescription: 'TetraXchange supports Cash on Delivery only.',

        readOnly: 'Read-only',
        saveChanges: 'Save changes',
        saveSuccess: 'Settings saved successfully.',

        invalidEmail: 'Please enter a valid email address.',
        invalidPlatformName: 'Please enter a valid platform name.',

        settingsNotice: 'These settings are stored by the administration service. Changes may not automatically propagate to other microservices.',

        discardChanges: 'You have unsaved changes. Discard them and continue?',
        partialSave: 'Some settings were saved. Review the remaining changes before trying again.',

        appearance: 'Appearance',
        language: 'Language',
        light: 'Light',
        dark: 'Dark',
        system: 'System'
      },

      // Shared Field Labels

      fields: {
        id: 'ID',

        username: 'Username',
        email: 'Email',
        role: 'Role',
        status: 'Status',
        createdAt: 'Created at',
        updatedAt: 'Updated at',

        productName: 'Product name',
        productId: 'Product ID',
        sellerId: 'Seller ID',
        buyerId: 'Buyer ID',
        userId: 'User ID',
        category: 'Category',
        price: 'Price',
        stock: 'Stock',
        description: 'Description',
        imageId: 'Image ID',

        orderId: 'Order ID',
        totalPrice: 'Order value',
        tradeId: 'Trade ID',
        deliveryAddress: 'Delivery address',
        paymentMethod: 'Payment method',

        auctionId: 'Auction ID',
        startingPrice: 'Starting price',
        highestAmount: 'Highest bid',
        highestBidId: 'Highest bid ID',
        participants: 'Participants',
        capacity: 'Capacity',
        auctionDate: 'Auction date',
        startsAt: 'Starts at',
        entryClosesAt: 'Entry closes',
        endsAt: 'Ends at',
        winnerUserId: 'Winner ID',
        revision: 'Revision',

        reportId: 'Report ID',
        reporterId: 'Reporter ID',
        reporterUserId: 'Reporter user ID',
        evidenceReference: 'Evidence reference',
        reportedUserId: 'Reported user ID',
        targetId: 'Target ID',
        targetType: 'Target type',
        reason: 'Reason',
        resolution: 'Resolution',
        adminNotes: 'Administrator notes',
        assignedAdminId: 'Assigned administrator ID',

        disputeId: 'Dispute ID',
        subject: 'Subject',

        announcementId: 'Announcement ID',
        title: 'Title',
        message: 'Message',
        recipientCount: 'Recipient count',
        deliveredCount: 'Notifications created',

        administratorId: 'Administrator ID',
        administratorIdentityId: 'Administrator identity ID',
        administratorUserId: 'Administrator user ID',

        actionType: 'Action type',
        actionDescription: 'Action description',
        targetService: 'Target service',
        result: 'Result',

        serviceName: 'Service name',
        registeredCount: 'Registered instances',
        healthyCount: 'Healthy instances',
        checkedAt: 'Last checked',

        key: 'Setting',
        value: 'Value'
      },

      // Shared Status Labels

      status: {
        ACTIVE: 'Active',
        INACTIVE: 'Inactive',
        SUSPENDED: 'Suspended',
        RESTRICTED: 'Restricted',
        AVAILABLE: 'Available',
        UNAVAILABLE: 'Unavailable',
        PARTIALLY_AVAILABLE: 'Partially available',
        REGISTERED_UNHEALTHY: 'Health unconfirmed',
        NOT_REGISTERED: 'Not registered',
        DISCOVERY_UNAVAILABLE: 'Discovery unavailable',

        PENDING: 'Pending',
        PROCESSING: 'Processing',
        CONFIRMED: 'Confirmed',
        SHIPPED: 'Shipped',
        DELIVERED: 'Delivered',
        COMPLETED: 'Completed',
        CANCELLED: 'Cancelled',

        SCHEDULED: 'Scheduled',
        UPCOMING: 'Upcoming',
        WAITING: 'Waiting',
        RUNNING: 'Running',
        LIVE: 'Live',
        ENDED: 'Ended',
        CLOSED: 'Closed',
        FINISHED: 'Finished',

        OPEN: 'Open',
        ASSIGNED: 'Assigned',
        UNDER_REVIEW: 'Under review',
        RESOLVED: 'Resolved',
        DISMISSED: 'Dismissed',
        APPROVED: 'Approved',
        REJECTED: 'Rejected',

        PUBLISHED: 'Published',
        PARTIAL: 'Partial',
        UNCONFIRMED: 'Unconfirmed',

        SUCCESS: 'Success',
        FAILURE: 'Failure',
        FAILED: 'Failed',

        UP: 'Healthy',
        DOWN: 'Unhealthy',
        UNKNOWN: 'Unknown',

        ADMIN: 'Administrator',
        BUYER: 'Buyer',
        SELLER: 'Seller'
      }
    }
  },

  // ==================================================
  // Simplified Chinese
  // ==================================================

  'zh-CN': {
    admin: {

      // General

      console: '管理控制台',
      administration: '平台管理',
      administrator: '管理员',
      session: '管理员会话',
      marketplace: '交易市场',
      toggleSidebar: '切换侧边栏',
      signOut: '退出登录',
      cod: '货到付款',

      refresh: '刷新',
      search: '搜索',
      reset: '重置',
      actions: '操作',
      details: '详情',
      cancel: '取消',
      confirm: '确认',
      save: '保存',
      create: '创建',
      close: '关闭',
      edit: '编辑',
      submit: '提交',
      back: '返回',
      loading: '加载中...',
      retry: '重试',
      viewAll: '查看全部',
      all: '全部',
      yes: '是',
      no: '否',
      unknown: '未知',
      unavailable: '暂不可用',

      noData: '暂无记录',
      noDataDescription: '没有符合条件的记录。',
      lastUpdated: '最后更新',

      reason: '操作原因',
      reasonDescription: '请输入本次管理操作的原因，该原因将记录在审计日志中。',
      invalidReason: '请输入1至400个字符的操作原因。',
      operationSuccess: '操作成功。',
      requestFailed: '无法完成请求。',
      requiredField: '此字段为必填项。',
      invalidInput: '请检查输入内容。',
      confirmOperation: '确定要执行此操作吗？',
      permissionDenied: '您没有执行此操作的权限。',

      // Navigation

      overview: '概览',
      trustSafety: '信任与安全',
      system: '系统',

      dashboard: '仪表盘',
      users: '用户管理',
      products: '商品管理',
      orders: '订单管理',
      auctions: '拍卖管理',
      moderation: '内容审核',
      disputes: '纠纷管理',
      announcements: '平台公告',
      auditLogs: '审计日志',
      services: '服务健康状态',
      settings: '系统设置',

      // Dashboard

      dashboardPage: {
        description: '监控交易市场运营情况与系统性能。',
        welcome: '欢迎，{name}',
        welcomeDescription: '共同建设更加可持续的交易市场。',

        totalAccounts: '账户总数',
        activeProducts: '在售商品',
        totalOrders: '订单总数',
        totalAuctions: '拍卖总数',

        activeAccounts: '活跃账户',
        suspendedAccounts: '停用账户',
        buyers: '买家',
        sellers: '卖家',
        administrators: '管理员',

        accountOverview: '账户概览',
        orderOverview: '订单概览',
        moderationOverview: '审核概览',
        productOverview: '商品概览',
        auctionOverview: '拍卖概览',

        pendingReports: '待处理举报',
        underReview: '审核中',
        resolved: '已解决',

        openDisputes: '待处理纠纷',
        publishedAnnouncements: '已发布公告',

        registeredServices: '已注册服务',
        availableServices: '可用服务',

        liveData: '实时服务数据',
        partialData: '部分统计数据暂不可用或尚未集成。',
        viewServices: '查看全部服务'
      },

      // Marketplace Management

      management: {
        usersDescription: '管理交易市场账户及访问权限。',
        productsDescription: '监控商品信息并执行平台商品管理政策。',
        ordersDescription: '监控平台订单及货到付款履约情况。',
        auctionsDescription: '监控拍卖活动、参与情况及竞价结果。',

        userSearch: '用户名或电子邮箱',
        productSearch: '搜索商品',

        allRoles: '全部角色',
        allStatuses: '全部状态',
        allCategories: '全部分类',

        suspend: '停用',
        activate: '启用',
        restrict: '限制',
        restore: '恢复',

        userDetails: '账户详情',
        productDetails: '商品详情',
        orderDetails: '订单详情',
        auctionDetails: '拍卖详情'
      },

      // Moderation

      moderationPage: {
        description: '审核交易市场举报并维护平台社区规范。',

        totalReports: '举报总数',
        pendingReports: '待处理举报',
        underReview: '审核中',
        resolvedReports: '已解决举报',
        dismissedReports: '已驳回举报',

        reportDetails: '举报详情',
        reportHistory: '审核历史',

        assign: '分配给我',
        assigned: '分配成功',
        startReview: '开始审核',
        updateStatus: '更新状态',
        makeDecision: '作出审核决定',
        submitDecision: '提交审核决定',

        resolution: '处理结果',
        resolutionPlaceholder: '请输入本次举报的处理结果。',
        adminNotes: '管理员备注',
        notesPlaceholder: '请输入补充审核备注。',

        resolve: '解决',
        dismiss: '驳回',

        allCategories: '全部分类',
        allStatuses: '全部状态',

        noHistory: '暂无审核历史记录。',
        decisionSuccess: '审核决定提交成功。',
        confirmAssignment: '确定将此举报分配给当前管理员账户吗？',
        confirmDismissal: '确定驳回此已审核的举报吗？'
      },

      // Dispute Management

      disputesPage: {
        description: '管理交易市场纠纷并记录处理结果。',

        totalDisputes: '纠纷总数',
        openDisputes: '待处理纠纷',
        underReview: '处理中',
        resolvedDisputes: '已解决纠纷',

        createDispute: '创建纠纷',
        disputeDetails: '纠纷详情',

        orderId: '订单编号',
        subject: '纠纷主题',
        descriptionLabel: '纠纷描述',

        subjectPlaceholder: '请输入纠纷主题。',
        descriptionPlaceholder: '请详细描述纠纷情况。',

        startReview: '开始处理',
        resolve: '解决纠纷',

        resolution: '处理结果',
        resolutionPlaceholder: '请描述纠纷的处理结果。',

        createSuccess: '纠纷创建成功。',
        reviewSuccess: '纠纷已进入处理状态。',
        resolveSuccess: '纠纷处理成功。',

        confirmReview: '确定开始处理此纠纷吗？',
        confirmResolve: '确定提交此纠纷的处理结果吗？',

        orderNotice: '解决纠纷不会自动修改关联订单或执行退款。'
      },

      // Announcements

      announcementsPage: {
        description: '向指定用户发布重要的平台更新和通知。',

        totalAnnouncements: '公告总数',
        publishedAnnouncements: '已发布公告',

        createAnnouncement: '创建公告',
        announcementDetails: '公告详情',

        title: '公告标题',
        message: '公告内容',
        recipients: '接收用户',
        recipientUserIds: '接收用户编号',

        titlePlaceholder: '请输入公告标题。',
        messagePlaceholder: '请输入公告内容。',
        recipientsPlaceholder: '请输入用户编号，并使用逗号分隔。',

        recipientHelp: '请输入1至100个有效的用户资料编号，而非身份认证账户编号。',

        recipientCount: '接收人数',
        deliveredCount: '已创建通知数',

        publish: '发布公告',
        confirmPublish: '确定向指定用户发布此公告吗？',

        publishSuccess: '公告发布请求已完成。',
        invalidRecipients: '请输入1至100个有效的正整数用户编号。',

        deliveryNotice: '通知创建成功并不代表接收用户已经阅读公告。',
        partialDelivery: '部分通知的发送结果无法确认。',
        unconfirmedDelivery: '无法确认通知发送结果。'
      },

      // Audit Logs

      auditLogsPage: {
        description: '查看已记录的管理操作，确保平台管理过程可追溯。',

        logDetails: '审计日志详情',
        administratorId: '管理员编号',
        administratorIdentityId: '管理员身份账户编号',
        administratorUserId: '管理员用户编号',

        actionType: '操作类型',
        targetService: '目标服务',
        targetType: '目标类型',
        targetId: '目标编号',

        actionDescription: '操作描述',
        result: '操作结果',
        timestamp: '操作时间',

        allActions: '全部操作',
        allResults: '全部结果',

        readOnlyNotice: '审计日志为只读管理记录。'
      },

      // Service Health

      servicesPage: {
        description: '监控微服务注册情况及应用健康状态。',

        totalServices: '监控服务总数',
        registeredServices: '已注册服务',
        availableServices: '可用服务',
        unavailableServices: '不可用服务',

        serviceName: '服务名称',
        registeredInstances: '已注册实例数',
        healthyInstances: '健康实例数',

        healthStatus: '健康状态',
        lastChecked: '最后检查时间',
        descriptionLabel: '描述',

        serviceDetails: '服务详情',
        refreshHealth: '刷新服务状态',

        available: '可用',
        partiallyAvailable: '部分可用',
        registeredUnhealthy: '健康状态未确认',
        notRegistered: '未注册',
        discoveryUnavailable: '服务发现不可用',

        healthNotice: '服务健康状态基于服务发现及应用健康检查结果。',
        discoveryNotice: '服务发现当前不可用，无法确认服务注册数量及健康实例数量。'
      },

      // System Settings

      settingsPage: {
        description: '管理平台行政设置及相关偏好。',

        generalSettings: '常规设置',
        platformSettings: '平台设置',
        paymentSettings: '支付设置',

        platformName: '平台名称',
        platformNameDescription: '存储在管理服务设置中的平台名称。',

        supportEmail: '客服邮箱',
        supportEmailDescription: '平台配置的客服电子邮箱地址。',

        adminNotice: '管理员通知',
        adminNoticeDescription: '存储在管理服务设置中的内部通知。',

        paymentMethod: '支付方式',
        paymentMethodDescription: 'TetraXchange仅支持货到付款。',

        readOnly: '只读',
        saveChanges: '保存修改',
        saveSuccess: '设置保存成功。',

        invalidEmail: '请输入有效的电子邮箱地址。',
        invalidPlatformName: '请输入有效的平台名称。',

        settingsNotice: '这些设置由管理服务存储，修改内容可能不会自动同步至其他微服务。',
        discardChanges: '您有尚未保存的修改，确定放弃修改并继续吗？',
        partialSave: '部分设置已保存，请检查剩余修改后再试。',

        appearance: '外观',
        language: '语言',
        light: '浅色模式',
        dark: '深色模式',
        system: '跟随系统'
      },

      // Shared Field Labels

      fields: {
        id: '编号',

        username: '用户名',
        email: '电子邮箱',
        role: '角色',
        status: '状态',
        createdAt: '创建时间',
        updatedAt: '更新时间',

        productName: '商品名称',
        productId: '商品编号',
        sellerId: '卖家编号',
        buyerId: '买家编号',
        userId: '用户编号',
        category: '商品分类',
        price: '价格',
        stock: '库存',
        description: '描述',
        imageId: '图片编号',

        orderId: '订单编号',
        totalPrice: '订单金额',
        tradeId: '交易编号',
        deliveryAddress: '收货地址',
        paymentMethod: '支付方式',

        auctionId: '拍卖编号',
        startingPrice: '起拍价格',
        highestAmount: '最高出价',
        highestBidId: '最高出价编号',
        participants: '参与人数',
        capacity: '人数上限',
        auctionDate: '拍卖日期',
        startsAt: '开始时间',
        entryClosesAt: '报名截止时间',
        endsAt: '结束时间',
        winnerUserId: '竞拍成功用户编号',
        revision: '版本号',

        reportId: '举报编号',
        reporterId: '举报人编号',
        reporterUserId: '举报用户编号',
        evidenceReference: '证据引用',
        reportedUserId: '被举报用户编号',
        targetId: '目标编号',
        targetType: '目标类型',
        reason: '原因',
        resolution: '处理结果',
        adminNotes: '管理员备注',
        assignedAdminId: '负责管理员编号',

        disputeId: '纠纷编号',
        subject: '主题',

        announcementId: '公告编号',
        title: '标题',
        message: '内容',
        recipientCount: '接收人数',
        deliveredCount: '已创建通知数',

        administratorId: '管理员编号',
        administratorIdentityId: '管理员身份账户编号',
        administratorUserId: '管理员用户编号',

        actionType: '操作类型',
        actionDescription: '操作描述',
        targetService: '目标服务',
        result: '操作结果',

        serviceName: '服务名称',
        registeredCount: '已注册实例数',
        healthyCount: '健康实例数',
        checkedAt: '最后检查时间',

        key: '设置项',
        value: '设置值'
      },

      // Shared Status Labels

      status: {
        ACTIVE: '正常',
        INACTIVE: '未启用',
        SUSPENDED: '已停用',
        RESTRICTED: '已限制',
        AVAILABLE: '可用',
        UNAVAILABLE: '不可用',
        PARTIALLY_AVAILABLE: '部分可用',
        REGISTERED_UNHEALTHY: '健康状态未确认',
        NOT_REGISTERED: '未注册',
        DISCOVERY_UNAVAILABLE: '服务发现不可用',

        PENDING: '待处理',
        PROCESSING: '处理中',
        CONFIRMED: '已确认',
        SHIPPED: '已发货',
        DELIVERED: '已送达',
        COMPLETED: '已完成',
        CANCELLED: '已取消',

        SCHEDULED: '已安排',
        UPCOMING: '即将开始',
        WAITING: '等待中',
        RUNNING: '进行中',
        LIVE: '竞拍中',
        ENDED: '已结束',
        CLOSED: '已关闭',
        FINISHED: '已结束',

        OPEN: '待处理',
        ASSIGNED: '已分配',
        UNDER_REVIEW: '审核中',
        RESOLVED: '已解决',
        DISMISSED: '已驳回',
        APPROVED: '已批准',
        REJECTED: '已拒绝',

        PUBLISHED: '已发布',
        PARTIAL: '部分完成',
        UNCONFIRMED: '未确认',

        SUCCESS: '成功',
        FAILURE: '失败',
        FAILED: '失败',

        UP: '健康',
        DOWN: '不健康',
        UNKNOWN: '未知',

        ADMIN: '管理员',
        BUYER: '买家',
        SELLER: '卖家'
      }
    }
  }
}
