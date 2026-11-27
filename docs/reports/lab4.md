# Лабораторная работа №4 — EntityManager, Persistence Context, lifecycle

**Студент:** Анисимов Виктор, IA2403

## Цель

Изучить состояния Entity, Persistence Context, first-level cache, dirty checking, detach/merge, flush/clear.

## Подготовка

- PostgreSQL запущен через Docker Compose.
- Используется профиль `lab4` и `Lab4LifecycleRunner` (`CommandLineRunner`).
- Для воспроизводимости профиль `lab4` использует `spring.jpa.hibernate.ddl-auto=create` на учебной БД.

## Сценарии и наблюдения

| Эксперимент | State до | Операция | State после | SQL/наблюдение |
|---|---|---|---|---|
| find дважды | нет managed Order(201) в новом EM | `find(201)`, затем `find(201)` в одном EntityManager | оба объекта managed, одна и та же ссылка | второй SQL SELECT не нужен; `a == b == true`; first-level cache даёт identity |
| clear + find | Order(201) managed | `clear()`, затем `find(201)` | старый объект detached, новый managed | после clear нужен новый SELECT; `a == b == false` |
| dirty checking | Order(201) managed, total=99.00 | изменить `total`, commit без save/update | изменение синхронизировано в БД | Hibernate генерирует UPDATE при flush/commit |
| detach + change | Order(201) managed | `detach(order)`, изменить total | detached, изменения не отслеживаются | UPDATE не генерируется |
| merge detached | detached Order после закрытия EM1 | изменить detached, `merge()` в EM2 | возвращённый объект managed, исходный detached | `contains(detached)=false, contains(managed)=true`; SQL UPDATE при commit |
| flush + clear batch | новые/transient entities в PC | persist N объектов, каждые 3 `flush(); clear()` | после clear объекты detached, SQL уже отправлен | flush отправляет INSERT, clear освобождает PC; полезно для batch, чтобы не раздувать память |

## Ответы на вопросы самопроверки

1. **Зачем Persistence Context, если есть EntityManager?** EntityManager — API-интерфейс, через который мы работаем; Persistence Context — внутреннее состояние/набор управляемых сущностей, где обеспечиваются identity, dirty checking, write-behind.
2. **Почему first-level cache связан с identity?** В пределах одного PC повторный запрос той же сущности должен вернуть тот же Java-объект, иначе изменения и ссылки разъедутся.
3. **Transient vs detached?** Transient/new никогда не был привязан к PC и не имеет гарантированного управляемого состояния в БД; detached когда-то был managed, но PC его больше не отслеживает.
4. **Почему dirty checking работает только для managed?** Hibernate сравнивает snapshot только для сущностей, находящихся в текущем PC.
5. **Когда detach разумнее clear?** Когда нужно прекратить отслеживание одного объекта, не теряя остальные managed entities.
6. **Почему detach редко нужен в короткой Spring transaction?** Транзакция короткая, PC закрывается в конце, объекты естественно становятся detached.
7. **Что после merge(detached), если менять исходный detached?** Исходный detached не станет managed; изменения в него после merge не попадут в БД, если не сделать merge снова.
8. **Почему merge не универсальный update/save?** merge копирует state в managed instance; для managed сущностей достаточно изменить поле, а merge может создавать лишнюю работу/путаницу.
9. **flush vs commit?** flush синхронизирует SQL с БД внутри транзакции; commit фиксирует транзакцию. flush может произойти до commit, но без commit изменения могут быть откатаны.
10. **Почему detach не замена rollback?** detach только прекращает отслеживание; уже отправленные SQL/состояние транзакции не отменяет, rollback отменяет транзакцию.

## Итог

Transaction отвечает за атомарность commit/rollback. Persistence Context отвечает за managed entities, identity, dirty checking и flush. Это разные, но связанные механизмы.
