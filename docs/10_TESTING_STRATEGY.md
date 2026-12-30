# MealBox Testing Strategy

This document describes a practical, incremental way to verify MealBox MVP work. Test only behavior in the task's scope and follow approved requirements; proposed or unresolved behavior is not a test expectation.

## 1. Testing Principles

- Test each task at the level appropriate to its scope.
- Prefer simple, maintainable tests that are easy to understand and update.
- Verify business rules, not just successful responses.
- Report only tests that were actually executed as passed.
- Avoid unnecessary testing tools and dependencies.

## 2. Testing Levels

- **Unit tests:** Check one small piece of logic in isolation, such as a validation rule or calculation.
- **Integration tests:** Check that parts work together, such as application logic with database persistence and transactions.
- **API tests:** Send requests to an API and verify response data, status, validation, and access control.
- **Frontend component tests:** Check that a component renders correctly and responds to user interactions.
- **End-to-end tests:** Check an approved customer or admin journey through the running application.
- **Manual exploratory testing:** Use the application to investigate behavior that is difficult to cover automatically, including usability and unexpected interactions. Record what was checked and any issues found.

Choose tools only when needed and approved; this strategy does not mandate specific libraries.

## 3. Backend Testing

Test relevant backend behavior for each task:

- Business logic and validation, including invalid input and boundary cases.
- Database persistence and migrations using an isolated test database.
- API request and response behavior, including errors and authorization.
- Authentication and authorization for permitted and denied access.
- Transaction boundaries: a failed operation must not leave partial changes.
- Wallet ledger consistency, non-negative balances, and concurrent debits where wallet behavior is implemented.
- Idempotency and duplicate request handling, including rejection of an idempotency key reused with a different payload.
- Subscription occurrence generation and duplicate prevention.
- Payment verification and fulfilment eligibility; an order is not fulfilment-eligible until trusted server-side verification succeeds.

Test proposed technical mechanisms only when they are approved and implemented; test the applicable confirmed business rules regardless of implementation details.

## 4. Frontend Testing

For frontend work in scope, check:

- Components render and respond correctly to user interactions.
- Forms accept valid input and clearly identify invalid input.
- Loading, empty, success, and error states are understandable.
- Approved customer checkout and subscription journeys work as intended.
- Layout remains usable on supported mobile and desktop sizes, with basic accessibility checks such as keyboard access, labels, and clear focus.
- Admin workflows work only where they are included in the approved launch scope.

## 5. Critical Business Rule Tests

Add or run focused tests for these rules when the related behavior is implemented:

- One-time orders cannot be cancelled.
- Online-payment orders are not fulfilment-eligible before trusted server-side verification.
- Subscription orders require sufficient wallet balance.
- Insufficient balance skips the occurrence without creating an order or debit.
- A later wallet top-up does not restore a skipped occurrence.
- Wallet balance cannot become negative, including under concurrent debits.
- Duplicate subscription occurrences and duplicate payment events are handled safely without duplicate orders, debits, or credits.
- Subscription cancellation and rescheduling respect the approved 12 AM cutoff. The timezone and exact boundary interpretation must be approved before testing that boundary; do not assume them.
- Client requests cannot directly mutate wallet ledger entries.

## 6. Test Data and Environment

- Use isolated, disposable test data and a safe test database that cannot affect production.
- Use synthetic customer, order, wallet, and payment data. Never use production customer or payment data in automated tests.
- Keep test credentials and provider test settings separate from production configuration.
- Clean up or reset test data safely so tests can run repeatedly.
- Use provider sandboxes or controlled test responses only when the related integration is approved and available.

## 7. Test Execution and Reporting

For each development task:

- Record the commands actually executed and their actual results.
- Identify failures, skipped checks, and unresolved tests; explain why any check could not be run.
- Add verification details to the task entry in `08_TASK_LOG.md`.
- Do not mark a task **Completed** while required verification is failing or incomplete.

Run the smallest relevant checks for the task. Broader suites may be run when needed to check interactions or release readiness.

## 8. MVP Release Verification

After the launch journeys are selected in `P0-T07`, verify those journeys end to end in a safe, production-like test environment. Include the relevant critical business-rule and regression checks for the selected journeys, and record results and unresolved issues.

Do not make conditional features mandatory release gates unless they are selected for launch. If a selected journey depends on an unresolved decision or a failing required check, report it as a blocker rather than assuming behavior.
