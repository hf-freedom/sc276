import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Devices from '../views/Devices.vue'
import Tasks from '../views/Tasks.vue'
import Events from '../views/Events.vue'
import Strategies from '../views/Strategies.vue'
import Statistics from '../views/Statistics.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/devices', component: Devices },
  { path: '/tasks', component: Tasks },
  { path: '/events', component: Events },
  { path: '/strategies', component: Strategies },
  { path: '/statistics', component: Statistics }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
