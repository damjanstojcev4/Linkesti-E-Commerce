# Phase 1.1.2 — Catalogue and inventory domain foundation

This phase delivers the Java 21 / Spring Boot 4.1.4 backend skeleton, Jakarta Persistence models, initial PostgreSQL 16+ Flyway migration, domain unit tests, and PostgreSQL-backed CI tests. No public API is exposed. No real products, staff accounts or production data are seeded.

## Model relationships

- Category 1:N Product; Category can have a parent. Translation records support MK and EN.
- Product stores unique model code, optional non-unique old SKU, and a single MKD price as an exact decimal. It begins as a draft.
- Product 1:N ProductVariant. Each variant has a unique new SKU, optional legacy SKU and optional barcode.
- Size and color are independently optional or required/forbidden by category. Stock belongs to a variant, never disconnected size/color rows. Use a single dimensionless variant for a product with neither size nor color. PostgreSQL prevents duplicates even with null dimensions.
- ProductVariant 1:N InventoryBalance, one row per location. The first location will represent the physical stock shared by online and shop sales.
- InventoryBalance 1:N InventoryMovement. On-hand minus reserved equals available. Opening stock, receipts, sales, reservation, release, dispatch, inspected return and adjustments produce movement records. Hibernate optimistic locking exists on balances.

## Decisions pending business approval

- Legacy codes preserved on models and variants as non-unique text; exact alias/import/search normalization depends on the client's existing data. New codes normalized to uppercase, UUIDs serve as technical identifiers. Multiple aliases per record may require a separate mapping table.
- Categories use basic size/color policies, not a generic attribute engine yet. More fashion attributes, product media, availability windows and publication workflow are later tasks.
- Accessories without sizes use null size; never assign an artificial "one size" entity. Variants share the product price.
- Order lifecycle, per-order reservation identity, delivery, return authorization/inspection, fiscal integration, authorization, idempotency, and payment reconciliation require subsequent service design.
- The movement model records proposed actor/reference UUIDs; relationships and authorization are not implemented yet. No interface can perform stock operations. A service must atomically persist both balance and movement and validate the specific order's reservation. Aggregate reserved stock is not a substitute for that check. DB checks cover quantity bounds and movement shapes; category dimension policies are currently enforced by domain constructors, not cross-table database triggers.
- Archived variants are not saleable or reservable. Existing fulfillment/release and legitimate adjustments still need workflow/permission checks. Hard delete, stock mutation through direct SQL and uncontrolled inventory edits must be prevented by future access controls and service design.

## Run tests

Install Java 21 and Maven 3.6.3+; from the repository root:

```sh
cd backend
mvn verify
```

This runs model unit tests. Full persistence tests require a **disposable** PostgreSQL 16+ database: set LINKESTI_TEST_DB_URL, LINKESTI_TEST_DB_USER and LINKESTI_TEST_DB_PASSWORD to that database, then rerun `mvn verify`. Flyway applies V1 and Hibernate validates the schema. The GitHub Actions job supplies an isolated PostgreSQL service. Never point integration tests at a live store.

The next task is persistence/repository and transactional reservation design, followed by private staff auth, POS and online order workflows. This phase does not implement the operational system itself or claim production readiness.

## Verification on 2026-12-18

`mvn verify` completed successfully on Java 21, Maven 3.9.11 and a fresh disposable PostgreSQL 16.16 instance: **8 tests passed, 0 failed, 0 skipped** (5 domain tests and 3 PostgreSQL integration tests). Flyway applied V1, Hibernate validated the schema, and the Spring Boot JAR was packaged. No production database was used.
