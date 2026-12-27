import { Search } from 'lucide-react';
import { useEffect, useLayoutEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigationType, useSearchParams } from 'react-router-dom';
import { GROUPS, lookOf, money } from '../catalog';
import { useShop } from '../shop';
import { Empty, Quantity, Stock, Tile } from '../ui';

const PAGE = 24;

/** Where the shopper was in the list, so Back returns them to the same spot. */
const lastView = { visible: PAGE, scrollY: 0 };

export function HomePage() {
  const { products, loadError, reload } = useShop();
  // Filters live in the URL so Back from a product keeps them.
  const [params, setParams] = useSearchParams();
  const returning = useNavigationType() === 'POP';
  const [visible, setVisible] = useState(returning ? lastView.visible : PAGE);
  const listEnd = useRef<HTMLDivElement>(null);
  const query = params.get('q') ?? '';
  const group = params.get('group') ?? '';
  const sort = params.get('sort') ?? '';

  const update = (key: string, value: string) => {
    setVisible(PAGE);
    setParams(
      (current) => {
        if (value) current.set(key, value);
        else current.delete(key);
        return current;
      },
      { replace: true },
    );
  };

  const results = useMemo(() => {
    const needle = query.trim().toLowerCase();
    const found = (products ?? []).filter(
      (p) => p.name.toLowerCase().includes(needle) && (!group || lookOf(p.name).group === group),
    );
    if (sort === 'low') found.sort((a, b) => a.price - b.price);
    if (sort === 'high') found.sort((a, b) => b.price - a.price);
    return found;
  }, [products, query, group, sort]);

  useLayoutEffect(() => {
    if (returning) window.scrollTo(0, lastView.scrollY);
    const remember = () => (lastView.scrollY = window.scrollY);
    remember();
    window.addEventListener('scroll', remember, { passive: true });
    return () => window.removeEventListener('scroll', remember);
    // Only when the page opens.
  }, []);

  useEffect(() => {
    lastView.visible = visible;
    const end = listEnd.current;
    if (!end || visible >= results.length) return;
    // Load the next batch a little before the shopper reaches the end.
    const observer = new IntersectionObserver(
      ([entry]) => entry.isIntersecting && setVisible((count) => count + PAGE),
      { rootMargin: '600px' },
    );
    observer.observe(end);
    return () => observer.disconnect();
  }, [visible, results.length]);

  return (
    <>
      <section className="intro">
        <h1>Good gear.<br />No fuss.</h1>
        <label className="search">
          <Search size={22} aria-hidden="true" />
          <input
            type="search"
            placeholder="Search all products"
            aria-label="Search products"
            value={query}
            onChange={(event) => update('q', event.target.value)}
          />
        </label>
      </section>

      <div className="filters">
        <div className="chips" role="group" aria-label="Filter by category">
          {['', ...GROUPS].map((g) => (
            <button key={g} className="chip" aria-pressed={group === g} onClick={() => update('group', g)}>
              {g || 'Everything'}
            </button>
          ))}
        </div>
        <select aria-label="Sort products" value={sort} onChange={(event) => update('sort', event.target.value)}>
          <option value="">Featured</option>
          <option value="low">Price: low to high</option>
          <option value="high">Price: high to low</option>
        </select>
      </div>

      {loadError ? (
        <Empty title="The shelves didn’t load">
          <p>{loadError}</p>
          <button className="btn btn-dark" onClick={reload}>Try again</button>
        </Empty>
      ) : !products ? (
        <div className="grid" aria-busy="true" aria-label="Loading products">
          {Array.from({ length: 8 }, (_, i) => <div key={i} className="card skeleton" />)}
        </div>
      ) : results.length === 0 ? (
        <Empty title="No matches">
          <p>Try a shorter word, or look through everything.</p>
          <button className="btn btn-dark" onClick={() => setParams({}, { replace: true })}>Clear filters</button>
        </Empty>
      ) : (
        <>
          <div className="grid">
            {results.slice(0, visible).map((product) => (
              <article key={product.id} className="card">
                <Link to={`/products/${product.id}`} className="card-link">
                  <Tile name={product.name} imageUrl={product.imageUrl} />
                  <h2>{product.name}</h2>
                </Link>
                <Stock stock={product.stock} />
                <div className="card-foot">
                  <strong className="price">{money(product.price, product.currency)}</strong>
                  <Quantity product={product} />
                </div>
              </article>
            ))}
          </div>
          <div className="more" ref={listEnd}>
            {visible < results.length ? 'Loading more…' : `That’s all ${results.length} products`}
          </div>
        </>
      )}
    </>
  );
}
