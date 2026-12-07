# PharmaOS Android — Backend API Contract (LIVE Mode)

Inspected against:
- Initial full Spring Boot & schema sources:
  - `All_Project_Code-PharmaOS_Backend_SpringBoot_f8e7e732.txt`
  - `pharmaos_db_schema_no_data_488eceec.txt`
  - `PharmaOS-Data_retrieval_strategy_b0c18702.txt`
- Upgraded Spring Boot service layer:
  - `New-All_Project_Code-PharmaOS_Backend_SpringBoot1_e5d11465.txt` (`AdminService.java`, `AuthService.java`, `InventoryService.java`, `OrderService.java`, `ProductCatalogService.java`, `ReturnService.java`, `StockReservationService.java`, `UserService.java`)

> **Attachment Inspection Note**: The upgraded backend attachment contained all 8 updated `service/*.java` implementations, while updated `controller/`, `dto/`, `entity/`, and `SecurityConfig.java` files were not included in that export. All Android Retrofit routes and DTO contracts below match the upgraded service signatures and existing `/api/pharmaos1/` controller conventions, with defensive Gson `@SerializedName(..., alternate = [...])` deserialization for field casing variations.

Base prefix: `/api/pharmaos1/`

---

## 1. Connectivity & Base URL Setup (Android -> Spring Boot)

- **Android Emulator**: `http://10.0.2.2:8080/` (routes to host `localhost:8080`).
- **Physical Device via USB (`adb reverse`)**: Run `adb reverse tcp:8080 tcp:8080` and select `http://127.0.0.1:8080/` in **Environment & Server Config**.
- **Physical Device via LAN**: `http://<machine-lan-ip>:8080/`.
- **Cleartext vs HTTPS**:
  - `app/src/debug/res/xml/network_security_config.xml` permits HTTP cleartext for local Spring Boot development.
  - `app/src/main/res/xml/network_security_config.xml` enforces HTTPS in release builds.

---

## 2. Authentication & Session (`AuthService`)

| Method | Path | Request Body / Params | Response DTO | Notes |
|---|---|---|---|---|
| `POST` | `/api/pharmaos1/auth/login` | `{ "emailId": String?, "userId": String?, "passwordHash": String }` | `TokenResponseDto` (`accessToken`, `refreshToken`, `tokenType`, `expiresInSeconds`) | Client attaches `Authorization: Bearer <accessToken>` to protected routes; decodes JWT claims via `JwtClaimsParser`. |
| `POST` | `/api/pharmaos1/auth/register` | `{ "fullname", "emailid", "passwordHash", "phoneno", "role" }` | `LiveUserDto` (`userid`, `fullname`, `emailid`, `role`, `accountstatus`, `documentverificationstatus`) | Server generates `userid` and sets `accountstatus = PENDING_VERIFICATION`. |
| `POST` | `/api/pharmaos1/auth/refresh` | `{ "refreshToken": String }` | `TokenResponseDto` | Invoked automatically with single-flight `synchronized` OkHttp `Authenticator` on `401` and manually via "Refresh Account Status". |

---

## 3. Marketplace Discovery & Stock (`ProductCatalogService`)

| Method | Path | Params / Query | Response DTO |
|---|---|---|---|
| `GET` | `/api/pharmaos1/products/generic-materials` | None | `List<GenericMaterialSummaryDto>` |
| `GET` | `/api/pharmaos1/products/factory-offers` | `productName: String` | `List<FactoryProductDetailDto>` (uses `manufacturerId` / `sellerId` + specs) |
| `GET` | `/api/pharmaos1/products/factory-offers-by-spec` | `casNumber?`, `chemicalGrade?`, `purityPercentage?`, `dosageForm?` | `List<FactoryProductDetailDto>` |
| `GET` | `/api/pharmaos1/products/salt-exploration` | None | `List<GenericSaltExplorationDto>` |
| `GET` | `/api/pharmaos1/products/brand-comparison` | `saltComposition`, `drugStrength: Short`, `dosageForm` | `List<BrandComparisonDto>` (uses `brandId` / `sellerId`) |
| `GET` | `/api/pharmaos1/products/{productId}/available-stock` | `productId`, `sellerId?` | `AvailableStockDto` |
| `GET` | `/api/pharmaos1/products/seller-stock` | `sellerId`, `sellerRole` | `List<DynamicStockRecordDto>` |
| `GET` | `/api/pharmaos1/products/low-stock-alerts` | `sellerId`, `sellerRole`, `threshold?` | `List<DynamicStockRecordDto>` |

---

## 4. Seller Products & Batch Inventory (`ProductCatalogService`, `InventoryService`)

