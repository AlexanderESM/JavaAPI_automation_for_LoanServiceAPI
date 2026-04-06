# Loan Service API — Фреймворк автоматизации тестирования

Продакшн-стиль фреймворк для автоматизации API-тестирования Loan Service REST API.

## Технологический стек

| Компонент              | Технология                |
|------------------------|---------------------------|
| Язык                   | Java 17                   |
| Сборка                 | Maven                     |
| Тестовый фреймворк     | JUnit 5                   |
| HTTP-клиент            | Rest Assured 5.4          |
| Асинхронное тестирование | Awaitility               |
| Сериализация           | Jackson 2.16              |
| Отчётность             | Allure 2.25               |
| Конфигурация           | Owner (aeonbits)          |
| Генерация кода         | Lombok                    |
| Логирование            | SLF4J + Logback           |
| Контрактное тестирование | JSON Schema Validator    |

## Архитектура

### Слои фреймворка

```
Тесты (14 классов, 97 тестов)
  ↓ используют
Шаги (3 класса — составные бизнес-операции)
  ↓ используют
API-клиенты (3 класса — типизированный HTTP-слой)
  ↓ наследуют
BaseApiClient (общая спецификация + retry)
  ↓ использует
RestAssuredConfig → EnvironmentConfig → property-файлы
```

### Структура проекта

```
src/test/java/com/example/loan/
├── base/                # BaseTest, BaseApiClient — общая настройка и retry
├── clients/             # API-клиенты (Auth, Loan, Manager) — типизированный HTTP-слой
├── config/              # Конфигурация окружения, RestAssured спецификации
├── dto/
│   ├── request/         # DTO запросов (Register, Login, LoanApplication, ManagerDecision)
│   └── response/        # DTO ответов (Login, Register, LoanApplication, Decision, Error, StatusUpdate)
├── assertions/          # Переиспользуемые доменные ассерты (Auth, Error, Loan, Page, Contract)
├── data/                # Фабрика тестовых данных, шаблоны, генераторы пользователей
├── utils/               # TokenProvider, WaitUtils, RetryUtils, IdGenerator, JwtTestUtils
├── validation/          # Контрактная валидация OpenAPI (OpenApiValidator)
├── steps/               # Бизнес-шаги (Auth, Client, Manager)
├── tests/
│   ├── auth/            # Аутентификация и регистрация (10 тестов)
│   ├── client/          # Клиентские операции с заявками (4 теста)
│   ├── manager/         # Решения менеджера, выдача, фильтрация (7 тестов)
│   ├── async/           # Асинхронная обработка и polling (7 тестов)
│   ├── decision/        # История решений (5 тестов)
│   ├── pagination/      # Пагинация и сортировка (8 тестов)
│   ├── boundary/        # Граничные значения (9 тестов)
│   ├── negative/        # Негативные сценарии, валидация, бизнес-правила (21 тест)
│   ├── security/        # JWT-валидация, токен-рефреш (9 тестов)
│   ├── concurrency/     # Параллельные запросы (3 теста)
│   ├── contract/        # Контрактная валидация OpenAPI (9 тестов)
│   └── regression/      # E2E регрессионные сценарии (5 тестов)
└── listeners/           # Allure RestAssured фильтр

src/test/resources/
├── schemas/             # JSON-схемы из OpenAPI спецификации (7 файлов)
├── openapi.json         # Полная OpenAPI спецификация
├── junit-platform.properties  # Параллельное выполнение тестов
├── env-local.properties       # Конфигурация для локальной разработки
├── env-docker.properties      # Конфигурация для Docker
├── env-test.properties        # Конфигурация для CI/CD
├── allure.properties
└── logback-test.xml
```

## Запуск тестов

### Все тесты
```bash
mvn clean test
```

### По тегу (JUnit 5 теги)
```bash
mvn clean test -Dtest.groups=smoke
mvn clean test -Dtest.groups=regression
mvn clean test -Dtest.groups=security
mvn clean test -Dtest.groups=negative
mvn clean test -Dtest.groups=async
mvn clean test -Dtest.groups=boundary
mvn clean test -Dtest.groups=contract
mvn clean test -Dtest.groups=concurrency
```

### По Maven-профилю
```bash
mvn clean test -Psmoke
mvn clean test -Pregression
mvn clean test -Psecurity
```

