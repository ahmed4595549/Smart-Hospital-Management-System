# Member 3 integration seams

The current `main` and `member2` remote branches still contain the starter skeleton, so this branch cannot yet compile against the shared module APIs. When those classes arrive, replace the temporary in-memory collections and record placeholders in Member 3 services with the agreed interfaces below.

## Required shared APIs

- `Patient`: stable `getId()` plus patient identity fields.
- `Doctor`: stable `getId()`, consultation fee, active state, and schedule as defined in the people UML.
- `Appointment`: patient/doctor association, appointment status, and date/time; consultation start/completion must coordinate through `QueueService` and `AppointmentService` as specified by the team plan.
- Repositories: consultation, prescription, invoice, inventory and dispense-record interfaces. Services should receive interfaces through constructors; only the application composition root should create file-backed implementations.
- `IdGenerator`: generate IDs with the agreed prefixes instead of service-local counters.
- `TransactionManager`: group stock deduction, prescription update and dispense-record save; group invoice/payment persistence and rollback on save failure.
- Shared `Validator<T>`/`ValidationResult`: convert the current list-of-message validators to the common validation contract.
- `HospitalFacade`: expose Member 3 operations after checking the permissions from the shared `Session`.
- Shared `Screen` contract: screens should implement `getTitle`, required permission, panel, and refresh, and call the facade rather than services directly.

## Member 3 facade operations to add

- `getPatientHistory`, `startConsultation`, save findings/vitals, request/record tests, prescribe, and complete consultation.
- `getOpenPrescriptions`, get availability, dispense, dispense item, reject prescription, inventory listing/add-stock/reorder-level operations.
- Generate invoice, add service, apply discount, record payment, list patient/unpaid invoices, and revenue query.
- Dashboard summary/weekly stats and report list/run operations.

Do not merge this branch as integrated until these seams compile against the real shared contracts, tests pass on that combined branch, and the UML/design-decision documentation is updated to match.
