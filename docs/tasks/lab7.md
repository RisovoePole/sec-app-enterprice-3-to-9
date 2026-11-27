**Лабораторная работа**

**Разработка REST API с использованием Spring MVC**

Продолжение индивидуального Spring-проекта

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Эта работа НЕ является новым проектом. Необходимо продолжить
собственное приложение из предыдущих лабораторных и добавить к нему
HTTP/REST-интерфейс.</strong></th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# 1. Цель работы

**Цель —** превратить существующее консольное Spring Boot приложение в
REST backend, не переписывая уже созданные слои работы с данными и
бизнес-логики.

- понять роль Controller как нового внешнего слоя приложения;

- научиться принимать HTTP-запросы и возвращать HTTP-ответы;

- использовать URI, HTTP methods, path/query parameters, headers и body;

- создать REST endpoints для основных бизнес-операций своего проекта;

- разделить JPA Entity и API DTO;

- сохранить архитектуру Controller → Service → Repository;

- проверить API с помощью HTTP-клиента без графического интерфейса.

# 2. Исходное состояние проекта

К началу работы проект уже должен содержать:

- несколько JPA Entity и связи между ними;

- Spring Data JPA repositories;

- минимум два Service-класса с бизнес-логикой;

- транзакционные операции через @Transactional;

- PostgreSQL и рабочую схему БД;

- ConsoleRunner / CommandLineRunner, через который раньше
  демонстрировалась работа приложения.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>В новой версии ConsoleRunner больше не является основным
интерфейсом. Клиент обращается к приложению по HTTP, а существующие
Service и Repository продолжают выполнять ту же работу.</strong></th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# 3. Общая архитектура

HTTP Client  
↓  
Tomcat  
↓  
DispatcherServlet  
↓  
REST Controller  
↓  
Service  
↓  
Spring Data JPA Repository  
↓  
Hibernate  
↓  
PostgreSQL

**Запрещено:** Controller → Repository. Контроллер не должен обходить
Service.

# 4. Основное задание

## 4.1. Подключение Web-слоя

1.  Подключите Spring MVC через стандартный Spring Boot starter, если
    Web-зависимость ещё отсутствует.

2.  Убедитесь, что приложение запускает embedded Tomcat и принимает
    HTTP-запросы.

3.  Существующий ConsoleRunner не удаляйте, но отключите его по
    умолчанию либо оставьте только для подготовки demo data.

## 4.2. Выберите два ресурса предметной области

REST API должен работать минимум с двумя связанными ресурсами вашего
проекта:

- основной бизнес-ресурс — сущность, вокруг которой выполняется главная
  операция проекта;

- связанный ресурс — клиент, товар, помещение, книга, курс, счёт,
  сотрудник, категория и т. п.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Пример для бронирования: основной ресурс — Booking,
связанный ресурс — Room. Для библиотеки: Loan и Book. Для платежной
системы: Payment и Account.</strong></th>
</tr>
</thead>
<tbody>
</tbody>
</table>

## 4.3. REST Controller для основного ресурса

Создайте Controller для основного ресурса. Он должен поддерживать
минимум следующие операции:

<table>
<colgroup>
<col style="width: 25%" />
<col style="width: 25%" />
<col style="width: 25%" />
<col style="width: 25%" />
</colgroup>
<thead>
<tr>
<th><strong>HTTP</strong></th>
<th><strong>URI</strong></th>
<th><strong>Назначение</strong></th>
<th><strong>Ожидаемый статус</strong></th>
</tr>
</thead>
<tbody>
<tr>
<td>GET</td>
<td>/api/{resources}</td>
<td>получить список</td>
<td>200 OK</td>
</tr>
<tr>
<td>GET</td>
<td>/api/{resources}/{id}</td>
<td>получить по id</td>
<td>200 OK / 404</td>
</tr>
<tr>
<td>GET</td>
<td>/api/{resources}?...</td>
<td>фильтрация через @RequestParam</td>
<td>200 OK</td>
</tr>
<tr>
<td>POST</td>
<td>/api/{resources}</td>
<td>создать новый ресурс</td>
<td>201 Created</td>
</tr>
<tr>
<td>PUT</td>
<td>/api/{resources}/{id}/...</td>
<td>изменить состояние / выполнить бизнес-операцию</td>
<td>200 OK</td>
</tr>
<tr>
<td>DELETE</td>
<td>/api/{resources}/{id}</td>
<td>удалить ресурс, если это допустимо предметной областью</td>
<td>204 No Content</td>
</tr>
</tbody>
</table>

