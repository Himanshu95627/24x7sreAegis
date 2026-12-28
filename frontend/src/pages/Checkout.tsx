import { useState, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, errorMessage, type PaymentOutcome } from '../api';
import { money } from '../catalog';
import { useShop, type Address } from '../shop';
import { Alert, Empty, PaymentPicker, Tile } from '../ui';

const FIELDS: { key: keyof Address; label: string; autoComplete: string; type?: string; wide?: boolean }[] = [
  { key: 'name', label: 'Full name', autoComplete: 'name', wide: true },
  { key: 'line', label: 'Street address', autoComplete: 'street-address', wide: true },
  { key: 'city', label: 'City', autoComplete: 'address-level2' },
  { key: 'postcode', label: 'PIN code', autoComplete: 'postal-code' },
  { key: 'phone', label: 'Phone', autoComplete: 'tel', type: 'tel', wide: true },
];

export function CheckoutPage() {
  const { lines, total, products, loadError, reload, customerId, savedOrders, saveOrder, clearCart } = useShop();
  const navigate = useNavigate();
  const [address, setAddress] = useState<Address>(
    savedOrders[0]?.address ?? { name: '', line: '', city: '', postcode: '', phone: '' },
  );
  const [outcome, setOutcome] = useState<PaymentOutcome>('SUCCESS');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  if (loadError) {
    return (
      <Empty title="Your cart didn’t load">
        <p>{loadError}</p>
        <button className="btn btn-dark" onClick={reload}>Try again</button>
      </Empty>
    );
  }
  if (!products) return <div className="card skeleton skeleton-page" aria-busy="true" aria-label="Loading" />;
  if (lines.length === 0 && !busy) {
    return <Empty title="Your cart is empty"><Link className="btn btn-dark" to="/">Find something good</Link></Empty>;
  }

  const currency = lines[0]?.product.currency ?? 'INR';

  async function placeOrder(event: FormEvent) {
    event.preventDefault();
    if (busy) return;
    setBusy(true);
    setError(null);
    try {
      const order = await api.createOrder(
        customerId,
        currency,
        lines.map(({ product, quantity }) => ({ productId: product.id, quantity })),
      );
      saveOrder({ id: order.id, address });

      // The order exists from here on, so payment problems belong on its page.
      let paymentError: string | undefined;
      try {
        await api.payOrder(order.id, outcome);
      } catch (failure) {
        paymentError = errorMessage(failure);
      }
      navigate(`/orders/${order.id}`, { replace: true, state: { paymentError } });
      clearCart();
      reload(); // The order took stock, so show what is left.
    } catch (failure) {
      // The backend refers to products by ID; shoppers know them by name.
      setError(lines.reduce((text, { product }) => text.replace(product.id, product.name), errorMessage(failure)));
      setBusy(false);
      reload(); // Stock or price may have changed.
    }
  }

  return (
    <>
      <h1 className="page-title">Checkout</h1>
      <form className="checkout" onSubmit={placeOrder}>
        <div className="stack">
          <section className="panel">
            <h2>Where’s it going?</h2>
            <div className="fields">
              {FIELDS.map((field) => (
                <label key={field.key} className={field.wide ? 'field wide' : 'field'}>
                  {field.label}
                  <input
                    required
                    type={field.type ?? 'text'}
                    autoComplete={field.autoComplete}
                    value={address[field.key]}
                    onChange={(event) => setAddress({ ...address, [field.key]: event.target.value })}
                  />
                </label>
              ))}
            </div>
            <p className="hint">Your address stays in this browser. The store doesn’t save it yet.</p>
          </section>
          <section className="panel">
            <h2>Payment</h2>
            <PaymentPicker value={outcome} onChange={setOutcome} />
            <p className="hint">This is a test store. No card needed, and no real money moves.</p>
          </section>
        </div>
        <aside className="panel summary">
          <h2>Your order</h2>
          <ul className="lines">
            {lines.map(({ product, quantity }) => (
              <li key={product.id}>
                <Tile name={product.name} imageUrl={product.imageUrl} size="thumb" />
                <div className="line-main"><span>{product.name}</span><small>Qty {quantity}</small></div>
                <strong>{money(product.price * quantity, product.currency)}</strong>
              </li>
            ))}
          </ul>
          <div className="total"><span>Total</span><strong>{money(total, currency)}</strong></div>
          {error && <Alert>{error}</Alert>}
          <button className="btn btn-lime btn-big" disabled={busy}>
            {busy ? 'Placing your order…' : `Pay ${money(total, currency)}`}
          </button>
        </aside>
      </form>
    </>
  );
}
