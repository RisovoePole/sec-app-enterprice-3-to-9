# Лабораторная работа №7 — REST API на Spring MVC

**Студент:** Анисимов Виктор, IA2403

## Цель

Добавить HTTP/REST интерфейс к существующему Spring Boot приложению, сохранив архитектуру `Controller -> Service -> Repository` и предметную модель варианта 06 (Support Ticket System).

## Что реализовано

### Контроллеры

- `TicketController` (`/api/tickets`) — основной ресурс.
- `CustomerController` (`/api/customers`) — связанный ресурс.
- `AgentController` (`/api/agents`) — дополнительный связанный ресурс.
- `OrderController` (`/api/orders`) — alias для совместимости с требованиями Lab 9 по именованию endpoints.

### Endpoints (>=8)

| HTTP | URI | Назначение | Статус |
|---|---|---|---|
| GET | `/api/tickets` | список тикетов | 200 |
| GET | `/api/tickets?status=OPEN` | фильтрация по статусу | 200 |
| GET | `/api/tickets/{id}` | тикет по id | 200/404 |
| POST | `/api/tickets` | создание тикета | 201 |
| PUT | `/api/tickets/{id}/assign` | назначение агента | 200 |
| PUT | `/api/tickets/{id}/close` | закрытие тикета | 200 |
| DELETE | `/api/tickets/{id}` | удаление закрытого тикета | 204/409 |
| GET | `/api/customers` | список клиентов | 200 |
| GET | `/api/customers/{id}` | клиент по id | 200/404 |
| POST | `/api/customers` | создание клиента | 201 |
| GET | `/api/agents` | список агентов | 200 |
| GET | `/api/agents/{id}` | агент по id | 200/404 |
| POST | `/api/agents` | создание агента | 201 |

### DTO и mapping

JPA Entity не возвращаются из контроллеров и не принимаются напрямую. Используются request/response DTO (`CreateTicketRequest`, `TicketResponse` и т.д.), преобразование выполняется в `DtoMapper`.

### Бизнес-операция

Составные операции реализованы в сервисах: создание тикета проверяет priority/customer/category, назначение проверяет ACTIVE agent и статус, закрытие проверяет resolution и назначенного agent. Все операции проходят через `@Transactional` service methods.

### HTTP semantics

- `200 OK` — чтение/изменение с body.
- `201 Created` — создание ресурса.
- `204 No Content` — удаление.
- `404 Not Found` — ресурс не найден.
- Ошибки бизнес-логики и валидации обрабатываются глобально в Lab 8.

### Проверка

Файл `http/api.http` содержит запросы для всех обязательных сценариев, включая 404.

## Архитектура

Controller принимает HTTP, вызывает Service, Service работает с Repository/Entity, Repository обращается к БД через Spring Data JPA/Hibernate. ConsoleRunner из Lab 6 сохранён как профильный сценарий, но не является основным интерфейсом.
