export type OrderStatus = 'PENDING' | 'PAID' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'
export type UserRole = 'USER' | 'ADMIN'

export interface User {
  id: number
  name: string
  email: string
  role: UserRole
  totalSpent: number
  membershipLevel: number
  tierName: string
  tierRate: number
  createdAt: string
}

export interface Product {
  id: number
  name: string
  slug: string
  description: string | null
  price: number
  image: string | null
  stock: number
  categoryId: number
  categoryName: string | null
  categorySlug: string | null
  createdAt: string
}

export interface Category {
  id: number
  name: string
  slug: string
  description: string | null
  image: string | null
  productCount: number
}

export interface Tier {
  level: number
  name: string
  threshold: number
  rate: number
}

export interface HomeData {
  featured: Product[]
  categories: Category[]
}

export interface ProductDetailData {
  product: Product
  related: Product[]
}

export interface PageResult<T> {
  list: T[]
  total: number
  page: number
  size: number
  totalPages: number
}

export interface CartItemView {
  id: number
  productId: number
  name: string
  slug: string
  price: number
  image: string | null
  stock: number
  quantity: number
}

export interface CartView {
  items: CartItemView[]
  itemCount: number
  originalTotal: number
  discountedTotal: number
  discountAmount: number
  tier: Tier
}

export interface OrderItemView {
  id: number
  productId: number
  name: string
  slug: string
  image: string | null
  quantity: number
  price: number
}

export interface OrderUserView {
  id: number
  name: string
  email: string
}

export interface Order {
  id: number
  userId: number
  status: OrderStatus
  total: number
  originalTotal: number | null
  discountAmount: number
  shippingName: string | null
  shippingAddress: string | null
  shippingPhone: string | null
  createdAt: string
  updatedAt: string
  user: OrderUserView | null
  items: OrderItemView[]
}

export interface AdminStats {
  productCount: number
  categoryCount: number
  userCount: number
  orderCount: number
  pendingOrders: number
  revenue: number
  recentOrders: Order[]
}

export interface AdminUser {
  id: number
  name: string
  email: string
  role: UserRole
  totalSpent: number
  membershipLevel: number
  tierName: string
  tierRate: number
  createdAt: string
  orderCount: number
}

export interface UserDetail {
  user: AdminUser
  orders: Order[]
}

export const ORDER_STATUS_LABELS: Record<OrderStatus, string> = {
  PENDING: '待支付',
  PAID: '已支付',
  SHIPPED: '已发货',
  DELIVERED: '已完成',
  CANCELLED: '已取消',
}

export const ORDER_STATUS_COLORS: Record<OrderStatus, string> = {
  PENDING: 'bg-amber-100 text-amber-800',
  PAID: 'bg-blue-100 text-blue-800',
  SHIPPED: 'bg-violet-100 text-violet-800',
  DELIVERED: 'bg-emerald-100 text-emerald-800',
  CANCELLED: 'bg-gray-100 text-gray-600',
}

export const ALL_STATUSES: OrderStatus[] = ['PENDING', 'PAID', 'SHIPPED', 'DELIVERED', 'CANCELLED']

export const MEMBERSHIP_TIERS = [
  { level: 0, name: '普通用户', threshold: 0, rate: 1, badge: '', discount: '无' },
  { level: 1, name: '心悦1', threshold: 800_000, rate: 0.98, badge: 'bg-amber-100 text-amber-800', discount: '9.8折' },
  { level: 2, name: '心悦2', threshold: 8_000_000, rate: 0.95, badge: 'bg-blue-100 text-blue-800', discount: '9.5折' },
  { level: 3, name: '心悦3', threshold: 80_000_000, rate: 0.9, badge: 'bg-violet-100 text-violet-800', discount: '9折' },
] as const

export function tierInfo(level: number) {
  return MEMBERSHIP_TIERS.find((t) => t.level === level) ?? MEMBERSHIP_TIERS[0]
}
