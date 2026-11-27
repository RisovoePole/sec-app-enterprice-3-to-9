# Лабораторные 3-9 — единый проект Support Ticket System

**Студент:** Анисимов Виктор, IA2403  
**Вариант:** 06 — Создание обращения в поддержку

Один Spring Boot проект, развиваемый поэтапно в рамках лабораторных 3-9. Каждая лабораторная фиксируется отдельным коммитом, отчёты лежат в `docs/reports/`.

## Стек

- Java 21, Gradle
- Spring Boot 3.3.x, Spring Web, Spring Data JPA, Validation, Security
- PostgreSQL 16 (Docker Compose)
- H2 для тестов

## Быстрый старт

```bash
docker compose up -d
./gradlew :app:bootRun --args='--spring.profiles.active=web'
```

Приложение: `http://localhost:8080`.

## Профили/сценарии

| Профиль | Назначение |
|---|---|
| `jdbc` | Lab 3: JdbcTemplate repository + demo runner |
| `jpa` | Lab 3: EntityManager/JPA repository + demo runner |
| `lab4` | Lab 4: lifecycle/PC эксперименты |
| `lab5` | Lab 5: relationship experiments |
| `lab6` | Lab 6: ConsoleRunner бизнес-сценарии варианта 06 |
| `web` / default | Lab 7-9: REST API + validation + security |

## Бизнес-модель (вариант 06)

Entity: `CustomerEntity`, `SupportTicketEntity`, `SupportCommentEntity`, `SupportAgentEntity`, `TicketCategoryEntity`.

Правила:
- priority 1-5, 4-5 => HIGH.
- новый ticket = OPEN, agent необязателен.
- назначать можно только ACTIVE agent.
- комментарий только для незакрытого ticket.
- CLOSED только при resolution и назначенном agent.
- после CLOSED комментарии запрещены.

## API

Основные ресурсы: `/api/tickets`, `/api/customers`, `/api/agents`. Совместимость для lab9: `/api/orders`.

Проверочные запросы: `http/api.http`.

## Security (Lab 9)

- session-based auth, `JSESSIONID`, formLogin.
- users: `user/user123` (USER), `admin/admin123` (ADMIN).
- CSRF enabled, token: `GET /api/csrf`, header `X-XSRF-TOKEN`.
- GET/POST orders/tickets - USER/ADMIN; PUT/DELETE - ADMIN.

## Отчёты

- `docs/reports/lab3.md` ... `docs/reports/lab9.md`
- Задания: `docs/tasks/lab3.md` ... `docs/tasks/lab9.md`
