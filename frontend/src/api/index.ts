import http from './http'

export const api = {
  register: (data: { name: string; email: string; password: string }) =>
    http.post('/auth/register', data, { silent: true } as any),
  login: (data: { login: string; password: string }) => http.post('/auth/login', data, { silent: true } as any),
  logout: () => http.post('/auth/logout'),
  me: () => http.get('/me'),
  updateNickname: (data: { name: string }) => http.put('/me/nickname', data, { silent: true } as any),

  home: () => http.get('/home'),
  products: (params: { q?: string; category?: string; page?: number; size?: number }) =>
    http.get('/products', { params }),
  productDetail: (slug: string) => http.get(`/products/${slug}`),
  categories: () => http.get('/categories'),

  cart: () => http.get('/cart'),
  addCart: (data: { productId: number; quantity: number }) => http.post('/cart', data, { silent: true } as any),
  updateCartItem: (id: number, data: { quantity: number }) => http.put(`/cart/items/${id}`, data, { silent: true } as any),
  removeCartItem: (id: number) => http.delete(`/cart/items/${id}`),

  placeOrder: (data: { name: string; address: string; phone: string }) =>
    http.post('/orders', data, { silent: true } as any),
  myOrders: () => http.get('/orders'),
  orderDetail: (id: number) => http.get(`/orders/${id}`),
  payOrder: (id: number) => http.post(`/orders/${id}/pay`),
  cancelOrder: (id: number) => http.post(`/orders/${id}/cancel`),

  adminStats: () => http.get('/admin/stats'),
  adminProducts: (params: { page?: number; size?: number }) => http.get('/admin/products', { params }),
  adminProduct: (id: number) => http.get(`/admin/products/${id}`),
  adminCreateProduct: (data: any) => http.post('/admin/products', data, { silent: true } as any),
  adminUpdateProduct: (id: number, data: any) => http.put(`/admin/products/${id}`, data, { silent: true } as any),
  adminDeleteProduct: (id: number) => http.delete(`/admin/products/${id}`, { silent: true } as any),
  adminUploadImage: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/admin/images', formData, { silent: true } as any)
  },

  adminCategories: () => http.get('/admin/categories'),
  adminCategory: (id: number) => http.get(`/admin/categories/${id}`),
  adminCreateCategory: (data: any) => http.post('/admin/categories', data, { silent: true } as any),
  adminUpdateCategory: (id: number, data: any) => http.put(`/admin/categories/${id}`, data, { silent: true } as any),
  adminDeleteCategory: (id: number) => http.delete(`/admin/categories/${id}`, { silent: true } as any),

  adminOrders: () => http.get('/admin/orders'),
  adminOrder: (id: number) => http.get(`/admin/orders/${id}`),
  adminUpdateOrderStatus: (id: number, status: string) =>
    http.patch(`/admin/orders/${id}/status`, { status }, { silent: true } as any),

  adminUsers: () => http.get('/admin/users'),
  adminUser: (id: number) => http.get(`/admin/users/${id}`),
  adminUpdateUser: (id: number, data: { name: string; role: string }) =>
    http.put(`/admin/users/${id}`, data, { silent: true } as any),
  adminDeleteUser: (id: number) => http.delete(`/admin/users/${id}`, { silent: true } as any),
}
