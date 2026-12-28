import { ArrowLeft } from 'lucide-react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { money } from '../catalog';
import { useShop } from '../shop';
import { Empty, Quantity, Stock, Tile } from '../ui';

export function ProductPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { products, loadError, reload, quantityOf, setCartOpen } = useShop();
  const product = products?.find((p) => p.id === id);

  if (loadError) {
    return (
      <Empty title="This product didn’t load">
        <p>{loadError}</p>
        <button className="btn btn-dark" onClick={reload}>Try again</button>
      </Empty>
    );
  }
  if (!products) return <div className="card skeleton skeleton-page" aria-busy="true" aria-label="Loading" />;
  if (!product) {
    return <Empty title="We don’t sell this any more"><Link className="btn btn-dark" to="/">Back to the store</Link></Empty>;
  }

  return (
    <>
      <button
        className="link back"
        onClick={() => (window.history.state?.idx > 0 ? navigate(-1) : navigate('/'))}
      >
        <ArrowLeft size={16} /> Back
      </button>
      <article className="product">
        <Tile name={product.name} imageUrl={product.imageUrl} size="large" />
        <div className="product-info">
          <h1>{product.name}</h1>
          <Stock stock={product.stock} />
          <p>{product.description}</p>
          <strong className="price price-big">{money(product.price, product.currency)}</strong>
          <div className="row">
            <Quantity product={product} addLabel="Add to cart" />
            {quantityOf(product.id) > 0 && (
              <button className="btn btn-lime" onClick={() => setCartOpen(true)}>View cart</button>
            )}
          </div>
        </div>
      </article>
    </>
  );
}
