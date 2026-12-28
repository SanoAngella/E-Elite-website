import { apiRequest } from "./client";

export function submitQuoteRequest(payload) {
  return apiRequest("/quote-requests", {
    method: "POST",
    body: JSON.stringify(payload),
  });
}
