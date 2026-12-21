# Развёртывание приложения "Поликлиника"

### Markdown написан с использованием **Qwen 4.0**

Инструкция по установке сервера приложений и СУБД, настройке подключения
к базе данных и развёртыванию приложения (задания 1, 2 и 7 практической работы).

Окружение: Windows (cmd/PowerShell). Для Linux отличия отмечены по тексту.
Развёртывание выполняется через консоль администратора GlassFish или утилиту
`asadmin`, **не из IDE** - согласно требованию задания.

## 1. Необходимые компоненты

| Компонент | Версия | Назначение |
|---|---|---|
| JDK (Eclipse Temurin / OpenJDK) | 17 | Компиляция и работа GlassFish |
| Apache Maven | 3.9+ | Сборка WAR |
| Eclipse GlassFish | 8.0.x | Сервер приложений (Jakarta EE 10) |
| PostgreSQL | 14+ | СУБД |
| PostgreSQL JDBC Driver | 42.7.x | Подключение GlassFish к PostgreSQL |

Проверка установленных инструментов:

```bat
java -version
mvn -version
psql --version
```

## 2. GlassFish: установка и запуск (задание 1)

1. Скачать архив Eclipse GlassFish 8.0.x: <https://glassfish.org/download>
2. Распаковать в путь **без пробелов и кириллицы**, например `C:\glassfish8`.
3. Запустить домен:

   ```bat
   cd C:\glassfish8\bin
   asadmin start-domain domain1
   ```

   На Linux: `./asadmin start-domain domain1`.

4. Проверить:
    - приветственная страница сервера: <http://localhost:8080>
    - консоль администратора: <http://localhost:4848>
      (пользователь `admin`, пароль по умолчанию пустой;
      задать пароль можно командой `asadmin change-admin-password`).

Основные разделы консоли администратора, используемые в работе:

- **Applications** - развёртывание и удаление приложений;
- **Resources → JDBC → JDBC Connection Pools** - пулы соединений с БД;
- **Resources → JDBC → JDBC Resources** - JNDI-имена источников данных;
- **Configurations → server-config** - настройки сервера (порты, JVM и т.д.).

Журнал сервера (первое место, куда смотреть при ошибках):

```text
C:\glassfish8\glassfish\domains\domain1\logs\server.log
```

Остановка сервера:

```bat
asadmin stop-domain domain1
```

## 3. PostgreSQL: установка и создание БД (задание 2)

Установить PostgreSQL с официального сайта, запомнить пароль суперпользователя
`postgres`. Затем создать пользователя и базу данных приложения:

```bat
psql -U postgres -h localhost
```

```psql
CREATE USER polyclinic_user WITH PASSWORD 'secret';  -- учебный пароль
CREATE DATABASE polyclinic OWNER polyclinic_user ENCODING 'UTF8' TEMPLATE template0;
\q
```

`TEMPLATE template0` гарантирует кодировку UTF8 независимо от настроек кластера.
Проверка: `SHOW server_encoding;` должна вернуть `UTF8`.

### 3.1. Создание и заполнение таблиц (задание 3)

Скрипт: [`sql/schema.sql`](../sql/schema.sql).

> **Важно 1 - кодировка.** Файл скрипта сохранён в UTF-8. Windows-версия psql
> по умолчанию берёт клиентскую кодировку из консоли (WIN1251) и падает с
> ошибкой "для символа ... 0x98 ... нет эквивалента в UTF8". Поэтому первая
> строка скрипта - `SET client_encoding TO 'UTF8';`. Дополнительно можно
> задать переменную окружения:
>
> ```bat
> set PGCLIENTENCODING=UTF8          & :: cmd
> ```
> ```powershell
> $env:PGCLIENTENCODING = "UTF8"     # PowerShell
> ```

Запуск:

```bat
psql -U polyclinic_user -d polyclinic -h localhost -f sql/schema.sql
```

Ожидаемый результат: три `CREATE TABLE` и три `INSERT 0 3`.
Скрипт идемпотентен (начинается с `DROP TABLE IF EXISTS`) - можно перезапускать.

Проверка:

```bat
psql -U polyclinic_user -d polyclinic -h localhost -c "SELECT * FROM doctors;"
```

Если кириллица в консоли отображается некорректно - выполнить `chcp 65001`
и повторить; на данные в базе это не влияет.

## 4. JDBC-драйвер PostgreSQL для GlassFish

1. Скачать `postgresql<версия>.jar`: <https://jdbc.postgresql.org/download/>
2. Скопировать jar в каталог:

   ```text
   C:\glassfish8\glassfish\lib\
   ```

3. Перезапустить домен, чтобы сервер увидел драйвер:

   ```bat
   asadmin stop-domain domain1
   asadmin start-domain domain1
   ```

Сам драйвер в репозиторий не включается - это внешняя зависимость сервера.

## 5. Настройка JDBC-пула и JDBC-ресурса

### 5.1. Пул соединений (через консоль администратора)

**Resources → JDBC → JDBC Connection Pools → New**

| Поле | Значение |
|---|---|
| Pool Name | `PostgresPool` |
| Resource Type | `javax.sql.DataSource` |

