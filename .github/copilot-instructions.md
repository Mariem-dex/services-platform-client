# Project instructions

## Scope and sources of truth

- Read `docs/cahier-des-charges.pdf`, `docs/decisions.md`, and the four source images in `docs/tableau/` before making project changes.
- The CDC is authoritative if it conflicts with a mockup. Record clarified decisions and remaining discrepancies in `docs/ecarts-et-precisions.md`.
- Implement only the Client slice: MS4 public service browsing, MS8 authentication, MS9 service search, MS10 feedback, MS11 booking tracking, MS12 predefined chatbot, registration, client profile/preferences, notifications, booking, and cancellation.
- Provider, Administrator, and SaaS Administrator features belong to other contributors. Add only the minimal `shared-stub` entities, seed/demo data, admin seed, and registration-approval endpoint needed to run client flows end to end.
- Do not add features outside the CDC and approved scope. Every extra entity must be justified by the CDC and listed in the final report.

## Approved product decisions

- Require administrator approval for client and provider registration.
- Permit client cancellation while a request is `PENDING`; after acceptance, permit cancellation only until 24 hours before the scheduled service.
- Support French and Arabic, translation from the beginning, and right-to-left layout for Arabic.
- Service payment is outside the platform. Providers pay one subscription of 300 TND per three months; commission remains configurable.
- Use English identifiers in source code; Java 21, Spring Boot 3, Angular 20, MySQL, and Flutter for the later mobile phase.
- Use a predefined chatbot behind an interface; use OpenStreetMap/Leaflet with manual service-zone entry as fallback.
- Categories are administrator-managed. Moderation is configurable and progressive, with human review for serious sanctions and in-app contestation.

## Domain and business rules

- Preserve the instructor model: `User`, `Client`, `Provider`, `Service`, `Appointment`/`Reservation`, `Review`, `Conversation`, `ChatBot`, and `Notification`; use the reservation states `PENDING`, `ACCEPTED`, `REFUSED`, `CANCELLED`, and `COMPLETED`.
- Only authenticated, approved, non-suspended clients may book or review (RG4/RG14). A review is allowed only after a completed service (RG5).
- Notify the user when registration is refused (RG6). Generate a notification for every reservation-state change.
- Block content containing an administrator-configured forbidden term (RG10). First violation warns; repeat violations may suspend; permanent deletion is never automatic; record and notify sanctions (RG11-RG13).
- Do not invent forbidden terms, severity mappings, or suspension durations. Keep these configurable and ask the product owner before selecting defaults.
- Enforce authorization, validation, and business rules on the server; never trust client-side checks.

## Technical requirements

- Monorepo layout: `backend/`, `frontend/`, `mobile/`, `docs/`, `.github/workflows/`, and root `docker-compose.yml`.
- Backend: Spring Boot 3 / Java 21, Spring Security, JWT, BCrypt, RBAC (`VISITOR`, `CLIENT`, `PROVIDER`, `ADMIN`, `ADMIN_SAAS`), MySQL, Flyway, springdoc OpenAPI, and JUnit 5/Mockito/MockMvc.
- Use controller/service/repository/DTO/mapper layers. Never expose JPA entities from API endpoints. Document and test endpoints and business rules.
- Frontend: Angular 20, strict TypeScript, responsive accessible UI, `ngx-translate`, and RTL support. Add focused automated tests.
- Mobile: Flutter, a simple adaptation of the key client screens, after the web implementation.
- Validate all inputs and return explicit, useful errors. Apply secure password handling, CORS/CSRF protections appropriate to JWT transport, output encoding, parameterized persistence, and role-based access.
- Do not commit credentials or secrets. Provide `.env.example`; use environment variables and safe local demo values only.

## Delivery and workflow

- Work in the requested order: repository foundation; backend; auth/registration/profile; public browsing/search; bookings/notifications; feedback/moderation; chatbot; validation; mobile; deployment/report.
- Keep each commit atomic and conventional. Use `main`, `develop`, and `feature/*` branches when repository configuration permits. Do not claim a build or test passed unless it was run and its result is known.
- CI must build and test backend and frontend on pull requests. Configure GitHub Pages with a working base path and SPA fallback; document hosting limits and manual account/secret setup.
- Provide a Docker Compose demo when hosted deployment is unavailable.
- Deliver the CDC copy and discrepancy note, source code and README, runnable or deployed demo, Mermaid diagrams, and an exportable Markdown report in `docs/rapport/`. The report must cover requirements, actors, use cases, classes, MCD/MLD, required sequences, architecture, mockups/final screenshots, tests, deployment, difficulties, conclusion, and defense talking points.
- Before completion, verify the scope, run the smallest relevant builds/tests, report exact commands/results, and disclose any blocked validation. Do not leave untracked TODOs, dead code, or undocumented added entities.
