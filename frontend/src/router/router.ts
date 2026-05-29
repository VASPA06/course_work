import { createRouter, createWebHistory } from 'vue-router'
const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/pages/simulations/index.vue'),
      name: 'index',
    },
    {
      path: '/simulation/:id',
      component: () => import('@/pages/simulations/simulation.vue'),
      name: 'simulation',
    },
    {
      path: '/simulation/plot',
      component: () => import('@/pages/plot/index.vue'),
      name: 'simulation.plot',
    },
    {
      path: '/simulation/create',
      component: () => import('@/pages/simulations/createSimulation.vue'),
      name: 'simulation.create',
    },
    {
      path: '/sumulation/:id/plots',
      component: () => import('@/pages/plot/index.vue'),
      name: 'simulation.plot',
    }
  ],
})

export default router
