# Student accounts and access control

## What changed from the registration lesson

| Finding in commit `107156d` | Change in this lesson |
|---|---|
| Registration saved BCrypt hashes, but the login provider had no database user lookup. | Form login and HTTP Basic load the same saved account, enabled flag and permissions. |
| Any authenticated principal could reach every student operation. | The controller checks a specific permission for each read, individual write and bulk operation. |
| A single enum column held each user's role. Hibernate updated the schema at startup. | A versioned PostgreSQL migration backfills memberships and grants. Hibernate validates the schema. |
| The student entity served as both incoming JSON and outgoing JSON. | DTOs keep the account association out of public student writes and responses. |
| Database conflicts always mentioned student data. A duplicate exception placeholder and repeated validation obscured the business rules. | Central exception handling covers both domains, and single and bulk creation share validation. |
| The only application test loaded the context using the configured database. | HTTP tests use an isolated database, and a separate PostgreSQL test checks the upgrade. |

## Running the lesson

Use Java 21, PostgreSQL with the `psql` client, and the repository's Maven wrapper. The application reads `.env` from its working directory. Copy `.env.example` to `.env` locally and set `DB_PASSWORD` to the password for `student_app`. The defaults are database `student_management`, host `localhost`, port `5432`, and HTTP port `8081`.

For a **new** PostgreSQL installation, a database administrator can create the training account and database with the following commands. Both commands prompt for credentials where needed.

```sh
createuser --pwprompt student_app
createdb --owner=student_app student_management
```

For an existing database, stop the previous application version and take a backup before upgrading. Its Hibernate configuration can change the schema if restarted. From the repository root, run the migration as the table owner, then start the app.

```sh
psql -X -h localhost -U student_app -d student_management -f db/migrate.sql
./mvnw spring-boot:run
```

On Windows use `.\mvnw.cmd spring-boot:run`. The SQL command is the same. The migration runs once per database in a transaction. Repeating it preserves subsequent role assignments. Hibernate validates the resulting schema on startup.

The upgrade keeps student IDs, names, departments and roll numbers. Each academic record starts with a null `user_id`. Each existing account retains its ID, password hash, enabled state and original role membership. Legacy accounts receive the migration timestamp for `created_at` and `updated_at` because the earlier schema recorded neither. Unknown roles, invalid password hashes, or existing values that violate case-insensitive uniqueness abort the upgrade and roll back the transaction.

## Sign in and create the first administrator

For a local classroom database, add the `CLASSROOM_ADMIN_*` settings from `.env.example` to your ignored `.env`, provide a password, and set `CLASSROOM_ADMIN_SEED_ENABLED=true`. Start the application after running the database migrations. The seeder creates the first administrator with a BCrypt password or grants `ADMIN` to an enabled account whose username, email, and password match the configuration. It skips databases that already have an enabled admin.

To bootstrap an administrator manually, follow these steps.

1. Register with `POST /api/auth/register`, content type `application/json`, and a body containing `username`, `email`, and `password`. Registration returns HTTP 201 and the account ID. All public registrations start with the STUDENT role. Usernames and emails are trimmed and lowercased.
2. Open `http://localhost:8081/login` for browser sign-in. API clients can use HTTP Basic. Use HTTPS when sending credentials outside localhost.
3. For a new installation, sign in to the account you intend to administer and verify its ID and username at `GET /api/profile/account`. An existing ADMIN keeps access after migration.
4. In `psql`, the database owner can promote that verified account once. Enter the ID and normalized username from its profile. Check that the statement returns one user ID. Subsequent assignments use the authenticated API.

```sql
\prompt 'Verified account ID: ' account_id
\prompt 'Verified username: ' account_name
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u CROSS JOIN roles r
WHERE u.id = :'account_id'::bigint AND u.username = :'account_name'
  AND u.enabled AND r.name = 'ADMIN'
ON CONFLICT DO NOTHING
RETURNING user_id;
```

A role change ends the user's existing browser session on its next authenticated request. Sign in again to use the new permissions. HTTP Basic reads the current account from the database. Disabling an account prevents both kinds of access. The API protects the last enabled administrator from demotion or disablement.

## Review academic profile link requests

An unlinked student can submit a roll number from **My academic profile**. The request stays pending until an administrator reviews it. In **Admin Dashboard → Link Requests**, verify the account owner and the matching academic record before selecting **Approve and link**. Declining lets the student submit a corrected request. After approval, **Check again** on the student page loads the linked record.

This workflow requires migration 3 in `db/migrate.sql`. The review actions require the `ADMIN` role and `STUDENT_ACCOUNT_LINK` permission. The existing manual linking flow also resolves any pending request for the linked account.

## Default access

| Role | Academic records | Own profile | Account and access administration |
|---|---|---|---|
| STUDENT | Read their linked record at `/api/profile/student` | Read account, update email | None |
| TEACHER | Search, list, read, create one, update one | Read account and linked record, update email | None |
| ADMIN | All reads, individual writes and bulk operations | Read account and linked record, update email | All 19 seeded permissions |

