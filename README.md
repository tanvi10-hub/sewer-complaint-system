# Sewer Complaint System

Citizens report sewer problems and track them. Admins review complaints and update their status.

**Built with:** Java 21, Spring Boot, Spring Security, Spring Data JPA, MySQL, HTML, CSS, JavaScript

## Run

You need Java 21 and MySQL running on `localhost:3306`.

1. Set these environment variables:

   | Variable | Value |
   |---|---|
   | `DB_PASSWORD` | Your MySQL password |
   | `DB_USERNAME` | Only if it is not `root` |
   | `ADMIN_EMAIL` | Email for the admin account |
   | `ADMIN_PASSWORD` | Password for the admin account |

2. Run `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
3. Open http://localhost:8080. Register to use it as a citizen, or log in with the admin account.

The database and tables are created automatically. The admin account is created on first start;
changing `ADMIN_PASSWORD` later does not change an existing account.

## Put it online

The `Dockerfile` lets any Docker host run the app. Set these variables on the host,
never in the code: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`.

Example `DB_URL` for TiDB Cloud (MySQL-compatible):

`jdbc:mysql://HOST:4000/sewer_complaints?createDatabaseIfNotExist=true&sslMode=VERIFY_IDENTITY`

## Test

`./mvnw test` uses an in-memory database, so MySQL is not needed.

## API

| Method | URL | Who | Purpose |
|---|---|---|---|
| POST | `/api/users/register` | Everyone | Create a citizen account |
| POST | `/api/login` | Everyone | Log in |
| POST | `/api/logout` | Everyone | Log out |
| GET | `/api/users/me` | Logged in | Current user |
| POST | `/api/complaints` | Citizen | Submit a complaint |
| GET | `/api/complaints/mine` | Logged in | Own complaints |
| GET | `/api/complaints/{id}` | Owner or admin | One complaint |
| PUT | `/api/complaints/{id}` | Owner | Edit, only while SUBMITTED |
| DELETE | `/api/complaints/{id}` | Owner | Delete, only while SUBMITTED |
| GET | `/api/complaints?status=` | Admin | All complaints, optional filter |
| PATCH | `/api/complaints/{id}/status` | Admin | Move to the next status |

Status order: SUBMITTED -> IN_PROGRESS -> RESOLVED

## Request flow

Browser -> Spring Security -> Controller -> Service -> Repository -> MySQL
