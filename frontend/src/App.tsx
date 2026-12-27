import { ReceiptText, ShoppingBag, X } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { Link, NavLink, Route, Routes, useLocation, useNavigationType } from 'react-router-dom';
import { api } from './api';
import { money } from './catalog';
import { CheckoutPage } from './pages/Checkout';
import { HomePage } from './pages/Home';
import { OrderPage } from './pages/Order';
import { OrdersPage } from './pages/Orders';
import { ProductPage } from './pages/Product';
import { useShop } from './shop';
import { ThemeToggle } from './theme';
import { Empty, Quantity, Tile } from './ui';

export function App() {
  const { pathname } = useLocation();
  const navigation = useNavigationType();
  const { count, setCartOpen } = useShop();

  useEffect(() => {
    // Going back to the store restores its own scroll position.
    if (navigation !== 'POP' || pathname !== '/') window.scrollTo(0, 0);
    setCartOpen(false);
  }, [pathname, navigation, setCartOpen]);

  return (
    <>
      <header className="topbar">
        <Link to="/" className="brand">
          <svg viewBox="0 0 32 32" width="30" height="30" aria-hidden="true">
            <rect width="32" height="32" rx="9" fill="var(--mark)" />
            <path d="M8 24 16 7l8 17" fill="none" stroke="var(--on-mark)" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
          <span>Aegis<span className="brand-more"> Store</span></span>
        </Link>
        <nav>
          <ThemeToggle />
          <NavLink to="/orders" className="btn btn-ghost"><ReceiptText size={18} /> <span>Orders</span></NavLink>
          <button className="btn btn-dark" onClick={() => setCartOpen(true)} aria-label={`Open cart, ${count} items`}>
            <ShoppingBag size={18} /> <span>Cart</span>
            {count > 0 && <b className="count" key={count}>{count}</b>}
          </button>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/products/:id" element={<ProductPage />} />
          <Route path="/checkout" element={<CheckoutPage />} />
          <Route path="/orders" element={<OrdersPage />} />
          <Route path="/orders/:id" element={<OrderPage key={pathname} />} />
          <Route path="*" element={
            <Empty title="This page doesn’t exist"><Link className="btn btn-dark" to="/">Back to the store</Link></Empty>
          } />
        </Routes>
      </main>
      <ServiceStatus />
      <CartDrawer />
    </>
  );
}

function CartDrawer() {
  const { cartOpen, setCartOpen, lines, total, setQuantity } = useShop();
  const dialog = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    if (cartOpen) dialog.current?.showModal();
    else dialog.current?.close();
  }, [cartOpen]);

  return (
    <dialog
      ref={dialog}
      className="drawer"
      aria-label="Cart"
      onClose={() => setCartOpen(false)}
      onClick={(event) => event.target === dialog.current && setCartOpen(false)}
    >
      <div className="drawer-body">
        <header>
          <h2>Your cart</h2>
          <button className="icon-btn" aria-label="Close cart" onClick={() => setCartOpen(false)}><X size={20} /></button>
        </header>
        {lines.length === 0 ? (
          <Empty title="Nothing in here yet">
            <button className="btn btn-dark" onClick={() => setCartOpen(false)}>Keep browsing</button>
          </Empty>
        ) : (
          <>
            <ul className="lines">
              {lines.map(({ product, quantity }) => (
                <li key={product.id}>
                  <Tile name={product.name} imageUrl={product.imageUrl} size="thumb" />
                  <div className="line-main">
                    <Link to={`/products/${product.id}`}>{product.name}</Link>
                    <Quantity product={product} />
                  </div>
                  <div className="line-end">
                    <strong>{money(product.price * quantity, product.currency)}</strong>
                    <button className="link" onClick={() => setQuantity(product, 0)}>Remove</button>
                  </div>
                </li>
              ))}
            </ul>
            <footer>
              <div className="total"><span>Total</span><strong>{money(total, lines[0].product.currency)}</strong></div>
              <Link className="btn btn-lime btn-big" to="/checkout" onClick={() => setCartOpen(false)}>Check out</Link>
            </footer>
          </>
        )}
      </div>
    </dialog>
  );
}

function ServiceStatus() {
  const [down, setDown] = useState<string[] | null>(null);

  useEffect(() => {
    const check = () =>
      api.health().then(
        (health) => setDown(Object.keys(health).filter((name) => health[name].status !== 'UP')),
        () => setDown(['store']),
      );
    check();
    const timer = setInterval(check, 20_000);
    return () => clearInterval(timer);
  }, []);

  return (
    <footer className={down?.length ? 'status status-down' : 'status'} aria-live="polite">
      {down && (
        <span className={down.length ? 'stock stock-out' : 'stock stock-ok'}>
          {down.length ? `Having trouble: ${down.join(', ')}` : 'All services running'}
        </span>
      )}
    </footer>
  );
}
