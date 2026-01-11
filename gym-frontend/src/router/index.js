import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/LoginView.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/auth/RegisterView.vue'),
      meta: { requiresAuth: false }
    },
    {      path: '/admin',      name: 'Admin',      component: () => import('../components/MainLayout.vue'),      meta: { requiresAuth: true, roles: ['ADMIN'] },      children: [        {          path: 'dashboard',          name: 'AdminDashboard',          component: () => import('../views/admin/Dashboard.vue')        },        {          path: 'home',          name: 'AdminHome',          component: () => import('../views/admin/AdminHome.vue')        },        {          path: 'members',          name: 'AdminMembers',          component: () => import('../views/admin/MembersView.vue')        },        {          path: 'staff',          name: 'AdminStaff',          component: () => import('../views/admin/StaffView.vue')        },        {          path: 'courses',          name: 'AdminCourses',          component: () => import('../views/admin/CourseList.vue')        },        {          path: 'card-types',          name: 'AdminCardTypes',          component: () => import('../views/admin/CardTypeList.vue')        },        {          path: 'coaches',          name: 'AdminCoaches',          component: () => import('../views/admin/CoachList.vue')        },        {          path: 'schedules',          name: 'AdminSchedules',          component: () => import('../views/admin/ScheduleList.vue')        },        {          path: 'finance/stats',          name: 'AdminFinanceStats',          component: () => import('../views/admin/FinanceStats.vue')        },        {          path: 'health',          name: 'AdminHealthRecord',          component: () => import('../views/staff/HealthRecordPage.vue')        },        {          path: 'gifts',          name: 'AdminGiftManage',          component: () => import('../views/admin/GiftManagePage.vue')        },        {          path: 'logs/operation',          name: 'AdminOperationLogs',          component: () => import('../views/admin/OperationLogPage.vue')        }
      ]
    },
    {        path: '/staff',        name: 'Staff',        component: () => import('../components/MainLayout.vue'),        meta: { requiresAuth: true, roles: ['ADMIN', 'STAFF'] },        children: [            {                path: 'dashboard',                name: 'StaffDashboard',                component: () => import('../views/admin/Dashboard.vue')            },            {                path: 'home',                name: 'StaffHome',                component: () => import('../views/staff/StaffHome.vue')            },            {            path: 'courses',                name: 'StaffCourses',                component: () => import('../views/admin/CourseList.vue')            },            {            path: 'coaches',                name: 'StaffCoaches',                component: () => import('../views/admin/CoachList.vue')            },            {            path: 'card-types',                name: 'StaffCardTypes',                component: () => import('../views/admin/CardTypeList.vue')            },            {            path: 'schedules',                name: 'StaffSchedules',                component: () => import('../views/admin/ScheduleList.vue')            },            {                path: 'booking-management',                name: 'StaffBookingManagement',                component: () => import('../views/staff/BookingManagement.vue')            },            {          path: 'finance/stats',          name: 'StaffFinanceStats',          component: () => import('../views/admin/FinanceStats.vue')        },        {          path: 'health',          name: 'StaffHealthRecord',          component: () => import('../views/staff/HealthRecordPage.vue')        }
        ]    },
    {
        path: '/member',
        name: 'Member',
        component: () => import('../components/MainLayout.vue'),
        meta: { requiresAuth: true, roles: ['MEMBER'] },
        children: [
            {                path: 'home',                name: 'MemberHome',                component: () => import('../views/member/MemberHome.vue')            },            {                path: 'courses',                name: 'MemberCourses',                component: () => import('../views/member/AvailableCourses.vue')            },            {                path: 'booking',                name: 'MemberBooking',                component: () => import('../views/member/BookingPage.vue')            },            {                path: 'bookings',                name: 'MemberMyBookings',                component: () => import('../views/member/MyBookings.vue')            },            {                path: 'recharge',                name: 'MemberRecharge',                component: () => import('../views/member/RechargePage.vue')            },            {                path: 'transactions',                name: 'MemberTransactions',                component: () => import('../views/member/MyTransactions.vue')            },            {                path: 'health',                name: 'MemberMyHealth',                component: () => import('../views/member/MyHealthPage.vue')            },            {                path: 'signin',                name: 'MemberSignIn',                component: () => import('../views/member/SignInPage.vue')            },            {                path: 'points',                name: 'MemberMyPoints',                component: () => import('../views/member/MyPointsPage.vue')            },            {                path: 'gifts',                name: 'MemberGiftShop',                component: () => import('../views/member/GiftShopPage.vue')        }        ]    },
    {
      path: '/',
      redirect: '/login'
    }
  ]
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const requiresAuth = to.meta.requiresAuth
  const requiredRoles = to.meta.roles

  if (requiresAuth) {
    if (!userStore.token) {
      next('/login')
    } else if (requiredRoles && !requiredRoles.includes(userStore.role)) {
      next('/login')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router