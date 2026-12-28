import { CircleAlert, Minus, Plus } from 'lucide-react';
import { useState, type ReactNode } from 'react';
import type { OrderStatus, PaymentOutcome, Product } from './api';
import { lookOf } from './catalog';
import { useShop } from './shop';

interface TileProps {
  name: string;
  imageUrl?: string | null;
  size?: 'card' | 'thumb' | 'large';
}

/** Shows the product photo, or a drawn icon if there is none or it fails to load. */
export function Tile({ name, imageUrl, size = 'card' }: TileProps) {
  const [broken, setBroken] = useState(false);
  const { icon: Icon, hue } = lookOf(name);
  return (
    <div className={`tile tile-${size}`} style={{ '--hue': hue } as React.CSSProperties} aria-hidden="true">
      {imageUrl && !broken ? (
        <img src={imageUrl} alt="" loading="lazy" onError={() => setBroken(true)} />
      ) : (
        <Icon strokeWidth={{ thumb: 1.8, card: 1.2, large: 0.9 }[size]} />
      )}
    </div>
  );
}

export function Stock({ stock }: { stock: number }) {
  const level = stock === 0 ? 'out' : stock <= 20 ? 'low' : 'ok';
  const text = { out: 'Sold out', low: `Only ${stock} left`, ok: 'In stock' }[level];
  return <span className={`stock stock-${level}`}>{text}</span>;
}

export function Quantity({ product, addLabel = 'Add' }: { product: Product; addLabel?: string }) {
  const { quantityOf, setQuantity } = useShop();
  const quantity = quantityOf(product.id);
  if (quantity === 0) {
    return (
      <button
        className="btn btn-dark btn-add"
        disabled={product.stock === 0}
        aria-label={`Add ${product.name} to cart`}
        onClick={() => setQuantity(product, 1)}
      >
        <Plus size={16} /> {addLabel}
      </button>
    );
  }
  return (
    <div className="stepper" role="group" aria-label={`Quantity of ${product.name}`}>
      <button aria-label="One fewer" onClick={() => setQuantity(product, quantity - 1)}><Minus size={16} /></button>
      <output>{quantity}</output>
      <button aria-label="One more" disabled={quantity >= product.stock} onClick={() => setQuantity(product, quantity + 1)}>
        <Plus size={16} />
      </button>
    </div>
  );
}

const STATUS_TEXT: Record<OrderStatus, string> = {
  CREATED: 'Awaiting payment',
  PENDING_PAYMENT: 'Payment pending',
  CONFIRMED: 'Confirmed',
  PAYMENT_FAILED: 'Payment failed',
  CANCELLED: 'Cancelled',
};

export const StatusPill = ({ status }: { status: OrderStatus }) => (
  <span className={`pill pill-${status.toLowerCase()}`}>{STATUS_TEXT[status]}</span>
);

export const Alert = ({ children }: { children: ReactNode }) => (
  <div className="alert" role="alert"><CircleAlert size={18} /> <span>{children}</span></div>
);

export function Empty({ title, children }: { title: string; children: ReactNode }) {
  return <div className="empty"><h2>{title}</h2>{children}</div>;
}

const OUTCOMES: { value: PaymentOutcome; title: string; detail: string }[] = [
  { value: 'SUCCESS', title: 'Approve it', detail: 'Payment goes through' },
  { value: 'DECLINED', title: 'Decline it', detail: 'Bank says no' },
  { value: 'TIMEOUT', title: 'Time out', detail: 'Bank never answers' },
  { value: 'PROVIDER_500', title: 'Break it', detail: 'Provider has an error' },
];

export function PaymentPicker({ value, onChange }: { value: PaymentOutcome; onChange: (v: PaymentOutcome) => void }) {
  return (
    <fieldset className="outcomes">
      <legend>What should the test bank do?</legend>
      {OUTCOMES.map((o) => (
        <label key={o.value} className="outcome">
          <input type="radio" name="outcome" checked={value === o.value} onChange={() => onChange(o.value)} />
          <strong>{o.title}</strong>
          <span>{o.detail}</span>
        </label>
      ))}
    </fieldset>
  );
}
