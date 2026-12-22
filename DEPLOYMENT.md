# CCAE production runtime configuration

The container starts with the `prod` Spring profile. Supply these environment variables through the hosting platform's secret manager:

- `DB_URL`: PostgreSQL JDBC URL reachable from the CCAE container.
- `DB_USERNAME`: dedicated PostgreSQL runtime user.
- `DB_PASSWORD`: PostgreSQL runtime password.
- `REDIS_URL`: Redis connection URL; defaults to `redis://redis:6379` when the host is named `redis`.
- `JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET`: base64-encoded random 64-byte HMAC signing key for HS512. Generate a new value with `openssl rand -base64 64`; do not reuse a development key or commit it.

The production profile disables Spring Boot Docker Compose management, uses Flyway migrations, and exposes only `/management/health` and `/management/info`. The Docker healthcheck uses `/management/health/readiness`.

TLS should terminate at the ingress or reverse proxy. If direct TLS is required, mount the PKCS12 keystore as a runtime secret and configure the TLS properties with file paths and secret-backed passwords. Do not place a keystore in the source tree or container build context.

CCAE has JWT authentication and role-based authorization. It is not yet integrated with the ecosystem's planned managed OIDC identity provider, so do not assume cross-application single sign-on is active.
