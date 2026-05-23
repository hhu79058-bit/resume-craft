import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/HomePage.vue')
  },
  {
    path: '/create',
    name: 'Create',
    component: () => import('../views/CreatePage.vue')
  },
  {
    path: '/preview/:id?',
    name: 'Preview',
    component: () => import('../views/PreviewPage.vue')
  },
  {
    path: '/agent/:resumeId?',
    name: 'Agent',
    component: () => import('../views/AgentChatPage.vue')
  },
  {
    path: '/history',
    name: 'History',
    component: () => import('../views/HistoryPage.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

export default router
