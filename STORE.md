# Elite Medical store

## Run locally on Windows

Open two PowerShell terminals in the E-elite folder. Use a Java 17 JDK for the Gradle 9.7.1 wrapper. Set JAVA_HOME to your JDK 17 installation. To create the first local admin, set BOOTSTRAP_ADMIN_PASSWORD in your shell before starting the backend (at least 16 characters, at most 72 UTF-8 bytes). Choose a unique password. Remove the variable after initial setup.

    Set-Location elite-backend
    .\gradlew.bat bootRun

In the other terminal, use the following commands.

    Set-Location elite-frontend
    npm.cmd ci
    npm.cmd run dev -- --port 5173 --strictPort

Open [the storefront](http://localhost:5173), [staff login](http://127.0.0.1:8081/admin/login) or [health](http://127.0.0.1:8081/actuator/health). The local API uses port 8081. The development API defaults to that address. For local overrides copy elite-frontend/.env.example to elite-frontend/.env.development.local. The local profile binds to loopback. Do not expose it publicly.

Local bootRun saves development data in elite-backend/data and original photos in elite-backend/uploads. Existing accounts retain their passwords. Change any legacy demo password through My Account. Sample images, certifications, availability and products are for development only. Tests use a separate in-memory database.

## Prepare a product for sale

1. In Products, edit a product or add one in a category. Use the category slugs in elite-frontend/src/catalogue.js for the seven linked storefront collections.
2. Enter a whole-number RWF unit price, a positive stock count and select In stock. Save. A missing price or count keeps the product enquiry-only. Do not use sample prices for live products.
3. Upload an approved photograph (JPEG, PNG, GIF or WebP) up to 10 MB and an optional PDF specification sheet up to 10 MB. Prefer a sharp original at least 1600 pixels on the long side. The server stores uploaded originals unchanged. Check each product against the photo, manufacturer details and certifications before publishing.
4. Open Products on the storefront, add the product to the cart and check the quantity. The subtotal excludes delivery. The server uses its own prices and rejects outdated prices, unavailable quantities and duplicate lines.
5. Customers submit their details and receive a reference. They are not charged online. Staff monitor Dashboard and Orders. Contact the customer to agree delivery costs and payment before confirming. Order notifications are in the admin panel. Email configuration applies to quote requests.
6. Confirming deducts stock. Pending orders do not reserve units. A failed confirmation leaves the entire order pending. Cancelling a confirmed order restores the units. Fulfilled and cancelled orders are final. Keep stock tracking enabled while orders are open.

## Production

- Run the backend with SPRING_PROFILES_ACTIVE=prod and PostgreSQL. Set DB_HOST, DB_PORT, DB_NAME, DB_USERNAME, DB_PASSWORD, ADMIN_TOTP_FILE, STOREFRONT_ORIGIN (exact HTTPS origin), UPLOAD_DIRECTORY (persistent absolute path), SMTP_HOST, SMTP_USERNAME and SMTP_PASSWORD. Set SPRING_MAIL_PORT if different from 587. Configure ELITEMEDICAL_NOTIFICATION_EMAIL for the staff quote inbox. Use a secret manager.
- For a new database, set BOOTSTRAP_ADMIN_PASSWORD (at least 16 characters, at most 72 UTF-8 bytes) to create admin, then remove it after startup. Production does not seed sample products or the development login. Replace any existing default password and remove sample catalogue content before rollout.
- Run .\gradlew.bat test bootJar and deploy the executable JAR from build/libs. Back up PostgreSQL and uploads before migration. Flyway runs on startup. Verify a restore and test against a staging database before launch.
- Run npm.cmd ci, npm.cmd test, npm.cmd run lint and npm.cmd run build. Serve dist over HTTPS. Route /api, /uploads, /admin, /css, /js and /actuator/health to Spring before SPA fallback. If using a separate API origin, set VITE_API_BASE_URL to its HTTPS URL ending in /api at build time. Production admin session cookies require HTTPS.
- Use a trusted reverse proxy with request size limits and per-client rate limiting. Configure trusted client IP handling at the server so multiple customers do not share the proxy address. The built-in limits are per instance, per remote address and per endpoint.
- Verify the storefront, approved photos, real price list, stock, permissions, delivery terms, payment process and quote email delivery in staging. Review customer data handling, retention and dependency updates before going live.

## Admin security and rollout

Run the backend tests with `.\gradlew.bat test bootJar` from elite-backend using Java 17. Back up the database before applying migration V6. Test the upgrade against a staging PostgreSQL copy and confirm that a backup restores successfully.

### Authenticator enrollment

1. Before starting with the prod profile, generate a different 160-bit random Base32 secret for each staff account using a trusted secret manager. Include the initial admin account named admin. Use simple usernames with letters, digits, periods, underscores or hyphens.
2. Enroll each person privately in their authenticator app with their own key, time-based mode, SHA-1, six digits and a 30-second period. Keep server time synchronized.
3. Mount a read-only Java properties file outside the repository and uploads directory. Limit access to the service account. Each line contains the exact username, an equals sign and its 32 uppercase Base32 characters without padding. Set ADMIN_TOTP_FILE to the absolute path. Never put keys in frontend configuration, logs or Git.
4. Production startup requires the file. A user without a matching entry cannot log in. Local development enables the same checks when the variable is set. Restart all instances after changing keys. Test a second authorized administrator before removing access. For device loss, verify identity independently, replace the key, invalidate active sessions and enroll again. Remove old entries when deleting accounts and never reuse a former key.
5. Rotate existing demo passwords. New passwords require 16 characters and at most 72 UTF-8 bytes. Idle sessions expire after 15 minutes. Keep production behind HTTPS and keep the local profile off public networks.

### Operations

- The application allows five login attempts per account and 30 per source address per 15-minute window. A successful login resets the account counter. Limits are per process. Configure a shared rate limiter at the gateway for multiple replicas and verify client addresses behind a trusted proxy. Restrict direct access to the backend.
- Collect admin.audit events in a restricted log destination. Review rejected and throttled logins and staff write attempts. Logs contain staff usernames and route patterns. Set retention and alerting policies before rollout.
- Uploaded originals are public. Use static PDF sheets without forms, scripts or embedded files. Scan files for malware before publishing. Check the storefront host separately for TLS and security headers.
- Enable the GitHub dependency graph, Dependabot alerts and the pull request dependency review workflow. Weekly update configuration takes effect on the default branch. Review updates and run tests before merging.
