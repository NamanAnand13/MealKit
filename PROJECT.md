# MealBox

## 1. Project Name and Overview

MealBox is a Delhi NCR-based food-tech platform for recipe-based meal kits and fresh-cut vegetable preparation kits. The project aims to build a simple, reliable MVP before introducing advanced features.

## 2. Business Concept and Value Proposition

MealBox provides prepared food-kit solutions for customers in Delhi NCR:

- Recipe-based meal kits that support meal preparation.
- Fresh-cut vegetable preparation kits that reduce the preparation work required for cooking.

The primary value proposition is convenient, category-focused food kits available through one-time purchases. Recurring subscriptions are deferred beyond the MVP.

## 3. Product Categories

1. **Complete recipe-based meal kits**
2. **Fresh-cut vegetable preparation kits**

## 4. Target Market

The initial target market is Delhi NCR.

## 5. Ordering Models

- MVP: one-time orders only.
- Recurring subscriptions are deferred beyond the MVP.

## 6. Core MVP Objectives

- Deliver a simple and reliable MVP.
- Support both MealBox product categories.
- Support one-time orders using cash on delivery (COD) only. Online payments are deferred until after MVP launch.
- Defer all subscription and wallet functionality beyond the MVP.
- Establish a maintainable foundation before adding advanced features.

## 7. Planned Technology Stack

- Frontend: React, TypeScript, Vite, and Tailwind CSS.
- Backend: Java, Spring Boot, and Maven.
- Database: PostgreSQL.
- Database migrations: Flyway.
- API style: REST APIs.

Technology initialization or implementation must wait until the relevant development phase is explicitly started.

### Approved local toolchain baseline

| Tool | Approved version |
| --- | --- |
| Java | 21 LTS |
| Maven | 3.9.12 |
| Node.js | 24 LTS |
| PostgreSQL | 18 |
| Frontend package manager | npm bundled with Node.js 24 |

The founder approved this local development baseline on 2026-12-30; see DEC-030 in `docs/09_DECISIONS.md`. Spring Boot's current system requirements support Java 17-27 and Maven 3.6.3 or later. This approval does not mean the tools have been installed or configured.

## 8. Project Documentation Index

The `docs/` directory is the source of truth for project information:

- [`00_PRODUCT_OVERVIEW.md`](docs/00_PRODUCT_OVERVIEW.md)
- [`01_REQUIREMENTS.md`](docs/01_REQUIREMENTS.md)
- [`02_ARCHITECTURE.md`](docs/02_ARCHITECTURE.md)
- [`03_DATABASE_SCHEMA.md`](docs/03_DATABASE_SCHEMA.md)
- [`04_API_CONTRACT.md`](docs/04_API_CONTRACT.md)
- [`05_DESIGN_SYSTEM.md`](docs/05_DESIGN_SYSTEM.md)
- [`06_BUSINESS_RULES.md`](docs/06_BUSINESS_RULES.md)
- [`07_DEVELOPMENT_ROADMAP.md`](docs/07_DEVELOPMENT_ROADMAP.md)
- [`08_TASK_LOG.md`](docs/08_TASK_LOG.md)
- [`09_DECISIONS.md`](docs/09_DECISIONS.md)
- [`10_TESTING_STRATEGY.md`](docs/10_TESTING_STRATEGY.md)
- [`CHANGELOG.md`](CHANGELOG.md)

Before implementation, read the relevant documentation, the development roadmap, the task log, and existing decisions. Do not silently change documented business rules, database structures, API contracts, architecture, or requirements.

## 9. Development Philosophy

- Build a simple MVP first.
- Implement work incrementally.
- Keep dependencies minimal.
- Prefer simple, readable, beginner-friendly solutions.
- Avoid unnecessary abstractions, microservices, Kubernetes, and unrelated infrastructure.
- Work on one requested task at a time.
- Do not introduce unrequested features.

## 10. Current Implementation Status

- Phase 1 project and local-development foundation is complete.
- Flyway migrations V1 through V4 are complete.
- Catalogue, cart, checkout, order, authentication, COD and admin feature implementation remains pending. Online payment implementation is deferred until after MVP launch.
- Database tables and migration foundations do not constitute implemented application functionality.