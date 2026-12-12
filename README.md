# Chinook Album REST API — Labs 1–6

This project extends the Chinook Album REST API through six development labs. It uses Java 21, Spring Boot, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, Bootstrap 5, and PostgreSQL.

The application provides user registration and login, role-based administration, and a secured REST API for managing and querying albums.

## Requirements

- Java 21
- Maven (included through Maven Wrapper)
- PostgreSQL
- Existing Chinook database

## Database Configuration

The application uses PostgreSQL.

The default database URL is:

```text
jdbc:postgresql://localhost:5432/chinook
```

Database settings can be configured with environment variables:

| Variable | Purpose | Default |
|---|---|---|
| `DB_URL` | PostgreSQL connection URL | `jdbc:postgresql://localhost:5432/chinook` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | No default |
| `PORT` | Application server port | `8080` |

The database schema is managed separately. Hibernate is configured with `ddl-auto=none`, so the application does not automatically create or modify the Chinook tables.

### User Table Setup

Run the SQL script to create the application users table:

```text
sql_scripts/users.sql
```

Make sure the Chinook database exists before starting the application.

## Local Startup

1. Start PostgreSQL.
2. Ensure the `chinook` database exists and contains the Chinook tables.
3. Configure the database credentials.
4. Run `sql_scripts/users.sql` to create the users table.
5. Start the application:

```bash
./mvnw spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## Application Pages

| Page | URL |
|---|---|
| Home | http://localhost:8080/ |
| Registration | http://localhost:8080/register |
| Login | http://localhost:8080/login |
| Password Change | http://localhost:8080/change-password |
| User Administration | http://localhost:8080/admin/users |
| Album REST API | http://localhost:8080/api/albums |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI Documentation | http://localhost:8080/v3/api-docs |

Swagger UI and OpenAPI documentation require authentication.

## Administrator Bootstrap

If no administrator exists, the application can create one during startup.

Set the administrator environment variables before starting the application:

```bash
export LAB4_ADMIN_USERNAME=admin
export LAB4_ADMIN_PASSWORD=temporary-demonstration-password
./mvnw spring-boot:run
```

Use a temporary demonstration password rather than a personal password.

The bootstrap administrator is created with:

- Role: `ADMIN`
- Enabled: `true`
- Password change required: `true`

The bootstrap process does not overwrite an existing administrator.

## Authentication and Authorization

The application uses Spring Security for authentication and authorization.

Passwords are hashed using BCrypt rather than stored as plain text.

Users have one of two roles:

| Role | Permissions |
|---|---|
| USER | Read album information and access permitted application pages |
| ADMIN | Read album information, create/update/delete albums, and access user administration |

### REST API Security

The REST API uses stateless HTTP Basic authentication.

- Anonymous users cannot access the album API.
- Authenticated USER and ADMIN accounts can perform GET requests.
- Only ADMIN accounts can perform POST, PUT, and DELETE requests.
- Unsupported API operations are denied.

### Browser Security

Browser pages use session-based authentication through the login page.

- Registration and login pages are public.
- Authenticated users can access protected pages.
- Only ADMIN accounts can access `/admin/**`.
- CSRF protection is enabled for browser requests.

Swagger and OpenAPI documentation are also protected by authentication.

## Lab 6: Paging, Filtering, and Query DTOs

Lab 6 expands the Album API with database-backed pagination, filtering, joined artist information, and track counts.

The Album API remains the only public CRUD API. Artist and Track are used for database queries; they do not have separate CRUD controllers or endpoints.

### Album Collection Endpoint

```http
GET /api/albums
```

Returns a paginated collection of `AlbumDto` objects.

Supported parameters:

| Parameter | Description | Example |
|---|---|---|
| `page` | Zero-based page number | `page=0` |
| `size` | Number of records per page | `size=5` |
| `sort` | Field and sort direction | `sort=title,asc` |
| `title` | Optional album title filter | `title=rock` |

Examples:

```http
GET /api/albums?page=0&size=5
GET /api/albums?page=1&size=5
GET /api/albums?page=0&size=5&sort=title,asc
GET /api/albums?title=rock&page=0&size=5
```

The title filter is case-insensitive and searches for titles containing the supplied text.

Pagination is performed through the database query rather than retrieving the entire collection before paging. The returned page includes information such as `content`, `totalElements`, and `totalPages`.

### Album Summary Query Endpoint

```http
GET /api/albums/summaries
```

Returns paginated album summary records containing joined artist information and track counts.

Each summary contains:

| Field | Description |
|---|---|
| `albumId` | Album identifier |
| `title` | Album title |
| `artistName` | Artist name from the joined Artist table |
| `trackCount` | Number of tracks belonging to the album |

Supported parameters:

| Parameter | Description | Example |
|---|---|---|
| `page` | Zero-based page number | `page=0` |
| `size` | Number of records per page | `size=5` |
| `sort` | Field and sort direction | `sort=title,asc` |
| `artistName` | Optional artist-name filter | `artistName=AC/DC` |

Examples:

```http
GET /api/albums/summaries?page=0&size=5
GET /api/albums/summaries?artistName=AC%2FDC&page=0&size=5
GET /api/albums/summaries?artistName=aero&page=0&size=5
```

The artist-name filter is case-insensitive and searches for artist names containing the supplied text.

Track counts use a LEFT JOIN and COUNT operation. This preserves albums even when they have no associated tracks.

### DTO and Query Record Design

The project separates CRUD data from query results:

- `Album` represents the album database entity.
- `AlbumDto` represents album CRUD request and response data.
- `AlbumQueryRecord` represents joined query results containing album ID, title, artist name, and track count.

The query fields do not change the existing `AlbumDto`.

## Album CRUD Operations

The following endpoints manage albums:

| Method | Endpoint | Permission |
|---|---|---|
| GET | `/api/albums` | USER or ADMIN |
| GET | `/api/albums/{id}` | USER or ADMIN |
| POST | `/api/albums` | ADMIN |
| PUT | `/api/albums/{id}` | ADMIN |
| DELETE | `/api/albums/{id}` | ADMIN |

The POST, PUT, and DELETE operations require an authenticated administrator.

No separate Artist or Track CRUD endpoints are provided.

## Swagger and OpenAPI

The project uses Springdoc OpenAPI 3.1.1 to document the REST API.

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Users must authenticate to access the documentation. The OpenAPI configuration documents HTTP Basic authentication for API operations.

## Testing

Run the complete automated test suite:

```bash
./mvnw clean test
```

The tests cover:

- User registration and password hashing.
- Authentication and disabled-account handling.
- Role-based authorization.
- Album CRUD operations.
- Pagination and sorting.
- Album title filtering.
- Artist-name filtering.
- Joined artist information.
- Album track counts.
- Swagger and OpenAPI authentication requirements.

The Lab 6 test suite completed successfully with 46 tests passing and zero failures or errors.

## Project Scope

The project builds on the work completed in Labs 1–6:

- Chinook database integration.
- Album REST API and CRUD operations.
- User registration and browser login.
- BCrypt password hashing.
- Spring Security and role-based access control.
- Pagination and filtering.
- Joined album summary queries.
- Track count aggregation.
- Automated integration and security testing.

The final application keeps Album as its only public CRUD API while using Artist and Track data to support richer album queries.