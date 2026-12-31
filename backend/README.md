# MealBox backend

## Local database configuration

The backend connects to the local PostgreSQL database using these defaults:

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `DB_HOST` | No | `localhost` | PostgreSQL host |
| `DB_PORT` | No | `5433` | PostgreSQL port |
| `DB_NAME` | No | `mealbox_dev` | Database name |
| `DB_USERNAME` | Yes | — | PostgreSQL role for local development |
| `DB_PASSWORD` | Yes | — | Password for that role; leave empty when local PostgreSQL uses trust authentication |

The backend binds database settings to typed `mealbox.database.*` properties. `DB_HOST`, `DB_PORT`, and `DB_NAME` map to those properties and keep their local defaults. `DB_USERNAME` must be non-blank. `DB_PASSWORD` must be explicitly present, but may be empty when local PostgreSQL uses trust authentication. A blank host or database name and a port outside 1-65535 fail startup with an error naming the invalid property; errors do not include credential values.

Copy `.env.example` to `.env`, replace `your_postgres_role` with the local PostgreSQL role, and set a password only if the role requires one. The `.env` file is ignored by Git. Never put real credentials in tracked files.

The application does not load `.env` files itself. From this directory, export the values before running tests or starting the backend:

```sh
set -a
. ./.env
set +a
./mvnw test
```

The same exported variables apply to `./mvnw package` and `./mvnw spring-boot:run`. Missing `DB_USERNAME` or `DB_PASSWORD` stops startup with an actionable error naming the missing variable; the password value is never included.

The frontend currently needs no environment variables. Values exposed to browser code, including Vite variables prefixed with `VITE_`, are public and must never contain secrets.
