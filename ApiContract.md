# PharmaOS Android — Verified Backend API Contract

Inspected against:
- `All_Project_Code-PharmaOS_Backend_SpringBoot_f8e7e732.txt`
- `pharmaos_db_schema_no_data_488eceec.txt`
- `PharmaOS-Data_retrieval_strategy_b0c18702.txt`

Base prefix verified in Spring Boot controllers: `/api/pharmaos1/`

---

## 1. Verified Implemented Endpoints

### Product Catalog (`ProductCatalogController.java`)
| Method | Path | Query / Path Params | Verified Response DTO | Notes / Caveats |
|---|---|---|---|---|
| `GET` | `/api/pharmaos1/products/generic-materials` | None | `List<GenericMaterialSummaryProjection>` (`genericMaterial`, `totalBulkAvailable`, `competingFactories`) | Omits salt composition, available dosage forms, and price range. |
| `GET` | `/api/pharmaos1/products/factory-offers` | `productName: String` | `List<FactoryProductDetailProjection>` (`productId`, `factoryCompanyName`, `unitPrice`, `factoryAvailableStock`) | Omits `casnumber`, `drugstrength`, `dosageform`, `chemicalgrade`, `puritypercentage`, `minorderquantity`, `leadtimedays`. |
| `GET` | `/api/pharmaos1/products/salt-exploration` | None | `List<GenericSaltExplorationProjection>` (`genericSalt`, `drugStrength`, `dosageForm`, `totalAvailableBrands`, `startingPrice`, `totalFormulationStock`) | Ready for Stockist exploration. |
| `GET` | `/api/pharmaos1/products/brand-comparison` | `saltComposition: String`, `drugStrength: Short`, `dosageForm: String` | `List<BrandComparisonProjection>` (`productId`, `brandName`, `manufacturingCompany`, `unitPrice`, `minOrderQuantity`, `brandSpecificStock`, `schemeDetails`) | Note: `brandName` maps `b.productname`; `manufacturingCompany` maps `b.brandname`. |
| `GET` | `/api/pharmaos1/products/{productId}/available-stock` | `productId: String` | `{ "productId": String, "availableQuantity": Long }` | Reads `dynamic_stock_records` (subtracts `PENDING` only). |

### Orders (`OrderController.java`)
| Method | Path | Request / Params | Verified Response DTO | Notes / Caveats |
|---|---|---|---|---|
| `POST` | `/api/pharmaos1/orders` | Body: `OrderRequestDTO(buyerId: Int, sellerRole: UserRole, items: List<OrderItemStructure>, totalAmount: BigDecimal)` | `201 Created` `OrderHistory` | `OrderService` recalculates total; no `sellerId` or delivery address; `OrderHistory` maps `orderitems` as `jsonb` whereas Postgres schema uses `orderitemstructure[]`. |
| `GET` | `/api/pharmaos1/orders/{orderId}` | `orderId: Int` | `OrderHistory` | Returns buyer object + items + status. |
| `GET` | `/api/pharmaos1/orders/buyer/{buyerId}` | `buyerId: Int` | `List<OrderHistory>` | Ordered newest first. |
| `PATCH` | `/api/pharmaos1/orders/{orderId}/status` | `orderId: Int`, query `status: OrderStatus` (`PENDING`, `CONFIRMED`, `DISPATCHED`, `DELIVERED`, `CANCELLED`) | `OrderHistory` | Does not support `REJECTED`; does not deduct `batchdetails.recordedquantity` on `DELIVERED`. |

---

## 2. Stubbed / Uncompilable Controller Routes in Supplied Code
- `UserController` (`/api/pharmaos1/users`):
  - `POST /api/pharmaos1/users/register` (`UserDetails` entity, raw `passwordHash`, no BCrypt hashing in `UserService.registerUser`).
  - `GET /profile/{userId}`, `POST /msubmitdocuments`, `POST /bsubmitdocuments`, `POST /ssubmitdocuments`, `GET /trackDocumentVerification/{role}` — **Broken in supplied backend** (`UserService` lacks `authenticateUser`, `verifyLegalDocumentsM/B/S`, `trackDocumentVerificationProgress`, and `LegalDocumentVerification` class is missing).
- `SecurityConfig.java`:
  - Permits `/api/auth/**`, `/api/registration/**`, `/api/products/**`, `/api/user/**`, `/api/orders/**` — **does NOT permit `/api/pharmaos1/**`**.

---

## 3. Operations `NOT IMPLEMENTED IN CURRENT BACKEND`
- JWT / Session Login, Refresh Token issuance (`refresh_tokens` table unused), and Forgot Password.
- Manufacturer Product & Dosage Form CRUD + Atomic Product-plus-First-Batch registration.
- Brand Product CRUD, Image Upload/Storage, and Atomic Product-plus-First-Batch registration.
- Separate Batch Addition / Removal / Near-Expiry Batch Alert APIs.
- Seller Incoming Orders query (`orderhistory` lacks `sellerid`).
- Multi-seller Parent Checkout Grouping.
- Order Delivery Address, Estimated Delivery Date, Logistics Cost, and `REJECTED` status + reason.
- Role-specific Dashboard Aggregation APIs.
- Administrator Document Verification Queue & Approve/Reject endpoints.
- Administrator Complaint Management endpoints.
- Profile Update (`PUT`/`PATCH`) endpoints.
- Returns (`ReturnedOrders` entity exists without repository, service, or controller).
