# ADR-001 — Narrow Visit and Vet Service Interfaces

**Status:** Accepted

## Context

The existing PetClinic application uses `ClinicService` as a shared service interface for operations involving Pet, Visit, Vet, Owner, PetType and Specialty.

Both `VisitRestController` and `VetRestController` depend on this broad interface, although each controller uses only a subset of its operations.

`ClinicServiceImpl` implements the shared interface and receives six repository dependencies, including `VisitRepository` and `VetRepository`.

The accepted CR-01 requirement introduces architectural pressure for Visit and Veterinarian responsibilities to coordinate.

Related requirement: CR-01 — Assign a Veterinarian to a Visit.

Related work item: [Week 7 Issue link]

## Decision

Introduce two narrower service interfaces:

- `VisitService` for Visit-related operations.
- `VetService` for Veterinarian-related operations.

Make the existing `ClinicService` extend both interfaces, retaining its existing operations for Pet, Owner, PetType and Specialty.

Update `VisitRestController` to depend on `VisitService` and `VetRestController` to depend on `VetService`.

Keep `ClinicServiceImpl`, its repository dependencies, persistence implementations and external REST endpoints unchanged.

This reduces the dependency surface of the two controllers without requiring a broader service implementation rewrite.

## Alternatives considered

### Option 1 — Retain the existing ClinicService interface

This avoids migration and preserves the existing structure. However, the Visit and Vet controllers continue depending on an interface exposing unrelated operations.

### Option 2 — Introduce narrower VisitService and VetService interfaces

This allows each controller to depend on its relevant operations. It introduces two additional interfaces but allows the existing implementation and other ClinicService consumers to remain compatible.

### Option 3 — Split ClinicServiceImpl into separate implementations

This could separate implementation responsibilities further, but would introduce a larger change involving repositories, transaction behaviour, persistence configuration and tests.

## Consequences

### Positive consequences

- VisitRestController now depends on VisitService rather than the broader ClinicService interface.
- VetRestController now depends on VetService.
- The controllers expose narrower service dependencies, making their required responsibilities clearer.
- Existing ClinicService consumers remain compatible because ClinicService extends both specialised interfaces.

### Negative consequences

- Two additional service interfaces must be maintained.
- ClinicServiceImpl continues to coordinate multiple repository responsibilities.
- The change improves the controller dependency boundaries but does not fully separate the underlying service implementation.

### Dependencies and complexity

The direct dependencies from VisitRestController and VetRestController to ClinicService have been replaced with dependencies on VisitService and VetService respectively.

ClinicService now extends both specialised interfaces. ClinicServiceImpl continues implementing ClinicService and retains its existing repository dependencies.

The change therefore narrows the controller dependency contracts without changing the implementation-to-repository structure.

### Verification

The Visit and Vet controller test classes completed successfully after the change.

Full Maven verification completed successfully:
- 169 tests run.
- 0 failures.
- 0 errors.
- 0 skipped.

The application JAR was successfully rebuilt.

The existing Visit and Vet controller behaviour remained covered by the same test suite.

### Final assessment

The change provides a bounded improvement to the internal architecture by reducing the number of unrelated service operations visible to each controller.

The existing implementation and persistence structure remain unchanged, limiting migration and regression risk. The trade-off is that ClinicServiceImpl retains its broader responsibilities.

The change is considered worthwhile because it establishes clearer service contracts for Visit and Vet operations without introducing unnecessary implementation complexity or changing the external REST API.

