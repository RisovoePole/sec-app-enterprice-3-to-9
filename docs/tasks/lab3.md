
Цель практики — не скопировать готовый код, а несколько раз предсказать, что именно должно произойти на следующем слое.
    1. Запустите PostgreSQL через docker compose up -d и подтвердите состояние через docker compose ps.
    2. Через psql создайте таблицу orders и выполните ручные INSERT + SELECT без Java.
    3. Добавьте starter-jdbc и PostgreSQL driver. Проверьте dependency:tree.
    4. Добавьте spring.datasource.* и запустите DatabaseConnectionCheck.
    5. Реализуйте JdbcOrderRepository: сначала save(), затем findById().
    6. Включите profile jdbc, запустите OrderDemoRunner и проверьте строку через psql.
    7. Покажите в коде точную строку, где происходит ResultSet → Order mapping.
    8. Добавьте starter-data-jpa и настройки Hibernate validate/show-sql.
    9. Создайте OrderEntity, не меняя таблицу PostgreSQL.
    10. Реализуйте JpaOrderRepository через EntityManagerFactory/EntityManager.
    11. Удалите demo-row, включите profile jpa и повторите запуск.
    12. Сравните SQL, который вы писали в JdbcOrderRepository, с SQL, который печатает Hibernate.
    13. Нарисуйте цепочку save(order) → ... → PostgreSQL и подпишите каждый слой.
12.1. Контрольный эксперимент: сломать mapping специально
Измените @Table(name = "orders") на @Table(name = "orders_wrong") и запустите приложение с ddl-auto=validate. Зафиксируйте ошибку, затем верните правильное имя.
Этот эксперимент показывает, что Hibernate не хранит таблицу внутри Java-класса: он пытается связать entity metadata с реальной schema PostgreSQL.
12.2. Контрольный эксперимент: увидеть persistence после перезапуска
После успешного сохранения остановите Spring Boot-приложение, но не удаляйте Docker volume. Затем выполните SELECT через psql. Строка должна остаться. После этого выполните docker compose down и снова поднимите container — данные также должны остаться. Только down -v должен удалить volume.


Что нужно уметь объяснить без кода
    • почему PostgreSQL server и PostgreSQL JDBC Driver — разные вещи;
    • как dependency в pom.xml приводит к driver в classpath;
    • зачем Spring Boot создаёт DataSource и почему там появляется HikariCP;
    • как PreparedStatement превращает параметры Java в параметры SQL;
    • где JDBC требует ручного mapping;
    • зачем появился ORM;
    • чем Jakarta Persistence отличается от Hibernate;
    • какой путь проходит entity до PostgreSQL.
