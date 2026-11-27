**Spring Security: Authentication и Authorization**

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th>Цель: добавить аутентификацию на основе серверной сессии и ролевую
авторизацию к существующему Order REST API.</th>
</tr>
</thead>
<tbody>
</tbody>
</table>

# Исходный проект

Используйте копию проекта из предыдущей лабораторной. В приложении уже
должны существовать слои **Controller → Service → Repository**,
CRUD-endpoints для заказов, DTO, Validation и обработка ошибок.

# Задание

**1. Подключите Spring Security.** Добавьте зависимость Spring Security
и создайте класс конфигурации безопасности.

**2. Настройте PasswordEncoder.** Используйте BCrypt. Пароли не должны
храниться в открытом виде.

**3. Создайте двух учебных пользователей.** USER и ADMIN. Для этой
лабораторной допускается InMemoryUserDetailsManager.

**4. Настройте session-based authentication:
SessionCreationPolicy.IF\_REQUIRED + formLogin. После входа клиент
должен получить JSESSIONID; следующие запросы используют эту сессию без
повторной передачи пароля.**

**5. Оставьте CSRF-защиту включённой. Получайте CSRF token через GET
/api/csrf и передавайте его в POST, PUT и DELETE.**

**6. Настройте доступ: GET и POST — USER/ADMIN; PUT и DELETE — только
ADMIN; остальные запросы — denyAll().**

**7. Включите Method Security: @EnableMethodSecurity и минимум один
@PreAuthorize в Service.**

# 8. Проверьте login, session и logout. После logout старый JSESSIONID не должен давать доступ.

<table>
<colgroup>
<col style="width: 56%" />
<col style="width: 21%" />
<col style="width: 21%" />
</colgroup>
<thead>
<tr>
<th><strong>Запрос</strong></th>
<th><strong>USER</strong></th>
<th><strong>ADMIN</strong></th>
</tr>
</thead>
<tbody>
<tr>
<td>GET /api/orders</td>
<td>разрешено</td>
<td>разрешено</td>
</tr>
<tr>
<td>GET /api/orders/{id}</td>
<td>разрешено</td>
<td>разрешено</td>
</tr>
<tr>
<td>POST /api/orders</td>
<td>разрешено</td>
<td>разрешено</td>
</tr>
<tr>
<td>PUT /api/orders/{id}</td>
<td>403</td>
<td>разрешено</td>
</tr>
<tr>
<td>DELETE /api/orders/{id}</td>
<td>403</td>
<td>разрешено</td>
</tr>
</tbody>
</table>

# Минимальный ориентир конфигурации

**Конфигурация должна концептуально содержать:**

> • PasswordEncoder → BCryptPasswordEncoder
>
> • UserDetailsService → USER и ADMIN
>
> • SessionCreationPolicy.IF\_REQUIRED
>
> • formLogin(...)
>
> • CSRF protection + получение CSRF token
>
> • authorizeHttpRequests(...) + @EnableMethodSecurity /
> @PreAuthorize(...)

# Проверка

В REST Client / Postman / curl проверьте:

• защищённый endpoint без сессии → 401;

• login от USER → получен JSESSIONID;

• GET от USER с JSESSIONID → успешный ответ;

• DELETE от USER с JSESSIONID + CSRF token → 403;

• DELETE от ADMIN → успешный ответ; после logout старый JSESSIONID →
401.

# Что предоставить

**1. Рабочий проект. 2. HTTP-файл с проверками. 3. Краткий README: роли,
правила доступа, login/session/logout и различие 401/403.**

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<thead>
<tr>
<th>Ограничение: JWT, Access Token, Refresh Token и OAuth2 не
реализуются. Используется серверная HTTP Session с JSESSIONID.</th>
</tr>
</thead>
<tbody>
</tbody>
</table>
