# PharmaOS LIVE Mode QA & Integration Test Checklist

## Environment Verification Status
- **Container Environment**: Built in a web-only workspace without Java JDK, Kotlin compiler, Gradle, or Android SDK.
- **Gradle Build (`./gradlew assembleDebug`)**: `NOT RUN — No JDK / Gradle / Android SDK in current container`
- **JVM Unit Tests (`./gradlew testDebugUnitTest`)**: `NOT RUN — Requires local JVM / Android Studio Gradle`
- **Live Spring Boot End-to-End Walkthrough**: `NOT RUN — Requires running Spring Boot server + PostgreSQL + Emulator/Device`

Run `./gradlew testDebugUnitTest` (covering both `InventoryEngineTest` and `LiveContractAndMapperTest`) and execute the scenarios below against a running Spring Boot `/api/pharmaos1/` instance.

---

## Local Backend Connection Setup
1. Start PostgreSQL and Spring Boot on `localhost:8080`.
2. In PharmaOS Android → **Environment / Config**:
   - Select **LIVE Spring Boot**.
   - Select **Emulator (`http://10.0.2.2:8080/`)** OR run `adb reverse tcp:8080 tcp:8080` and select **ADB Reverse (`http://127.0.0.1:8080/`)**.
   - Tap **Test Connection** and verify green reachable status + latency.

---

## Wave 1–5 LIVE Acceptance Checklist

| # | Scenario | Code Coverage | Status |
|---|---|---|---|
| 1 | **Strict DEMO/LIVE isolation**: Switching environments clears active sessions, LIVE tokens, and carts; LIVE errors never fall back to DEMO data. | `SessionViewModel`, `LiveAuthStore`, `PharmaOsApp` | Pending Gradle/Device run |
| 2 | **LIVE Registration & Pending Gating**: Register Manufacturer/Brand/Stockist → receipt dialog shows server `userId` & `PENDING_VERIFICATION` → login shows `PendingAccountBanner` blocking writes while allowing catalog browse. | `AuthScreens`, `PendingAccountBanner`, `AuthRepository` | Pending Gradle/Device run |
| 3 | **Token Persistence & Single-Flight 401 Refresh**: App restart restores `LiveAuthStore` session; expired access token triggers single `POST /auth/refresh`; invalid refresh clears session and returns to `Welcome`. | `LiveAuthStore`, `RetrofitClient` `Authenticator`, `PharmaOsApp` | Pending Gradle/Device run |
| 4 | **Wave 5 Admin Approval**: Sign in as LIVE `ADMINISTRATOR` → `GET /admin/pending-approvals` lists new user → **Update Doc Status** (`APPROVED`) and **Approve Account** → user taps **Refresh Account Status** and becomes `ACTIVE`. | `AdminViewModel`, `AdminScreens`, `AdminRepository` | Pending Gradle/Device run |
| 5 | **Wave 3 Manufacturer Product + Batch CRUD**: Active Manufacturer runs 2-step **Add Generic Medicine** (`POST /products/manufacturer` + `POST /inventory/batches`), edits price/MOQ (`PATCH`), adds & deletes batches, and views near-expiry & low-stock alerts. | `ManufacturerViewModel`, `ManufacturerScreens` | Pending Gradle/Device run |
| 6 | **Wave 2 & 3 Brand Spec Sourcing + Product CRUD**: Active Brand browses `generic-materials`, tests **Search by Chemical Spec** (`factory-offers-by-spec`), compares factory offers, adds offers to LIVE Brand cart, and registers a Branded SKU + batch (`POST /products/brand` + batch). | `BrandViewModel`, `BrandScreens` | Pending Gradle/Device run |
| 7 | **Wave 4 Multi-Seller Grouped Checkout (Stockist & Brand)**: Add items from 2+ LIVE sellers → verify seller grouping → `POST /orders/checkout` returns `parentOrderId` + packages and clears LIVE cart. | `OrderRepository`, `StockistCartCheckoutScreen`, `BrandPurchasingCartScreen` | Pending Gradle/Device run |
| 8 | **Wave 4 Seller Package Lifecycle & FEFO Delivery**: Seller views `GET /orders/seller/{sellerId}` → transitions `CONFIRMED` → `DISPATCHED` → `DELIVERED` (`REJECTED` disabled) → verify physical/available stock deducts on server. | `ManufacturerOrderDetailScreen`, `BrandOrderDetailScreen` | Pending Gradle/Device run |
| 9 | **Wave 4 Buyer Restrictions & Returns**: Buyer order detail blocks self-cancellation cleanly (explaining seller/admin rule) and enables **Request Return** (`POST /orders/returns`) once `DELIVERED`; submitted returns appear under the Returns tab. | `StockistOrderDetailScreen`, `BrandOrderDetailScreen`, `ReturnRepository` | Pending Gradle/Device run |
| 10 | **Explicit Guardrails**: Complaints (Admin), Profile Edit, Password Change/Reset, and Binary File Uploads clearly display `"Not available in LIVE mode yet"` without mocking success. | `AdminScreens`, `BrandScreens`, `ManufacturerScreens`, `StockistScreens`, `AuthScreens` | Pending Gradle/Device run |
