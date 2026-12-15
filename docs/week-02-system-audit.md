# Week 2 — Inherited System Audit

## Baseline
- Repository: https://github.com/CS-UniversityOfGalway-Teaching/ct417-software-engineering-iii-petclinic-engineering-project-oskarthebob.git
- Runtime: JDK 11 and Spring Boot 2.1.5.RELEASE.
- Build/test state: The inherited Maven build and automated tests completed successfully using the Maven wrapper.

## Request traced
- Request: GET /petclinic/api/visits
- Controller: VisitRestController is annotated with @RestController and @RequestMapping("api/visits"). Its getAllVisits() method handles GET requests to the base path.
- Service contract: ClinicService declares findAllVisits(), which returns a collection of Visit objects and can throw DataAccessException.
- Service implementation: ClinicServiceImpl implements this method by delegating to visitRepository.findAll().
- Repository: VisitRepository declares findAll(), which returns a collection of visits.

## Behavioural evidence
- Relevant test: VisitRestControllerTests#testGetAllVisitsSuccess.
- What this test supports: The test uses a predefined collection of visits returned by a mocked ClinicService. It sends a GET request to /api/visits/ and checks that the response has HTTP status 200, the expected JSON content type, and the expected IDs and descriptions for two visits.
- What it does not establish: Because the service is mocked, this test does not demonstrate that the repository or database successfully retrieves visits. It also does not, by itself, verify the empty-collection response or the access-control behaviour.

## Repository orientation
- Build definition: pom.xml defines the Maven project, including its dependencies and build configuration. The Maven wrapper (mvnw) is used to run the project build.
- Runtime configuration: src/main/resources/application.properties contains the application's runtime settings, including active profiles, server port 9966 and the /petclinic/ context path.
- REST code: src/main/java contains the main application source code. The REST controllers are located in the rest package, including VisitRestController.java, which handles the visits API.
- Tests: src/test/java contains the automated tests. VisitRestControllerTests.java tests the behaviour of the visits REST controller.
- Inherited CI: .travis.yml contains the inherited legacy continuous-integration configuration.

## Initial engineering observations
- Observation: The visits REST endpoints have role-based access control.
  - Evidence: The @PreAuthorize("hasRole(@roles.OWNER_ADMIN)") annotation appears on the GET, POST, PUT and DELETE methods in VisitRestController.
- Observation: The collection GET request returns HTTP 404 when no visits are found.
  - Evidence: In getAllVisits(), the controller checks whether the collection is empty and returns HttpStatus.NOT_FOUND in that case. When visits are present, it returns HttpStatus.OK.