# Week 6 — Security Review

# Week 6 — Security Review

## Scope

- **Revision reviewed:** Pull request #9, initial Actions merge revision `f44f036`.
- **Runtime/deployment assumption:** PetClinic packaged as a Java 11 executable JAR inside the Week 5-style Docker image, using Ubuntu 22.04 as the underlying image operating system.
- **Source scope:** Java source under `src/main/java`.
- **Image/component scope:** The `ct417-petclinic:week-06` Docker image, including its operating-system packages and packaged Java dependencies.
- **Explicit exclusions:** Running-service attack testing, deployment to cloud infrastructure, architecture restructuring, API redesign, dependency modernisation and unrelated feature development.

## Security workflow

- **Workflow:** `.github/workflows/security.yml`
- **SAST tool/version:** Semgrep 1.176.0 using the `p/java` ruleset.
- **SCA/image tool/version:** Trivy 0.74.0.
- **Initial Actions run:** Pull request #9, containing the separate `sast` and `image-security` jobs.
- **Semgrep result:** The scan completed successfully across 82 Java files using 60 rules. Zero findings and zero blocking findings were reported.
- **Trivy result:** The scan completed successfully and identified 143 vulnerabilities in the packaged Java application dependencies: 108 HIGH and 35 CRITICAL. No vulnerabilities were reported in the Ubuntu 22.04 operating-system package target.
- **Build result:** The application JAR was successfully verified using the Maven Wrapper. All 169 tests passed, with zero failures, errors or skipped tests. The candidate Docker image was built successfully.
- **What a successful workflow run establishes:** The configured source and image scanners executed successfully against the pull-request revision, and their findings were recorded in the Actions logs.
- **What it does not establish:** A successful scan does not prove that the application is free from vulnerabilities. Semgrep only checks its configured ruleset, while Trivy identifies potentially vulnerable components without independently proving that the relevant vulnerability is exploitable or reachable in this deployment.

## Inherited security configuration

- **Selected configuration:** `DisableSecurityConfig` is active because `petclinic.security.enable=false` in `application.properties`.
- **Evidence:** The `@ConditionalOnProperty` annotation on `DisableSecurityConfig` matches the configured false value. Its `configure()` method uses `anyRequest().permitAll()` and disables CSRF protection.
- **Alternative configuration:** `BasicAuthenticationConfig` is conditional on `petclinic.security.enable=true`. It configures authenticated requests using HTTP Basic authentication and JDBC authentication. It also contains `@EnableGlobalMethodSecurity(prePostEnabled = true)`.
- **Context:** The current CT417 configuration uses the `hsqldb,spring-data-jpa` profiles, port 9966 and the `/petclinic/` context path. The default configuration does not require users to authenticate before accessing endpoints.
- **Human/contextual observation:** The inherited application has an explicit security configuration that permits all requests by default. This is relevant to the local CT417 deployment, but would create a significant security concern if the application were exposed publicly or on an insufficiently restricted network. A publicly accessible deployment would require an appropriate authentication and authorisation configuration.
- **Exposure / reachability:** The owners endpoint was verified through the locally published Docker port. This establishes local accessibility but does not independently establish whether external devices can reach the application.
- **Uncertainty:** The current configuration files show that the class containing `@EnableGlobalMethodSecurity` is conditional on security being enabled. Other method-security enablement configurations have not yet been ruled out.
- **Decision:** Defer any public deployment until the authentication configuration and network exposure have been reviewed.
- **Rationale:** The security-disabled configuration is part of the inherited development setup. Changing it during this bounded review without assessing compatibility could affect existing application behaviour.
- **Action:** No security configuration changes made during this review.
- **Retest:** Not applicable because no remediation was performed.

## Finding: CVE-2022-22965 — Spring Framework data binding

