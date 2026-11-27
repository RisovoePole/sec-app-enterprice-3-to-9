# Лабораторная работа №9 — Spring Security: Authentication и Authorization

**Студент:** Анисимов Виктор, IA2403

## Цель

Добавить session-based authentication и role-based authorization к REST API проекта.

## Реализация

### SecurityConfig

- `PasswordEncoder` — `BCryptPasswordEncoder`.
- `InMemoryUserDetailsManager` — два учебных пользователя:
  - `user / user123` — роль `USER`
  - `admin / admin123` — роль `ADMIN`
- `SessionCreationPolicy.IF_REQUIRED` — серверная HTTP session.
- `formLogin(...)` — вход через форму/login endpoint.
- `logout(...)` — инвалидирует сессию.
- CSRF включён: `CookieCsrfTokenRepository.withHttpOnlyFalse()` и endpoint `GET /api/csrf`.
- `@EnableMethodSecurity` включён; в сервисе есть `@PreAuthorize("hasRole('ADMIN')")` (`SecurityAuditService.adminOnlyPing`).

### Правила доступа

| Запрос | USER | ADMIN |
|---|---:|---:|
| GET `/api/orders/**` | 200 | 200 |
| POST `/api/orders` | 201 | 201 |
| PUT `/api/orders/{id}` | 403 | 200 |
| DELETE `/api/orders/{id}` | 403 | 204 |

Также настроены правила для `/api/tickets`, `/api/customers`, `/api/agents` в том же стиле: чтение/создание для USER/ADMIN, изменяющие PUT/DELETE — только ADMIN. Остальные запросы — `denyAll()`.

### CSRF

Для POST/PUT/DELETE клиент должен получить CSRF token через `GET /api/csrf` и передать его в заголовке `X-XSRF-TOKEN` вместе с cookie сессии.

### Проверка

Сценарии для HTTP client:

1. Защищённый endpoint без сессии -> 401/redirect to login depending on client; для API проверяется отсутствие авторизации.
2. Login USER -> получает `JSESSIONID`.
3. GET от USER с сессией -> 200.
4. DELETE от USER с сессией + CSRF -> 403.
5. DELETE от ADMIN -> 204.
6. После logout старый `JSESSIONID` не даёт доступ.

## 401 vs 403

- **401 Unauthorized** — пользователь не аутентифицирован: нет валидной сессии/логина.
- **403 Forbidden** — пользователь аутентифицирован, но не имеет нужной роли/прав.

## Ограничение

JWT/OAuth2 не используются. Используется только server-side session (`JSESSIONID`).
