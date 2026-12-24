# Phase 1.1.3 — Persistence and Repository Layer

The backend now has ten Spring Data JPA repositories for the existing catalogue and inventory entities. Product model codes and variant SKUs identify current records. Legacy SKUs remain optional, non-unique text on both entities. Exact comparisons preserve leading zeros. Import normalization and alias rules await representative data in 1.3.1.

## Database and upgrade

Flyway owns the PostgreSQL 16+ schema. Hibernate runs with `ddl-auto: validate` and Open Session in View disabled. V1 retains its original checksum for existing databases. [V2](../backend/src/main/resources/db/migration/V2__retire_variant_barcode.sql) removes the retired barcode column and its unique constraint. The variant constructor, accessors and tests now use SKU identifiers only.

V2 takes an exclusive table lock in the Flyway transaction. If any retired value exists, the migration stops before altering the table. Plan a maintenance window for an existing installation. Preserve any populated values in an approved export and obtain a data disposition decision before clearing them and retrying. V2 never copies those values into SKU fields.

- UUID primary keys, application timestamps in `timestamptz`, string enums and lazy child-owned foreign keys follow V1. Parent deletion is restricted by references. Repositories expose save and ID lookup without delete methods. Read related entities within a transaction.
- Products own the exact `numeric(14,2)` MKD price. All variants share it. Unique model codes and SKUs support exact lookups. Indexed legacy SKUs allow multiple matches. Category and product indexes support child lists. Unique dimensions use `NULLS NOT DISTINCT` for size-free and colour-free variants.
- Translation uniqueness applies per owner and language and per language and slug. Size system and code form a unique pair. Category, colour and location codes are unique.
- Balances require a valid variant and location, unique as a pair. Checks enforce nonnegative on-hand stock and reservations within stock. Movements require a balance, valid deltas by type and bounded resulting quantities. V1 indexes history by balance and creation time and separately indexes reference IDs.

## Query coverage

All repositories inherit `save` and `findById` from `EntityRepository`. Unique lookups return `Optional`. Multi-row reads return a Spring Data `Page`. Use unsorted page requests for the default orders below.

| Repository | Lookup and order |
|---|---|
| Product | Exact model code, legacy SKU or category ID pages ordered by model code |
| ProductVariant | Exact SKU, legacy SKU or product ID pages ordered by SKU |
| Category, ColorOption, InventoryLocation | Exact code |
| SizeOption | Size system and code |
| CategoryTranslation, ProductTranslation | Owner ID and language, or language and slug |
| InventoryBalance | Variant ID and location ID |
| InventoryMovement | Balance ID, oldest first with UUID as a stable tie-breaker |

## Verification

Run `mvn verify` from `backend` with `LINKESTI_TEST_DB_URL`, `LINKESTI_TEST_DB_USER` and `LINKESTI_TEST_DB_PASSWORD` pointing to an empty disposable PostgreSQL database. The URL enables both integration suites.

Java 21, Maven 3.10.3 and PostgreSQL 17.12 passed verification. Flyway applied V1 and V2 on an empty database. Hibernate validated the mappings and Spring Boot packaged the JAR.

| Suite | Passed |
|---|---:|
| DomainModelTest | 5 |
| PostgresModelTest | 3 |
| PostgresRepositoryTest | 11 |
| Total | 19 |

Zero failures, errors or skips. Coverage includes dimensionless accessories, size and colour relationships, exact prices, localized reads, paginated legacy collisions, location isolation, timestamp ties, uniqueness, foreign keys, stock bounds, movement checks and stale balance writes. A separate V1 upgrade rehearsal verified rollback when the retired column contained data. After clearing the synthetic value, the upgrade preserved current and legacy SKU mappings.

## Remaining decisions

Keep optimistic versioning on balances. Future stock commands must commit balance changes and movements together, handle conflicts across the whole transaction and verify reservation ownership. Measure contention before adding pessimistic locks. Timestamp ties have deterministic display order, but UUID order cannot establish business causality. Concurrent checkout tests are pending in 1.4.4.

Category dimension policy remains a constructor rule. Direct SQL can bypass it. Physical-store synchronization and POS integration remain undecided. The next roadmap task is **1.1.4 — Reproducible Development and CI**, including a gate against skipped PostgreSQL tests.
