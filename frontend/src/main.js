import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import ProductsView from './views/ProductsView.vue'
import CartView from './views/CartView.vue'
import './style.css'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/products' },
    { path: '/products', component: ProductsView },
    { path: '/cart', component: CartView },
  ],
})

createApp(App).use(router).mount('#app')