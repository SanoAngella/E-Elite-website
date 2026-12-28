import { apiRequest } from "./client";

export function getProducts({ category } = {}) {
  const query = category ? `?category=${encodeURIComponent(category)}` : "";
  return apiRequest(`/products${query}`);
}

export function getProduct(id) {
  return apiRequest(`/products/${id}`);
}