На следующем шаге:

| Поле | Значение |
|---|---|
| Datasource Classname | `org.postgresql.ds.PGSimpleDataSource` |

Additional Properties:

| Свойство | Значение |
|---|---|
| serverName | `localhost` |
| portNumber | `5432` |
| databaseName | `polyclinic` |
| user | `polyclinic_user` |
| password | `secret` |

Сохранить и нажать **Ping** - должно появиться сообщение об успешном
подключении. Если Ping не проходит - см. раздел 9.

### 5.2. JDBC-ресурс

**Resources → JDBC → JDBC Resources → New**

| Поле | Значение |
|---|---|
| JNDI Name | `jdbc/polyclinic` |
| Pool Name | `PostgresPool` |

Имя `jdbc/polyclinic` должно совпадать с `<jta-data-source>` в файле
`src/main/resources/META-INF/persistence.xml` - так приложение находит базу.

### 5.3. Альтернатива: те же действия через asadmin

```bat
asadmin create-jdbc-connection-pool --restype javax.sql.DataSource --datasourceclassname org.postgresql.ds.PGSimpleDataSource --property "serverName=localhost:portNumber=5432:databaseName=polyclinic:user=polyclinic_user:password=secret" PostgresPool

asadmin ping-connection-pool PostgresPool

asadmin create-jdbc-resource --connectionpoolid PostgresPool jdbc/polyclinic
```

## 6. Сборка приложения

В корне проекта:

```bat
mvn clean package
```

Результат: `target\polyclinic.war` (имя задано `<finalName>` в `pom.xml`).
Каталог `target/` не попадает в систему контроля версий.

## 7. Развёртывание (задание 7)

### Вариант А - консоль администратора

1. Открыть <http://localhost:4848> → **Applications**.
2. Нажать **Deploy**, выбрать *Select Archive File* и указать
   `target\polyclinic.war`.
3. Нажать **OK**. В списке приложений появится `polyclinic`.

### Вариант Б - asadmin

```bat
asadmin deploy --force target\polyclinic.war
```

Повторное развёртывание после изменений:

```bat
mvn clean package
asadmin deploy --force target\polyclinic.war
```

Удаление приложения:

```bat
asadmin undeploy polyclinic
```

## 8. Проверка работоспособности

| Страница | URL |
|---|---|
| Главная (редирект на врачей) | <http://localhost:8080/polyclinic/> |
| Врачи | <http://localhost:8080/polyclinic/doctors> |
| Палаты | <http://localhost:8080/polyclinic/rooms> |
| Пациенты | <http://localhost:8080/polyclinic/patients> |

Сценарии проверки:

1. Списки врачей, палат и пациентов отображают тестовые данные из скрипта.
2. Врач: добавление, редактирование (кнопка "Сохранить" в строке), удаление.
3. Палата: добавление, редактирование, удаление.
4. Пациент: добавление с выбором врача и палаты, удаление.
5. Изменения видны в БД: `SELECT * FROM doctors;` и т.д.

Скриншоты работающего приложения и консоли администратора - в каталоге
[`docs/img/`](img/).

## 9. Типовые ошибки

| Симптом | Причина | Решение |
|---|---|---|
| `для символа ... 0x98 из кодировки WIN1251 нет эквивалента в UTF8` при запуске скрипта | Клиентская кодировка psql на Windows - WIN1251, файл - UTF-8 | `SET client_encoding TO 'UTF8';` в начале скрипта (уже добавлено) или `PGCLIENTENCODING=UTF8` |
| `нарушает ограничение внешнего ключа fk_patients_doctor` | Предыдущий INSERT (doctors) упал из-за кодировки, таблица пуста | Устранить ошибку кодировки и перезапустить скрипт целиком |
| `permission denied for table doctors` в приложении | Таблицы созданы под `postgres`, а приложение ходит под `polyclinic_user` | Пересоздать таблицы скриптом под `polyclinic_user` (раздел 3.1) |
| Ping пула не проходит, `ClassNotFoundException: org.postgresql.ds.PGSimpleDataSource` | Драйвер не в `glassfish\lib` или домен не перезапущен | Раздел 4 |
| Ping не проходит, connection refused | PostgreSQL не запущен / неверные host, порт, пароль | Проверить службу PostgreSQL и свойства пула |
| HTTP 404 на страницах | Неверный контекстный путь | Путь = имя WAR: `/polyclinic/...`; проверить Applications в админке |
| В логе `Persistence unit not found` | Имя unit не совпадает | В `persistence.xml` и `@PersistenceContext` должно быть `polyclinicPU` |
| В логе ошибка про `jdbc/polyclinic` | Не создан JDBC-ресурс | Раздел 5.2 |
| Вместо русского текста `????` в браузере | Кодировка запросов/страниц | `EncodingFilter` + `charset=UTF-8` в JSP (уже в коде); проверить кодировку БД |
| Порт 8080/4848 занят | Другое приложение | Освободить порт или сменить порты домена |

## 10. Примечание о паролях

Пароль `secret` - демонстрационный, используется только в учебном стенде.
Реальные пароли в репозитории не хранятся.