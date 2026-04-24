import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: () => import('./views/Home.vue') },
    { path: '/activities', component: () => import('./views/Activities.vue') },
    { path: '/forum', component: () => import('./views/Forum.vue') },
    { path: '/lost-and-found', component: () => import('./views/LostAndFound.vue') },
    { path: '/parking', component: () => import('./views/Parking.vue') },
    { path: '/admin', component: () => import('./views/Admin.vue') },
  ],
})

export default router