- **Source or tool:** Trivy 0.74.0.
- **Exact evidence:** Trivy identified `org.springframework:spring-beans` version `5.1.7.RELEASE` in `petclinic.jar` and reported CVE-2022-22965 as CRITICAL. The report lists `5.2.20.RELEASE` and `5.3.18` as fixed versions.
- **Classification:** Scanner-reported dependency vulnerability; exploitability in the current deployment has not yet been established.
- **Exposure / reachability:** The application uses Spring MVC and JDK 11. The scanner output alone does not establish whether the specific vulnerable data-binding conditions are reachable in the current executable-JAR deployment.
- **Risk / context:** The scanner describes a potential remote code execution issue. This would have serious consequences if the relevant conditions were present and externally reachable.
- **Uncertainty:** The applicable deployment conditions and vulnerable code path need to be verified.
- **Decision:** Defer pending applicability investigation.
- **Rationale:** The reported Spring Framework version is inherited from the locked Spring Boot 2.1.5 baseline. A framework upgrade would require compatibility assessment and broader testing.
- **Action:** No dependency upgrade or application modification made solely on the basis of the scanner result.
- **Retest:** Not applicable at this stage; no remediation was performed.

## Finding: CVE-2022-22978 — Spring Security authorization bypass

- **Source or tool:** Trivy 0.74.0.
- **Exact evidence:** Trivy identified `spring-security-core` version `5.1.5.RELEASE` and reported CVE-2022-22978 as CRITICAL. The same CVE also appears against `spring-security-web`.
- **Classification:** Scanner-reported dependency vulnerability; applicability has not yet been confirmed.
- **Exposure / reachability:** The reported issue concerns `RegexRequestMatcher`. The active Spring Security configuration and any use of this matcher need to be inspected before determining whether the vulnerable condition is reachable.
- **Risk / context:** If the affected matcher is used in a relevant security configuration, the issue could undermine access-control decisions.
- **Uncertainty:** It has not yet been established whether the application uses the affected matcher or meets the relevant conditions.
- **Decision:** Defer pending configuration and reachability investigation.
- **Rationale:** The dependency is part of the inherited application baseline. A security-library upgrade needs to be assessed alongside the existing Spring Security configuration.
- **Action:** No security configuration or dependency changes made solely to suppress the scanner result.
- **Retest:** Not applicable at this stage; no remediation was performed.

## Finding: CVE-2022-41853 — HSQLDB

- **Source or tool:** Trivy 0.74.0.
- **Exact evidence:** Trivy identified `org.hsqldb:hsqldb` version `2.4.1` in `petclinic.jar` and reported CVE-2022-41853 as CRITICAL. The listed fixed version is `2.7.1`.
- **Classification:** Scanner-reported dependency vulnerability; actual exposure has not yet been established.
- **Exposure / reachability:** The HSQLDB component is packaged in the application. Its actual database configuration, operating mode and exposure to untrusted input must be investigated.
- **Risk / context:** The scanner describes a potential remote code execution consequence involving untrusted input.
- **Uncertainty:** The scan does not establish whether the vulnerable database functionality is reachable through the application's current configuration.
- **Decision:** Defer pending database configuration and exposure investigation.
- **Rationale:** The component belongs to the inherited HSQLDB configuration. Changing it would require compatibility and behaviour testing.
- **Action:** No database dependency or configuration changes made solely because of the scanner alert.
- **Retest:** Not applicable at this stage; no remediation was performed.

## Finding: CVE-2019-17495 — Swagger UI

- **Source or tool:** Trivy 0.74.0.
- **Exact evidence:** Trivy identified `io.springfox:springfox-swagger-ui` version `2.6.1` in `petclinic.jar` and reported CVE-2019-17495 as CRITICAL. The listed fixed version is `2.10.0`.
- **Classification:** Scanner-reported dependency vulnerability; actual exposure has not yet been established.
- **Exposure / reachability:** The dependency is included in the packaged application. The current Swagger UI configuration, endpoint availability and access restrictions need to be investigated.
- **Risk / context:** The scanner describes a cross-site scripting issue. Its relevance depends on whether the affected UI is available and the vulnerable functionality can be reached.
- **Uncertainty:** The scan does not establish whether Swagger UI is enabled or accessible in the current deployment.
- **Decision:** Defer pending endpoint and configuration investigation.
- **Rationale:** The dependency is inherited from the existing application. Updating it should be considered only after confirming its use and compatibility.
- **Action:** No dependency upgrade made solely to remove the scanner alert.
- **Retest:** Not applicable at this stage; no remediation was performed.