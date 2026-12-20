import { useEffect, useRef, useState } from 'react';

const CATEGORIES = ['', 'TOOLS', 'OFFICE', 'ELECTRONICS'];
const PAGE_SIZE = 20;
const DEBOUNCE_MS = 300;

export function formatUsd(priceCents) {
  return `$${(priceCents / 100).toFixed(2)}`;
}

export default function App() {
  const [queryInput, setQueryInput] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);

  const [data, setData] = useState({ items: [], page: 0, size: PAGE_SIZE, total: 0, totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const requestIdRef = useRef(0);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(queryInput);
      setPage(0);
    }, DEBOUNCE_MS);
    return () => clearTimeout(timer);
  }, [queryInput]);

  useEffect(() => {
    const controller = new AbortController();
    const requestId = ++requestIdRef.current;

    async function loadProducts() {
      setLoading(true);
      setError('');
      try {
        const params = new URLSearchParams({
          q: debouncedQuery,
          category,
          page: String(page),
          size: String(PAGE_SIZE),
        });
        const response = await fetch(`/api/products/search?${params.toString()}`, {
          signal: controller.signal,
        });
        if (!response.ok) {
          let message = `Request failed (${response.status})`;
          try {
            const payload = await response.json();
            if (payload?.error) message = payload.error;
          } catch {
            // Keep default status message when body is not JSON.
          }
          throw new Error(message);
        }
        const json = await response.json();
        if (requestId === requestIdRef.current) {
          setData(json);
          setLoading(false);
        }
      } catch (err) {
        if (err.name === 'AbortError') return;
        if (requestId === requestIdRef.current) {
          setError(err.message || 'Failed to load products');
          setLoading(false);
        }
      }
    }

    loadProducts();
    return () => controller.abort();
  }, [debouncedQuery, category, page]);

  function handleCategoryChange(event) {
    setCategory(event.target.value);
    setPage(0);
  }

  return (
    <main className="container py-4">
      <header className="mb-4">
        <h1 className="h3 mb-1">Product Search</h1>
        <p className="text-secondary mb-0">Search active catalog items by name prefix and category.</p>
      </header>

      <section className="row g-3 mb-4" aria-label="Search filters">
        <div className="col-md-7">
          <label htmlFor="search-query" className="form-label">
            Name prefix
          </label>
          <input
            id="search-query"
            type="search"
            className="form-control"
            placeholder="e.g. Alpha Drill"
            maxLength={80}
            value={queryInput}
            onChange={(e) => setQueryInput(e.target.value)}
          />
        </div>
        <div className="col-md-5">
          <label htmlFor="search-category" className="form-label">
            Category
          </label>
          <select
            id="search-category"
            className="form-select"
            value={category}
            onChange={handleCategoryChange}
          >
            {CATEGORIES.map((cat) => (
              <option key={cat || 'ALL'} value={cat}>
                {cat || 'All categories'}
              </option>
            ))}
          </select>
        </div>
      </section>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      <div className="d-flex justify-content-between align-items-center mb-2">
        <span className="text-secondary small">
          {loading ? 'Searching...' : `${data.total} result${data.total === 1 ? '' : 's'}`}
        </span>
        {data.totalPages > 0 && (
          <span className="text-secondary small">
            Page {data.page + 1} of {data.totalPages}
          </span>
        )}
      </div>

      {!loading && !error && data.items.length === 0 ? (
        <div className="alert alert-secondary" role="status">
          No matching products found.
        </div>
      ) : (
        <div className="table-responsive">
          <table className="table table-striped align-middle">
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Name</th>
                <th scope="col">Category</th>
                <th scope="col" className="text-end">Price</th>
              </tr>
            </thead>
            <tbody>
              {data.items.map((item) => (
                <tr key={item.id}>
                  <td><code>{item.id}</code></td>
                  <td>{item.name}</td>
                  <td>{item.category}</td>
                  <td className="text-end">{formatUsd(item.priceCents)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <nav className="d-flex gap-2 mt-3" aria-label="Pagination">
        <button
          type="button"
          className="btn btn-outline-secondary"
          disabled={loading || page <= 0}
          onClick={() => setPage((p) => Math.max(0, p - 1))}
        >
          Previous
        </button>
        <button
          type="button"
          className="btn btn-outline-secondary"
          disabled={loading || page + 1 >= data.totalPages}
          onClick={() => setPage((p) => p + 1)}
        >
          Next
        </button>
      </nav>
    </main>
  );
}
