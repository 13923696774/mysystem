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
    {
      path: '/admin',
      name: 'Admin',
      component: () => import('../components/MainLayout.vue'),
      meta: { requiresAuth: true, roles: ['ADMIN'] },
      children: [
        {
          path: 'home',
          name: 'AdminHome',
          component: () => import('../views/admin/AdminHome.vue')
        },
        {
          path: 'members',
          name: 'AdminMembers',
          component: () => import('../views/admin/MembersView.vue')
        },
        {
          path: 'staff',
          name: 'AdminStaff',
          component: () => import('../views/admin/StaffView.vue')
        },
        {
          path: 'card-types',
          name: 'AdminCardTypes',
          component: () => import('../views/admin/CardTypeList.vue')
        }
      ]
    },
    {
      path: '/staff',
      name: 'Staff',
      component: () => import('../components/MainLayout.vue'),
      meta: { requiresAuth: true, roles: ['ADMIN', 'STAFF'] },
      children: [
        {
          path: 'home',
          name: 'StaffHome',
          component: () => import('../views/staff/StaffHome.vue')
        }
      ]
    },
    {
      path: '/member',
      name: 'Member',
      component: () => import('../components/MainLayout.vue'),
      meta: { requiresAuth: true, roles: ['MEMBER'] },
      children: [
        {
          path: 'home',
          name: 'MemberHome',
          component: () => import('../views/member/MemberHome.vue')
        }
      ]
    },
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