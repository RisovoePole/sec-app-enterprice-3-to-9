set shell := ["bash", "-cu"]

# Список команд
default:
    @just --list

# ── Docker / DB ───────────────────────────────────────────────────────────────

# Поднять PostgreSQL (Docker Compose)
db-up:
    docker compose up -d

# Остановить PostgreSQL (данные сохраняются в volume)
db-down:
    docker compose down

# Остановить PostgreSQL и удалить volume (полный сброс данных)
db-reset:
    docker compose down -v

# Статус контейнеров
db-ps:
    docker compose ps

# Открыть psql в контейнере
db-psql:
    docker exec -it support_lab_pg psql -U support -d supportdb

# ── Сборка / тесты ────────────────────────────────────────────────────────────

# Собрать проект и прогнать тесты
build:
    ./gradlew :app:build

# Только тесты
test:
    ./gradlew :app:test --rerun-tasks

# Собрать исполняемый boot JAR
jar:
    ./gradlew :app:clean :app:bootJar

# Полная очистка и пересборка
rebuild:
    ./gradlew clean build

# Очистка build/
clean:
    ./gradlew clean

# ── Lab 3: JDBC / JPA / DataSource ────────────────────────────────────────────

# Lab 3 — JDBC профиль (JdbcTemplate, ручной SQL mapping)
lab3-jdbc:
    ./gradlew :app:bootRun --args='--spring.profiles.active=jdbc'

# Lab 3 — JPA профиль (EntityManager/Hibernate)
lab3-jpa:
    ./gradlew :app:bootRun --args='--spring.profiles.active=jpa'

# Lab 3 — проверка подключения к БД (DataSource/HikariCP)
lab3-db-check:
    ./gradlew :app:bootRun --args='--spring.profiles.active=jdbc-check'

# ── Lab 4: Persistence Context / Entity lifecycle ─────────────────────────────

# Lab 4 — эксперименты с lifecycle EntityManager/Persistence Context
lab4:
    ./gradlew :app:bootRun --args='--spring.profiles.active=lab4'

# ── Lab 5: JPA relationships ──────────────────────────────────────────────────

# Lab 5 — эксперименты со связями JPA (owning side, cascade, orphanRemoval, etc.)
lab5:
    ./gradlew :app:bootRun --args='--spring.profiles.active=lab5'

# ── Lab 6: Domain model / Services / ConsoleRunner ────────────────────────────

# Lab 6 — ConsoleRunner сценарии варианта 06 (Support Ticket System)
lab6:
    ./gradlew :app:bootRun --args='--spring.profiles.active=lab6'

# ── Lab 7-9: REST API / Validation / Security ─────────────────────────────────

# Lab 7-9 — запустить REST API (web профиль)
web:
    ./gradlew :app:bootRun --args='--spring.profiles.active=web'

# Alias для REST API
run: web

# Быстрый запуск REST API с менее шумным выводом Gradle
start:
    ./gradlew :app:bootRun --args='--spring.profiles.active=web' --quiet

# ── Зависимости ───────────────────────────────────────────────────────────────

# Дерево зависимостей compile classpath
deps-compile:
    ./gradlew :app:dependencies --configuration compileClasspath

# Дерево зависимостей runtime classpath
deps-runtime:
    ./gradlew :app:dependencies --configuration runtimeClasspath

# Дерево тестовых зависимостей
deps-test:
    ./gradlew :app:dependencies --configuration testCompileClasspath

# Поиск зависимости: just deps-find spring-security
deps-find target:
    ./gradlew :app:dependencyInsight --dependency {{ target }} --configuration compileClasspath

# ── Утилиты ───────────────────────────────────────────────────────────────────

# Показать полезные URL/учётки после запуска web
info:
    @echo "App:      http://localhost:8080"
    @echo "CSRF:     GET  http://localhost:8080/api/csrf"
    @echo "Login:    POST http://localhost:8080/login (form: username/password)"
    @echo "Users:    user/user123 (USER), admin/admin123 (ADMIN)"
    @echo "API:      http/api.http"
    @echo "Reports:  docs/reports/lab3.md ... lab9.md"
