# prezius-register-scs

Prezius Register maintains precious-metal mark and licence registrations for the Swiss Federal Office for Customs and Border Security. It provides registration search, mark-image browsing and REST interfaces for connected Prezius services.

## Features

- Search mark and licence registrations and browse mark images.
- Maintain mark attributes and registration comments.
- Deactivate registrations and regenerate outdated registration PDFs.

## Build and usage

Use Java 25, Maven and Node.js 22 with npm. Run `mvn verify` from the repository root to build and test the modules. The Angular application is in `prezius-register-scs-ui`; its `package.json` provides build, test and development-server commands.

Builds require access to the configured artifact repositories. Configure database, messaging, authentication, document services and the legacy registration integration before starting the executable JAR from `prezius-register-scs-web`. Oracle dependencies retain their own terms; see the generated dependency notices and the version-specific metadata corrections in `src/license/override-THIRD-PARTY.properties`. Their original license texts remain inside the unmodified vendor JARs. The published source does not include a complete deployment environment.

## Public API and client versioning

The service build version and the public API version are independent. The root POM's project version identifies the service build; its `public-api.version` property controls the fixed versions of `prezius-register-scs-public-api` and `prezius-register-scs-public-api-client`.

Public API and client versions follow semantic versioning: use a patch for compatible contract fixes, a minor version for compatible additions and a major version for breaking changes. Change their version when the [OpenAPI contract](prezius-register-scs-public-api/src/main/resources/prezius-register-scs-public-api.yaml) changes, rather than for unrelated documentation or licensing updates. Consumers should select a client version compatible with the API they use.

Public API publishing is configured in the repository's GitHub Actions workflows and publishing hooks. Fixed release artifacts must not be overwritten; publishing them requires the configured release credentials and is separate from a local build.

## Contributions

This repository is published for transparency. We do not accept contributions from the public. See [CONTRIBUTING.md](CONTRIBUTING.md) for the contribution policy.

## License

Licensed under the [Apache License 2.0](LICENSE).
See [third-party licenses](THIRD-PARTY-LICENSES.md) for dependency notices.