### Конкретный тестовый класс
```bash
mvn clean test -Dtest=AuthTests
mvn clean test -Dtest=NegativeTests
mvn clean test -Dtest=BoundaryTests
mvn clean test -Dtest=ContractTests
mvn clean test -Dtest=ConcurrencyTests
mvn clean test -Dtest=TokenRefreshTests
```

### Несколько тегов (OR-логика)
```bash
mvn clean test -Dtest.groups="smoke | security"
```

## Конфигурация окружения

Файлы конфигурации в `src/test/resources/`:

| Файл                     | Окружение         |
|--------------------------|-------------------|
| `env-local.properties`   | Локальная разработка |
| `env-docker.properties`  | Docker            |
| `env-test.properties`    | CI/CD             |

Выбор окружения:
```bash
mvn clean test -Denv=local
mvn clean test -Denv=docker
mvn clean test -Denv=test
```

Переопределение base URL:
```bash
mvn clean test -Dbase.url=http://custom-host:9090
```

### Параметры конфигурации

| Параметр                    | По умолчанию              | Описание                          |
|-----------------------------|---------------------------|-----------------------------------|
| `base.url`                  | `http://localhost:8080`   | Базовый URL API                   |
| `manager.username`          | `manager`                 | Логин менеджера                   |
| `manager.password`          | `manager123`              | Пароль менеджера                  |
| `async.timeout.seconds`     | `30`                      | Таймаут ожидания async-обработки  |
| `async.poll.interval.millis`| `500`                     | Интервал polling                  |
| `openapi.validation.enabled`| `true`                    | Включить контрактную валидацию    |
| `retry.max.attempts`        | `3`                       | Макс. попыток retry               |
| `retry.delay.millis`        | `1000`                    | Задержка между retry (мс)         |

## Группы тестов

| Тег            | Описание                                                  | Кол-во |
|----------------|-----------------------------------------------------------|--------|
| `smoke`        | Основные happy-path тесты (регистрация, логин, создание)  | 4      |
| `regression`   | Полное регрессионное покрытие                             | 60+    |
| `auth`         | Аутентификация и регистрация                              | 10     |
| `async`        | Асинхронная обработка и polling                           | 7      |
| `negative`     | Валидация, ошибки авторизации, бизнес-правила             | 21     |
| `security`     | JWT-валидация, авторизация, токен-рефреш                  | 12     |
| `boundary`     | Точные граничные значения                                 | 9      |
| `contract`     | Контрактная валидация OpenAPI-схем                        | 9      |
| `concurrency`  | Параллельные запросы и потокобезопасность                  | 3      |

## Слой надёжности (Reliability Layer)

### Retry (повторные попытки)

Все типизированные методы API-клиентов обёрнуты в `withRetry()`:

```
AuthApiClient.register()       → withRetry()
AuthApiClient.login()          → withRetry()
LoanApplicationApiClient.*()   → withRetry() (5 методов)
ManagerApiClient.makeDecision() → withRetry()
ManagerApiClient.issueLoan()   → withRetry()
```

Retry срабатывает **только** при инфраструктурных ошибках:
- `Connection refused`
- `Connection reset`
- `Read timed out`

**Не** повторяются: HTTP 4xx/5xx, ошибки ассертов, бизнес-ошибки.

Конфигурация через `retry.max.attempts` и `retry.delay.millis`.

### Управление токенами (TokenProvider)

- **TTL-кэш**: токены кэшируются на 20 минут, автоматически обновляются при истечении
- **Потокобезопасность**: `ConcurrentHashMap.compute()` — атомарная операция, только один поток аутентифицируется для каждого пользователя
- **Принудительное обновление**: `refreshToken(username)` — для явного обновления токена
- **Проактивный подход**: TTL-обновление предотвращает 401 до того, как токен истечёт

### Параллельное выполнение

Конфигурация в `junit-platform.properties`:

```properties
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=same_thread
junit.jupiter.execution.parallel.mode.classes.default=concurrent
junit.jupiter.execution.parallel.config.fixed.parallelism=4
```

- Тестовые **классы** выполняются параллельно (до 4 одновременно)
- **Методы** внутри класса — последовательно
- Каждый тест создаёт собственного пользователя → полная изоляция данных

## Асинхронный поток обработки

Loan Service обрабатывает заявки асинхронно:

```
NEW → IN_PROGRESS → APPROVED / REJECTED / MANUAL_REVIEW
```

Для ручного рассмотрения:
```
MANUAL_REVIEW → (Решение менеджера) → APPROVED / REJECTED → ISSUED
```

