# Лабораторная работа №5 — JPA Relationships

**Студент:** Анисимов Виктор, IA2403

## Цель

Понять, как JPA отображает связи между сущностями: owning side, bidirectional sync, cascade, orphanRemoval, one-to-one, many-to-many, embeddable.

## Модель экспериментов

Для изолированных экспериментов созданы demo-entities в пакете `lab5`: `CustomerDemo`, `OrderDemo`, `OrderItemDemo`, `CustomerProfileDemo`, `StudentDemo`, `CourseDemo`, `Address` (`@Embeddable`).

## Эксперименты

| Эксперимент | Действие | Ожидаемый SQL/наблюдение |
|---|---|---|
| Many-to-one owning side | `order.setCustomer(customer2)` | UPDATE `lab5_orders SET customer_id=?` — FK в таблице orders, owning side = `OrderDemo.customer` |
| Bidirectional inverse vs helper | добавить order только в `customer.orders` | FK не меняется, т.к. inverse side (`mappedBy`) не управляет FK; при `order.setCustomer` FK обновится |
| Cascade persist | `persist(order)` с новым `OrderItemDemo` | INSERT order и INSERT order_item; item становится managed благодаря `CascadeType.PERSIST/ALL` |
| orphanRemoval | `order.removeItem(item)` на managed order + flush | DELETE из `lab5_order_items`; ребёнок удаляется, потому что жизненный цикл зависит от aggregate root |
| One-to-one | `CustomerProfileDemo` с unique FK `customer_id` | INSERT profile с FK; уникальность обеспечивает 1:1 |
| Many-to-many | `student.addCourse(course)` | INSERT в join table `lab5_student_courses`; сами Student/Course уже существуют |
| Embeddable | изменить `address.city` у managed Customer | UPDATE `lab5_customers`; embeddable не сущность, у него нет своего id, он часть owner entity |

## Выводы

- FK физически хранится на owning side. Для `@ManyToOne` это обычно колонка в child table.
- `mappedBy` указывает на Java-поле owning side, а не на колонку.
- Bidirectional связь нужно синхронизировать helper methods, иначе объектная модель и БД расходятся.
- `CascadeType.PERSIST` удобен для композиции Order->OrderItem, но опасен для независимых справочников вроде Customer.
- `orphanRemoval` удаляет ребёнка при удалении из коллекции родителя; это не то же самое, что перенос к другому владельцу.
- `@ManyToMany` хранится через join table; для Order-Product обычно лучше явная сущность OrderItem.
- `@Embeddable` — value object без собственного lifecycle/id.
