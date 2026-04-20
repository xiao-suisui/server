import { createRouter, createWebHistory } from 'vue-router'
import ScreenView from '../views/screen/ScreenView.vue'
import ManageView from '../views/manage/ManageView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'screen', component: ScreenView },
    { path: '/manage', name: 'manage', component: ManageView },
  ],
})

export default router