`WaitUtils` инкапсулирует всю логику polling через Awaitility:
- `waitForFinalStatus(id, token)` — ожидание терминального статуса
- `waitForDecision(id, token)` — ожидание появления решения

Таймауты и интервалы настраиваются через конфигурацию окружения.

## Контрактное тестирование (OpenAPI)

Фреймворк валидирует ответы API против JSON-схем, извлечённых из OpenAPI спецификации.

### Что валидируется
- Структура тела ответа соответствует схеме из OpenAPI
- Обязательные поля присутствуют
- Типы полей корректны (string, integer, number, boolean, array)
- Nullable-поля обрабатываются правильно

### Схемы

| Файл схемы                         | Ответ API                    |
|-------------------------------------|------------------------------|
| `loan-application-response.json`    | Заявка на кредит             |
| `loan-decision-response.json`       | Решение по заявке            |
| `status-update-response.json`       | Обновление статуса           |
| `user-response.json`                | Регистрация пользователя     |
| `login-response.json`               | Логин (JWT-токен)            |
| `error-response.json`               | Ошибки (400/401/404/409)     |
| `page-response.json`                | Пагинированные списки        |

### Включение/отключение
```bash
mvn clean test -Dopenapi.validation.enabled=false
```

### Обновление схем
```bash
curl http://localhost:8080/v3/api-docs -o src/test/resources/openapi.json
```

## Тесты конкурентности

3 теста проверяют поведение API при параллельных запросах:

| Тест                                | Что проверяет                                    |
|-------------------------------------|--------------------------------------------------|
| `shouldCreateApplicationsConcurrently` | 5 параллельных POST → все получают уникальные ID |
| `shouldReadApplicationConcurrently`    | 5 параллельных GET → данные консистентны         |
| `shouldRegisterUsersConcurrently`      | 5 параллельных регистраций → уникальные user ID  |

Реализация: `ExecutorService.newFixedThreadPool(5)` + `Future<T>`.

## Allure-отчёты

```bash
mvn allure:serve        # Открыть в браузере
mvn allure:report       # Сгенерировать в target/site/allure-maven-plugin/
```

### Возможности отчётов
- Иерархия `@Epic` / `@Feature` / `@Story`
- `@DisplayName` для читаемых имён тестов
- `@Tag` для группировки
- Вложения request/response через кастомный фильтр
- Шаги через `@Step` аннотации

## CI/CD

GitHub Actions workflow: `.github/workflows/api-tests.yml`

- Триггеры: push в `main`/`develop`, pull requests
- Ручной запуск с выбором окружения и группы тестов
- Allure-отчёт загружается как артефакт
- Surefire-отчёты сохраняются

### Пример ручного запуска
```bash
# В GitHub Actions → Actions → Loan API Tests → Run workflow
# Environment: test
# Test groups: smoke
```

## Ключевые проектные решения

| Решение                        | Обоснование                                                              |
|--------------------------------|--------------------------------------------------------------------------|
| Owner для конфигурации         | Типобезопасность, каскадные источники (system props → env vars → файлы)  |
| Raw + typed методы клиентов    | `createApplicationRaw()` для негативных тестов, `createApplication()` для happy path |
| Слой шагов (Steps)             | Уменьшает дублирование, инкапсулирует многошаговые бизнес-потоки         |
| Централизованный WaitUtils     | Единое место для async-логики, настраиваемые таймауты                    |
| Уникальные пользователи        | `IdGenerator` предотвращает коллизии при параллельном/повторном запуске   |
| Классы ассертов                | Явные, переиспользуемые, читаемые — лучше inline-ассертов                |
| TTL-кэш токенов                | Проактивное обновление предотвращает 401 до истечения токена              |
| Retry только для infra-ошибок  | Не маскирует реальные баги, защищает от нестабильности сети               |
| Параллельное выполнение классов | Ускорение прогона при сохранении изоляции данных                         |
| Assumptions.assumeTrue         | Предотвращает ложные срабатывания при недетерминированных условиях        |

## Статистика

| Метрика                  | Значение |
|--------------------------|----------|
| Java-файлов              | 50       |
| Тестовых классов         | 14       |
| Тестов                   | 97       |
| Классов ассертов         | 5 (38 методов) |
| API-клиентов             | 3        |
| Шаблонов тестовых данных | 12       |
| JSON-схем                | 7        |
| Конфигураций окружений   | 3        |
