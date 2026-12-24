# Linkesti E-Commerce

Retail platform for Linkesti Bitola: public bilingual storefront (MK/EN), authenticated staff administration, catalogue and inventory management. Current site: https://linkestibitola.com/; design inspiration: https://bitsiani.com/.

## Development plan

- 1.1.1 — Repository initialization and initial scope.
- 1.1.2 — Java backend foundation and catalogue/inventory model.
- 1.1.3 — [Persistence and Repository Layer](docs/PHASE_1_1_3.md), ready for review.
- Next — Reproducible Development and CI (1.1.4).

Use Java 21, Spring Boot, PostgreSQL, Flyway, Next.js and Tailwind CSS. The backend is a modular monolith. Consumers have guest checkout only; staff accounts are private. Cash-on-delivery comes first; online cards are a later integration.

Stock belongs to a concrete sellable variant, not independently to the size or colour. Use model codes and variant SKUs for exact identification. Legacy SKUs can match multiple products or variants. Accessories may have no size or colour. Physical-store inventory synchronization and POS integration remain undecided.

Delivery, returns/exchanges, fiscal-system integration, legacy data import and online payment-provider selection remain decisions to confirm before implementation of those workflows.

## Commit convention

`[Task name x.x.x]` (e.g. `[Repository Initialization 1.1.1]`).
