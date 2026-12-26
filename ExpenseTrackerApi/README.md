# Personal Expense Tracker – REST API

A Spring Boot REST API for tracking personal expenses, built from my Core Java
Personal Expense Tracker. Data is stored in text files (no database).
Login is protected with JWT tokens.

## Tech
Java 21 · Spring Boot 3.5 · Spring Web · Spring Security · JWT (jjwt) · Bean Validation ·
springdoc OpenAPI (Swagger) · JUnit 5 · MockMvc

## Architecture
```
Client --(JWT token)--> JwtAuthFilter --> Controller --> Service --> Repository (file handler) --> data files
                                          (DTOs in/out)   (rules)     (read/write)
```
- `controller/` – URLs, JSON, status codes, DTO <-> Entity conversion
- `dto/` – what clients send (`ExpenseRequest`, `RegisterRequest`, `LoginRequest`) and receive (`ExpenseResponse`, `AuthResponse`, reports)
- `mapper/ExpenseMapper` – converts DTOs to the `Expense` entity and back
- `service/` – business rules (`ExpenseService`) and register/login (`AuthService`)
- `repository/` – `FileHandler` (expenses.txt) and `UserFileHandler` (users.txt)
- `security/` – `JwtService` (make/check tokens), `JwtAuthFilter` (reads the token), `SecurityConfig` (who can call what)
- `exception/GlobalExceptionHandler` – turns every error into the same JSON shape

## Run
1. Open this folder in IntelliJ (Maven project, Java 21).
2. Run `ExpenseTrackerApiApplication`.
3. Open Swagger UI: http://localhost:8080/swagger-ui.html
4. Call `POST /api/auth/register`, copy the `token`, click **Authorize**, paste it. Now all APIs work.

## Login (JWT)
| Method | URL | What it does |
|---|---|---|
| POST | `/api/auth/register` | Create an account, returns a token (201). The **first** account becomes ADMIN. |
| POST | `/api/auth/login` | Login, returns a token |

Send the token with every other request:
```
Authorization: Bearer <token>
```
Tokens last 60 minutes. Passwords are stored as BCrypt hashes in `users.txt`.

## Expense APIs (token required)
| Method | URL | What it does |
|---|---|---|
| POST | `/api/expenses` | Add an expense (201) |
| GET | `/api/expenses` | Get all expenses |
| GET | `/api/expenses/{id}` | Get one expense (404 if missing) |
| PUT | `/api/expenses/{id}` | Update an expense |
| DELETE | `/api/expenses/{id}` | Delete an expense (204) |
| GET | `/api/expenses/total` | Count and total amount |
| GET | `/api/expenses/reports/monthly?year=2026&month=12` | Monthly total + by category |
| GET | `/api/expenses/reports/category` | Category totals + highest category |
| POST | `/api/expenses/backup` | Copy data to `backup.txt` |
| POST | `/api/expenses/restore` | Restore from `backup.txt` – **ADMIN only** |
| POST | `/api/expenses/import` | Replace ALL expenses with the JSON list sent (used by the console app's .ser restore) – **ADMIN only** |

## Error codes
| Status | When |
|---|---|
| 400 | Invalid fields, not-a-real date, bad JSON, bad ID in URL, invalid month |
| 401 | No token, bad or expired token, wrong username or password |
| 403 | Logged in, but not allowed (a USER calling restore or import) |
| 404 | Expense not found, or restore with no backup |
| 409 | Expense ID or username already exists |
| 500 | File could not be read or written |

## Secret key
`jwt.secret` in `application.properties` signs every token. Before pushing to GitHub,
set your own secret as an environment variable instead:
```
JWT_SECRET=your-own-long-random-secret-at-least-32-chars
```
The app uses `JWT_SECRET` when it is set.

## Testing
- `ExpenseApiTest` – every API via MockMvc, including login, 401 and 403.
- `ExpenseServiceTest` – expense rules. `AuthServiceTest` – register, login, hashing, tokens.
- Postman: import `postman/ExpenseTrackerApi.postman_collection.json`, run **Register** first (it saves the token).
