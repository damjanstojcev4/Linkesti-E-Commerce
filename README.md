# Linkesti E-Commerce

Retail platform for Linkesti Bitola: public bilingual storefront (MK/EN), authenticated staff administration, physical-store sales and shared inventory. Current site: https://linkestibitola.com/; design inspiration: https://bitsiani.com/.

## Development plan

- 1.1.1 — Repository initialization and initial scope.
- 1.1.2 — Java backend foundation and catalogue/inventory model.
- Next — Persistence/integration verification, staff authentication, transactional inventory and sales workflows, storefront, checkout, reporting and staged deployment.

Use Java 21, Spring Boot, PostgreSQL, Flyway, Next.js and Tailwind CSS. The backend is a modular monolith. Consumers have guest checkout only; staff accounts are private. Cash-on-delivery comes first; online cards are a later integration.

Stock belongs to a concrete sellable variant, not independently to the size or colour. Legacy identifiers remain searchable. Accessories may have no size or colour. Store sales and online orders will share one inventory source of truth.

Delivery, returns/exchanges, fiscal-system integration, legacy data import and online payment-provider selection remain decisions to confirm before implementation of those workflows.

## Commit convention

`[Task name x.x.x]` (e.g. `[Repository Initialization 1.1.1]`).
