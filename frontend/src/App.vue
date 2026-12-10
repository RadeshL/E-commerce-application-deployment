<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, RouterView, useRoute } from 'vue-router'
import { ShoppingBag, ShoppingCart } from '@lucide/vue'

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
const route = useRoute()
const cartCount = ref(0)
const activePage = computed(() => route.path === '/cart' ? 'cart' : 'products')

async function loadCartCount() {
  try {
    const response = await fetch(`${API_BASE}/cart/all`)
    if (!response.ok) throw new Error('Unable to load cart')
    const items = await response.json()
    cartCount.value = items.reduce((total, item) => total + (item.qty || 0), 0)
  } catch {
    cartCount.value = 0
  }
}

onMounted(loadCartCount)
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <RouterLink class="wordmark" to="/products" aria-label="Field and Found home">
        <span class="brand-mark"><ShoppingBag :size="18" :stroke-width="1.8" /></span>
        <span>field<span class="wordmark-amp">&</span>found</span>
      </RouterLink>
      <nav class="main-nav" aria-label="Main navigation">
        <RouterLink to="/products" :class="{ selected: activePage === 'products' }">Products</RouterLink>
        <RouterLink to="/cart" :class="{ selected: activePage === 'cart' }">
          <ShoppingCart :size="16" /> Cart <span class="cart-count">{{ cartCount }}</span>
        </RouterLink>
      </nav>
    </header>

    <main class="page-wrap">
      <RouterView @cart-updated="loadCartCount" />
    </main>
    <footer class="site-footer"><span>Considered goods for everyday living.</span><span>Field & Found · 2026</span></footer>
  </div>
</template>