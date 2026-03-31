# ShoeRecommender

Веб-приложение на Java для интеллектуального подбора обуви с рекомендательной моделью на основе content-based фильтрации.

Дипломный проект (ВКР) по специальности 09.02.07 «Информационные системы и программирование», АНО ПО «ИТ ХАБ».

## Стек технологий

| Технология | Версия | Назначение |
|---|---|---|
| Java | 17 | Язык программирования |
| Spring Boot | 3.4.x | Фреймворк |
| Spring Security | 6.x | Аутентификация и авторизация |
| Spring Data JPA | 3.x | Работа с базой данных |
| PostgreSQL | 15+ | СУБД |
| Thymeleaf | 3.x | Шаблонизатор (серверный рендеринг) |
| Hibernate Validator | 8.x | Валидация данных |
| Lombok | — | Генерация boilerplate-кода |
| Maven | 3.9+ | Сборка проекта |
| JUnit 5 | 5.x | Тестирование |
| Bootstrap | 5.3 | CSS-фреймворк (CDN) |

## Функциональность

- **Каталог обуви** — фильтрация по категории, бренду, полу, сезону
- **Рекомендательная модель** — content-based фильтрация (косинусное сходство профиля пользователя и характеристик обуви)
- **Аутентификация** — регистрация, вход, BCrypt-хэширование, роли USER/ADMIN
- **Личный кабинет** — профиль, история просмотров, избранное
- **Оценки и отзывы** — рейтинг 1-5 звёзд с комментариями
- **Панель администратора** — CRUD обуви, управление пользователями, аналитический дашборд
- **Обработка ошибок** — кастомные страницы 403, 404, глобальный обработчик

## Требования

- **JDK 17** или выше
- **PostgreSQL 15** или выше
- **Maven 3.9** или выше

## Инструкция по запуску

### 1. Установить PostgreSQL

Скачать и установить с [postgresql.org](https://www.postgresql.org/download/).

### 2. Создать базу данных

```sql
CREATE DATABASE shoe_recommender;
```

### 3. Настроить подключение

Отредактировать файл `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/shoe_recommender
spring.datasource.username=postgres
spring.datasource.password=ваш_пароль
```

### 4. Запустить приложение

```bash
cd shoe-recommender
mvn spring-boot:run
```

Приложение будет доступно по адресу: **http://localhost:8080**

### 5. Тестовые учётные записи

| Роль | Email | Пароль |
|---|---|---|
| Администратор | admin@shoe.ru | admin123 |
| Пользователь | user@shoe.ru | user1234 |

### 6. Запуск тестов

```bash
mvn test
```

## Структура проекта

```
shoe-recommender/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/ru/ithub/shoerecommender/
    │   │   ├── Application.java
    │   │   ├── config/          — конфигурация (Security)
    │   │   ├── controller/      — контроллеры (Web, Shoe, Admin, ...)
    │   │   ├── service/         — бизнес-логика
    │   │   ├── repository/      — доступ к данным (JPA)
    │   │   ├── model/           — JPA-сущности
    │   │   ├── enums/           — перечисления
    │   │   └── init/            — инициализация данных
    │   └── resources/
    │       ├── application.properties
    │       ├── static/          — CSS, JS, изображения
    │       └── templates/       — Thymeleaf шаблоны
    └── test/                    — JUnit 5 тесты
```

