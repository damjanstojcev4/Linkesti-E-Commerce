# Phase 1.3.2 — Catalogue Management API

## Internal service layer

This change implements the application services within 1.3.2. The complete API still requires 1.1.5 (API Contracts and Error Handling) and 1.2.4 (Staff Audit Trail), including the staff security prerequisites. No HTTP or staff entry points are exposed. Task 1.1.4 remains pending.

| Service | Operations |
| --- | --- |
| CategoryService | create, get, byCode, list, changeParent, translation, putTranslation |
| ProductService | create, get, byModelCode, list, changePrice, translation, putTranslation |
| VariantService | create, get, bySku, forProduct, archive |
| AttributeService | createSize, size, sizes, relabelSize, createColor, color, colors, updateColor |
| LegacySkuService | assignProduct, assignVariant, lookup |

Constructor-injected Spring services return immutable snapshots. Pages start at zero and sort by category code, model code, SKU, size system and code, or colour code. A missing translation returns an empty Optional. Missing owners or references raise NoSuchElementException. Invalid values raise IllegalArgumentException. Repository flush exposes database conflicts as DataIntegrityViolationException inside the write transaction. Callers should roll back the entire transaction on failure.

## Rules and transactions

- Read-only transactions are the default. Writes join the caller's transaction or open one. Creation saves the owner and supplied translations together. MK and EN each support a unique slug per language within their respective table. Empty translation maps permit drafts. Publication checks are deferred. Only products support descriptions.
- Category codes and policies stay fixed. A null parent makes a root. Reparenting serializes category writes with a PostgreSQL table lock, then checks ancestors for cycles. Use the default READ COMMITTED isolation. Keep these transactions short.
- Products have one fixed category and unique normalized model code. Nonnegative MKD prices fit numeric(14,2) without rounding. Every variant reads the product price. Size and colour independently follow REQUIRED, OPTIONAL or FORBIDDEN. PostgreSQL rejects duplicate combinations including nulls and enforces unique current SKUs and foreign keys.
- Size system and code identify a size with one editable label. Colours have a unique code, required MK name, optional EN name and optional #RRGGBB value.
- Variant archive uses the existing one-way active flag. SKU, dimensions and owner stay fixed. No deletion or stock writes occur. Dynamic updates keep price and active-flag writes independent of legacy mapping changes. Simultaneous changes to the same field have no catalogue version check.
- Each product and variant can hold one optional legacy value. Explicit assignment replaces it with nonblank text. Domain trimming preserves case and leading zeros. Lookup returns separate pages using the same page index and size. The ambiguity flag uses both totals, including off-page matches. Standalone lookup uses repeatable read. Alias history, import reconciliation and normalization decisions remain with 1.3.1.

## Verification

Run Maven verify in backend with LINKESTI_TEST_DB_URL, LINKESTI_TEST_DB_USER and LINKESTI_TEST_DB_PASSWORD targeting an empty disposable PostgreSQL database.

Java 21 and Maven 3.10.3 completed offline verify using the local dependency cache and a preloaded Byte Buddy test agent. PostgreSQL 17.12 applied unchanged Flyway V1 and V2. Hibernate schema validation and Spring Boot JAR packaging passed. The application Java source contains no barcode references.

| Suite | Passed |
| --- | ---: |
| DomainModelTest | 5 |
| PostgresModelTest | 3 |
| PostgresRepositoryTest | 11 |
| CatalogServiceTest | 3 |
| PostgresCatalogServiceTest | 15 |
| Total | 37 |

Zero failures, errors or skips. A duplicate dimensionless combination rolled back an enclosing transaction after flushing the category, product, translation and first variant. Another test compared complete balance and movement rows before and after changing price and archiving a variant. Concurrent hierarchy edits were not load-tested.

## Next

Proceed with 1.1.5 before REST development. Obtain staff permission decisions and complete the staff audit chain before exposing administrative writes.
