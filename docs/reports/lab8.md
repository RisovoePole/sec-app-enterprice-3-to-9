# Лабораторная работа №8 — Validation и Error Handling в REST API

**Студент:** Анисимов Виктор, IA2403

## Цель

Добавить Jakarta Validation, business exceptions и централизованную обработку ошибок в REST API.

## Реализация

### 1. Jakarta Validation

Подключён `spring-boot-starter-validation`. Request DTO используют ограничения:

- `@NotBlank` — subject, author, text, resolution, name, email;
- `@Email` — email;
- `@NotNull` — id полей, active;
- `@Min(1) @Max(5)` — priorityValue.

Контроллеры принимают DTO через `@Valid @RequestBody`, поэтому некорректный запрос не попадает в service.

### 2. Business exceptions

- `NotFoundException` — ресурс отсутствует -> 404.
- `BusinessConflictException` — нарушение бизнес-состояния/правила -> 409.

Сервисы бросают доменные исключения и не зависят от `ResponseEntity`.

### 3. Global error handler

`@RestControllerAdvice` `GlobalExceptionHandler` обрабатывает:

- `MethodArgumentNotValidException` -> 400 + список ошибок по полям;
- `HttpMessageNotReadableException` -> 400 malformed JSON;
- `NotFoundException` -> 404;
- `BusinessConflictException` -> 409;
- `Exception` -> 500 без stack trace клиенту.

### 4. Единый формат ошибки

`ErrorResponse` содержит: `timestamp`, `status`, `error`, `message`, `path`, `fieldErrors[]`.

Пример validation response:

```json
{
  "timestamp": "...",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/tickets",
  "fieldErrors": [
    {"field": "subject", "message": "must not be blank"}
  ]
}
```

## Проверка

В `http/api.http` есть запросы:

- корректный POST -> 201;
- пустой subject / priority 99 -> 400 с fieldErrors;
- malformed JSON -> 400;
- несуществующий id -> 404;
- закрытие без resolution / некорректный бизнес-переход -> 409.

Клиент не получает stack trace, SQL и внутренние детали.
