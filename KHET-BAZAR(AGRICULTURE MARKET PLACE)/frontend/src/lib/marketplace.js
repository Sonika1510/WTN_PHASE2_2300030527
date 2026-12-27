// Locally bundled Unsplash photographs; see PROJECT_UI_CORRECTION_REPORT.md for license/source record.
export const categoryFallbacks = { Rice: '/images/fallback-rice.jpg', Wheat: '/images/fallback-wheat.jpg', Pulses: '/images/fallback-pulses.jpg', Vegetables: '/images/fallback-vegetables.jpg', Fruits: '/images/fallback-fruits.jpg', Spices: '/images/fallback-spices.jpg' }
export function productImage(product) {
  if (product?.image) return product.image.startsWith('/products/images/') ? `/api${product.image}` : product.image
  return categoryFallbacks[product?.category] || categoryFallbacks.Rice
}
export const statusMessages = { CONFIRMED: 'Your order has been confirmed.', AWAITING_PAYMENT: 'Your order is awaiting payment.', PAYMENT_COMPLETED: 'Your payment was successful.', STOCK_RESERVED: 'Stock has been reserved for your order.', PACKED: 'Your order has been packed.', SHIPPED: 'Your order has been shipped.', DELIVERED: 'Your order has been delivered.', CANCELLED: 'Your order has been cancelled.' }
export function friendlyNotification(item) { const key = String(item?.type || '').toUpperCase().replaceAll('.', '_'); return statusMessages[key] || item?.message || 'There is an update on your marketplace activity.' }
