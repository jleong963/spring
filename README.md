# Spring Boot Base Project Template

A production-ready starter for building Spring Boot services with Java 21, MySQL or PostgreSQL, robust security, observability, and CI/CD.

## Prerequisites

- Java 21 (Temurin recommended)
- Maven 3.9+
- MySQL 8.x (default) or PostgreSQL 17
- Git
- Docker (optional, for containerization)
- Keystore Explorer (optional, for SSL/MTLS keystores)

## Key Features Implemented

- Security
  - Spring Security configuration with custom filters and authentication tokens
  - RSA request signing (`SHA256withRSA`) with method/URI/timestamp binding and a freshness check (see [Request Signing](#request-signing-api-authentication))
  - MTLS client-certificate detection utilities
  - Keystore/truststore support (resources/security/*.p12)
- Reliability
  - Rate limiting via Bucket4j with Caffeine JCache (configurable properties)
  - Retry with backoff using Spring Retry + AOP
  - Resilience4j integration (circuit breaker + retry)
  - Shedlock for distributed scheduled jobs
  - Spring Batch for batch job processing
- Data & Persistence
  - Spring Data JPA
  - Hibernate Envers for entity change audit trails
- Messaging & External Integrations
  - Email service (attachments supported)
  - SFTP file transfer via WinSCP scripts
  - Google Firebase Admin SDK
  - Google Pay decryption (Tink)
  - Alert notifications via Slack webhook and support email
- Observability
  - Actuator health endpoints (management port 8444)
  - Micrometer Prometheus metrics
  - Micrometer Tracing with Brave (distributed tracing)
  - Logback + Logstash encoder
  - Request logging & JSON masking utilities
- API & Docs
  - RFC7807 problem responses (consistent error format)
- Build Quality
  - OWASP Dependency-Check (optional via NVD API key)
  - Spring properties cleaner plugin
- Optional Libraries
  - ISO8583 message parsing (j8583)
  - Fake test data generation (JavaFaker)

## Customization Checklist (When Using as a Base for a New Project)

If you clone this template to start a new application, go through the following checklist to adapt it to your project.

> **First, detach from the template repo** so your commits don't push back here:
> ```bash
> # bash
> rm -rf .git              # drop the template's history
> git init && git add . && git commit -m "Initial commit from spring template"
> git remote add origin <your-new-repo-url>
> ```

### Minimum required to build and run

The template currently identifies itself as **`spring`** everywhere (groupId, artifactId, app name, context path, key aliases). At minimum, change the following before your first run — the rest can be done incrementally:

1. `pom.xml` → `<groupId>`, `<artifactId>`, `<name>` (see step 1)
2. Base Java package `com.*` → your package (see step 2)
3. `spring.application.name` and `server.servlet.context-path` in each `application-*.yml` (see step 3)
4. Datasource URL / credentials + run `setup.sql` (see steps 4 and [Database Setup](#database-setup))
5. Generate your own keystore/truststore and API signing keys (see step 5)

Everything below is the full, exhaustive list.

### 1. Maven Project Identity (`pom.xml`)
- `<groupId>` → change from `com` to your organization (e.g., `com.mycompany`)
- `<artifactId>` → rename to your project name (e.g., `my-service`)
- `<name>` and `<description>` → update to describe your project
- `<url>` → update to your repository URL
- `<developer>` block → replace with your own details

### 2. Java Package Structure
- Rename the base package from `com` to match your groupId (e.g., `com.mycompany.myservice`)
- Update all import statements and component scan paths accordingly
- Update `Application.java` main class package declaration

### 3. Application Name & Context Path (all `application-*.yml`)
- `spring.application.name` → rename from `spring` to your service name
- `server.servlet.context-path` → change `/spring` to your desired URL prefix (e.g., `/my-service`)
- `management.server.base-path` → update to match your context path
- `rate.limit.endpoints` keys → update all endpoint paths to match your new context path

### 4. Database
- Update datasource URL, username, and password (or set via environment variables)
- Replace `src/main/resources/db_script/setup.sql` with your own schema
- Keep `spring-batch.sql` only if you use Spring Batch; remove it otherwise

### 5. Security & Keystores
- Generate new `keystore.p12` and `truststore.p12` under `src/main/resources/security/` using Keystore Explorer or `keytool`
- Update `key-alias` in all yml files to match your new keystore alias (currently `spring`)
- Replace API key files under `src/main/resources/security/api key/` with your own (named `<keyId>-rsa-public.pem` / `<keyId>-rsa-private.pem`; the `<keyId>` is what callers send in `X-SIGNING-KEY-ID` — see [Request Signing](#request-signing-api-authentication))

### 6. Mail (SMTP)
- Update `spring.mail.*` settings or provide via environment variables: `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_SENDER`
- Update `alert.support.email` addresses in all yml files to your team's emails

### 7. Google Services
- Replace `src/main/resources/security/google/firebase/firebase-service-account.json` with your Firebase project credentials
- Replace Google Pay keys under `src/main/resources/security/google/pay/` with your own merchant keys
- Remove `FirebaseConfig`, `FirebaseService`, `GooglePayConfig`, `GooglePayService` if not needed

### 8. SSHJ / SFTP (Optional)
- Update `src/main/resources/ftp_script/` WinSCP scripts with your SFTP server details, or remove if not used

### 9. Alert Notifications
- Set `alert.slack.webhook-url` in each yml file (or remove the Slack alert integration if not needed)
- Update `alert.support.email.to` and `alert.support.email.cc` to your team addresses

### 10. CORS
- Set `ALLOWED_ORIGINS` environment variable to your allowed frontend/client origins

### 11. Render Deployment (`render.yaml`)
- Rename service names (`spring-prod`, `spring-uat`) to match your project
- Update environment variable keys if you removed or renamed any integrations

### 12. CI/CD (`.github/workflows/build.yml`)
- Update GitHub Secrets to match your Render services and app-specific credentials
- Adjust branch names if your branching strategy differs

### 13. Logback (`logback-spring.xml`)
- Review log file paths and application name references

### 14. Remove Unused Template Code
- `src/main/java/com/api/template/` — sample REST controllers (JAX-RS + Spring MVC)
- `src/main/java/com/service/template/` — sample service, thread service, API caller
- `src/main/java/com/pojo/template/` — sample POJO
- `src/main/java/com/validation/template/` — sample custom validator
- `src/main/java/com/enums/` — sample enums (`CardType`, `ResponseCode`)
- `src/main/java/com/service/bank/` — sample card service

## Configuration Profiles

Available profiles:
- dev → src/main/resources/application-dev.yml
- test → src/main/resources/application-test.yml
- uat → src/main/resources/application-uat.yml
- prod → src/main/resources/application-prod.yml

To select a profile, set SPRING_PROFILES_ACTIVE.

### Environment Variables

Common variables (example naming):
- SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD
- SMTP_HOST, SMTP_PORT, SMTP_USERNAME, SMTP_PASSWORD, SMTP_SENDER
- ALLOWED_ORIGINS
- Firebase credentials (mounted file or env)

## Database Setup

Run the provided SQL scripts:
- src/main/resources/db_script/setup.sql
- src/main/resources/db_script/spring-batch.sql

### Optional PostgreSQL fallback

MySQL remains the default. To switch a deployed copy that already includes this
change, provision a PostgreSQL database first. For Neon, use its **direct** endpoint
for the first setup. On Render, change these together and redeploy:

```dotenv
SPRING_PROFILES_ACTIVE=prod,postgresql
SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/<database>?sslmode=verify-full
SPRING_DATASOURCE_USERNAME=<database-role>
SPRING_DATASOURCE_PASSWORD=<database-password>
POSTGRES_SCHEMA_INIT=always
```

Keep `postgresql` last; use `uat,postgresql` or `dev,postgresql` for other
environments. The PostgreSQL profile verifies TLS identity using JVM trust roots
and does not load the Aiven MySQL trust store. If your provider uses a private CA,
configure a trusted CA for pgJDBC rather than lowering TLS verification. Use a
dedicated database and role, not the provider's shared application database.

`POSTGRES_SCHEMA_INIT=always` creates missing app, Envers, ShedLock and Spring
Batch tables and sequences without dropping or clearing data. It does **not**
upgrade existing schemas or copy MySQL rows. For a database initialized by an
operator, apply both scripts under `src/main/resources/db_script/postgresql/`,
starting with `schema.sql`, and leave `POSTGRES_SCHEMA_INIT` unset. After a
successful first boot, remove the flag to leave only schema validation on startup.

Back up and verify any required MySQL data before its retirement. If you need to
keep rows, migrate and reconcile them separately before switching; Hibernate
validation alone does not verify data. Check Render health, a database-backed
read/write, and one completed scheduled batch job before retiring the old database.
Rollback requires a usable MySQL instance: remove the `postgresql` profile and
restore its JDBC settings together; writes made to PostgreSQL will not be copied
back automatically.

GitHub CI continues to use disposable MySQL for the existing tests. The separate
PostgreSQL workflow uses its own disposable PostgreSQL 17 and no deployment
credentials. Its TLS-disabled JDBC option is strictly for that local test service.

## Local Setup

### Build JAR

```bash
# bash
mvn --batch-mode clean verify
```

JAR outputs to target/.

### Run (Dev)

```bash
# bash
export SPRING_PROFILES_ACTIVE=dev
mvn spring-boot:run
```

Or:

```bash
# bash
java -Xms256m -Xmx2048m -jar target/spring-*.jar
```

### Windows Service (Optional)

```powershell
# powershell
java -Xms256m -Xmx512m -jar spring.jar
```

Use systemd on Linux as described in original guide if needed.

## Testing

- Unit tests: mvn test
- Integration tests: mvn verify (failsafe runs *ITests.java)
- Optional OWASP scan:
```bash
# bash
mvn --batch-mode clean verify -Dnvd.api.key=${NVD_API_KEY}
```

## Containerization

Dockerfile is multi-stage and uses Maven + JDK 21 to build, then JRE 21 to run.

```bash
# bash
docker build -t spring:latest .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod spring:latest
```

## Observability

Actuator runs on a dedicated management port (8444) with base path `/spring`:
- Health: GET /spring/actuator/health (port 8444)
- Metrics: GET /spring/actuator/prometheus (port 8444)

## CI/CD

GitHub Actions workflow (.github/workflows/build.yml):
- Builds and versions artifacts on pushes to:
  - uat, staging → UAT pipeline
  - main, master → Production pipeline
- Creates release tags and publishes JAR assets

Render deployment (Blueprint render.yaml + Actions):
- UAT service (branch: uat), Production service (branch: master)
- Required GitHub secrets:
  - RENDER_API_KEY
  - RENDER_SERVICE_ID_UAT
  - RENDER_SERVICE_ID_PROD
- App-specific secrets (per environment):
  - SPRING_DATASOURCE_*, SMTP_*, Firebase creds

## Request Signing (API Authentication)

Protected endpoints authenticate callers with an **RSA `SHA256withRSA` request signature**. A request is treated as signed when it carries the `SIGNATURE` header, and the signature is verified against the canonical request string below. Endpoints registered with `.permitAll()` (the sample `/v1/template/*` routes) skip verification; every other endpoint requires a valid signature.

### Required headers

| Header | Description |
|--------|-------------|
| `SIGNATURE` | Base64-encoded `SHA256withRSA` signature of the canonical string (max 1024 chars, Base64 charset only). |
| `X-SIGNING-KEY-ID` | Identifier selecting the RSA public key to verify against. Matches the key file prefix, e.g. `spring` → `spring-rsa-public.pem`. Allowed characters: `[a-zA-Z0-9_-]`. |
| `X-TIMESTAMP` | Request time as epoch **milliseconds**. Binds the signature in time so stale/replayed requests are rejected. |

### Canonical string (what to sign)

The signature is computed over these four fields joined by `\n` (newline), in order:

```
<HTTP-METHOD>\n<REQUEST-URI>\n<X-TIMESTAMP>\n<RAW-REQUEST-BODY>
```

Binding the method, URI and timestamp prevents a captured signature from being replayed against a different endpoint, and the timestamp freshness check limits how long a captured request remains valid.

### Freshness window

A request whose `X-TIMESTAMP` differs from server time by more than the allowed skew is rejected:

```yaml
security:
  signature:
    max-clock-skew-ms: 300000   # default: 5 minutes
```

> Note: timestamp binding limits the replay window but does not by itself block replays *within* that window. Add a nonce / seen-signature store if you require strict once-only semantics.

### Keys

- Public keys (verify inbound requests) and private keys (signing side) live under `src/main/resources/security/api key/<profile>/`, named `<keyId>-rsa-public.pem` and `<keyId>-rsa-private.pem`.
- The classpath folder is set by `spring.application.api-key` in each `application-*.yml`.
- Keys are cached in memory at startup and refreshed every 5 minutes (`RsaKeyCacheService`).

### Client signing example (OpenSSL)

```bash
# bash
TS=$(date +%s000)                                   # epoch milliseconds
BODY='{"amount":50}'
printf 'POST\n/spring/v1/payment\n%s\n%s' "$TS" "$BODY" > canonical.txt
SIG=$(openssl dgst -sha256 -sign spring-rsa-private.pem canonical.txt | openssl base64 -A)

curl -X POST https://localhost:8443/spring/v1/payment \
  -H "Content-Type: application/json" \
  -H "X-SIGNING-KEY-ID: spring" \
  -H "X-TIMESTAMP: $TS" \
  -H "SIGNATURE: $SIG" \
  --data "$BODY"
```

## Security Notes

- Keystores/truststores in resources/security/ for SSL/MTLS
- Ensure secrets are managed via environment variables or secret managers
- Block force pushes and enforce branch protections on main/master

## Contributing

- Fork, branch, commit, push, PR

## License

Apache-2.0. See LICENSE.
