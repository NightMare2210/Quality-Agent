<!--
Sync Impact Report
- Version change: [TEMPLATE] → 1.0.0 (initial ratification)
- Modified principles: n/a (first concrete adoption from placeholder template)
- Added sections:
  - Core Principles I–V (Clean Architecture, BDD Testing Discipline, SOLID/YAGNI/DRY,
    API-First Contract Design, Quality Gates: Coverage & JaCoCo)
  - Technology & Tooling Constraints
  - Development Workflow & Quality Gates
  - Governance
- Removed sections: none (placeholders replaced with concrete content)
- Templates requiring updates:
  - .specify/templates/plan-template.md ✅ compatible as-is (Constitution Check section
    reads gates dynamically from this file; no hardcoded principle references to update)
  - .specify/templates/spec-template.md ✅ compatible as-is (generic, technology-agnostic)
  - .specify/templates/tasks-template.md ✅ compatible as-is (generic task structure;
    BDD/coverage/contract-first gates apply at task-authoring time, not template structure)
  - .specify/templates/checklist-template.md ⚠ pending manual review (not inspected this pass)
- Follow-up TODOs:
  - TODO(BUILD_GRADLE): build.gradle does not yet declare the `jacoco` plugin, an
    `org.openapitools.generator` plugin, or a BDD test framework (e.g., Cucumber-JVM).
    These must be added when the first feature under this constitution is planned/implemented.
-->

# CitaSalud Service Constitution

## Core Principles

### I. Clean Architecture (Robert C. Martin)
The codebase MUST be organized into four concentric layers: **Entities** (domain
model), **Use Cases** (application/business rules), **Interface Adapters**
(controllers, presenters, gateways, DTO mappers), and **Frameworks & Drivers**
(Spring Boot, JPA, H2, web/HTTP). The Dependency Rule is NON-NEGOTIABLE: source
code dependencies MUST point only inward — Entities and Use Cases MUST NOT
import or reference Spring annotations, JPA entities, HTTP types, or any other
outer-layer/framework concern. Use Cases MUST depend on abstractions (ports/
interfaces) for persistence and external services; concrete adapters implement
those ports in the outer layer, per the Dependency Inversion Principle.
**Rationale**: isolating business logic from frameworks keeps the domain
independently testable, allows frameworks to be replaced without rewriting
business rules, and prevents accidental coupling to infrastructure details.

### II. BDD Testing Discipline (NON-NEGOTIABLE)
Every feature MUST be covered at three test levels: **unit** (isolated Entities/
Use Cases), **integration** (adapters against real or in-memory infrastructure,
e.g., JPA against H2), and **functional/end-to-end** (full HTTP flow exercising
the published API contract). All three levels MUST be authored using
Behavior-Driven Development: scenarios expressed in **Given-When-Then** form,
derived directly from the acceptance scenarios in the feature spec. A scenario
MUST be written and MUST fail before its implementation exists (Red-Green-
Refactor); tests written after the code already "works," without ever failing,
are non-compliant. **Rationale**: BDD keeps tests traceable to specified
behavior rather than incidental implementation, and the three levels catch
defects at the boundary where they actually occur (domain logic, framework
integration, or contract behavior).

### III. SOLID, YAGNI & DRY
All production code MUST follow the five SOLID principles (Single
Responsibility, Open/Closed, Liskov Substitution, Interface Segregation,
Dependency Inversion). **YAGNI**: abstractions, configuration hooks, or
extensibility points for requirements not present in the current spec/tasks
MUST be rejected in review — speculative generality is a defect, not a virtue.
**DRY**: duplicated business rules or validation logic MUST be consolidated
into a single source of truth (a Use Case, domain service, or shared utility);
duplication that exists solely to preserve the Clean Architecture Dependency
Rule (e.g., a mapper duplicating field names across layer boundaries) is NOT a
DRY violation and MUST NOT be "fixed" by collapsing layers. **Rationale**:
these three practices are the operational definition of "good code" for this
project — SOLID keeps the layering honest, YAGNI keeps scope bounded, DRY keeps
business rules from diverging.

