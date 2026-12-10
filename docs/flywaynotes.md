# Flyway

## What is it?
A database migration tool: **version control for the database schema**.
Schema changes are written as numbered SQL files that live in Git next to the code,
and Flyway applies them in order, exactly once, on every environment.

## How it works
1. On startup, Spring Boot runs Flyway before JPA/Hibernate starts.
2. Flyway scans `classpath:db/migration` for files like `V1__create_individual.sql`.
3. It reads the table `flyway_schema_history` to see which versions are already applied.
4. It applies only the **new** files, in version order, each in a transaction
   (PostgreSQL supports transactional DDL).
5. It records version, description, **checksum**, who ran it, when, and success.
6. Next startup: it re-checks checksums; an edited applied file → **validation fails**.

## File naming
- `V<version>__<description>.sql` – versioned, runs once (`V1__create_individual.sql`)
- `R__<description>.sql` – repeatable, re-runs when its checksum changes (views, functions)
- Two underscores between version and description.

## Advantages
- **Repeatable & consistent:** dev, test and prod all get the exact same schema, the same way.
- **Versioned in Git:** schema changes are reviewed in PRs and tied to the code that needs them.
- **Auditable:** `flyway_schema_history` shows exactly what ran, when, and whether it succeeded.
- **Automatic:** runs on app startup; no manual SQL scripts handed to DBAs.
- **Safe:** checksums detect tampering; failed migrations roll back (on PostgreSQL).
- **Easy onboarding:** a new developer gets an empty DB → start app → full schema.
- **Fits microservices:** each service owns its migrations for its own database.
- **Concurrency-safe:** with several instances starting together, Flyway takes a lock,
  so only one instance migrates.

## Flyway vs `ddl-auto: update`
- `ddl-auto=update`: Hibernate guesses the changes; it never drops or renames anything
  correctly, leaves no history, can't migrate data → **never in production**.
- Flyway: explicit, reviewed, versioned SQL. Hibernate uses `ddl-auto=validate` and only
  checks that entities match the schema.

## Flyway vs Liquibase
- Flyway: plain SQL, simple, convention-based.
- Liquibase: XML/YAML/JSON changelogs, database-independent, built-in rollback.
- Both are industry standard; Flyway is simpler when you use one database type.

## Best practices / rules
- **Never edit an applied migration** → add a new `V<n+1>` instead.
- One logical change per migration; keep them small.
- No secrets, no `CREATE DATABASE` / users in service migrations (that's infrastructure).
- **Zero-downtime changes (expand / contract):** add the new column → deploy code that writes
  both → backfill → switch reads → drop the old column in a later release.
  Old and new app versions run side by side during a rolling deploy.
- Rollback = a new forward migration (Flyway's undo needs the paid edition).

## Interview one-liners
- "Flyway is version control for the schema. Migrations live in Git, run in order, exactly
  once, and are tracked in `flyway_schema_history` with checksums."
- "We use Flyway for the schema and `ddl-auto=validate` so Hibernate only verifies it."
- "For zero downtime, migrations must be backward compatible: expand, migrate, contract."