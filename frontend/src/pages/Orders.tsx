import { ArrowRight } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, ApiError, errorMessage, type Order } from '../api';
import { money, shortId, when } from '../catalog';
import { useShop } from '../shop';
import { Empty, StatusPill } from '../ui';

export function OrdersPage() {
  const { savedOrders } = useShop();
  return (
    <>
      <h1 className="page-title">Your orders</h1>
      {savedOrders.length === 0 ? (
        <Empty title="No orders yet">
          <p>Orders you place in this browser show up here.</p>
          <Link className="btn btn-dark" to="/">Start shopping</Link>
        </Empty>
      ) : (
        <ul className="orders">{savedOrders.map(({ id }) => <OrderRow key={id} id={id} />)}</ul>
      )}
    </>
  );
}

function OrderRow({ id }: { id: string }) {
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.order(id).then(setOrder, (failure) =>
      setError(failure instanceof ApiError && failure.status === 404
        ? 'The store no longer has this order.'
        : errorMessage(failure)),
    );
  }, [id]);

  return (
    <li>
      <Link to={`/orders/${id}`} className="order-row">
        <div>
          <strong>#{shortId(id)}</strong>
          <small>
            {order
              ? `${when(order.createdAt)}, ${order.items.map((i) => i.productName).slice(0, 2).join(', ')}${order.items.length > 2 ? ` + ${order.items.length - 2} more` : ''}`
              : (error ?? 'Loading…')}
          </small>
        </div>
        {order && <StatusPill status={order.status} />}
        {order && <strong className="order-total">{money(order.totalAmount, order.currency)}</strong>}
        <ArrowRight size={18} aria-hidden="true" />
      </Link>
    </li>
  );
}
