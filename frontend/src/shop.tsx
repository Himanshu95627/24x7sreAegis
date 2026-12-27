import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { api, errorMessage, type Product } from './api';

export interface Address {
  name: string;
  line: string;
  city: string;
  postcode: string;
  phone: string;
}

/** What this browser remembers about an order; the order itself lives in the backend. */
export interface SavedOrder {
  id: string;
  address: Address;
}

export interface CartLine {
  product: Product;
  quantity: number;
}

interface Shop {
  products: Product[] | null;
  loadError: string | null;
  reload: () => void;
  lines: CartLine[];
  count: number;
  total: number;
  quantityOf: (productId: string) => number;
  setQuantity: (product: Product, quantity: number) => void;
  clearCart: () => void;
  cartOpen: boolean;
  setCartOpen: (open: boolean) => void;
  savedOrders: SavedOrder[];
  saveOrder: (order: SavedOrder) => void;
  customerId: string;
}

const ShopContext = createContext<Shop | null>(null);

function useStored<T>(key: string, initial: () => T) {
  const [value, setValue] = useState<T>(() => {
    try {
      const raw = localStorage.getItem(key);
      return raw ? (JSON.parse(raw) as T) : initial();
    } catch {
      return initial();
    }
  });
  useEffect(() => {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch {
      // Storage blocked or full: the store still works for this visit.
    }
  }, [key, value]);
  return [value, setValue] as const;
}

export function ShopProvider({ children }: { children: ReactNode }) {
  const [products, setProducts] = useState<Product[] | null>(null);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [cart, setCart] = useStored<Record<string, number>>('aegis.cart', () => ({}));
  const [savedOrders, setSavedOrders] = useStored<SavedOrder[]>('aegis.orders', () => []);
  const [customerId] = useStored('aegis.customer', () => `guest-${Math.random().toString(36).slice(2, 10)}`);
  const [cartOpen, setCartOpen] = useState(false);

  const reload = useCallback(() => {
    setLoadError(null);
    api.products().then(setProducts, (error) => setLoadError(errorMessage(error)));
  }, []);
  useEffect(reload, [reload]);

  // Prices always come from the catalog; the cart only remembers quantities.
  const lines = useMemo(
    () =>
      Object.entries(cart).flatMap(([id, wanted]) => {
        const product = products?.find((p) => p.id === id);
        const quantity = Math.min(wanted, product?.stock ?? 0);
        return product && quantity > 0 ? [{ product, quantity }] : [];
      }),
    [cart, products],
  );

  const setQuantity = useCallback(
    (product: Product, quantity: number) =>
      setCart((current) => {
        const { [product.id]: _removed, ...rest } = current;
        const next = Math.min(quantity, product.stock);
        return next > 0 ? { ...current, [product.id]: next } : rest;
      }),
    [setCart],
  );

  const shop: Shop = {
    products,
    loadError,
    reload,
    lines,
    count: lines.reduce((sum, line) => sum + line.quantity, 0),
    total: lines.reduce((sum, line) => sum + Math.round(line.product.price * 100) * line.quantity, 0) / 100,
    quantityOf: (id) => lines.find((line) => line.product.id === id)?.quantity ?? 0,
    setQuantity,
    clearCart: () => setCart({}),
    cartOpen,
    setCartOpen,
    savedOrders,
    saveOrder: (order) => setSavedOrders((current) => [order, ...current]),
    customerId,
  };

  return <ShopContext.Provider value={shop}>{children}</ShopContext.Provider>;
}

export function useShop() {
  const shop = useContext(ShopContext);
  if (!shop) throw new Error('useShop must be used inside ShopProvider');
  return shop;
}
