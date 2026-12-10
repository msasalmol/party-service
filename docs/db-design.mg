# party-service – database design

## Table: individual (V1)

### Why a `version` column?
- **Optimistic locking:** a version column detects concurrent modification at
  write time without holding locks. Ideal for REST, where read and write are
  separate requests; maps naturally onto ETag / If-Match.
- **Optimistic vs pessimistic:** optimistic when conflicts are rare and work spans
  requests; pessimistic (`SELECT … FOR UPDATE`) when conflicts are frequent and
  inside one short transaction (e.g. decrementing a balance).

### Why `ck_individual_status`?
- `status` is an enum in the API contract (initialized / validated / deceased).
- Validate in the application for user experience; enforce in the database for
  integrity. The database is the last line of defence (manual SQL, scripts,
  future bugs bypass Java validation).
- VARCHAR + CHECK instead of a PostgreSQL ENUM: easier to change in a migration.

### Why `ck_individual_given_name_not_blank` / `ck_individual_family_name_not_blank`?
- The contract says `minLength: 1`. NOT NULL alone still allows `''` or `'   '`.
- `length(trim(x)) > 0` rejects empty and whitespace-only names.

### Why index `idx_individual_created_at_id`?
- The list API needs a stable sort order: `created_at, id`.
- `id` breaks ties when two rows have the same `created_at`.
- The same index will support keyset pagination later.

### Not stored
- `href` and `@type`: derived when building the response, so storing them would
  duplicate data.

### Conventions
- snake_case, singular table names.
- Constraint prefixes: `pk_`, `ck_`, `fk_`, `uq_`; index prefix: `idx_`.
- Migrations are frozen once applied; changes go in a new `V<n>__…sql`.