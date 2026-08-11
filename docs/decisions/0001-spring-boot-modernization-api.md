# ADR 0001: Spring Boot for the modernization API

Status: Accepted

## Decision

Use Java 25 LTS and Spring Boot 4.1 for one versioned REST service, with Spring MVC, Bean Validation, Actuator, JPA, and Flyway.

## Rationale and consequences

The stack is current, operationally familiar, and provides production controls without a framework assembled by hand. A single deployable avoids premature service distribution. Spring/JPA remain outside the legacy module; upgrades are an explicit platform responsibility. Boot 4's modular test and Flyway starters are pinned by the build and verified rather than assumed compatible.
