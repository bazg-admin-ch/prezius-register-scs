# Changelog

## prezius-register-scs service

## [0.2.1] - 2026-11-26

### Changed
- Remove private documentation links from OpenAPI and Swagger metadata.
- Document the public contribution policy in the public README.
- Remove unused Frutiger and Material font assets from the frontend.
- Remove unused local legacy Oracle datasource settings.

##  prezius-register-scs-public-api

Notes:
- This changelog covers only the Public API artifact and its generated client.
- A version bump occurs only when the OpenAPI contract changes (additions, breaking changes, deprecations, fixes to the contract).
- CI enforces version bumps when the API contract changes, and controls publishing of fixed versions.

## [0.2.0] - 2026-11-08

### Dependencies
- **ch.admin.bit.jeap:jeap-spring-boot-parent**: 41.23.0 → 41.34.0 (minor)
- **org.openapitools:openapi-generator-maven-plugin**: 7.26.0 → 7.27.0 (minor)
- **org.openapitools:jackson-databind-nullable**: 0.2.12 → 0.2.13 (patch)
- **com.oracle.database.jdbc:ojdbc10**: 19.32.0.0 → 19.33.0.0 (minor)
- **com.oracle.database.security:oraclepki**: 19.32.0.0 → 19.33.0.0 (minor)
- **com.oracle.database.security:osdt_core**: 19.32.0.0 → 19.33.0.0 (minor)
- **com.oracle.database.security:osdt_cert**: 19.32.0.0 → 19.33.0.0 (minor)
- **org.apache.maven.plugins:maven-surefire-plugin**: 3.6.0 → 3.6.1 (patch)
- **000000000000.dkr.ecr.eu-central-2.amazonaws.com/jeap-runtime-coretto**: 25.20261024033554 → 25.20261101033046 (minor)

## [0.1.0] - 2026-10-25

### Dependencies
- **ch.admin.bit.jeap:jeap-spring-boot-parent**: 41.18.0 → 41.23.0 (minor)
- **com.fasterxml.uuid:java-uuid-generator**: 5.1.0 → 5.2.0 (minor)
- **org.togglz:togglz-testing**: 4.4.0 → 4.6.4 (minor)
- **org.togglz:togglz-junit**: 4.4.0 → 4.6.4 (minor)
- **org.mapstruct:mapstruct**: 1.6.2 → 1.6.3 (patch)
- **org.mapstruct:mapstruct-processor**: 1.6.2 → 1.6.3 (patch)
- **org.springdoc:springdoc-openapi-starter-webmvc-ui**: 2.8.13 → 2.10.0 (minor)
- **org.openapitools:openapi-generator-maven-plugin**: 7.16.0 → 7.26.0 (minor)
- **org.codehaus.mojo:exec-maven-plugin**: 3.0.0 → 3.6.4 (minor)
- **ch.admin.bazg.prezius:prezius-common-core**: 4.0.0 → 4.8.0 (minor)
- **ch.admin.bazg.prezius:prezius-application-scs-public-api-client**: 2.0.0 → 2.1.0 (minor)
- **com.squareup.okhttp3:okhttp**: 5.4.0 → 5.5.1 (minor)
- **com.squareup.okhttp3:mockwebserver**: 5.4.0 → 5.5.1 (minor)
- **org.testcontainers:junit-jupiter**: 1.18.0 → 1.21.4 (minor)
- **org.testcontainers:testcontainers**: 1.18.0 → 1.21.4 (minor)
- **org.testcontainers:postgresql**: 1.18.0 → 1.21.4 (minor)
- **org.openapitools:jackson-databind-nullable**: 0.2.6 → 0.2.12 (patch)
- **org.codehaus.mojo:build-helper-maven-plugin**: 3.6.0 → 3.6.2 (patch)
- **org.apache.maven.plugins:maven-javadoc-plugin**: 3.6.3 → 3.12.0 (minor)
- **org.apache.maven.plugins:maven-deploy-plugin**: 3.1.2 → 3.2.0 (minor)
- **com.oracle.database.jdbc:ojdbc10**: 19.3.0.0 → 19.32.0.0 (minor)
- **com.oracle.database.security:oraclepki**: 19.3.0.0 → 19.32.0.0 (minor)
- **com.oracle.database.security:osdt_core**: 19.3.0.0 → 19.32.0.0 (minor)
- **com.oracle.database.security:osdt_cert**: 19.3.0.0 → 19.32.0.0 (minor)
- **com.tngtech.archunit:archunit-junit5**: 1.4.1 → 1.5.1 (minor)
- **org.apache.maven.plugins:maven-surefire-plugin**: 3.5.4 → 3.6.0 (minor)
- **org.pitest:pitest-junit5-plugin**: 1.2.1 → 1.2.3 (patch)
- **org.pitest:pitest-maven**: 1.15.3 → 1.30.1 (minor)
- **000000000000.dkr.ecr.eu-central-2.amazonaws.com/jeap-runtime-coretto**: 25.20260623161122 → 25.20261024033554 (minor)

## [1.3.0] — 06-11-2025
### Added
- New endpoint `GET /public-api/registrations/{registrationId}`

## [1.2.0] — 10-09-2025
### Added
- New endpoint `GET /public-api/legacy-owners/unmatched`

## [1.1.0] — 09-09-2025
### Changed
- New fields to response of `GET /public-api/registrations/{registrationId}`
  - `detailType`
  - `businessPartnerId`
  - `appliedOn`
  - `expiresOn`
  - `deletedOn`

## [1.0.0] — 09-08-2025
### Added
- Initial stable release of the Public API with fixed semantic versioning.
- Added new endpoint `GET /public-api/registrations/{registrationId}`


---
