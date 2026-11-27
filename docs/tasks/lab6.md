<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Главная цель</strong> Перестать развивать учебный проект как
одну операцию над одной record-моделью и превратить его в небольшое
приложение с несколькими связанными Entity, реальными бизнес-правилами,
репозиториями и сервисами. Пользовательского web-интерфейса пока нет:
бизнес-сценарии запускаются через ConsoleRunner.</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# Общие требования ко всем вариантам

- Продолжайте именно свой проект из предыдущих лабораторных. Не
  создавайте новую предметную область и не возвращайтесь к package
  bad/good.

- Используйте Spring Boot, PostgreSQL и JPA/Hibernate. Схема БД должна
  соответствовать Entity-модели; рекомендуется сохранить
  ddl-auto=validate и управлять схемой явно.

- Создайте минимум 4 Entity. Используйте только те типы связей, которые
  указаны в вашем варианте; не добавляйте @ManyToMany или cascade «для
  галочки».

- Для двунаправленных связей определите владеющую сторону и
  поддерживайте обе Java-стороны согласованными через helper methods,
  если это необходимо.

- Создайте минимум 2 Spring Data JPA repository и минимум 2
  service-класса. Repository отвечает за доступ к данным, service — за
  бизнес-операцию.

- Бизнес-операции, затрагивающие несколько Entity/Repository, выполняйте
  в одной @Transactional границе на уровне service.

- ConsoleRunner должен получать сервисы через constructor injection и
  демонстрировать минимум 4 сценария из варианта. В runner не размещайте
  бизнес-правила и прямую работу с repository.

- Добавьте как минимум один derived query и один осмысленный
  запрос/метод repository для бизнес-поиска. Если JPQL ещё не нужен
  конкретному варианту, не усложняйте его искусственно.

- Перед сохранением данных проверяйте бизнес-ограничения на уровне
  service. Ограничения БД (UNIQUE/FK/NOT NULL) должны дополнять, а не
  заменять бизнес-проверки.

- Покажите в консоли результат операции и ключевые связанные данные.
  SQL-логи Hibernate должны позволять проверить, что связи и транзакции
  работают ожидаемо.

## Что сдаётся

- Рабочий проект с Entity, repositories, services и ConsoleRunner.

- SQL-схема/миграции, необходимые для запуска проекта.

- README: схема Entity-связей, основные бизнес-правила и команды
  запуска.

- Краткая демонстрация четырёх сценариев ConsoleRunner, включая минимум
  один ошибочный сценарий.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Важно</strong> Новые требования намеренно развивают исходные
задачи. Старое бизнес-правило варианта не отменяется, а становится
частью более крупного сценария. Например, «7+ ночей — скидка 8%» теперь
работает внутри полноценной модели Guest → Booking → Room →
ExtraService.</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# Вариант 06. Создание обращения в поддержку

**Продолжение исходного проекта:** SupportService / SupportTicket

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Сохраняем исходное правило</strong> Значение приоритета 1-5;
4-5 преобразуется в HIGH</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

## 1. Требуемая предметная модель

<table>
<colgroup>
<col style="width: 50%" />
<col style="width: 50%" />
</colgroup>
<thead>
<tr>
<th><strong>Entity / value object</strong></th>
<th><strong>Назначение</strong></th>
</tr>
</thead>
<tbody>
<tr>
<td><strong>CustomerEntity</strong></td>
<td>Клиент.</td>
</tr>
<tr>
<td><strong>SupportTicketEntity</strong></td>
<td>Тикет: subject, priority, status, resolution.</td>
</tr>
<tr>
<td><strong>SupportCommentEntity</strong></td>
<td>Комментарий.</td>
</tr>
<tr>
<td><strong>SupportAgentEntity</strong></td>
<td>Агент.</td>
</tr>
<tr>
<td><strong>TicketCategoryEntity</strong></td>
<td>Категория проблемы.</td>
</tr>
</tbody>
</table>

## 2. Связи JPA

- Ticket → Customer/Agent/Category — @ManyToOne.

- Ticket → SupportCommentEntity — @OneToMany с orphanRemoval.

- Agent не является дочерней сущностью Ticket.

## 3. Репозитории и сервисы

<table>
<colgroup>
<col style="width: 50%" />
<col style="width: 50%" />
</colgroup>
<thead>
<tr>
<th><strong>Repositories</strong></th>
<th>SupportTicketRepository, SupportAgentRepository,
TicketCategoryRepository</th>
</tr>
</thead>
<tbody>
<tr>
<td><strong>Services</strong></td>
<td>TicketService, TicketAssignmentService</td>
</tr>
</tbody>
</table>

## 4. Бизнес-требования

**1.** priorityValue 1–5; 4–5 преобразуется в HIGH.

**2.** Новый ticket имеет OPEN и не обязан сразу иметь agent.

**3.** Назначать можно только ACTIVE-agent.

**4.** Комментарий добавляется только к незакрытому ticket.

**5.** CLOSED разрешён только при наличии resolution и назначенного
agent.

**6.** После CLOSED новые комментарии запрещены.

**7.** Удаление Comment не удаляет Ticket/Customer.

## 5. Что должен показать ConsoleRunner

- Открыть NORMAL и HIGH ticket.

- Назначить agent.

- Добавить комментарии и закрыть ticket.

- Попытаться закрыть без resolution.

## 6. Требование к repository-запросам

Поиск OPEN HIGH tickets и тикетов конкретного agent по status.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th><strong>Критерий готовности</strong> Основной сценарий выполняется
через service, несколько связанных Entity сохраняются/изменяются
согласованно, repository содержит только доступ к данным, а
ConsoleRunner только запускает сценарии и печатает результат.</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# Общие критерии проверки преподавателем

- Предметная модель соответствует требованиям варианта: Entity не
  созданы искусственно только ради аннотаций.

- Студент может показать, где физически находится FK для каждой связи и
  какая сторона является owning side.

- Нет cascade REMOVE/ALL на независимые справочники и сущности, если их
  жизненный цикл не принадлежит aggregate root.

- Есть осмысленная транзакционная операция, меняющая несколько
  объектов/таблиц атомарно.

- Repository не содержит бизнес-решений; service не выполняет ручной
  SQL/JDBC.

- ConsoleRunner не содержит расчётов скидок, проверок статусов, поиска
  пересечений и другой бизнес-логики.

- Ошибка бизнес-правила приводит к понятному исключению и не оставляет
  БД частично изменённой.

- Студент может объяснить generated SQL хотя бы для создания root
  Entity, сохранения дочерней Entity и изменения связи.

- Проект запускается повторно без необходимости вручную очищать БД после
  каждого ConsoleRunner-сценария.

- README кратко описывает модель, связи и сценарии проверки.

## Минимум для защиты

- Показать диаграмму или устно объяснить 4+ Entity и их связи.

- Запустить один успешный составной сценарий и один сценарий с
  бизнес-ошибкой.

- Показать хотя бы один repository query и объяснить, зачем он нужен
  бизнес-сервису.

- Объяснить, почему выбранные cascade/orphanRemoval безопасны именно в
  этой модели.

- Объяснить, где проходит @Transactional boundary и что произойдёт при
  исключении.
