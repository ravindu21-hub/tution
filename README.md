# RL.LK - Tutes, Cart & PayHere module (Spring Boot 3.5 / Java 25 / MySQL)

Copy `lk/rl/tutes/*` into your existing project (adjust package) and merge the pom/properties.

## Integration points with your existing code
1. **JWT filter**: set `Authentication#getName()` = student user id (numeric), authorities `ROLE_STUDENT` / `ROLE_ADMIN`.
2. **SecurityConfig**: add `@EnableMethodSecurity`, and permit these without JWT:
   `POST /api/payhere/notify` (PayHere calls it; protected by md5sig) - also disable CSRF for it.
3. **Storage**: `FileStore` writes to local disk; replace with your cloud storage SDK (keep save/load/delete).
4. `payhere.notify-url` must be a PUBLIC https URL (use ngrok while testing in the PayHere sandbox).

## Endpoints
Student: GET /api/tutes?grade=&q= | GET /api/tutes/{id} | GET /api/tutes/{id}/file?download=true | GET /api/tutes/my-purchases
         POST /api/checkout | GET /api/orders/mine | GET /api/orders/{id}/receipt
Admin:   /api/admin/tutes (POST multipart, PUT, PUT /{id}/file, PATCH /{id}/publish, DELETE)
         GET /api/admin/payments?from=&to=&status= | GET /api/admin/payments/export

## Security rules implemented
- Card data never touches your server (PayHere hosted checkout).
- Price taken from DB at checkout, never from the browser.
- Access granted ONLY in /payhere/notify after md5sig + amount + currency + status_code==2 checks.
- Unique gateway payment id + unique (student, tute) = no duplicate processing.
- File paths hidden from JSON; paid PDFs streamed only if a StudentPurchase row exists.
