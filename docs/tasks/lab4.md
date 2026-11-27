
Выполните задания последовательно. Для каждого пункта сохраните короткий комментарий: какое состояние Entity было до операции, какое стало после и какой SQL вы увидели.
1. Запустите PostgreSQL и проект с profile jpa. Убедитесь, что order id=201 существует.
2. Дважды выполните find(201) в одном EntityManager. Проверьте first == second и количество SELECT.
3. После первого find() вызовите clear(), затем find() снова. Объясните, почему появляется новый managed instance.
4. Измените total managed Entity и завершите transaction. Покажите UPDATE без save()/update()/merge().
5. Повторите эксперимент, но вызовите detach(order) до изменения total. Объясните разницу.
6. Создайте detached Entity закрытием первого EntityManager, измените её и выполните merge() во втором EntityManager. Проверьте contains() для обоих objects.
7. Сравните два обновления: find()+changeTotal() и merge(detached). Напишите, какой вариант вы бы выбрали, если у вас есть только id и новое значение total.
8. Сделайте маленький batch из нескольких OrderEntity. После каждых N объектов вызовите flush()+clear() и объясните, зачем нужен этот порядок.
				
Таблица наблюдений
Эксперимент
find дважды
clear + find
dirty checking
detach + change
merge detached
flush + clear
--
State до | Операция |	State после | SQL / наблюдение | - нужно заполнить для кажого эксперемента


17. Вопросы для самопроверки
    1. Зачем Hibernate нужен Persistence Context, если уже есть EntityManager?
    2. Почему first-level cache связан с identity, а не только с производительностью?
    3. Чем transient/new Entity отличается от detached Entity?
    4. Почему dirty checking работает для managed Entity и не работает для detached?
    5. Когда detach(entity) разумнее, чем clear()?
    6. Почему в обычном коротком Spring transaction detach() чаще всего не нужен?
    7. Что произойдёт, если после merge(detached) продолжить менять исходный detached object?
    8. Почему merge() не следует воспринимать как универсальный update/save?
    9. Чем flush() отличается от commit()?
    10. Почему detach() нельзя использовать как замену rollback()?




				
17. Вопросы для самопроверки
    1. Зачем Hibernate нужен Persistence Context, если уже есть EntityManager?
    2. Почему first-level cache связан с identity, а не только с производительностью?
    3. Чем transient/new Entity отличается от detached Entity?
    4. Почему dirty checking работает для managed Entity и не работает для detached?
    5. Когда detach(entity) разумнее, чем clear()?
    6. Почему в обычном коротком Spring transaction detach() чаще всего не нужен?
    7. Что произойдёт, если после merge(detached) продолжить менять исходный detached object?
    8. Почему merge() не следует воспринимать как универсальный update/save?
    9. Чем flush() отличается от commit()?
    10. Почему detach() нельзя использовать как замену rollback()?
18. Итог урока
	Главный ответ занятия
Transaction и Persistence Context решают разные задачи. Transaction определяет атомарность и финальный исход SQL-изменений: commit или rollback. Persistence Context управляет Entity, их identity и lifecycle, отслеживает изменения и через flush превращает object state в SQL внутри transaction. Несколько состояний Entity нужны, чтобы provider точно знал, отслеживается конкретный object сейчас или нет.
Концепция	Одно предложение, которое нужно запомнить
Persistence Context	Рабочая область, в которой Hibernate управляет Entity.
Managed	Изменения Entity отслеживаются dirty checking.
Detached	Объект существует, но current context больше не синхронизирует его изменения.
detach()	Явно прекращает tracking одного managed instance.
merge()	Копирует state detached/new Entity в managed instance и возвращает его.
First-Level Cache	Одна из функций Persistence Context; не глобальный cache приложения.
flush()	Синхронизирует pending state с БД, но не равен commit.
Что сознательно НЕ вошло в урок 4
Тема	Почему отложена
@ManyToOne / @OneToMany / @OneToOne / @ManyToMany	Relationships требуют отдельного мышления о foreign keys, cardinality и ownership.
cascade / orphanRemoval	Имеют смысл после понимания отношений между Entity.
LAZY / EAGER / Hibernate proxies	Это следующий слой: когда и как загружается object graph.
JpaRepository / Spring Data JPA	Сначала нужно уверенно понимать EntityManager и Persistence Context.
@Transactional	Будет разобран после Entity lifecycle и fetching, чтобы аннотация не стала «магией».
