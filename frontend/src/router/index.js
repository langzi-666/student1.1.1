import { createRouter, createWebHistory } from 'vue-router'
import { getToken, getRole } from '@/utils/auth'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/Admin.vue'),
    meta: {
      title: '管理员首页',
      requiresAuth: true,
      role: 'admin'
    },
    children: [
      {
        path: '',
        redirect: '/admin/students'
      },
      {
        path: 'students',
        name: 'AdminStudents',
        component: () => import('@/views/admin/StudentManagement.vue'),
        meta: {
          title: '学生管理',
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'classes',
        name: 'AdminClasses',
        component: () => import('@/views/admin/ClassManagement.vue'),
        meta: {
          title: '班级管理',
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'courses',
        name: 'AdminCourses',
        component: () => import('@/views/admin/CourseManagement.vue'),
        meta: {
          title: '课程管理',
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'grades',
        name: 'AdminGrades',
        component: () => import('@/views/admin/GradeManagement.vue'),
        meta: {
          title: '成绩管理',
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'notices',
        name: 'AdminNotices',
        component: () => import('@/views/admin/NoticeManagement.vue'),
        meta: {
          title: '通知公告',
          requiresAuth: true,
          role: 'admin'
        }
      },
      {
        path: 'statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/Statistics.vue'),
        meta: {
          title: '数据统计',
          requiresAuth: true,
          role: 'admin'
        }
      }
    ]
  },
  {
    path: '/student',
    name: 'Student',
    component: () => import('@/views/Student.vue'),
    meta: {
      title: '学生首页',
      requiresAuth: true,
      role: 'student'
    },
    children: [
      {
        path: '',
        redirect: '/student/profile'
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('@/views/student/Profile.vue'),
        meta: {
          title: '个人信息',
          requiresAuth: true,
          role: 'student'
        }
      },
      {
        path: 'change-password',
        name: 'StudentChangePassword',
        component: () => import('@/views/student/ChangePassword.vue'),
        meta: {
          title: '修改密码',
          requiresAuth: true,
          role: 'student'
        }
      },
      {
        path: 'courses',
        name: 'StudentCourses',
        component: () => import('@/views/student/Courses.vue'),
        meta: {
          title: '课程列表',
          requiresAuth: true,
          role: 'student'
        }
      },
      {
        path: 'grades',
        name: 'StudentGrades',
        component: () => import('@/views/student/Grades.vue'),
        meta: {
          title: '我的成绩',
          requiresAuth: true,
          role: 'student'
        }
      },
      {
        path: 'notices',
        name: 'StudentNotices',
        component: () => import('@/views/student/Notices.vue'),
        meta: {
          title: '通知公告',
          requiresAuth: true,
          role: 'student'
        }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面不存在'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = getToken()
  const role = getRole()
  
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 学生管理系统` : '学生管理系统'
  
  // 如果访问登录页且已登录，跳转到对应首页
  if (to.path === '/login' && token) {
    if (role === 'admin') {
      next('/admin')
    } else if (role === 'student') {
      next('/student')
    } else {
      next()
    }
    return
  }
  
  // 如果路由需要认证但未登录，跳转到登录页
  if (to.meta.requiresAuth && !token) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }
  
  // 如果路由需要特定角色但角色不匹配，跳转到登录页
  if (to.meta.role && role !== to.meta.role) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }
  
  // 管理员访问学生路由或学生访问管理员路由，跳转到对应首页
  if (token && role) {
    if (to.path.startsWith('/admin') && role !== 'admin') {
      next('/student')
      return
    }
    if (to.path.startsWith('/student') && role !== 'student') {
      next('/admin')
      return
    }
  }
  
  next()
})

export default router

