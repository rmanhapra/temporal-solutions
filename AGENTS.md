# AGENTS.md

High-level instructions for generating th project structure.
The root project contains multiple backend services: each of them is an
isolated Maven project.
Root project contain utilities which is an independnet Maven project. classes 
inside is referenced by multiple services in backendservices.

## Repository layout

```
backendservices/<domain>/
    pom.xml
    src/main/java/
    src/main/resources/
    src/test/java/
```

Key rule: **there is no root/parent `pom.xml` and no multi-module aggregation.**
Every `<domain>` directory is a
completely independent, self-contained Maven project with its own
`groupId`/`artifactId`/`version` and its own copy of all dependencies and
plugin versions. Do not try to deduplicate this with a parent POM or BOM —
each exercise must be `cd`-able and buildable entirely on its own

## Creating a new domain


1. set `JDK 25` for the projects
2. **Directory**: For a new domain `backendservices/<new domain>/`
2. **pom.xml**
    - `groupId`: `temporal.solution`
    - `artifactId`: `temporal.<domain>`
    - Core dependencies: `io.temporal:temporal-sdk`, `ch.qos.logback:logback-classic`.
3. **Package/domain name**: `domainname`

  
