import { useState } from "react";
import { Link } from "react-router-dom";
import { useCart, money, canOrder } from "../cart";
import { getProducts } from "../api/products";
import { useFetch } from "../hooks/useFetch";
import { apiRequest } from "../api/client";
import { ProductImage } from "../components/Catalogue";
import QuantityStepper from "../components/ui/QuantityStepper";
import { COMPANY } from "../constants/site";
import "./cart.css";

export default function Cart() {
  const { lines, replace, requestKey, sending, setSending, receipt } =
    useCart();
  const [error, setError] = useState("");
  const { data, status, reload } = useFetch(getProducts);
  const rows = lines.map((line) => ({
    ...line,
    product: data?.find((p) => p.id === line.productId),
  }));
  const unavailable = rows.some(
    (row) =>
      !canOrder(row.product) || row.quantity > Math.min(999, row.product.stock),
  );
  const changed = rows.some(
    (row) => row.product?.priceRwf !== row.expectedPriceRwf,
  );
  const subtotal = rows.reduce(
    (sum, row) => sum + row.quantity * (row.product?.priceRwf || 0),
    0,
  );
  const ready = status === "success" && !unavailable && !changed && !sending;
  function change(id, quantity) {
    replace(
      lines
        .map((line) => (line.productId === id ? { ...line, quantity } : line))
        .filter((line) => line.quantity > 0),
    );
    setError("");
  }
  async function submit(event) {
    event.preventDefault();
    if (!ready) return;
    const details = Object.fromEntries(new FormData(event.currentTarget));
    setSending(true);
    setError("");
    try {
      const result = await apiRequest("/orders", {
        method: "POST",
        body: JSON.stringify({ ...details, requestKey, items: lines }),
      });
      replace([], result);
      window.scrollTo(0, 0);
    } catch (err) {
      setError(
        err.fieldErrors
          ? Object.values(err.fieldErrors).join(" ")
          : err.status
            ? err.message
            : "Connection lost. Retry with the same details to avoid duplicate orders.",
      );
      if (err.status === 400) reload();
    } finally {
      setSending(false);
    }
  }
  if (receipt)
    return (
      <section className="frame block checkoutResult">
        <h1>Order received</h1>
        <p>
          Reference <strong>{receipt.reference}</strong>
        </p>
        <p>Subtotal at submission · {money(receipt.totalRwf)}</p>
        <p>
          Keep this reference for questions about delivery or payment. No online
          payment was taken. Contact our Kigali team for the latest order
          status.
        </p>
        <a href={COMPANY.phoneHref}>{COMPANY.phone}</a>
        <Link className="pill" to="/products">
          Browse products
        </Link>
        <button
          type="button"
          className="removeLine"
          onClick={() => replace([])}
        >
          Dismiss receipt
        </button>
      </section>
    );
  if (!lines.length)
    return (
      <section className="frame block checkoutResult">
        <h1>Your cart is empty</h1>
        <p>
          Choose an item with a listed price or request a quote for specialist
          equipment.
        </p>
        <Link className="pill" to="/products">
          Browse products
        </Link>
      </section>
    );
  return (
    <section className="frame block checkout">
      <div>
        <h1>Your cart</h1>
        {status === "loading" && (
          <p role="status">Checking prices and stock…</p>
        )}
        {status === "error" && (
          <p role="alert">
            Cannot verify stock. <button onClick={reload}>Retry</button>
          </p>
        )}
        {status === "success" &&
          rows.map(({ product: p, productId, quantity, expectedPriceRwf }) => (
            <article key={productId}>
              {p && (
                <Link to={"/products/" + productId}>
                  <ProductImage product={p} />
                </Link>
              )}
              <div>
                <h3>{p?.name || "Product unavailable"}</h3>
                {canOrder(p) ? (
                  <>
                    <p>{money(p.priceRwf)} each</p>
                    {expectedPriceRwf !== p.priceRwf && (
                      <p>Previously {money(expectedPriceRwf)}</p>
                    )}
                    <fieldset disabled={sending}>
                      <QuantityStepper
                        value={quantity}
                        onChange={(qty) => change(productId, qty)}
                      />
                    </fieldset>
                    {quantity > Math.min(p.stock, 999) && (
                      <p role="alert">
                        Reduce quantity to {Math.min(p.stock, 999)} or less.
                      </p>
                    )}
                  </>
                ) : (
                  <p>
                    Remove this item to continue.{" "}
                    <Link className="textLink" to="/contact#enquiry">
                      Enquire instead
                    </Link>
                  </p>
                )}
                <button
                  type="button"
                  disabled={sending}
                  className="removeLine"
                  onClick={() => change(productId, 0)}
                >
                  Remove
                </button>
              </div>
              {canOrder(p) && <strong>{money(p.priceRwf * quantity)}</strong>}
            </article>
          ))}
        {status === "success" && !unavailable && (
          <>
            <h3>Subtotal · {money(subtotal)}</h3>
            {changed && (
              <button
                className="pill"
                onClick={() =>
                  replace(
                    lines.map((line, i) => ({
                      ...line,
                      expectedPriceRwf: rows[i].product.priceRwf,
                    })),
                  )
                }
              >
                Accept updated prices
              </button>
            )}
          </>
        )}
        <Link className="textLink" to="/products">
          Continue shopping
        </Link>
      </div>
      <form onSubmit={submit}>
        <h2>Delivery details</h2>
        <fieldset disabled={sending}>
          <label>
            Full name
            <input
              required
              name="customerName"
              autoComplete="name"
              maxLength={150}
            />
          </label>
          <label>
            Email
            <input
              required
              type="email"
              name="email"
              autoComplete="email"
              maxLength={254}
            />
          </label>
          <label>
            Phone
            <input
              required
              type="tel"
              name="phone"
              autoComplete="tel"
              maxLength={40}
            />
          </label>
          <label>
            Facility and delivery address
            <textarea
              name="deliveryAddress"
              required
              autoComplete="street-address"
              maxLength={500}
            />
          </label>
        </fieldset>
        <p>
          Stock is reserved only after staff confirmation. Our team will contact
          you to agree delivery fees and payment. No online payment is required.
        </p>
        {error && <p role="alert">{error}</p>}
        <button disabled={!ready} className="pill">
          {sending ? "Sending…" : "Submit order for confirmation"}
        </button>
      </form>
    </section>
  );
}
