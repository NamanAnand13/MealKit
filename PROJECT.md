# MealBox

## 1. Project Name and Overview

MealBox is a Delhi NCR-based food-tech platform for recipe-based meal kits and fresh-cut vegetable preparation kits. The project aims to build a simple, reliable MVP before introducing advanced features.

## 2. Business Concept and Value Proposition

MealBox provides prepared food-kit solutions for customers in Delhi NCR:

- Recipe-based meal kits that support meal preparation.
- Fresh-cut vegetable preparation kits that reduce the preparation work required for cooking.

The primary value proposition is convenient, category-focused food kits available through one-time or recurring purchasing models.

## 3. Product Categories

1. **Complete recipe-based meal kits**
2. **Fresh-cut vegetable preparation kits**

## 4. Target Market

The initial target market is Delhi NCR.

## 5. Ordering Models

- One-time orders
- Recurring subscriptions

## 6. Core MVP Objectives

- Deliver a simple and reliable MVP.
- Support both MealBox product categories.
- Support one-time orders and recurring subscriptions.
- Establish a maintainable foundation before adding advanced features.

## 7. Planned Technology Stack

- Frontend: React, TypeScript, Vite, and Tailwind CSS.
- Backend: Java, Spring Boot, and Maven.
- Database: PostgreSQL.
- Database migrations: Flyway.
- API style: REST APIs.

Technology initialization or implementation must wait until the relevant development phase is explicitly started.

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
- [`CHANGELOG.md`](docs/CHANGELOG.md)

Before implementation, read the relevant documentation, the development roadmap, the task log, and existing decisions. Do not silently change documented business rules, database structures, API contracts, architecture, or requirements.

## 9. Development Philosophy

- Build a simple MVP first.
- Implement work incrementally.
- Keep dependencies minimal.
- Prefer simple, readable, beginner-friendly solutions.
- Avoid unnecessary abstractions, microservices, Kubernetes, and unrelated infrastructure.
- Work on one requested task at a time.
- Do not introduce unrequested features.