# MealBox Changelog

This file records meaningful project-level changes to MealBox.

Entries use reverse chronological order. Approved or completed changes that have not been associated with a release are listed under `[Unreleased]`. Actual releases use `## [Version] - YYYY-MM-DD`.

Use these categories when entries are applicable:

- **Added** — New features or capabilities.
- **Changed** — Updates to existing behavior or documentation.
- **Fixed** — Corrections to defects.
- **Removed** — Deleted features or capabilities.
- **Security** — Security improvements or fixes.

Record meaningful changes, not every minor edit. Keep entries concise and user-facing where possible. Do not invent release versions or dates, do not duplicate detailed task execution records from `docs/08_TASK_LOG.md`, and do not record proposed or pending changes as completed.

## [Unreleased]

### Changed

- Centralized PostgreSQL settings into validated typed backend properties while preserving existing environment names and local defaults.
- Recorded DEC-037 and aligned MVP documentation with COD-only one-time orders; online payment APIs, persistence, provider integrations, callbacks, reconciliation, and online refund workflows are deferred beyond MVP.
- Aligned technical architecture, database/API contracts, business rules, roadmap, and testing documentation with DEC-026 authentication decisions and DEC-016 lifecycle rules; clarified P2-T07-T09 status and proposed P8-T09 for immutable order status history.
- Earlier scope update, superseded by DEC-037: one-time online/COD ordering was recorded as MVP scope before the founder deferred online payments.
- Earlier scope clarification, superseded by DEC-037: MVP online-or-COD payment scope was later replaced with COD-only; subscriptions and wallet functionality remain deferred beyond MVP.

### Added

- Added centralized backend JSON validation and error responses following the documented API envelope.
- Added initial catalogue, customers, cart, orders, and administration package boundaries with a lightweight cross-module import test; no business functionality or online-payments module was added.
- Added core database integrity and query indexes in the fifth Flyway migration, with repeat-migration verification.
- Added the fourth Flyway migration for order headers and immutable delivery and order-item snapshots.
- Added the third Flyway migration for customer carts and product-variant cart lines.
- Recorded the approved fresh-cut variant weight representation in grams.
- Added the second Flyway migration for product categories, products, and variants without seeding catalogue products or prices.
- Added the first Flyway migration for approved customer and customer-address tables.
- Added a lightweight backend `GET /health` endpoint.
- Added the initial React, TypeScript, Vite, and Tailwind frontend with a minimal MealBox landing page.
- Added the initial Java 21 Spring Boot/Maven backend workspace.
- Added backend local environment setup guidance and explicit database credential configuration.
