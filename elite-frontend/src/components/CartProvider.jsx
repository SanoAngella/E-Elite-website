import { useState } from "react";
import { Link } from "react-router-dom";
import {
  CartContext,
  useCart,
  readCart,
  storageKey,
  canOrder,
  readReceipt,
  saveReceipt,
} from "../cart";

export function CartProvider({ children }) {
  const [cart, setCart] = useState(readCart);
  const [receipt, setReceipt] = useState(() =>
    cart.lines.length ? null : readReceipt(),
  );
  const [sending, setSending] = useState(false);
  function replace(lines, confirmation = null) {
    setReceipt(confirmation);
    saveReceipt(confirmation);
    const next = {
      lines,
      requestKey: lines.length ? crypto.randomUUID() : null,
    };
    setCart(next);
    try {
      localStorage.setItem(storageKey, JSON.stringify(next));
    } catch {
      /* Keep the cart in memory. */
    }
  }
  const count = cart.lines.reduce((sum, line) => sum + line.quantity, 0);
  return (
    <CartContext.Provider
      value={{ ...cart, replace, count, sending, setSending, receipt }}
    >
      {children}
    </CartContext.Provider>
  );
}
export function AddToCart({ product, quantity = 1 }) {
  const { lines, replace, sending } = useCart();
  if (!canOrder(product)) return null;
  const existing = lines.find((item) => item.productId === product.id);
  const nextQty = (existing?.quantity || 0) + quantity;
  if (
    existing &&
    (nextQty > Math.min(999, product.stock) ||
      existing.expectedPriceRwf !== product.priceRwf)
  )
    return (
      <Link className="pill" to="/cart">
        Review cart
      </Link>
    );
  if (!existing && lines.length >= 50)
    return (
      <Link className="pill" to="/cart">
        Cart full · Review
      </Link>
    );
  const tooMany = nextQty > Math.min(999, product.stock);
  function add() {
    const item = {
      productId: product.id,
      quantity: nextQty,
      expectedPriceRwf: product.priceRwf,
    };
    replace(
      existing
        ? lines.map((line) => (line === existing ? item : line))
        : [...lines, item],
    );
  }
  return (
    <button
      type="button"
      className="pill"
      disabled={sending || tooMany}
      onClick={add}
    >
      {tooMany
        ? "Max " + Math.min(999, product.stock)
        : existing
          ? "Add more · " + existing.quantity + " in cart"
          : "Add to cart"}
    </button>
  );
}
