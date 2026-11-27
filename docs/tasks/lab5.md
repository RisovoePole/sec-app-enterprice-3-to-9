12. Практика: RelationsDemo и наблюдение SQL

## 12.1. Зачем отдельные эксперименты

Как и в уроке 4, полезно запускать по одному эксперименту. Тогда SQL в
консоли легко связать с конкретным изменением связи, а не с десятком
действий одновременно. Для выбора эксперимента можно использовать
параметр app.demo.relationship-experiment.

<table>
<colgroup>
<col style="width: 33%" />
<col style="width: 33%" />
<col style="width: 33%" />
</colgroup>
<thead>
<tr>
<th style="text-align: left;"><strong>Эксперимент</strong></th>
<th style="text-align: left;"><strong>Что делаем</strong></th>
<th style="text-align: left;"><strong>Что наблюдаем в SQL</strong></th>
</tr>
</thead>
<tbody>
<tr>
<td style="text-align: left;">многие-к-одному</td>
<td style="text-align: left;">Меняем order.customer.</td>
<td style="text-align: left;">UPDATE orders SET customer_id = ...</td>
</tr>
<tr>
<td style="text-align: left;">двунаправленная</td>
<td style="text-align: left;">Сравниваем изменение только обратная
сторона и вспомогательный метод.</td>
<td style="text-align: left;">FK контролируется владеющая сторона.</td>
</tr>
<tr>
<td style="text-align: left;">cascade-persist</td>
<td style="text-align: left;">persist(order) с новым OrderItem.</td>
<td style="text-align: left;">INSERT order + INSERT order_item без
отдельного persist(item).</td>
</tr>
<tr>
<td style="text-align: left;">orphan-removal</td>
<td style="text-align: left;">removeItem() у управляемого Order.</td>
<td style="text-align: left;">DELETE FROM order_items ... при
flush.</td>
</tr>
<tr>
<td style="text-align: left;">один-к-одному</td>
<td style="text-align: left;">Добавляем CustomerProfile.</td>
<td style="text-align: left;">INSERT/UPDATE с unique foreign key.</td>
</tr>
<tr>
<td style="text-align: left;">многие-ко-многим</td>
<td style="text-align: left;">Добавляем Course в Student.courses.</td>
<td style="text-align: left;">INSERT в join table.</td>
</tr>
<tr>
<td style="text-align: left;">embeddable</td>
<td style="text-align: left;">Меняем address.city у управляемый
Customer.</td>
<td style="text-align: left;">UPDATE customers ... как изменение state
owner Entity.</td>
</tr>
</tbody>
</table>

## 12.2. Эксперимент 1 — владеющая сторона действительно управляет FK

**Эксперимент — меняем владеющая сторона**

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th>OrderEntity order = em.find(OrderEntity.class, 10L);<br />
CustomerEntity customer = em.find(CustomerEntity.class, 2L);<br />
<br />
order.setCustomer(customer);<br />
<br />
em.flush();</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

Предскажите SQL до запуска. Если ожидается INSERT или UPDATE таблицы
customers, вернитесь к вопросу: в какой таблице реально находится
внешний ключ?

## 12.3. Эксперимент 2 — каскадирование PERSIST

Эксперимент — вызываем persist() только для родительской сущности

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th>OrderEntity order = new OrderEntity(...);<br />
OrderItemEntity item = new OrderItemEntity(...);<br />
<br />
order.addItem(item);<br />
<br />
em.persist(order);<br />
em.flush();</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

Проверка: OrderItem должен перейти в управляемое состояние благодаря
CascadeType.PERSIST или CascadeType.ALL. Сравните em.contains(item) до и
после persist(order).

## 12.4. Эксперимент 3 — orphanRemoval

**Эксперимент — дочерняя сущность удалён из связь**

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th>OrderEntity order = em.find(OrderEntity.class, orderId);<br />
OrderItemEntity item = order.getItems().get(0);<br />
<br />
order.removeItem(item);<br />
<br />
em.flush();</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

В консоли должен появиться DELETE из order\_items. Это отличается от
ситуации, когда дочернюю сущность переносят к другому родителю:
orphanRemoval предназначен для объектов, жизненный цикл которых зависит
от текущего родителя, и не является универсальным способом переноса
сущностей между владельцами.

## 12.5. Эксперимент 4 — таблица связи @ManyToMany

Эксперимент — изменяем владеющую сторону @ManyToMany

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th>StudentEntity student = em.find(StudentEntity.class, 1L);<br />
CourseEntity course = em.find(CourseEntity.class, 10L);<br />
<br />
student.addCourse(course);<br />
<br />
em.flush();</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

Если Student и Course уже существуют, ожидаем INSERT только в
student\_courses. Этот пример показывает, что связь может храниться в
отдельной таблице даже без отдельного Java-класса сущности.
# 15. Вопросы для самопроверки

1\. Почему @ManyToOne обычно хорошо соответствует foreign key в child
table?

2\. Чем один-ко-многим отличается от многие-к-одному, если в БД
физически может быть одна и та же внешний ключ?

3\. Что означает владеющая сторона? Как определить её по отображение?

4\. Что именно должно быть написано в mappedBy: имя колонки или имя
Java-поля?

5\. Почему двунаправленная связь нужно синхронизировать с обеих
Java-сторон?

6\. Какой SQL ожидается, если у управляемого Order поменять customer?

7\. Что делает CascadeType.PERSIST?

8\. Почему CascadeType.ALL разумен для Order → OrderItem, но опасен для
Order → Customer?

9\. Чем orphanRemoval отличается от CascadeType.REMOVE?

10\. Почему Order ↔ Product лучше моделировать через OrderItem, а не
напрямую через @ManyToMany?

11\. Как физически хранится связь @ManyToMany?

12\. Почему @OneToOne обычно требует уникальный внешний ключ?

13\. Чем @Embeddable отличается от @Entity с точки зрения собственного
идентификатора и жизненного цикла?

14\. Почему отображение связи всё равно нужно проверять по
сгенерированному SQL?
