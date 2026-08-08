export function formatPrice(cents: number): string {
  return `¥${(cents / 100).toFixed(2)}`
}

export function formatDateTime(value: string): string {
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return value
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

export function formatDate(value: string): string {
  return formatDateTime(value).slice(0, 10)
}

export function discountLabel(rate: number): string {
  if (rate >= 1) return '无折扣'
  const v = Math.round(rate * 100)
  return `${v / 10}折`
}
