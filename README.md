# GRH Backend Scaffold

This repository is a starting point for a group project implementing a HR management system backend.

## What is included
- Spring Boot backend using Maven
- JWT authentication + role-based access control (RBAC)
- Role and user seeding for initial development
- Modular package layout to help team collaboration

## Recommended structure
- `auth-module`: executable Spring Boot app, auth endpoints, security config, and data seeders
- `user-module`: user entity, repository, service, and user-facing endpoints
- `role-module`: role entity, repository, and role seed data
- `common-module`: shared DTOs, response types, exception handling, and reusable dependencies

## How this structure works
- The root `pom.xml` is a Maven aggregator. It does not contain the application itself.
- Each module is a separate Maven subproject with its own `src/` and `target/` directories.
- `target/` folders are generated build output. Each module has one because Maven compiles modules independently.
- The runnable app is only in `auth-module`.
- When `auth-module` depends on another module, Maven builds that module first and then includes it.

## Adding a new module
1. Create a new folder at the repository root, for example `conges-module`.
2. Add a `pom.xml` inside it and set the parent to the root `grh-backend` POM.
3. Add your code under `conges-module/src/main/java/...` and resources under `conges-module/src/main/resources`.
4. Add the module name under the root `pom.xml` `<modules>` list.
5. If the executable app must use it, add a dependency from `auth-module/pom.xml` to `conges-module`.

Example dependency in `auth-module/pom.xml`:
```xml
<dependency>
  <groupId>com.gl_b3_keyce</groupId>
  <artifactId>conges-module</artifactId>
  <version>0.0.1-SNAPSHOT</version>
</dependency>
```

## Running the application
1. Ensure JDK 21 is installed and JAVA_HOME is set to `C:\Program Files\Java\jdk-21` (or your JDK path).
2. Set up PostgreSQL and create a database named `grh`
3. Update `auth-module/src/main/resources/application.properties` with DB credentials
4. Run the app from the root:
   ```sh
   ./mvnw clean install -DskipTests
   ./mvnw -f auth-module/pom.xml spring-boot:run
   ```

> Do not use `./mvnw -f pom.xml spring-boot:run` from the root. The root POM is only an aggregator and does not contain the main Spring Boot application class.

Alternatively, run directly from the auth module:
```sh
./mvnw -f auth-module/pom.xml spring-boot:run
```

### Do we launch module by module?
No. In this structure, you do not launch each module separately. Only `auth-module` is the runnable Spring Boot application.
- `auth-module` depends on other modules like `user-module`, `role-module`, and `common-module`
- Maven builds those dependencies automatically because of `-am`
- The app starts once from `auth-module`

If a new module like `conges-module` is added and `auth-module` depends on it, you still launch the same command:
```sh
./mvnw -pl auth-module -am spring-boot:run
```

## API overview
- `POST /auth/signup` — register a new user (default role `EMPLOYE`)
- `POST /auth/login` — login and receive a JWT token
- `GET /users/me` — get authenticated user details
- `GET /users` — list users (admin and super-admin only)

## Seeded data
- Roles are seeded on startup
- Default accounts are seeded on startup for convenient testing and initial access:
  - `super.admin@email.com` / `123456` (SUPER_ADMIN)
  - `admin@email.com` / `123456` (ADMIN)
  - `dg@email.com` / `123456` (DG)
  - `rh.manager@email.com` / `123456` (RH_MANAGER)
  - `employe@email.com` / `123456` (EMPLOYE)

## Collaboration guidance
- Use feature branches for different modules
- Avoid editing shared configuration files unless necessary
- If you add new endpoints, document them in `README.md`
<<<<<<< HEAD
ecris en francais
=======
>>>>>>> c3141da5dfc679c7685f0256306a43a8ba7baec4