## 4.4. REST Controller для связанного ресурса

Для второго ресурса реализуйте минимум:

- GET списка;

- GET по id;

- POST создания либо другую осмысленную операцию, если создание данного
  ресурса через API логично для вашей предметной области.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Итого в проекте должно быть не менее 8 работающих
endpoint'ов. Не нужно искусственно делать одинаковый CRUD для каждой
Entity.</strong></th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# 5. DTO — обязательное требование

**JPA Entity нельзя использовать как тело внешнего API напрямую.**

- для POST/PUT создайте request DTO;

- для GET/POST response создайте response DTO;

- не возвращайте Entity из Controller;

- не принимайте Entity через @RequestBody;

- преобразование Entity → DTO и DTO → Entity выполните явно: отдельным
  Mapper или понятными методами преобразования.

public record CreateOrderRequest(  
Long customerId,  
List&lt;CreateOrderItemRequest&gt; items  
) {}  
  
public record OrderResponse(  
Long id,  
String status,  
BigDecimal total  
) {}

Названия и поля DTO должны соответствовать вашей предметной области. Код
выше — только пример структуры.

# 6. Бизнес-операция через POST/PUT

Хотя API добавляет новый способ взаимодействия с приложением,
бизнес-логика должна остаться в Service.

Одна из операций POST или PUT должна быть составной и использовать
реальные правила вашего варианта. Например:

- бронирование проверяет доступность помещения и создаёт Booking;

- выдача книги проверяет доступность экземпляра и создаёт Loan;

- перевод средств проверяет состояние счетов и изменяет баланс;

- заказ проверяет товары, создаёт позиции и рассчитывает итоговую сумму;

- запись на курс проверяет ограничения и создаёт Enrollment.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Controller должен только получить HTTP-данные, вызвать
Service и сформировать HTTP response. Проверки и изменение предметной
модели выполняются в Service.</strong></th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# 7. HTTP status codes

В работе необходимо осознанно использовать HTTP-коды, а не всегда
возвращать 200.

<table>
<colgroup>
<col style="width: 33%" />
<col style="width: 33%" />
<col style="width: 33%" />
</colgroup>
<thead>
<tr>
<th><strong>Код</strong></th>
<th><strong>Когда использовать</strong></th>
<th><strong>Пример</strong></th>
</tr>
</thead>
<tbody>
<tr>
<td>200 OK</td>
<td>успешное чтение или изменение с response body</td>
<td>GET /api/bookings/5</td>
</tr>
<tr>
<td>201 Created</td>
<td>успешное создание ресурса</td>
<td>POST /api/bookings</td>
</tr>
<tr>
<td>204 No Content</td>
<td>успешная операция без response body</td>
<td>DELETE /api/bookings/5</td>
</tr>
<tr>
<td>404 Not Found</td>
<td>ресурс с указанным id не найден</td>
<td>GET /api/bookings/999</td>
</tr>
<tr>
<td>500 Internal Server Error</td>
<td>непредвиденная серверная ошибка</td>
<td>не используется как нормальный бизнес-ответ</td>
</tr>
</tbody>
</table>

Полноценную Bean Validation и централизованную обработку ошибок через
@RestControllerAdvice в этой лабораторной пока реализовывать не
требуется.

# 8. Проверка API через HTTP Client

Создайте в проекте файл:

http/api.http

В нём должны находиться готовые запросы, позволяющие преподавателю
проверить проект без ручного набора URL.

\### List  
GET http://localhost:8080/api/resources  
  
\### Find by id  
GET http://localhost:8080/api/resources/1  
  
\### Filter  
GET http://localhost:8080/api/resources?status=ACTIVE  
  
\### Create  
POST http://localhost:8080/api/resources  
Content-Type: application/json  
  
{  
"...": "..."  
}  
  
\### Update business state  
PUT http://localhost:8080/api/resources/1/status  
Content-Type: application/json  
  
{  
"status": "..."  
}  
  
\### Delete  
DELETE http://localhost:8080/api/resources/1

- Файл должен использовать реальные URI и поля именно вашего проекта.

- Должно быть минимум 8 запросов — по одному для каждого обязательного
  endpoint.

- Добавьте минимум один запрос с несуществующим id, чтобы показать 404.

# 9. Требования к структуре проекта

controller/  
MainResourceController  
RelatedResourceController  
  
dto/  
request/  
response/  
  
mapper/  
...  
  
service/  
...  
  
repository/  
...  
  
entity/  
...  
  
