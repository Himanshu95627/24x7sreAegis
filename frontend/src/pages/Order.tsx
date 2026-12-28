import { Ban, Check, Clock, X, type LucideIcon } from 'lucide-react';
import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { api, ApiError, errorMessage, type Order, type OrderStatus, type PaymentOutcome } from '../api';
import { money, shortId, when } from '../catalog';
import { useShop } from '../shop';
import { Alert, Empty, PaymentPicker, StatusPill, Tile } from '../ui';

const COPY: Record<OrderStatus, { title: string; body: string }> = {
  CONFIRMED: { title: 'It’s yours!', body: 'Payment went through and your order is confirmed.' },
  PAYMENT_FAILED: { title: 'Payment didn’t go through', body: 'You haven’t been charged. Try again, or cancel the order.' },
  PENDING_PAYMENT: {
    title: 'Still waiting on the payment',
    body: 'We don’t know yet if the payment went through. Finish it below. You won’t be charged twice.',
  },
  CREATED: { title: 'One step left', body: 'Your order is saved. Pay to confirm it.' },
  CANCELLED: { title: 'Order cancelled', body: 'This order is closed and can’t be paid for.' },
};

export function OrderPage() {
  const { id = '' } = useParams();
  const location = useLocation();
  const { savedOrders, products, reload } = useShop();
  const address = savedOrders.find((o) => o.id === id)?.address;
  const [order, setOrder] = useState<Order | null>(null);
  const [loadError, setLoadError] = useState<ApiError | null>(null);
  const [actionError, setActionError] = useState<string | null>(location.state?.paymentError ?? null);
  const [outcome, setOutcome] = useState<PaymentOutcome>('SUCCESS');
  const [busy, setBusy] = useState(false);
  // Bumped by every action so a slower background refresh can't overwrite its result.
  const revision = useRef(0);

  const load = useCallback(() => {
    const started = revision.current;
    return api.order(id).then(
      (fresh) => {
        if (started !== revision.current) return;
        setOrder(fresh);
        setLoadError(null);
      },
      (failure) => setLoadError(failure as ApiError),
    );
  }, [id]);

  const settled = order?.status === 'CONFIRMED' || order?.status === 'CANCELLED';
  const missing = loadError?.status === 404 || loadError?.status === 400;
  useEffect(() => {
    if (settled || missing) return;
    load();
    const timer = setInterval(load, 5_000);
    return () => clearInterval(timer);
  }, [load, settled, missing]);

  async function act(action: () => Promise<Order>) {
    revision.current++;
    setBusy(true);
    setActionError(null);
    try {
      const updated = await action();
      revision.current++;
      setOrder(updated);
      if (updated.status === 'CANCELLED') reload(); // Its stock is back on sale.
    } catch (failure) {
      setActionError(errorMessage(failure));
      await load();
    } finally {
      setBusy(false);
    }
  }

  if (!order) {
    if (!loadError) return <div className="card skeleton skeleton-page" aria-busy="true" aria-label="Loading order" />;
    return missing ? (
      <Empty title="We can’t find that order"><Link className="btn btn-dark" to="/orders">See your orders</Link></Empty>
    ) : (
      <Empty title="Your order didn’t load">
        <p>{loadError.message}</p>
        <button className="btn btn-dark" onClick={load}>Try again</button>
      </Empty>
    );
  }

  const { status } = order;
  const pending = status === 'PENDING_PAYMENT';
  const canCancel = status === 'CREATED' || status === 'PAYMENT_FAILED';

  return (
    <div className="order">
      <section className={`banner banner-${status.toLowerCase()}`} aria-live="polite">
        <div className="banner-top"><span>Order #{shortId(order.id)}</span><StatusPill status={status} /></div>
        <h1>{COPY[status].title}</h1>
        <p>{COPY[status].body}</p>
      </section>

      <div className="order-cols">
        <div className="stack">
          {actionError && !settled && <Alert>{actionError}</Alert>}
          {!settled && (
            <section className="panel">
              <h2>{pending ? 'Finish the payment' : 'Pay for this order'}</h2>
              {!pending && <PaymentPicker value={outcome} onChange={setOutcome} />}
              <div className="row">
                <button
                  className="btn btn-lime"
                  disabled={busy}
                  onClick={() => act(() => api.payOrder(order.id, pending ? 'SUCCESS' : outcome))}
                >
                  {busy ? 'Working on it…' : pending ? 'Finish payment' : `Pay ${money(order.totalAmount, order.currency)}`}
                </button>
                {canCancel && (
                  <button className="btn btn-ghost" disabled={busy} onClick={() => act(() => api.cancelOrder(order.id))}>
                    Cancel order
                  </button>
                )}
              </div>
            </section>
          )}
          <section className="panel">
            <h2>What’s in it</h2>
            <ul className="lines">
              {order.items.map((item) => (
                <li key={item.id}>
                  <Tile
                    name={item.productName}
                    imageUrl={products?.find((p) => p.id === item.productId)?.imageUrl}
                    size="thumb"
                  />
                  <div className="line-main">
                    <span>{item.productName}</span>
                    <small>{item.quantity} × {money(item.unitPrice, order.currency)}</small>
                  </div>
                  <strong>{money(item.subtotal, order.currency)}</strong>
                </li>
              ))}
            </ul>
            <div className="total"><span>Total</span><strong>{money(order.totalAmount, order.currency)}</strong></div>
          </section>
        </div>
        <div className="stack">
          <section className="panel">
            <h2>Progress</h2>
            <Timeline order={order} />
          </section>
          {address && (
            <section className="panel">
              <h2>Going to</h2>
              <address>
                {address.name}<br />{address.line}<br />{address.city} {address.postcode}<br />{address.phone}
              </address>
            </section>
          )}
          {settled && <Link className="btn btn-dark btn-big" to="/">Keep shopping</Link>}
        </div>
      </div>
    </div>
  );
}

type Step = { label: string; detail: string; state: 'done' | 'now' | 'bad' | 'todo'; icon?: LucideIcon };

/** The backend keeps only the latest status, so this shows its created and last-updated times. */
function Timeline({ order }: { order: Order }) {
  const updated = when(order.updatedAt);
  const placed: Step = { label: 'Order placed', detail: when(order.createdAt), state: 'done' };
  const confirmed: Step = { label: 'Confirmed', detail: 'After payment', state: 'todo' };
  const rest: Record<OrderStatus, Step[]> = {
    CREATED: [{ label: 'Payment', detail: 'Waiting for you', state: 'now' }, confirmed],
    PENDING_PAYMENT: [{ label: 'Payment', detail: `Pending since ${updated}`, state: 'now' }, confirmed],
    PAYMENT_FAILED: [{ label: 'Payment failed', detail: updated, state: 'bad', icon: X }, confirmed],
    CONFIRMED: [
      { label: 'Payment received', detail: updated, state: 'done' },
      { label: 'Confirmed', detail: updated, state: 'done' },
    ],
    CANCELLED: [{ label: 'Cancelled', detail: updated, state: 'bad', icon: Ban }],
  };
  return (
    <ol className="timeline">
      {[placed, ...rest[order.status]].map((step) => {
        const Icon = step.icon ?? (step.state === 'done' ? Check : Clock);
        return (
          <li key={step.label} className={`step step-${step.state}`}>
            <span className="step-dot"><Icon size={14} strokeWidth={3} aria-hidden="true" /></span>
            <strong>{step.label}</strong>
            <small>{step.detail}</small>
          </li>
        );
      })}
    </ol>
  );
}
