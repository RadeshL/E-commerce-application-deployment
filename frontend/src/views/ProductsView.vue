<script setup>
import { computed, onMounted, ref } from 'vue'
import { AlertCircle, ArrowUpRight, LoaderCircle, Plus, Search, Trash2 } from '@lucide/vue'

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
const products = ref([])
const loading = ref(true)
const error = ref('')
const search = ref('')
const saving = ref(false)
const toast = ref('')
const form = ref({ name: '', price: '', stock: '' })
const filteredProducts = computed(() => products.value.filter((product) =>
  product.name?.toLowerCase().includes(search.value.trim().toLowerCase()),
))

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

async function loadProducts() {
  loading.value = true
  error.value = ''
  try {
    products.value = await request('/prod/all')
  } catch (issue) {
    error.value = `Could not load products. ${issue.message}`
  } finally {
    loading.value = false
  }
}

async function addProduct() {
  if (!form.value.name.trim() || Number(form.value.price) < 0 || Number(form.value.stock) < 0) return
  saving.value = true
  error.value = ''
  try {
    await request('/prod/add', {
      method: 'POST',
      body: JSON.stringify({
        name: form.value.name.trim(),
        price: Number(form.value.price),
        stock: Number(form.value.stock),
      }),
    })
    form.value = { name: '', price: '', stock: '' }
    await loadProducts()
    flash('Product added')
  } catch (issue) {
    error.value = `Could not add product. ${issue.message}`
  } finally {
    saving.value = false
  }
}

async function removeProduct(product) {
  if (!product.id || !window.confirm(`Remove ${product.name} from the catalog?`)) return
  error.value = ''
  try {
    await request(`/prod/${encodeURIComponent(product.id)}`, { method: 'DELETE' })
    products.value = products.value.filter((item) => item.id !== product.id)
    flash('Product removed')
  } catch (issue) {
    error.value = `Could not remove product. ${issue.message}`
  }
}

async function addToCart(product) {
  error.value = ''
  try {
    const cart = await request('/cart/all')
    const existing = cart.find((item) => item.name === product.name)
    await request('/cart/add', {
      method: 'POST',
      body: JSON.stringify({
        ...(existing?.id ? { id: existing.id } : {}),
        name: product.name,
        qty: (existing?.qty || 0) + 1,
      }),
    })
    flash(`${product.name} added to cart`)
    emitCartUpdate()
  } catch (issue) {
    error.value = `Could not add item to cart. ${issue.message}`
  }
}

let toastTimer
function flash(message) {
  toast.value = message
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toast.value = '' }, 2400)
}

const emit = defineEmits(['cart-updated'])
function emitCartUpdate() { emit('cart-updated') }
function formatPrice(price) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(price || 0)
}

onMounted(loadProducts)
</script>

<template>
  <section class="page-heading">
    <div>
      <p class="eyebrow">The collection</p>
      <h1>Good things,<br /><span>well chosen.</span></h1>
      <p class="heading-copy">Everyday pieces made to earn their place.</p>
    </div>
    <div class="heading-stamp"><span>01</span><i></i><span>PRODUCTS</span></div>
  </section>

  <section class="catalog-layout">
    <aside class="catalog-tools">
      <div class="section-label"><span>CATALOG</span><span>{{ products.length.toString().padStart(2, '0') }} ITEMS</span></div>
      <label class="search-field"><Search :size="17" /><input v-model="search" type="search" placeholder="Find something" /></label>
      <form class="add-form" @submit.prevent="addProduct">
        <div class="section-label"><span>ADD A PRODUCT</span><Plus :size="15" /></div>
        <label>Product name<input v-model="form.name" required maxlength="100" placeholder="e.g. Stoneware mug" /></label>
        <div class="form-row">
          <label>Price<input v-model="form.price" required type="number" min="0" step="0.01" placeholder="0.00" /></label>
          <label>Stock<input v-model="form.stock" required type="number" min="0" step="1" placeholder="0" /></label>
        </div>
        <button class="button button-dark add-button" type="submit" :disabled="saving">
          <LoaderCircle v-if="saving" class="spin" :size="16" />
          <Plus v-else :size="16" /> {{ saving ? 'Adding' : 'Add to catalog' }}
        </button>
      </form>
      <p class="side-note"><span class="note-dot"></span>Stock levels shown are managed in your catalog.</p>
    </aside>

    <div class="product-area">
      <div class="product-toolbar"><span>All products</span><span>Sort: <strong>Featured</strong></span></div>
      <div v-if="error" class="notice notice-error"><AlertCircle :size="18" /><span>{{ error }}</span></div>
      <div v-if="loading" class="state-message"><LoaderCircle class="spin" :size="20" /> Loading products</div>
      <div v-else-if="filteredProducts.length" class="product-grid">
        <article v-for="(product, index) in filteredProducts" :key="product.id || `${product.name}-${index}`" class="product-card">
          <div class="product-art" :class="`art-${index % 4}`">
            <span class="art-index">{{ String(index + 1).padStart(2, '0') }}</span>
            <span class="art-orbit"></span>
            <span class="art-object">{{ product.name?.slice(0, 1).toUpperCase() || '•' }}</span>
            <button class="icon-button remove-button" type="button" title="Remove product" aria-label="Remove product" @click="removeProduct(product)"><Trash2 :size="16" /></button>
          </div>
          <div class="product-info">
            <div class="product-title-row"><h2>{{ product.name }}</h2><span class="product-price">{{ formatPrice(product.price) }}</span></div>
            <div class="product-meta"><span>{{ product.stock > 0 ? `${product.stock} in stock` : 'Out of stock' }}</span><button class="text-action" :disabled="!product.stock" @click="addToCart(product)">Add <ArrowUpRight :size="14" /></button></div>
          </div>
        </article>
      </div>
      <div v-else class="empty-state"><span class="empty-glyph">○</span><h2>{{ search ? 'Nothing found' : 'A little room to begin' }}</h2><p>{{ search ? 'Try another product name.' : 'Add your first product using the form.' }}</p></div>
    </div>
  </section>
  <Transition name="toast"><div v-if="toast" class="toast-message">{{ toast }}</div></Transition>
</template>