http/  
api.http

- Не перемещайте существующие классы без необходимости.

- Constructor injection обязателен; field injection не использовать.

- Repository должен оставаться Spring Data JPA repository.

- Не добавлять generic BaseController / BaseService ради сокращения
  кода.

- Не добавлять Spring Security, Swagger/OpenAPI, WebFlux, frontend.

- Не добавлять @Valid и сложный глобальный exception handling — это
  следующая тема.

# 10. Обязательные сценарии демонстрации

**Сценарий 1 — GET списка.** Получить список основного ресурса и
показать JSON response.

**Сценарий 2 — GET по id.** Получить один объект; объяснить роль
@PathVariable.

**Сценарий 3 — фильтрация.** Передать хотя бы один @RequestParam и
получить отфильтрованные данные.

**Сценарий 4 — POST.** Передать JSON, создать объект через Service и
получить 201 Created.

**Сценарий 5 — бизнес-изменение.** Выполнить PUT/другую осмысленную
операцию, меняющую состояние нескольких объектов или проверяющую
бизнес-правило.

**Сценарий 6 — DELETE.** Удалить допустимый ресурс и получить 204 No
Content.

**Сценарий 7 — 404.** Запросить отсутствующий id.

**Сценарий 8 — SQL.** Показать Hibernate SQL, появившийся вследствие
одного HTTP-запроса.

# 11. Что должно быть сдано

- Рабочий Spring Boot проект — продолжение предыдущих лабораторных.

- Минимум 2 REST Controller.

- Минимум 8 работающих endpoint'ов.

- Request и Response DTO.

- Mapper или явное преобразование Entity → DTO и DTO → Entity.

- Файл http/api.http со всеми проверочными запросами.

- Существующие Entity, Repository, Service и PostgreSQL должны
  продолжать работать.

- Проект должен запускаться и проходить mvn clean test.

# 12. Критерии оценивания

<table>
<colgroup>
<col style="width: 33%" />
<col style="width: 33%" />
<col style="width: 33%" />
</colgroup>
<thead>
<tr>
<th><strong>Критерий</strong></th>
<th><strong>Баллы</strong></th>
<th><strong>Что проверяется</strong></th>
</tr>
</thead>
<tbody>
<tr>
<td>REST endpoints</td>
<td>2.0</td>
<td>URI, HTTP methods, path/query parameters</td>
</tr>
<tr>
<td>DTO и mapping</td>
<td>1.5</td>
<td>Entity не выходит напрямую в API</td>
</tr>
<tr>
<td>Архитектура</td>
<td>1.5</td>
<td>Controller → Service → Repository</td>
</tr>
<tr>
<td>Бизнес-операция</td>
<td>2.0</td>
<td>реальные правила своего варианта, @Transactional где требуется</td>
</tr>
<tr>
<td>HTTP semantics</td>
<td>1.0</td>
<td>200/201/204/404 используются по назначению</td>
</tr>
<tr>
<td>HTTP Client</td>
<td>1.0</td>
<td>все сценарии воспроизводимы из api.http</td>
</tr>
<tr>
<td>Защита</td>
<td>1.0</td>
<td>студент объясняет механизм, а не только показывает код</td>
</tr>
</tbody>
</table>

# 13. Вопросы для защиты

1\. Чем API отличается от пользовательского интерфейса приложения?

2\. Что такое HTTP request и HTTP response?

3\. Что обозначают URI, header и body?

4\. Какую роль выполняет embedded Tomcat?

5\. Что делает DispatcherServlet?

6\. Как Spring выбирает метод Controller для конкретного HTTP-запроса?

7\. Для чего нужны @PathVariable и @RequestParam и чем они отличаются?

8\. Что происходит с JSON после @RequestBody?

9\. Почему JPA Entity не следует использовать как внешний API contract?

10\. Почему Controller не должен обращаться к Repository напрямую?

11\. Когда нужно возвращать 200, 201 и 204?

12\. Что означает 404? Чем он отличается от 500?

13\. Что изменилось в архитектуре проекта по сравнению с ConsoleRunner?

14\. Какой SQL был выполнен после выбранного HTTP-запроса и почему?

# 14. Итог лабораторной работы

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>После этой работы ваше приложение должно быть полноценным
HTTP backend: внешний клиент обращается к REST Controller, Controller
передаёт управление существующему Service, а работа с данными
по-прежнему выполняется через Spring Data JPA и Hibernate.</strong></th>
</tr>
</thead>
<tbody>
</tbody>
</table>
