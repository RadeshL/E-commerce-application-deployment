import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import ProductsView from './ProductsView.vue'

function jsonResponse(data, status = 200) {
  return {
    ok: status >= 200 && status < 300,
    status,
    text: vi.fn().mockResolvedValue(data === null ? '' : JSON.stringify(data)),
  }
}

describe('ProductsView', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('loads products and filters them by name', async () => {
    fetch.mockResolvedValue(jsonResponse([
      { id: 'mug-1', name: 'Stoneware Mug', price: 12.5, stock: 3 },
      { id: 'lamp-1', name: 'Desk Lamp', price: 34.99, stock: 0 },
    ]))

    const wrapper = mount(ProductsView)
    await flushPromises()

    expect(wrapper.text()).toContain('Stoneware Mug')
    expect(wrapper.text()).toContain('$12.50')
    expect(wrapper.text()).toContain('Out of stock')
    expect(wrapper.findAll('button.text-action')[1].element.disabled).toBe(true)

    await wrapper.get('input[placeholder="Find something"]').setValue('MUG')

    expect(wrapper.text()).toContain('Stoneware Mug')
    expect(wrapper.text()).not.toContain('Desk Lamp')
  })

  it('shows the server error when products cannot be loaded', async () => {
    fetch.mockResolvedValue(jsonResponse('Database unavailable', 500))

    const wrapper = mount(ProductsView)
    await flushPromises()

    expect(wrapper.text()).toContain('Could not load products.')
    expect(wrapper.text()).toContain('Database unavailable')
  })

  it('submits a trimmed product with numeric price and stock, then refreshes', async () => {
    fetch
      .mockResolvedValueOnce(jsonResponse([]))
      .mockResolvedValueOnce(jsonResponse({ id: 'mug-2', name: 'Travel Mug', price: 12.5, stock: 4 }))
      .mockResolvedValueOnce(jsonResponse([
        { id: 'mug-2', name: 'Travel Mug', price: 12.5, stock: 4 },
      ]))

    const wrapper = mount(ProductsView)
    await flushPromises()

    await wrapper.get('input[placeholder="e.g. Stoneware mug"]').setValue('  Travel Mug  ')
    await wrapper.get('input[placeholder="0.00"]').setValue('12.50')
    await wrapper.get('input[placeholder="0"]').setValue('4')
    await wrapper.get('form').trigger('submit')
    await flushPromises()

    expect(fetch.mock.calls[1][0]).toBe('/api/prod/add')
    expect(JSON.parse(fetch.mock.calls[1][1].body)).toEqual({
      name: 'Travel Mug',
      price: 12.5,
      stock: 4,
    })
    expect(wrapper.text()).toContain('Travel Mug')
    expect(wrapper.text()).toContain('Product added')
  })

  it('increments an existing cart row and emits a cart update', async () => {
    const product = { id: 'mug-1', name: 'Stoneware Mug', price: 12.5, stock: 3 }
    fetch
      .mockResolvedValueOnce(jsonResponse([product]))
      .mockResolvedValueOnce(jsonResponse([{ id: 'cart-1', name: product.name, qty: 2 }]))
      .mockResolvedValueOnce(jsonResponse({ id: 'cart-1', name: product.name, qty: 3 }))

    const wrapper = mount(ProductsView)
    await flushPromises()
    await wrapper.get('button.text-action').trigger('click')
    await flushPromises()

    expect(fetch.mock.calls[2][0]).toBe('/api/cart/add')
    expect(JSON.parse(fetch.mock.calls[2][1].body)).toEqual({
      id: 'cart-1',
      name: 'Stoneware Mug',
      qty: 3,
    })
    expect(wrapper.emitted('cart-updated')).toHaveLength(1)
  })
})
