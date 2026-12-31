# MealBox - Agent Instructions

## Project Overview
MealBox is a Delhi NCR-based food-tech platform offering:
- Recipe-based meal kits.
- Fresh-cut vegetable preparation kits.
- One-time orders as the MVP.

The MVP supports cash on delivery (COD) only. Online payments will be introduced in a future phase after MVP launch. Recurring subscriptions and all wallet functionality are deferred beyond the MVP.

The goal is to build a simple, reliable MVP before introducing advanced features.

## Intended Technology Stack
- Frontend: React, TypeScript, Vite, Tailwind CSS.
- Backend: Java, Spring Boot, Maven.
- Database: PostgreSQL.
- Database migrations: Flyway.
- API: REST.

Do not initialise or implement these technologies until the user explicitly starts the relevant development phase.

## Documentation Rules
Documentation under `docs/` is the source of truth.

Before every task:
1. Read `PROJECT.md`.
2. Read relevant documentation.
3. Check the development roadmap and task log.
4. Check existing decisions before proposing alternatives.

Never silently change documented business rules, database structures, API contracts, or architecture.

If documentation conflicts, identify the conflict and ask before making assumptions.

## Development Rules
1. Work on exactly one requested task at a time.
2. Do not automatically start the next task.
3. Do not introduce unrequested features.
4. Avoid unnecessary dependencies and abstractions.
5. Prefer simple, readable, beginner-friendly implementations.
6. Avoid microservices, Kubernetes, and unnecessary infrastructure.
7. Do not perform unrelated refactoring.
8. Never claim functionality is working without testing it.

## Documentation Maintenance
Whenever a task changes requirements, architecture, database schema, API contracts, design, or business rules:
- Update the relevant documentation.
- Update `docs/08_TASK_LOG.md`.
- Record important decisions in `docs/09_DECISIONS.md`.
- Update the root `CHANGELOG.md` for meaningful project changes.

Do not update unrelated documents unnecessarily.

## Completion Report
After every task, report:
- What was implemented.
- Files created or modified.
- Tests/build commands executed and their results.
- Known limitations or unresolved issues.
- The next recommended task.

Stop after the requested task. Wait for user approval before proceeding.