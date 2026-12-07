# PharmaOS Backend Gap Register

Authoritative sources inspected:
- Initial baseline: `pharmaos_db_schema_no_data_488eceec.txt`, `All_Project_Code-PharmaOS_Backend_SpringBoot_f8e7e732.txt`
- Upgraded Spring Boot service layer: `New-All_Project_Code-PharmaOS_Backend_SpringBoot1_e5d11465.txt` (`AdminService`, `AuthService`, `InventoryService`, `OrderService`, `ProductCatalogService`, `ReturnService`, `StockReservationService`, `UserService`)

---

## 1. Resolved in Upgraded Spring Boot Backend (Integrated into LIVE Android)

| # | Previously Identified Gap | Current LIVE Status | Notes |
|---|---|---|---|
| 1 | JWT authentication, BCrypt password hashing & refresh tokens | **Resolved** | Implemented in `AuthService` + `LiveAuthStore` + OkHttp single-flight 401 refresh `Authenticator`. |
| 2 | `SecurityConfig` & `/api/pharmaos1/` RBAC verification gating | **Resolved** | `ACTIVE` status gating enforced server-side & surfaced in Android `PendingAccountBanner`. |
| 3 | Manufacturer & Brand product CRUD (`POST`, `PATCH`, `GET`) | **Resolved** | Integrated in Wave 3. Note: product + first batch remain two sequential API calls (`POST /products/...` then `POST /inventory/batches`). |
| 4 | Batch inventory add/list/remove & `inventory/summary` | **Resolved** | Integrated in Wave 3. (`manufacturingDate` column still absent on backend, validated locally as reference only). |
| 5 | Expanded discovery projections & spec search (`factory-offers-by-spec`) | **Resolved** | Includes `manufacturerId`/`brandId` seller IDs, CAS, grade, purity, MOQ, lead time, forms, min/max price. |
| 6 | Multi-seller grouped checkout (`/orders/checkout`), seller IDs & `deliveryAddress` | **Resolved** | Integrated in Wave 4 (`parentOrderId` + `packages` keyed by `orderId::sellerId`). |
| 7 | Reservation retention (`PENDING`, `CONFIRMED`, `DISPATCHED`) & idempotent FEFO delivery deduction | **Resolved** | Enforced server-side in `StockReservationService` & `OrderService`. |
| 8 | Buyer order returns (`POST /orders/returns`, `GET /orders/returns/buyer/{buyerId}`) | **Resolved** | Integrated for `DELIVERED` packages in Stockist & Brand portals. |
| 9 | Admin pending approvals queue, Approve, Reject & Document Status updates | **Resolved** | Integrated in Wave 5 (`AdminService`). |
| 10 | Seller stock & low-stock alerts queries | **Resolved** | Integrated on Brand & Manufacturer LIVE portals alongside batch expiry alerts. |

---

## 2. Remaining Backend Gaps (Explicitly Guarded as "Not Available in LIVE Mode Yet")

| # | Capability / Feature | What UI Needs | Current Backend State | Android LIVE Behavior |
|---|---|---|---|---|
| 1 | **Complaint management workflow** | Ticket filing, priority updates, internal notes, escalation, resolution | No complaint table, service, or controller | Admin Complaints tab shows `"Not Available in LIVE Mode Yet"`; DEMO mode stays active. |
| 2 | **User profile edit (`PUT`/`PATCH`)** | Update org name, address, phone, contact person, license number | No profile update endpoint in `UserService` | Edit Profile button disabled/replaced with explanatory banner in LIVE mode. |
| 3 | **Password change & forgot-password reset** | Self-service password rotation & recovery | Not in `AuthService` / `UserService` | Login "Forgot Password" & Admin Password Management show explicit unavailable notice. |
| 4 | **Binary document & image file upload/storage** | Upload & preview Form 20B/21B/25 PDFs and brand packaging images | Metadata URL/enums only; no multipart/S3 upload | Noted explicitly in Registration, Brand Product Detail, and Admin Review screens. |
| 5 | **Persistent server-side shopping cart** | Sync cart across devices/restarts | No cart endpoints on server | LIVE carts remain cleanly in memory per buyer role and clear on logout/switch. |
| 6 | **Buyer-initiated order cancellation** | Stockist/Brand cancels a `PENDING` order directly | `OrderService.updatePackageStatus` only allows designated seller or Admin | Buyer order detail explains seller/admin control and enables **Request Return** once `DELIVERED`. |
| 7 | **Order `REJECTED` status & rejection reason** | Seller marks pending order `REJECTED` with structured reason | `OrderStatus` supports `PENDING`, `CONFIRMED`, `DISPATCHED`, `DELIVERED`, `CANCELLED` only | `REJECTED` chip & button disabled in LIVE; sellers use `CANCELLED` ("Cancel Package"). |
| 8 | **Admin full user directory & system activity logs** | Filter approved/rejected users & review server audit feed | `AdminService` exposes `getPendingApprovals` only (pending queue) | Admin Approvals lists `PENDING_VERIFICATION` accounts; audit logs remain DEMO-only. |
| 9 | **Atomic Product + First Batch transaction** | Single `@Transactional` endpoint creating product + batch together | Two sequential endpoints (`/products/*` + `/inventory/batches`) | Android runs Step 1 -> Step 2 with partial-success state retention so user can retry Step 2 without duplicating product. |
