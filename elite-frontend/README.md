# Elite Medical — Frontend

React (Vite) frontend for **Elite Medical Ltd**, a B2B medical equipment
supplier in Kigali, Rwanda. Customers can submit RWF orders for staff confirmation or request a quotation. See [store setup](../STORE.md).

## Tech stack

- React 19 (functional components + hooks), Vite
- React Router for client-side routing
- Plain CSS with CSS Modules per component, design tokens as CSS variables
  in [src/index.css](src/index.css)
- Lucide icons and local components in `src/components/ui`
  and `src/components/icons`

## Running it locally

```bash
npm install
npm run dev
```

Runs on **http://localhost:5173** by default. Run [the Spring Boot backend](../elite-backend) on http://127.0.0.1:8081.

## Configuration

To override the local API address use this setting in .env.development.local.

```
# .env.development.local
VITE_API_BASE_URL=http://127.0.0.1:8081/api
```

See `.env.example` for the template. `.env` itself is gitignored.

## Pages and tests

The storefront includes a searchable catalogue, collections, product details, a cart, staff-confirmed orders, quote requests, contact forms, guides and FAQs. Use npm test for cart tests, npm run lint for static checks, and npm run build for the production bundle. Set VITE_API_BASE_URL at build time for a separate API origin. Production otherwise uses /api.
