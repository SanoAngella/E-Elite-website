import { Link, useSearchParams } from "react-router-dom";
import { getCategories } from "../../api/categories";
import { useFetch } from "../../hooks/useFetch";
import { Banner, Card } from "../../components/Catalogue";
import { collections, enquiryUrl, useCatalogue } from "../../catalogue";

export default function Products() {
  const [params, setParams] = useSearchParams();
  const { items, status, reload } = useCatalogue();
  const { data: categories } = useFetch(getCategories);
  const selected = params.get("category");
  const collection = collections.find((c) => c.slug === selected);
  const availability = params.get("availability");
  const query = params.get("q") || "";
  const sort = params.get("sort") || "default";
  const choices = status === "error" ? [] : categories || [];
  function update(key, value) {
    const next = new URLSearchParams(params);
    next.delete("page");

    if (value) next.set(key, value);
    else next.delete(key);
    setParams(next, { replace: true });
  }
  const results = items.filter((p) => {
    const text = [p.name, p.description, p.categoryName, p.id]
      .join(" ")
      .toLowerCase();
    const category = choices.find(
      (c) => c.slug === selected || String(c.id) === selected,
    );
    return (
      (!selected ||
        String(p.categoryId) === String(category?.id ?? selected) ||
        p.slug === selected ||
        p.categoryName === selected) &&
      (!availability ||
        (p.stock === 0 ? "ORDER_ON_REQUEST" : p.availability) ===
          availability) &&
      text.includes(query.trim().toLowerCase())
    );
  });
  if (sort !== "default")
    results.sort(
      (a, b) => a.name.localeCompare(b.name) * (sort === "asc" ? 1 : -1),
    );
  const pages = Math.ceil(results.length / 9);
  const page = Math.min(
    pages || 1,
    Math.max(1, parseInt(params.get("page"), 10) || 1),
  );
  const start = (page - 1) * 9;
  const filters = choices.length
    ? choices.map((c) => [c.slug || String(c.id), c.name])
    : status === "error"
      ? collections.map((c) => [c.slug, c.name])
      : [...new Set(items.map((p) => p.categoryName).filter(Boolean))].map(
          (name) => [name, name],
        );
  function changePage(n) {
    update("page", n);
    window.scrollTo(0, 0);
  }
  return (
    <>
      <Banner title={collection?.name || "Medical Equipment & Supplies"} />
      <section className="frame shop">
        <aside>
          <input
            type="search"
            aria-label="Search items"
            placeholder="Search items…"
            value={query}
            onChange={(e) => update("q", e.target.value)}
          />
          <details open>
            <summary>Collections</summary>
            {filters.map(([id, label]) => (
              <label key={id}>
                <input
                  type="checkbox"
                  checked={selected === id}
                  onChange={(e) =>
                    update("category", e.target.checked ? id : null)
                  }
                />
                {label}
              </label>
            ))}
            <Link to="/collections">Explore all collections →</Link>
          </details>
          {status !== "error" && (
            <details open>
              <summary>Availability</summary>
              {[
                ["IN_STOCK", "In stock"],
                ["ORDER_ON_REQUEST", "On request"],
              ].map(([key, title]) => (
                <label key={key}>
                  <input
                    type="checkbox"
                    checked={availability === key}
                    onChange={(e) =>
                      update("availability", e.target.checked ? key : null)
                    }
                  />
                  {title}
                </label>
              ))}
            </details>
          )}
          {params.size > 0 && (
            <Link className="pill" to="/products">
              Clear filters
            </Link>
          )}
        </aside>
        <div>
          <div className="row toolbar">
            <span>
              {status === "loading"
                ? "Loading…"
                : results.length
                  ? start +
                    1 +
                    "–" +
                    Math.min(start + 9, results.length) +
                    " of " +
                    results.length +
                    " products"
                  : "0 products"}
            </span>
            <label className="push">
              Sort by{" "}
              <select
                value={sort}
                onChange={(e) => update("sort", e.target.value)}
              >
                <option value="default">Featured</option>
                <option value="asc">Name A–Z</option>
                <option value="desc">Name Z–A</option>
              </select>
            </label>
          </div>
          {status === "error" && (
            <p className="notice">
              {items.length
                ? "Preview only. The live catalogue is unavailable."
                : "The catalogue is temporarily unavailable."}{" "}
              <button onClick={reload}>Retry</button>
            </p>
          )}
          <div className="listing">
            {results.slice(start, start + 9).map((p) => (
              <Card product={p} key={p.id} />
            ))}
          </div>
          {!results.length && status !== "loading" && (
            <p>
              No products found. <Link to="/products">View all products</Link>{" "}
              or{" "}
              <Link
                className="textLink"
                to={enquiryUrl(query || collection?.name)}
              >
                make a sourcing enquiry
              </Link>
              .
            </p>
          )}
          {pages > 1 && (
            <div className="row pagination">
              <button
                disabled={page === 1}
                onClick={() => changePage(page - 1)}
              >
                Previous
              </button>
              {page} / {pages}
              <button
                disabled={page === pages}
                onClick={() => changePage(page + 1)}
              >
                Next
              </button>
            </div>
          )}
        </div>
      </section>
    </>
  );
}