### IV. API-First Contract Design
Every API MUST be designed contract-first: an OpenAPI 3.x specification MUST
exist under version control (e.g., `contracts/openapi.yml` or
`specs/[###-feature]/contracts/`) **before** any controller code is written.
Server interfaces and DTOs MUST be generated from that contract using
`openapi-generator` (Gradle plugin or CLI); hand-written controller signatures
that drift from the generated interface are non-compliant. Any change to a
request/response shape, endpoint, or status code MUST start with a contract
edit, regenerate the generated sources, and only then update the
implementation — never the reverse. **Rationale**: API-First guarantees the
OpenAPI contract is the single source of truth for consumers and prevents the
implementation from silently becoming the "real," undocumented API.

### V. Quality Gates: Coverage & JaCoCo
JaCoCo MUST be configured in the Gradle build to produce a coverage report on
every test run. **Per-class** coverage MUST exceed 80%, and **global** project
coverage MUST be at or above 80%. Coverage MUST be enforced automatically via
`jacocoTestCoverageVerification` (or an equivalent Gradle rule) wired into the
`check` task — not measured manually or only observed on a dashboard after the
fact. A build or PR that drops below either threshold MUST fail the quality
gate. **Rationale**: enforcing both a per-class floor and a global floor
prevents a few well-covered modules from masking untested classes elsewhere in
the codebase.

## Technology & Tooling Constraints

- Backend: Java 17, Spring Boot, built with Gradle as defined in `build.gradle`.
- Mandatory build tooling: the `jacoco` plugin (coverage, Principle V), the
  `org.openapitools.generator` plugin (contract-first generation, Principle
  IV), and a BDD-capable test framework compatible with JUnit 5 (e.g.,
  Cucumber-JVM) for unit/integration/functional Given-When-Then scenarios
  (Principle II).
- Persistence: JPA/Hibernate. H2 is permitted for tests and local development
  only; the production persistence choice MUST be documented explicitly in
  each feature's `plan.md` Technical Context, never assumed from the H2
  dependency present in `build.gradle`.
- Lombok is permitted to reduce boilerplate in outer layers (Interface
  Adapters, Frameworks & Drivers). Domain Entities in the innermost layer
  SHOULD avoid annotation-processor/framework coupling where practical, per
  Principle I.

## Development Workflow & Quality Gates

Order of work for every feature: (1) author or update the OpenAPI contract,
(2) run `openapi-generator` to produce interfaces/DTOs, (3) write BDD
scenarios (Given-When-Then) for the feature's acceptance criteria across the
unit/integration/functional levels, (4) implement from the inside out —
Entities → Use Cases → Interface Adapters → Frameworks & Drivers, (5) generate
the JaCoCo report and verify the coverage gate.

A pull request MUST NOT merge if any of the following hold: the OpenAPI
contract is missing or out of sync with the implementation; BDD scenarios are
absent for new or changed behavior; a SOLID, YAGNI, or DRY violation is
flagged in review and left unresolved; or JaCoCo thresholds (>80% per class,
≥80% global) are not met. Code review MUST explicitly check compliance with
all five Core Principles before approval.

## Governance

This constitution supersedes any conflicting team convention, prior ad-hoc
practice, or generic template default. Amendments require: a documented
proposal stating what changes and why, a version bump following semantic
versioning (MAJOR for backward-incompatible principle removal/redefinition,
MINOR for a new or materially expanded principle/section, PATCH for wording
or clarification), and propagation of the change to any dependent template
(`plan-template.md`, `spec-template.md`, `tasks-template.md`) that references
the affected principle.

Every PR, and every `/speckit-plan` Constitution Check gate, MUST verify
compliance with this document. Unjustified complexity or principle violations
MUST be recorded with rationale in the plan's Complexity Tracking table, or
the plan MUST be revised to eliminate the violation. This constitution is
reviewed at the start of each new feature's planning phase.

**Version**: 1.0.0 | **Ratified**: 2026-07-06 | **Last Amended**: 2026-07-06