| Method | Path | Request / Params | Response DTO | Notes |
|---|---|---|---|---|
| `POST` | `/api/pharmaos1/products/manufacturer` | `MProductRequestDto` | `MProductResponseDto` | Requires `ACTIVE` Manufacturer account. |
| `PATCH` | `/api/pharmaos1/products/manufacturer/{productId}` | `MProductRequestDto` | `MProductResponseDto` | Updates price, MOQ, specs. |
| `GET` | `/api/pharmaos1/products/manufacturer` | `manufacturerId?` | `List<MProductResponseDto>` | Scoped by `manufacturerId`. |
| `POST` | `/api/pharmaos1/products/brand` | `BProductRequestDto` | `BProductResponseDto` | Requires `ACTIVE` Brand account. |
| `PATCH` | `/api/pharmaos1/products/brand/{productId}` | `BProductRequestDto` | `BProductResponseDto` | Updates price, MOQ, scheme. |
| `GET` | `/api/pharmaos1/products/brand` | `brandId?` | `List<BProductResponseDto>` | Scoped by `brandId`. |
| `POST` | `/api/pharmaos1/inventory/batches` | `BatchRequestDto` (`productId`, `batchNumber`, `expiryDate`, `recordedQuantity`, `unregisteredManufacturerName`) | `BatchResponseDto` | Backend expects `expiryDate > LocalDate.now()`. `manufacturingDate` is validated locally as reference only. |
| `GET` | `/api/pharmaos1/inventory/batches` | None | `List<BatchResponseDto>` | Returns batches owned by authenticated seller. |
| `GET` | `/api/pharmaos1/inventory/batches/{productId}` | `productId` | `List<BatchResponseDto>` | Product batches sorted by expiry on client. |
| `DELETE` | `/api/pharmaos1/inventory/batches/{productId}/{batchNumber}` | `unregisteredManufacturerName` | `Unit` | Blocked by server if required for active reservations. |
| `GET` | `/api/pharmaos1/inventory/summary` | None | `List<InventorySummaryDto>` | Physical / Reserved / Available breakdown per SKU. |

---

## 5. Grouped Checkout, Orders, Returns & Admin Governance (`OrderService`, `ReturnService`, `AdminService`)

| Method | Path | Request / Params | Response DTO | Notes |
|---|---|---|---|---|
| `POST` | `/api/pharmaos1/orders/checkout` | `CheckoutRequestDto` (`packages: List<SellerOrderPackageRequestDto>`) | `CheckoutResponseDto` (`parentOrderId`, `totalCheckoutAmount`, `packages`) | Server computes authoritative pricing, checks MOQ/availability, reserves stock. |
| `GET` | `/api/pharmaos1/orders/buyer/{buyerId}` | `buyerId` | `List<OrderHistoryDto>` | Orders placed by Brand or Stockist. |
| `GET` | `/api/pharmaos1/orders/seller/{sellerId}` | `sellerId` | `List<OrderHistoryDto>` | Incoming orders for Manufacturer or Brand. |
| `GET` | `/api/pharmaos1/orders/{orderId}/{sellerId}` | `orderId`, `sellerId` | `OrderHistoryDto` | Composite package key (`orderId::sellerId`). |
| `PATCH` | `/api/pharmaos1/orders/{orderId}/{sellerId}/status` | Query `status` (`CONFIRMED`, `DISPATCHED`, `DELIVERED`, `CANCELLED`) | `OrderHistoryDto` | `OrderService` restricts transitions to designated seller or Admin (`REJECTED` not supported; `DELIVERED` triggers FEFO batch deduction). |
| `POST` | `/api/pharmaos1/orders/returns` | `ReturnOrderRequestDto` (`orderId`, `sellerId`, `returnedItems`, `reason`) | `ReturnedOrderDto` | Allowed only when package is `DELIVERED`. |
| `GET` | `/api/pharmaos1/orders/returns/buyer/{buyerId}` | `buyerId` | `List<ReturnedOrderDto>` | Lists buyer return requests. |
| `GET` | `/api/pharmaos1/admin/pending-approvals` | None | `List<LiveUserDto>` | Lists `PENDING_VERIFICATION` registrations. |
| `POST` | `/api/pharmaos1/admin/users/{userId}/approve` | `AdminReviewActionRequestDto(comments)` | `LiveUserDto` | Activates account & approves doc verification. |
| `POST` | `/api/pharmaos1/admin/users/{userId}/reject` | `AdminReviewActionRequestDto(comments)` | `LiveUserDto` | Rejects account with reviewer reason. |
| `PATCH` | `/api/pharmaos1/admin/users/{userId}/document-status` | Query `status`, `comments?` | `LiveUserDto` | Sets `PENDING`, `APPROVED`, or `REJECTED`. |

---

## 6. Operations Not Available in LIVE Mode Yet (Explicitly Guarded in UI)
- Administrator Complaints management (`complaints` workflow remains DEMO-only).
- User Profile edits (`PUT/PATCH` profile endpoints do not exist).
- Password changes / Forgot-password recovery flows.
- Binary document or product packaging image file uploads/previews.
- Server-persistent shopping cart (LIVE carts are cleanly session-isolated in memory).
- Buyer-initiated order cancellation (`OrderService.updatePackageStatus` permits designated seller or Admin only).
- `REJECTED` order status enum (use `CANCELLED` in LIVE mode).
- Admin all-users directory or system activity logs listing (`GET /admin/pending-approvals` returns pending registrations only).