Multiple roles contribute their combined permissions. Directory access for accounts with STUDENT membership also requires TEACHER or ADMIN membership. The ADMIN and STUDENT permission sets are fixed through the API. This protects public registration and the administrator recovery path. Administrators can edit TEACHER permissions or create a custom role. Assigning roles and changing the access catalog require both the ADMIN role and the corresponding permission. Custom permission names become enforceable when an endpoint checks them.

## API contracts

All routes below use the `/api` prefix. Academic routes in the README retain their existing paths, field names and status codes. Student JSON contains `id`, `name`, `department`, and `rollNumber`. Account responses retain `role` for existing clients and add the full `roles` list and timestamps.

| Method and route | Purpose | Required permission |
|---|---|---|
| `POST /auth/register` | Register a student account | Public, JSON only |
| `GET /auth/csrf` | Obtain a CSRF token and session cookie | Public |
| `GET /profile`, `GET /profile/student` | Own linked academic record or 404 PROFILE_NOT_LINKED | PROFILE_READ |
| `GET /profile/account` | Own account details, including when unlinked | PROFILE_READ |
| `PATCH /profile` | Update own email using `{"email":"..."}` | PROFILE_UPDATE |
| `GET /users`, `GET /users/{id}` | List or read accounts | USER_READ |
| `POST /users` | Create an account with the registration contract | USER_CREATE |
| `PATCH /users/{id}` | Update the account email | USER_UPDATE |
| `PUT /users/{id}/enabled` | Set `{"enabled":true}` or `false` | USER_DISABLE |
| `PUT /users/{id}/roles` | Replace membership using `{"roles":["TEACHER"]}` | ADMIN and ROLE_ASSIGN |
| `GET /admin/students/unlinked`, `GET /admin/users/unlinked` | Review available academic records and eligible STUDENT accounts | ADMIN and STUDENT_ACCOUNT_LINK |
| `PUT /admin/students/{studentId}/link-user/{userId}` | Link a verified student account | ADMIN and STUDENT_ACCOUNT_LINK |
| `DELETE /admin/students/{studentId}/link-user` | Clear an academic link | ADMIN and STUDENT_ACCOUNT_UNLINK |
| `GET /roles`, `GET /permissions` | List roles with grants or list permission definitions | ROLE_READ or PERMISSION_READ respectively |
| `POST /roles`, `POST /permissions` | Create a definition using `name` and `description` | ADMIN and ROLE_MANAGE or PERMISSION_MANAGE respectively |
| `PUT /roles/{name}/permissions` | Replace grants using `{"permissions":["STUDENT_READ"]}` | ADMIN and ROLE_MANAGE |

The earlier user-oriented link and unlink routes use the same service and grants. The [profile ownership lesson](student-profile-ownership.mdx) includes the ER diagram, lifecycle rules and Postman lab.

A user can link to one student, and a student can link to one user. Linking the same pair again succeeds. A conflicting link returns 409. Unlink first to reassign. Deleting an academic record leaves the account intact. An account without an academic record receives 404 from `/profile/student`.

## Make a protected write

The browser form includes CSRF protection. In Postman or curl, first get `/api/auth/csrf`. Send the returned token in the header named by `headerName` and retain the same session cookie. This example uses an administrator or teacher username, prompts for its password, and requires `jq`. Public registration is the only API write exempted from CSRF and creates no authenticated session.

```sh
base=http://localhost:8081
cookies=$(mktemp)
csrf=$(curl -fsS -c "$cookies" "$base/api/auth/csrf")
header=$(echo "$csrf" | jq -r .headerName)
token=$(echo "$csrf" | jq -r .token)
curl -i -u teacher -b "$cookies" -H "$header: $token" \
  -H 'Content-Type: application/json' \
  -d '{"id":106,"name":"Sanjay","department":"CSE","rollNumber":"CSE006"}' \
  "$base/api/students"
rm "$cookies"
```

An unauthenticated API read returns 401. An authenticated caller missing a permission receives 403. Protected writes also return 403 for a missing or invalid CSRF token. The division example and home page remain public.

## Verify the lesson

```sh
./mvnw test
psql -X -h localhost -U student_app -d student_management_test -f src/test/postgresql/migration.sql
```

The Java tests use a disposable H2 database and the same seed SQL as PostgreSQL. They exercise the real Spring Security filter chain, form login, HTTP Basic, CSRF, CRUD, ownership, role changes and disablement. The PostgreSQL script runs in the connection's temporary schema on a separate test database. It checks record preservation, hashes, role backfill, constraints and a repeated migration after a permission change.

Spring reference material for this lesson covers [database-backed password authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/dao-authentication-provider.html) and [CSRF protection](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html).
