import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import CartView from './CartView.vue'

function jsonResponse(data, status = 200) {
  return {
    ok: status >= 200 && status < 300,
    status,
    text: vi.fn().mockResolvedValue(data === null ? '' : JSON.stringify(data)),
  }
}

function mountCartView() {
  return mount(CartView, {
    global: {
      stubs: { RouterLink: true },
    },
  })
}

describe('CartView', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('loads cart rows and calculates quantity and subtotal from product prices', async () => {
    fetch
      .mockResolvedValueOnce(jsonResponse([
        { id: 'cart-1', name: 'Stoneware Mug', qty: 2 },
      ]))
      .mockResolvedValueOnce(jsonResponse([
        { id: 'mug-1', name: 'Stoneware Mug', price: 12.5, stock: 3 },
      ]))

    const wrapper = mountCartView()
    await flushPromises()

    expect(wrapper.text()).toContain('2 pieces in your cart.')
    expect(wrapper.text()).toContain('$12.50 each')
    expect(wrapper.text()).toContain('$25.00')
    expect(wrapper.text()).toContain('Items (2)')
  })

  it('persists an increased quantity and emits a cart update', async () => {
    fetch
      .mockResolvedValueOnce(jsonResponse([
        { id: 'cart-1', name: 'Stoneware Mug', qty: 2 },
      ]))
      .mockResolvedValueOnce(jsonResponse([
        { id: 'mug-1', name: 'Stoneware Mug', price: 12.5, stock: 3 },
      ]))
      .mockResolvedValueOnce(jsonResponse({
        id: 'cart-1',
        name: 'Stoneware Mug',
        qty: 3,
      }))

    const wrapper = mountCartView()
    await flushPromises()
    await wrapper.get('button[aria-label="Increase quantity"]').trigger('click')
    await flushPromises()

    expect(fetch.mock.calls[2][0]).toBe('/api/cart/add')
    expect(JSON.parse(fetch.mock.calls[2][1].body)).toEqual({
      id: 'cart-1',
      name: 'Stoneware Mug',
      qty: 3,
    })
    expect(wrapper.text()).toContain('3 pieces in your cart.')
    expect(wrapper.emitted('cart-updated')).toHaveLength(1)
  })

  it('deletes a row when its quantity is decreased to zero', async () => {
    fetch
      .mockResolvedValueOnce(jsonResponse([
        { id: 'cart-1', name: 'Stoneware Mug', qty: 1 },
      ]))
      .mockResolvedValueOnce(jsonResponse([
        { id: 'mug-1', name: 'Stoneware Mug', price: 12.5, stock: 3 },
      ]))
      .mockResolvedValueOnce(jsonResponse(null))

    const wrapper = mountCartView()
    await flushPromises()
    await wrapper.get('button[aria-label="Decrease quantity"]').trigger('click')
    await flushPromises()

    expect(fetch.mock.calls[2][0]).toBe('/api/cart/cart-1')
    expect(fetch.mock.calls[2][1].method).toBe('DELETE')
    expect(wrapper.text()).toContain('Your cart is waiting.')
    expect(wrapper.emitted('cart-updated')).toHaveLength(1)
  })
})
