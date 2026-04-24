import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

// ——— 前台布局 ———
const PortalLayout = () => import('@/layouts/PortalLayout.vue')

// ——— 前台页面 ———
const Home        = () => import('@/views/portal/Home.vue')
const About       = () => import('@/views/portal/About.vue')
const News        = () => import('@/views/portal/News.vue')
const NewsDetail  = () => import('@/views/portal/NewsDetail.vue')
const Activities  = () => import('@/views/portal/Activities.vue')
const ActivityDetail = () => import('@/views/portal/ActivityDetail.vue')
const Science     = () => import('@/views/portal/Science.vue')
const Works       = () => import('@/views/portal/Works.vue')
const Recruit     = () => import('@/views/portal/Recruit.vue')
const Resources   = () => import('@/views/portal/Resources.vue')
const Message     = () => import('@/views/portal/Message.vue')
const Contact     = () => import('@/views/portal/Contact.vue')

// ——— 后台 ———
const AdminLogin  = () => import('@/views/admin/Login.vue')
const AdminLayout = () => import('@/layouts/AdminLayout.vue')
const Dashboard   = () => import('@/views/admin/Dashboard.vue')
const AdminAbout  = () => import('@/views/admin/About.vue')
const AdminBanner = () => import('@/views/admin/Banner.vue')
const AdminArticle = () => import('@/views/admin/Article.vue')
const AdminActivity = () => import('@/views/admin/Activity.vue')
const AdminActivitySignup = () => import('@/views/admin/ActivitySignup.vue')
const AdminRecruit = () => import('@/views/admin/Recruit.vue')
const AdminRecruitSignup = () => import('@/views/admin/RecruitSignup.vue')
const AdminWork   = () => import('@/views/admin/Work.vue')
const AdminTeamMember = () => import('@/views/admin/TeamMember.vue')
const AdminResource = () => import('@/views/admin/Resource.vue')
const AdminMessage = () => import('@/views/admin/AdminMessage.vue')
const AdminObservation = () => import('@/views/admin/Observation.vue')

const routes = [
  // ——— 前台 ———
  {
    path: '/',
    component: PortalLayout,
    children: [
      { path: '',           component: Home,           name: 'Home' },
      { path: 'about',      component: About,          name: 'About' },
      { path: 'news',       component: News,           name: 'News' },
      { path: 'news/:id',   component: NewsDetail,     name: 'NewsDetail' },
      { path: 'activities', component: Activities,     name: 'Activities' },
      { path: 'activities/:id', component: ActivityDetail, name: 'ActivityDetail' },
      { path: 'science',    component: Science,        name: 'Science' },
      { path: 'works',      component: Works,          name: 'Works' },
      { path: 'recruit',    component: Recruit,        name: 'Recruit' },
      { path: 'resources',  component: Resources,      name: 'Resources' },
      { path: 'message',    component: Message,        name: 'Message' },
      { path: 'contact',    component: Contact,        name: 'Contact' }
    ]
  },

  // ——— 后台登录 ———
  {
    path: '/admin/login',
    component: AdminLogin,
    name: 'AdminLogin',
    meta: { public: true }
  },

  // ——— 后台（需登录）———
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true },
    children: [
      { path: '',           redirect: '/admin/dashboard' },
      { path: 'dashboard',  component: Dashboard,          name: 'Dashboard' },
      { path: 'about',      component: AdminAbout,         name: 'AdminAbout' },
      { path: 'banner',     component: AdminBanner,        name: 'AdminBanner' },
      { path: 'article',    component: AdminArticle,       name: 'AdminArticle' },
      { path: 'activity',   component: AdminActivity,      name: 'AdminActivity' },
      { path: 'activity/:id/signups', component: AdminActivitySignup, name: 'AdminActivitySignup' },
      { path: 'recruit',    component: AdminRecruit,       name: 'AdminRecruit' },
      { path: 'recruit/:id/signups',  component: AdminRecruitSignup,  name: 'AdminRecruitSignup' },
      { path: 'work',       component: AdminWork,          name: 'AdminWork' },
      { path: 'team-member',component: AdminTeamMember,    name: 'AdminTeamMember' },
      { path: 'resource',   component: AdminResource,      name: 'AdminResource' },
      { path: 'message',    component: AdminMessage,       name: 'AdminMessage' },
      { path: 'observation',component: AdminObservation,   name: 'AdminObservation' }
    ]
  },

  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || { top: 0, behavior: 'smooth' }
  }
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    next('/admin/login')
  } else if (to.name === 'AdminLogin' && auth.isLoggedIn) {
    next('/admin/dashboard')
  } else {
    next()
  }
})

export default router
