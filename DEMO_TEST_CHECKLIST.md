# PharmaOS Demo QA Test Checklist & Presentation Script

## Environment Verification Status
- **Environment**: Generated inside a web-only container without Java JDK, Kotlin compiler, Gradle, or Android SDK.
- **Gradle Build (`./gradlew assembleDebug`)**: `NOT RUN — No JDK / Android SDK in current container`
- **Unit Tests (`./gradlew test` / `InventoryEngineTest`)**: `NOT RUN — Requires Android Studio / local JVM with Gradle`
- **Emulator / Device UI Walkthrough**: `NOT RUN — Requires Android Studio Emulator or physical device`

All business logic, state transitions, and UI screens listed below have been implemented in the Kotlin codebase (`app/src/main/java/com/pharmaos/app/`) and covered by JUnit4 tests in `app/src/test/java/com/pharmaos/app/InventoryEngineTest.kt`. Run `./gradlew testDebugUnitTest` and launch on an Android API 26+ emulator in Android Studio to execute and mark each row `PASSED`.

---

## Acceptance Criteria Checklist

| # | Test Scenario | Covered In Code | Execution Status |
|---|---|---|---|
| 1 | Android project builds cleanly (`assembleDebug`) | `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `libs.versions.toml` | Pending Android Studio / Gradle run |
| 2 | Role-specific navigation & distinct workflows (no shared identical dashboard) | `PharmaOsApp.kt`, `ManufacturerScreens.kt`, `BrandScreens.kt`, `StockistScreens.kt`, `AdminScreens.kt` | Pending emulator run |
| 3 | Empty Manufacturer account shows empty state without fake activity | `DemoSeedData.kt` (`userId=104`, NovaGenix Pilot Unit), `ManufacturerHomeTab` | Pending emulator run |
| 4 | 100-unit physical batch -> 30-unit order -> 70 available (`PENDING`) | `InventoryEngine.kt`, `InventoryEngineTest.kt` | Pending `./gradlew test` |
| 5 | Confirm (`CONFIRMED`) & Dispatch (`DISPATCHED`) retain 30-unit reservation (physical=100, reserved=30, available=70) | `InventoryEngine.kt`, `InventoryEngineTest.kt` | Pending `./gradlew test` |
| 6 | Delivery (`DELIVERED`) deducts physical batch stock once (physical=70, reserved=0, available=70) & is idempotent | `InventoryEngine.deliverOrder`, `InventoryEngineTest.kt` | Pending `./gradlew test` |
| 7 | Cancellation (`CANCELLED`) & Rejection (`REJECTED`) release reservation without physical deduction (physical=100, reserved=0, available=100) | `InventoryEngine.cancelOrder`, `InventoryEngine.rejectOrder`, `InventoryEngineTest.kt` | Pending `./gradlew test` |
| 8 | Manufacturer confirmation updates corresponding Brand's `Orders Placed` view | Shared `DemoDataStore` (`orders` StateFlow) | Pending emulator run |
| 9 | Stockist order placement appears immediately in Brand's `Orders Received` view | Shared `DemoDataStore` (`orders` StateFlow) | Pending emulator run |
| 10 | Multi-seller cart splits into separate seller-specific orders with shared `parentCheckoutId` | `InventoryEngine.submitOrders`, `BrandPurchasingCartScreen`, `StockistCartCheckoutScreen` | Pending `./gradlew test` & emulator |
| 11 | Batch addition validates dates (`expiry > mfg`) & quantity; batch deletion blocked if needed for active reservations | `InventoryEngine.validateBatchInput`, `InventoryEngine.canRemoveBatch`, `InventoryEngineTest.kt` | Pending `./gradlew test` |
| 12 | Stockist salt search, dosage/strength/price/MOQ filters, and brand sorting reorder actual results | `StockistScreens.kt` | Pending emulator run |
| 13 | Brand generic material search, filters, and factory comparison sorting work; unavailable fields show `"Not available yet"` | `BrandScreens.kt`, `PharmaCatalogRepository` | Pending emulator run |
| 14 | Admin document approval/rejection & complaint priority/notes/escalation/resolution update shared records | `AdminScreens.kt`, `DemoDataStore.kt`, `InventoryEngineTest.kt` | Pending `./gradlew test` & emulator |
| 15 | `DEMO` vs `LIVE` environment separation (no silent fallback to demo data on LIVE error) | `AppPreferences.kt`, `LiveAuthStore.kt`, `Repositories.kt`, `SettingsScreen.kt`, `LIVE_TEST_CHECKLIST.md` | Pending emulator run |
| 16 | Reset Demo Data restores all seeded records cleanly | `DemoDataStore.resetDemoData()`, `SettingsScreen.kt` | Pending emulator run |

---

## Live Team Demonstration Sequence (Recommended 8-Minute Flow)
1. **Welcome & Role Access**: Open PharmaOS → tap **Explore Demo Access** → select **MedCore Formulations Ltd. (Brand)**.
2. **Brand Supplier Exploration & Multi-Seller Checkout**: Open **Suppliers** tab → select **Paracetamol** → compare Vanguard API, Apex Synthesis, and Helios ChemPharma → add offers from two manufacturers to cart → open Cart → observe visible seller grouping → submit order and note the generated child orders & parent checkout ref.
3. **Manufacturer Fulfillment & Stock Lifecycle**: Tap top-right **Config** → **Switch Demo Role** → select **Vanguard API & Generics Pvt. Ltd. (Manufacturer)** → see the new **PENDING** Brand order on Home/Orders → open it → **Accept / Confirm** → **Mark Dispatched** → **Mark Delivered** → inspect **My Products → Paracetamol → Tablet** to observe physical stock deducted once and reservation released.
4. **Stockist Procurement & Near-Expiry Alerts**: Switch Demo Role → **Metro Medico Distributors (Stockist)** → review **Near-Expiry Batch Alerts** on Home (30-day demo threshold) → open **Explore** → search **Paracetamol** → select **650 mg Tablet** → compare **CorePara 650** vs **ZeniMol 650** → add to Cart and submit.
5. **Brand Dual Orders**: Switch back to **MedCore Formulations (Brand)** → open **Orders** → toggle between **Orders Received** (Stockist order just placed) and **Orders Placed** (updated status from Manufacturer!).
6. **Administrator Governance**: Switch to **PharmaOS Compliance Office (Administrator)** → approve/reject a **PENDING** document (`DOC-901`) → open complaint `CMP-301`, update priority, add an internal audit note, and resolve with a reason.
7. **Empty State & Reset**: Switch to **NovaGenix Pilot Unit (New Empty Manufacturer)** to show the clean onboarding empty state, then open **Config → Reset Demo Data** to restore the presentation baseline.
