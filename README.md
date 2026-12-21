# Практическая работа №1 - приложение с типовой архитектурой Jakarta EE

Йа не джавист, йа питонист/котлинист/толкинист, пощадите

**Автор:** Мусаилов Даниэль Рубенович  
ПМИ: 6132-010402D

## Описание

Веб-приложение "Поликлиника" с трёхслойной архитектурой Jakarta EE.
Предметная область: врачи, палаты, пациенты. Реализованы просмотр,
добавление, редактирование и удаление записей (CRUD).

## Стек

- Jakarta EE 10 (Servlet, JSP/JSTL, EJB, Jakarta Persistence)
- Сервер приложений: GlassFish 7
- СУБД: PostgreSQL
- Сборка: Maven, JDK 17

## Архитектура

| Слой | Технология | Файлы |
|---|---|---|
| Данные | JPA-сущности | `src/main/java/ru/daniel/example/polyclinic/model/` |
| Данные | Конфигурация JPA | `src/main/resources/META-INF/persistence.xml` |
| Логика | Stateless EJB | `src/main/java/ru/daniel/example/polyclinic/ejb/PolyclinicService.java` |
| Представление | Servlet + JSP | `src/main/java/ru/daniel/example/polyclinic/web/`, `src/main/webapp/` |

## Структура репозитория

- `sql/schema.sql` - создание и заполнение БД (задание 3)
- `docs/deployment.md` - настройка GlassFish, JDBC и развёртывание (задания 1, 2, 7)
- `docs/screenshots/` - скриншоты работающего приложения

## Быстрый запуск

1. Создать БД и выполнить скрипт:

   ```bash
   createdb -U postgres polyclinic
   psql -U polyclinic_user -d polyclinic -h localhost -f sql/schema.sql
   ```

2. Настроить в GlassFish JDBC-пул `PostgresPool` и ресурс `jdbc/polyclinic`
   (подробно - в [docs/deployment.md](docs/deployment.md)).

3. Собрать и задеплоить:

   ```bash
   mvn clean package
   asadmin deploy --force target/polyclinic.war
   ```

4. Открыть: <http://localhost:8080/polyclinic/doctors>

## Страницы

- `/polyclinic/doctors` - врачи (CRUD)
- `/polyclinic/rooms` - палаты (CRUD)
- `/polyclinic/patients` - пациенты (просмотр, добавление, удаление)

## Соответствие заданию

| № | Требование | Где выполнено |
|---|---|---|
| 1 | Установка и запуск сервера, админская консоль | `docs/deployment.md`, скриншот консоли |
| 2 | Установка СУБД | PostgreSQL, `docs/deployment.md` |
| 3 | Модель ≥2 сущностей + скрипт БД | 3 сущности, `sql/schema.sql` |
| 4 | Слой данных: Java Beans + Entity Persistence | `model/`, `persistence.xml` |
| 5 | Бизнес-слой на сессионных EJB | `PolyclinicService` (`@Stateless`) |
| 6 | Слой представления | Servlet + JSP |
| 7 | Всё вместе работает | `docs/screenshots/`, инструкция деплоя |