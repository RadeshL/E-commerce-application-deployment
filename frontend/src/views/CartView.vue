<script setup>
import { computed, onMounted, ref } from 'vue'
import { AlertCircle, ArrowLeft, LoaderCircle, Minus, Plus, ShoppingCart, Trash2 } from '@lucide/vue'
import { RouterLink } from 'vue-router'

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
const items = ref([])
const products = ref([])
const loading = ref(true)
const error = ref('')
const savingId = ref('')
const emit = defineEmits(['cart-updated'])
const totalQuantity = computed(() => items.value.reduce((sum, item) => sum + (item.qty || 0), 0))
const subtotal = computed(() => items.value.reduce((sum, item) => {
  const product = products.value.find((entry) => entry.name === item.name)
  return sum + (Number(product?.price) || 0) * (Number(item.qty) || 0)
}, 0))

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  })
  if (!response.ok) {
    const detail = await response.text()
    throw new Error(detail || `Request failed (${response.status})`)
  }
  const text = await response.text()
  return text ? JSON.parse(text) : null
}

async function loadCart() {
  loading.value = true
  error.value = ''
  try {
    const [cartRows, catalog] = await Promise.all([request('/cart/all'), request('/prod/all')])
    items.value = cartRows
    products.value = catalog
  } catch (issue) {
    error.value = `Could not load your cart. ${issue.message}`
  } finally {
    loading.value = false
  }
}

async function changeQuantity(item, amount) {
  const quantity = (item.qty || 0) + amount
  savingId.value = item.id
  error.value = ''
  try {
    if (quantity <= 0) {
      await request(`/cart/${encodeURIComponent(item.id)}`, { method: 'DELETE' })
      items.value = items.value.filter((entry) => entry.id !== item.id)
    } else {
      const saved = await request('/cart/add', { method: 'POST', body: JSON.stringify({ ...item, qty: quantity }) })
      items.value = items.value.map((entry) => entry.id === item.id ? saved : entry)
    }
    emit('cart-updated')
  } catch (issue) {
    error.value = `Could not update your cart. ${issue.message}`
  } finally {
    savingId.value = ''
  }
}

async function removeItem(item) {
  savingId.value = item.id
  error.value = ''
  try {
    await request(`/cart/${encodeURIComponent(item.id)}`, { method: 'DELETE' })
    items.value = items.value.filter((entry) => entry.id !== item.id)
    emit('cart-updated')
  } catch (issue) {
    error.value = `Could not remove item. ${issue.message}`
  } finally {
    savingId.value = ''
  }
}

function priceFor(item) {
  const product = products.value.find((entry) => entry.name === item.name)
  return Number(product?.price) || 0
}
function formatPrice(price) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(price)
}

onMounted(loadCart)
</script>

<template>
  <section class="page-heading cart-heading">
    <div>
      <p class="eyebrow">Your selection</p>
      <h1>A good place<br /><span>to gather.</span></h1>
      <p class="heading-copy">{{ totalQuantity }} {{ totalQuantity === 1 ? 'piece' : 'pieces' }} in your cart.</p>
    </div>
    <div class="heading-stamp"><span>02</span><i></i><span>YOUR CART</span></div>
  </section>

  <section class="cart-layout">
    <div class="cart-items">
      <div class="section-label"><span>YOUR ITEMS</span><span>{{ items.length.toString().padStart(2, '0') }} LINES</span></div>
      <div v-if="error" class="notice notice-error"><AlertCircle :size="18" /><span>{{ error }}</span></div>
      <div v-if="loading" class="state-message"><LoaderCircle class="spin" :size="20" /> Loading your cart</div>
      <div v-else-if="items.length" class="cart-list">
        <article v-for="item in items" :key="item.id" class="cart-row">
          <div class="cart-thumb"><ShoppingCart :size="23" :stroke-width="1.4" /></div>
          <div class="cart-description"><h2>{{ item.name }}</h2><span>{{ formatPrice(priceFor(item)) }} each</span></div>
          <div class="quantity-control" aria-label="Quantity controls">
            <button type="button" :disabled="savingId === item.id" title="Decrease quantity" aria-label="Decrease quantity" @click="changeQuantity(item, -1)"><Minus :size="14" /></button>
            <span>{{ item.qty }}</span>
            <button type="button" :disabled="savingId === item.id" title="Increase quantity" aria-label="Increase quantity" @click="changeQuantity(item, 1)"><Plus :size="14" /></button>
          </div>
          <strong class="line-total">{{ formatPrice(priceFor(item) * (item.qty || 0)) }}</strong>
          <button class="icon-button cart-remove" type="button" :disabled="savingId === item.id" title="Remove item" aria-label="Remove item" @click="removeItem(item)"><Trash2 :size="16" /></button>
        </article>
      </div>
      <div v-else class="empty-state cart-empty"><span class="empty-glyph"><ShoppingCart :size="28" /></span><h2>Your cart is waiting.</h2><p>Find something useful for the everyday.</p><RouterLink class="button button-dark" to="/products"><ArrowLeft :size="16" /> Browse products</RouterLink></div>
    </div>

    <aside class="order-summary">
      <p class="eyebrow">A small recap</p>
      <h2>Order summary</h2>
      <div class="summary-line"><span>Items ({{ totalQuantity }})</span><span>{{ formatPrice(subtotal) }}</span></div>
      <div class="summary-line"><span>Shipping</span><span class="shipping-note">Calculated later</span></div>
      <div class="summary-rule"></div>
      <div class="summary-total"><span>Subtotal</span><strong>{{ formatPrice(subtotal) }}</strong></div>
      <button class="button button-dark checkout-button" type="button" disabled>Checkout <span>Coming soon</span></button>
      <RouterLink class="continue-link" to="/products"><ArrowLeft :size="15" /> Continue browsing</RouterLink>
    </aside>
  </section>
</template>