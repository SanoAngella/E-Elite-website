import { createContext, useContext } from "react";

export const CartContext = createContext(null);
export const useCart = () => useContext(CartContext);
export const money = (value) =>
  new Intl.NumberFormat("en-RW", {
    style: "currency",
    currency: "RWF",
    maximumFractionDigits: 0,
  }).format(value);
export const canOrder = (p) =>
  p &&
  !p.sample &&
  p.priceRwf > 0 &&
  p.stock > 0 &&
  p.availability === "IN_STOCK";
export const storageKey = "elite.cart.v1";
const receiptKey = "elite.receipt.v1";

// Keep the receipt across a refresh in this tab, without persisting the checkout form.
export function saveReceipt(receipt) {
  try {
    if (!receipt) {
      sessionStorage.removeItem(receiptKey);
      return;
    }
    const { reference, totalRwf, status } = receipt;
    sessionStorage.setItem(
      receiptKey,
      JSON.stringify({ reference, totalRwf, status }),
    );
  } catch {
    // The in-memory confirmation still works if storage is disabled.
  }
}

export function readReceipt() {
  try {
    const receipt = JSON.parse(sessionStorage.getItem(receiptKey));
    if (
      typeof receipt?.reference === "string" &&
      Number.isSafeInteger(receipt.totalRwf) &&
      receipt.totalRwf > 0 &&
      ["PENDING", "CONFIRMED", "CANCELLED", "FULFILLED"].includes(
        receipt.status,
      )
    )
      return receipt;
  } catch {
    // Ignore unavailable or corrupt storage.
  }
  return null;
}

export function readCart() {
  try {
    const cart = JSON.parse(localStorage.getItem(storageKey));
    if (
      typeof cart?.requestKey === "string" &&
      Array.isArray(cart.lines) &&
      cart.lines.every(
        (line) =>
          Number.isSafeInteger(line.productId) &&
          Number.isSafeInteger(line.quantity) &&
          line.quantity > 0 &&
          Number.isSafeInteger(line.expectedPriceRwf),
      )
    )
      return cart;
  } catch {
    /* Storage may be unavailable in private browsing. */
  }
  return { lines: [] };
}
