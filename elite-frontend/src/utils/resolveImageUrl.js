import { BASE_URL as API_BASE_URL } from "../api/client";
// The backend serves uploaded files (e.g. /uploads/xyz.jpg) from its own
// origin, not under /api — so a root-relative imageUrl needs the API's
// origin prepended, not the frontend's.
const API_ORIGIN = API_BASE_URL.replace(/\/api\/?$/, "");

export function resolveImageUrl(imageUrl) {
  if (!imageUrl) return null;
  if (/^https?:\/\//i.test(imageUrl)) return imageUrl;
  if (!imageUrl.startsWith("/uploads/")&&!imageUrl.startsWith("/images/"))return null;
  return `${API_ORIGIN}${imageUrl.startsWith("/") ? "" : "/"}${imageUrl}`;
}
