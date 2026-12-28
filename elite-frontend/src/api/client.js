export const BASE_URL =
  import.meta.env.VITE_API_BASE_URL?.replace(/\/$/, "") || (import.meta.env.DEV ? "http://127.0.0.1:8081/api" : "/api");

export class ApiError extends Error {
  constructor(message, status, fieldErrors) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.fieldErrors = fieldErrors ?? null;
  }
}

export async function apiRequest(path, options = {}) {
  let response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      ...options,
      signal: options.signal ?? AbortSignal.timeout(20000),
      headers: {
        ...(options.body ? { "Content-Type": "application/json" } : {}),
        ...(options.headers ?? {}),
      },
    });
  } catch {
    throw new ApiError(
      "Could not reach the server. Please check your connection and try again.",
      0,
    );
  }

  if (!response.ok) {
    let body = null;
    try {
      body = await response.json();
    } catch {
      // response had no JSON body
    }
    throw new ApiError(
      body?.message || `Request failed with status ${response.status}`,
      response.status,
      body?.fieldErrors ?? null,
    );
  }

  if (response.status === 204) {
    return null;
  }

  return response.json();
}
