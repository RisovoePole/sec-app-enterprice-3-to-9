**ЛАБОРАТОРНАЯ РАБОТА №8**

Validation and Error Handling in REST API

*Spring Boot · Spring MVC · Jakarta Validation*

# Цель работы

Расширить REST API из предыдущей лабораторной работы: добавить
validation входных данных, business exceptions и централизованную
обработку ошибок с корректными HTTP status codes и единым JSON error
response.

# Задание

> **1. Jakarta Validation.** Подключите validation starter и добавьте
> constraints в request DTO: обязательные поля, ограничения числовых
> значений и nested validation через @Valid.
>
> **2. @Valid на входе.** Используйте @Valid с @RequestBody.
> Некорректный DTO не должен передаваться в Service.
>
> **3. Business exceptions.** Для ожидаемых ситуаций (ресурс не найден,
> конфликт состояния) создайте собственные RuntimeException. Service не
> должен зависеть от ResponseEntity.
>
> **4. Global error handler.** Создайте @RestControllerAdvice и
> @ExceptionHandler для централизованной обработки ошибок.
>
> **5. Единый error response.** Ошибка должна содержать минимум status,
> error, message, path; для validation добавьте список ошибок полей.

# Обязательное поведение API

<table>
<colgroup>
<col style="width: 33%" />
<col style="width: 33%" />
<col style="width: 33%" />
</colgroup>
<thead>
<tr>
<th><strong>Ситуация</strong></th>
<th><strong>HTTP</strong></th>
<th><strong>Пример</strong></th>
</tr>
</thead>
<tbody>
<tr>
<td>Неверные входные данные / malformed JSON</td>
<td>400 Bad Request</td>
<td>обязательное поле пустое, число вне ограничения</td>
</tr>
<tr>
<td>Ресурс отсутствует</td>
<td>404 Not Found</td>
<td>корректный id, но Entity не найдена</td>
</tr>
<tr>
<td>Конфликт состояния</td>
<td>409 Conflict</td>
<td>операция запрещена текущим состоянием</td>
</tr>
<tr>
<td>Неожиданная ошибка</td>
<td>500 Internal Server Error</td>
<td>непредвиденная серверная ошибка</td>
</tr>
</tbody>
</table>

# Проверка результата

> • корректный POST/PUT запрос возвращает успешный response;
>
> • нарушение constraint → 400 с указанием конкретного поля;
>
> • malformed JSON → 400 и не доходит до Service;
>
> • несуществующий ресурс → 404;
>
> • предусмотренный business conflict → 409;
>
> • клиент не получает stack trace, SQL и внутренние технические детали.

# Результат работы

Продемонстрируйте сценарии через Postman, IntelliJ HTTP Client или
аналогичный инструмент. Сохраните архитектуру **Controller → Service →
Repository**; известные исключения должны преобразовываться в
предсказуемые HTTP responses через глобальный exception handler.
