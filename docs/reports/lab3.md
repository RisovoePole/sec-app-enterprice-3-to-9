# Лабораторная работа №3 — JDBC, DataSource, JPA/Hibernate

**Студент:** Анисимов Виктор, IA2403  
**Проект:** `lab3-9` (единый проект, развитие по лабораторным 3-9)

## Цель

Понять путь данных от Java-кода до PostgreSQL: ручной SQL через JDBC, затем отображение через JPA/Hibernate, и роль Spring Boot в создании `DataSource`.

## Что было сделано

### 1. PostgreSQL через Docker Compose

Я поднял PostgreSQL в Docker Compose на порту `55432`, чтобы не конфликтовать с уже запущенными контейнерами на машине.

```bash
docker compose up -d
docker compose ps
```

Результат: контейнер `support_lab_pg` в статусе `Up`, порт `0.0.0.0:55432->5432/tcp`.

### 2. Ручная таблица и проверка через psql

Создал таблицу `orders` и выполнил ручной INSERT/SELECT без Java:

```sql
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY,
    customer_email VARCHAR(255) NOT NULL,
    product VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    total NUMERIC(12,2) NOT NULL,
    status VARCHAR(50) NOT NULL
);

INSERT INTO orders(id,customer_email,product,quantity,total,status)
VALUES (201,'student@example.com','Support Plan',1,99.00,'NEW')
ON CONFLICT (id) DO NOTHING;

SELECT * FROM orders;
```

Через `docker exec ... psql` получил строку `id=201, student@example.com, Support Plan, 1, 99.00, NEW`. Это подтвердило, что БД работает до подключения Java.

### 3. Зависимости JDBC/JPA и dependency tree

В `app/build.gradle.kts` подключены:

- `spring-boot-starter-web` (для дальнейших лаб, также включает инфраструктуру Spring)
- `spring-boot-starter-data-jpa` — включает JDBC, HikariCP, Hibernate, Jakarta Persistence API
- `spring-boot-starter-validation`, `spring-boot-starter-security` — для следующих лабораторных
- `org.postgresql:postgresql` — JDBC driver

Проверка дерева зависимостей:

```bash
./gradlew :app:dependencies --configuration runtimeClasspath
```

По дереву видно: `spring-boot-starter-data-jpa` тянет `spring-boot-starter-jdbc`, `HikariCP`, `hibernate-core`, `spring-data-jpa`, а драйвер PostgreSQL присутствует как runtime dependency.

### 4. DataSource и DatabaseConnectionCheck

В `application.properties` настроены `spring.datasource.*`. Класс `DatabaseConnectionCheck` (профиль `jdbc-check`) получает `DataSource` через constructor injection и печатает URL и класс DataSource. Spring Boot автоматически создаёт пул соединений HikariCP, если находит datasource settings и driver в classpath.

### 5. JdbcOrderRepository

Реализовал `JdbcOrderRepository` с `JdbcTemplate`.

- `save()` использует `INSERT ... ON CONFLICT (id) DO UPDATE` — параметризованный SQL через `PreparedStatement` внутри `JdbcTemplate`.
- `findById()` выполняет `SELECT ... WHERE id = ?` и маппит `ResultSet` в Java record `Order`.

Точная строка, где происходит `ResultSet -> Order` mapping, находится в `RowMapper`:

```java
return new Order(
    rs.getLong("id"),
    rs.getString("customer_email"),
    rs.getString("product"),
    rs.getInt("quantity"),
    rs.getBigDecimal("total"),
    rs.getString("status")
);
```

### 6. JPA Entity и JpaOrderRepository

Создал `OrderEntity` с `@Entity`, `@Table(name="orders")`, `@Id`, `@Column(...)`. Таблицу PostgreSQL не менял — маппинг соответствует существующей schema.

`JpaOrderRepository` реализован через `EntityManagerFactory/EntityManager` (по заданию, до Spring Data JPA repository abstraction). `save()` открывает транзакцию, делает `find/persist`, commit/rollback. `findById()` читает entity и преобразует в domain record.

### 7. Профили jdbc/jpa

- `jdbc` — включает `JdbcOrderRepository` и `OrderDemoRunner`.
- `jpa` — включает `JpaOrderRepository` и `OrderDemoRunner`.
- `app.demo.enabled=true` управляет запуском demo runner.

`OrderDemoRunner` сохраняет/читает order id=201 и печатает, какой repository используется. Это позволяет сравнить один и тот же сценарий на разных слоях доступа к данным.

### 8. Сравнение SQL

В JDBC SQL пишу я сам: `INSERT ...`, `SELECT ... WHERE id=?`. В Hibernate/JPA SQL генерирует провайдер на основе операций над EntityManager/Entity. При `spring.jpa.show-sql=true` и `format_sql=true` видно сгенерированные запросы Hibernate в логах.

### 9. Контрольный эксперимент: сломать mapping

Если изменить `@Table(name = "orders")` на `@Table(name = "orders_wrong")` и запустить с `ddl-auto=validate`, Hibernate при старте сверяет metadata entity с реальной схемой БД и падает с ошибкой валидации schema (таблица/маппинг не совпадает). Это показывает, что entity metadata — описание соответствия Java-объекта и БД, а не сама таблица.

### 10. Контрольный эксперимент: persistence после перезапуска

Данные в PostgreSQL хранятся в Docker volume `pgdata_lab3_9`. После остановки Spring Boot приложения строка остаётся в БД; после `docker compose down` и повторного `up` volume сохраняется, поэтому данные тоже остаются. Удаление данных произойдёт только при `docker compose down -v`.

## Цепочка save(order) → PostgreSQL

```text
Order (Java record/object)
  -> OrderRepository.save(order)
  -> JdbcTemplate/JPA EntityManager
  -> JDBC PreparedStatement / Hibernate SQL generation
  -> PostgreSQL JDBC Driver
  -> TCP connection to PostgreSQL server (DataSource/HikariCP)
  -> PostgreSQL parses/plans/executes SQL
  -> row written to table / WAL / disk via volume
```

## Что я могу объяснить без кода

- **PostgreSQL server vs JDBC Driver**: сервер — отдельный процесс/СУБД, который хранит данные и выполняет SQL; драйвер — Java-библиотека, реализующая JDBC-протокол общения клиента с сервером.
- **Dependency -> classpath**: dependency в build-файле скачивается Gradle/Maven в кэш и попадает в classpath при компиляции/запуске; Spring Boot auto-config видит классы driver/DataSource.
- **DataSource/HikariCP**: `DataSource` — фабрика соединений с БД; Spring Boot создаёт HikariCP pool автоматически, чтобы переиспользовать соединения и не открывать дорогое соединение на каждый запрос.
- **PreparedStatement**: Java-параметры передаются отдельно от SQL-текста, драйвер сериализует их в протокол PostgreSQL; это безопаснее и удобнее, чем конкатенация строк.
- **Ручной mapping в JDBC**: я сам читаю `ResultSet` и создаю объект; в ORM маппинг описывается metadata/аннотациями.
- **Зачем ORM**: уменьшает boilerplate CRUD/mapping, управляет lifecycle entity, отслеживает изменения, генерирует SQL.
- **Jakarta Persistence vs Hibernate**: Jakarta Persistence — спецификация/API; Hibernate — реализация/provider.
- **Путь entity до PostgreSQL**: entity попадает в EntityManager/Persistence Context, при flush/commit Hibernate генерирует SQL, отправляет его через JDBC driver в PostgreSQL.
