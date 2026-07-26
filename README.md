# Pipeline Manager

REST-сервис на Java + Spring Boot для управления графами пайплайнов: хранение узлов и направленных зависимостей, проверка отсутствия циклов и вычисление топологического порядка выполнения.

## Требования

- **Docker** и **Docker Compose** — основной способ запуска
- Для локальной разработки без контейнера приложения: Java 21, Maven 3.9+

## Конфигурация

Скопируйте шаблон и при необходимости измените значения:

```bash
cp .env.example .env
```

Docker Compose автоматически подхватывает `.env` из корня проекта. При локальном `./mvnw spring-boot:run` тот же файл загружается через `spring.config.import`.

| Переменная | Описание | По умолчанию |
|------------|----------|--------------|
| `POSTGRES_DB` | Имя базы данных | `pipeline_manager` |
| `POSTGRES_USER` | Пользователь PostgreSQL | `postgres` |
| `POSTGRES_PASSWORD` | Пароль PostgreSQL | `postgres` |
| `POSTGRES_HOST` | Хост БД для локального запуска | `localhost` |
| `POSTGRES_PORT` | Порт PostgreSQL на хосте | `5433` |
| `APP_PORT` | Порт приложения на хосте (Docker) | `8080` |
| `SERVER_PORT` | Порт Spring Boot | `8080` |

Файл `.env` не коммитится в git — в репозитории лежит только `.env.example`.

## Запуск через Docker Compose

Поднимает PostgreSQL и приложение одной командой, первый запуск:

```bash
docker compose up --build
```

В фоне:

```bash
docker compose up --build -d
```

После старта сервис доступен на `http://localhost:8080`, PostgreSQL — из системы на порту `5433`.

Swagger UI: `http://localhost:8080/swagger-ui.html`  

Последующие запуски:

```bash
docker compose up
```

Остановить:

```bash
docker compose down
```

### Что происходит при запуске

1. Собирается Docker-образ приложения из `Dockerfile` (multi-stage: Maven → JRE 21).
2. Запускается PostgreSQL и ожидается его готовность (`healthcheck`).
3. Запускается контейнер `app`, который подключается к БД по адресу `postgres:5432`.

Переменные окружения для приложения и PostgreSQL задаются в `.env`.

## Локальная разработка

Если нужно запускать приложение на хосте, а не в контейнере:

```bash
cp .env.example .env   # если ещё не создан
docker compose up -d postgres
./mvnw spring-boot:run
```

Приложение подключится к PostgreSQL по `POSTGRES_HOST` и `POSTGRES_PORT` из `.env`.

## Тесты

```bash
./mvnw test
```

Тесты используют in-memory H2, Docker для них не нужен.

## API

Документация доступна через **Swagger UI**: `http://localhost:8080/swagger-ui.html`

| Метод | Путь | Описание |
|-------|------|----------|
| `POST` | `/pipelines` | Создать пайплайн |
| `POST` | `/pipelines/{id}/nodes` | Добавить узел |
| `POST` | `/pipelines/{id}/edges` | Добавить зависимость |
| `GET` | `/pipelines/{id}` | Получить пайплайн |
| `GET` | `/pipelines/{id}/execution-order` | Топологический порядок узлов |

### Пример

```bash
# Создать пайплайн
curl -X POST http://localhost:8080/pipelines \
  -H "Content-Type: application/json" \
  -d '{"name":"example"}'

# Добавить узлы (id пайплайна = 1)
curl -X POST http://localhost:8080/pipelines/1/nodes \
  -H "Content-Type: application/json" \
  -d '{"id":"input"}'

curl -X POST http://localhost:8080/pipelines/1/nodes \
  -H "Content-Type: application/json" \
  -d '{"id":"filter"}'

curl -X POST http://localhost:8080/pipelines/1/nodes \
  -H "Content-Type: application/json" \
  -d '{"id":"enrich"}'

curl -X POST http://localhost:8080/pipelines/1/nodes \
  -H "Content-Type: application/json" \
  -d '{"id":"output"}'

# Добавить зависимости: A -> B означает, что B зависит от A
curl -X POST http://localhost:8080/pipelines/1/edges \
  -H "Content-Type: application/json" \
  -d '{"sourceNodeId":"input","targetNodeId":"filter"}'

curl -X POST http://localhost:8080/pipelines/1/edges \
  -H "Content-Type: application/json" \
  -d '{"sourceNodeId":"input","targetNodeId":"enrich"}'

curl -X POST http://localhost:8080/pipelines/1/edges \
  -H "Content-Type: application/json" \
  -d '{"sourceNodeId":"filter","targetNodeId":"output"}'

curl -X POST http://localhost:8080/pipelines/1/edges \
  -H "Content-Type: application/json" \
  -d '{"sourceNodeId":"enrich","targetNodeId":"output"}'

# Получить порядок выполнения
curl http://localhost:8080/pipelines/1/execution-order
```

## Принятые решения

### Развёртывание

- **`Dockerfile`** — multi-stage сборка: на этапе `build` Maven собирает JAR, на этапе runtime приложение запускается на JRE 21 Alpine от непривилегированного пользователя.
- **`compose.yaml`** — два сервиса: `postgres` и `app`. Приложение стартует только после готовности БД.
- **Локальная разработка** — опционально через `./mvnw spring-boot:run` с PostgreSQL из Compose.

### Хранение данных

- **PostgreSQL 16** — основное хранилище.
- **Spring Data JPA** — три таблицы: `pipelines`, `nodes`, `edges`.
- Идентификатор узла — строка, задаётся клиентом (например, `input`, `filter`). Внутри пайплайна узлы уникальны по составному ключу `(pipeline_id, node_id)`.
- Схема управляется **Flyway-миграциями** в `src/main/resources/db/migration`. Hibernate только проверяет соответствие entity и БД (`ddl-auto=validate`).

### Бизнес-логика

- Зависимость `A -> B` означает: узел `B` зависит от `A`, поэтому `A` должен идти раньше `B` в топологическом порядке.
- Перед добавлением ребра выполняются проверки: оба узла существуют, нет самозависимости, ребро не дублируется, граф остаётся ацикличным.
- Алгоритм Кана вынесен в отдельный `GraphService` и покрыт unit-тестами.
- `PipelineService` отвечает за работу с БД.

### Тесты

- Unit тесты для основной бизнес логики API 
- Unit тесты для мапперов
- Интеграционные тесты для проверки взаимодействия сервисов

### Обработка ошибок

- `404` — пайплайн или узел не найден
- `409` — попытка добавить существующий узел
- `400` — некорректное ребро (самозависимость, дубликат, цикл)
