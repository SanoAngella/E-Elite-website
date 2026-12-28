import { test } from "node:test";
import assert from "node:assert/strict";
import { canOrder, readCart, saveReceipt, readReceipt } from "../src/cart.js";

test("only live, priced products with stock allow checkout", () => {
  const product = { availability: "IN_STOCK", stock: 2, priceRwf: 25000 };
  assert.equal(canOrder(product), true);
  for (const change of [
    { priceRwf: null },
    { stock: 0 },
    { availability: "ORDER_ON_REQUEST" },
    { sample: true },
  ])
    assert.equal(canOrder({ ...product, ...change }), false);
});

test("receipt survives a refresh without storing contact details", (t) => {
  const storage = new Map();
  Object.defineProperty(globalThis, "sessionStorage", {
    configurable: true,
    value: {
      getItem: (key) => storage.get(key) ?? null,
      setItem: (key, value) => storage.set(key, value),
      removeItem: (key) => storage.delete(key),
    },
  });
  t.after(() => Reflect.deleteProperty(globalThis, "sessionStorage"));
  const receipt = {
    reference: "test-reference",
    totalRwf: 55000,
    status: "PENDING",
  };
  saveReceipt({
    ...receipt,
    email: "test@example.invalid",
    phone: "0000",
    deliveryAddress: "Test",
  });
  assert.deepEqual(readReceipt(), receipt);
  assert.deepEqual(JSON.parse([...storage.values()][0]), receipt);
  saveReceipt(null);
  assert.equal(readReceipt(), null);
});

test("malformed local cart data does not reach checkout", (t) => {
  Object.defineProperty(globalThis, "localStorage", {
    configurable: true,
    value: {
      getItem: () => JSON.stringify({ requestKey: "bad", lines: [null] }),
    },
  });
  t.after(() => Reflect.deleteProperty(globalThis, "localStorage"));
  assert.deepEqual(readCart(), { lines: [] });
});
