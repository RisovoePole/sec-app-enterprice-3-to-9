# Лабораторная работа №6 — Entity relationships, repositories, services, ConsoleRunner

**Студент:** Анисимов Виктор, IA2403  
**Вариант:** 06 — Создание обращения в поддержку (продолжение SupportService / SupportTicket)

## Цель

Превратить учебный проект в небольшое приложение с несколькими связанными Entity, бизнес-правилами, Spring Data JPA repositories и service-слоем. UI нет, сценарии демонстрируются через `ConsoleRunner`.

## Модель предметной области

### Entity

- `CustomerEntity` — клиент, создаёт обращения.
- `SupportTicketEntity` — тикет: subject, priority, status, resolution, createdAt.
- `SupportCommentEntity` — комментарий к тикету.
- `SupportAgentEntity` — агент поддержки, имеет статус ACTIVE/INACTIVE.
- `TicketCategoryEntity` — категория проблемы.

### Связи JPA

| Связь | Тип | Owning side / FK | Комментарий |
|---|---|---|---|
| Ticket -> Customer | `@ManyToOne` | FK `customer_id` в `support_tickets` | Ticket владеет связью |
| Ticket -> Agent | `@ManyToOne` | FK `agent_id` в `support_tickets` | Agent независимая сущность, не child Ticket |
| Ticket -> Category | `@ManyToOne` | FK `category_id` в `support_tickets` | Category — справочник |
| Ticket -> Comments | `@OneToMany(mappedBy="ticket", cascade=ALL, orphanRemoval=true)` | FK `ticket_id` в `support_comments` | Comment — дочерняя сущность тикета |

Для `Ticket <-> Comment` используется helper `addComment/removeComment`, который синхронизирует обе стороны.

## Репозитории

- `SupportTicketRepository` — поиск тикетов, derived query `findByStatusAndPriority`, JPQL query `findByAgentAndStatus`.
- `SupportAgentRepository` — поиск агентов по статусу.
- `TicketCategoryRepository` — поиск категории по имени.
- `CustomerRepository`, `SupportCommentRepository` — доступ к данным.

Repository слой не содержит бизнес-решений.

## Сервисы

- `TicketService` — открытие тикета, добавление комментария, закрытие, поиск, удаление по правилам.
- `TicketAssignmentService` — назначение агента на тикет.
- `ReferenceDataService` — создание/чтение справочных данных.

Бизнес-операции, затрагивающие несколько сущностей, выполняются в `@Transactional` методах сервисов.

## Бизнес-правила

1. `priorityValue` 1-5; 4-5 -> HIGH, 2-3 -> MEDIUM, 1 -> LOW. Невалидное значение даёт конфликт.
2. Новый ticket создаётся со статусом OPEN и без обязательного agent.
3. Назначать можно только ACTIVE agent.
4. Комментарий можно добавить только к незакрытому ticket.
5. CLOSED разрешён только при наличии `resolution` и назначенного agent.
6. После CLOSED новые комментарии запрещены.
7. Удаление Comment не удаляет Ticket/Customer; Ticket удаляется только по явному правилу и каскадирует comments через orphanRemoval/composition.

## ConsoleRunner сценарии

`Lab6ConsoleRunner` (профиль `lab6`) демонстрирует:

1. **Открыть NORMAL и HIGH ticket** — priority 2 -> MEDIUM/NORMAL по смыслу, priority 5 -> HIGH.
2. **Назначить agent** — ACTIVE agent назначается, ticket становится IN_PROGRESS.
3. **Добавить комментарии и закрыть ticket** — два комментария, затем close с resolution.
4. **Ошибочный сценарий** — попытка закрыть ticket без resolution даёт `BusinessConflictException`.

Также выводятся repository queries: OPEN HIGH tickets и tickets конкретного agent по status.

## Проверка работы

```bash
docker compose up -d
./gradlew :app:bootRun --args='--spring.profiles.active=lab6'
```

Ожидаемая консольная логика: созданы тикеты, назначение прошло, комментарии сохранены, закрытие без resolution даёт ожидаемую ошибку, БД не остаётся частично изменённой благодаря транзакции.

## SQL/схема

Схема описана в `app/src/main/resources/db/schema.sql`. Для lab6 demo используется профиль `lab6` с `ddl-auto=create` в учебной среде; для REST/web используется `validate` и явная схема.

## Критерий готовности

Основной сценарий идёт через service, связанные Entity сохраняются согласованно, repository только доступ к данным, ConsoleRunner только оркестрирует сценарии и печатает результат.
