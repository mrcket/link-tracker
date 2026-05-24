# LinkTracker

Telegram-бот, который отслеживает изменения на GitHub (новые PR/Issues) и StackOverflow (новые ответы) и оперативно уведомляет пользователя.

## Требования

- Java 25
- Maven 3.9+
- Docker (для PostgreSQL)
- Telegram-бот токен ([@BotFather](https://t.me/BotFather))
- GitHub personal access token
- (Опционально) StackOverflow API key и access token

## Переменные окружения

|         Переменная         |             Описание              | Обязательная |
|----------------------------|-----------------------------------|--------------|
| `TELEGRAM_TOKEN`           | Токен Telegram-бота от @BotFather | Да           |
| `GITHUB_TOKEN`             | GitHub personal access token      | Да           |
| `STACKOVERFLOW_KEY`        | StackOverflow API key             | Нет          |
| `STACKOVERFLOW_ACCESS_KEY` | StackOverflow access token        | Нет          |

## Запуск

### 1. Запустить базу данных

```bash
docker-compose up -d
```

Поднимает PostgreSQL 16 на порту `5432`. База данных `link_tracker`, пользователь `link_tracker`, пароль `link_tracker`.

### 2. Установить переменные окружения

```bash
export TELEGRAM_TOKEN=<токен>
export GITHUB_TOKEN=<токен>
# Опционально:
export STACKOVERFLOW_KEY=<ключ>
export STACKOVERFLOW_ACCESS_KEY=<токен>
```

На Windows (PowerShell):

```powershell
$env:TELEGRAM_TOKEN = "<токен>"
$env:GITHUB_TOKEN = "<токен>"
```

### 3. Собрать проект

```bash
mvn package -DskipTests
```

### 4. Запустить scrapper (порт 8081)

```bash
java -jar scrapper/target/scrapper-0.0.1.jar
```

Scrapper применяет Liquibase-миграции при старте автоматически.

### 5. Запустить bot (порт 8080)

```bash
java -jar bot/target/bot-0.0.1.jar
```

## Конфигурация scrapper

В [scrapper/src/main/resources/application.yaml](scrapper/src/main/resources/application.yaml):

- `app.access-type` — реализация репозитория: `SQL`, `ORM` или `IN_MEMORY`
- `app.scrapper.check-interval-ms` — интервал проверки ссылок в мс (по умолчанию 60000)
- `app.scrapper.batch-size` — размер батча для обработки ссылок (50–500, по умолчанию 100)
- `app.scrapper.threads` — количество потоков для параллельной обработки (по умолчанию 4)

## Запуск тестов

```bash
mvn test
```

Интеграционные тесты используют Testcontainers (требуется запущенный Docker).
