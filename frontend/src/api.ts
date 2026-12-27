const BASE = `${import.meta.env.VITE_BFF_URL ?? 'http://localhost:8084'}/api/bff`;

export interface Product {
  id: string;
  name: string;
  description: string | null;
  imageUrl: string | null;
  price: number;
  currency: string;
  stock: number;
}

export type OrderStatus =
  | 'CREATED'
  | 'PENDING_PAYMENT'
  | 'CONFIRMED'
  | 'PAYMENT_FAILED'
  | 'CANCELLED';

export interface Order {
  id: string;
  currency: string;
  status: OrderStatus;
  items: {
    id: string;
    productId: string;
    productName: string;
    quantity: number;
    unitPrice: number;
    subtotal: number;
  }[];
  totalAmount: number;
  createdAt: string;
  updatedAt: string;
}

export type PaymentOutcome = 'SUCCESS' | 'DECLINED' | 'TIMEOUT' | 'PROVIDER_500';

export class ApiError extends Error {
  /** status 0 means the BFF could not be reached at all. */
  constructor(readonly status: number, message: string) {
    super(message);
  }
}

async function request<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  let response: Response;
  try {
    response = await fetch(BASE + path, {
      method,
      headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
      body: body === undefined ? undefined : JSON.stringify(body),
      signal: AbortSignal.timeout(20_000),
    });
  } catch {
    throw new ApiError(0, 'We can’t reach the store right now. Check that the backend is running, then try again.');
  }
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new ApiError(
      response.status,
      response.status >= 500
        ? 'Part of the store is down right now. Try again in a moment.'
        : (data?.message ?? 'That request didn’t go through.'),
    );
  }
  return data as T;
}

export const api = {
  products: () => request<Product[]>('/products'),
  order: (id: string) => request<Order>(`/orders/${id}`),
  createOrder: (customerId: string, currency: string, items: { productId: string; quantity: number }[]) =>
    request<Order>('/orders', 'POST', { customerId, currency, items }),
  payOrder: (id: string, outcome: PaymentOutcome) =>
    request<{ order: Order }>(`/orders/${id}/payments`, 'POST', { outcome }).then((r) => r.order),
  cancelOrder: (id: string) => request<Order>(`/orders/${id}/cancel`, 'POST'),
  health: () => request<Record<string, { status: string }>>('/health'),
};

export const errorMessage = (error: unknown) =>
  error instanceof Error ? error.message : 'Something went wrong.';
