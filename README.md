# LinkTracker

Telegram-бот, который отслеживает изменения на GitHub (новые PR/Issues) и StackOverflow (новые ответы) и оперативно уведомляет пользователя через Kafka-пайплайн.

## Требования

- Java 25
- Maven 3.9+
- Docker и Docker Compose
- Telegram-бот токен ([@BotFather](https://t.me/BotFather))
- GitHub personal access token
- (Опционально) StackOverflow API key и access token

## Переменные окружения

Создайте файл `.env` в корне проекта (`.gitignore` уже исключает его):

```env
TELEGRAM_TOKEN=<токен от @BotFather>
GITHUB_TOKEN=<github personal access token>
STACKOVERFLOW_KEY=<stackoverflow api key>       # опционально
STACKOVERFLOW_ACCESS_KEY=<stackoverflow token>  # опционально
```

|         Переменная         |             Описание              | Обязательная |
|----------------------------|-----------------------------------|--------------|
| `TELEGRAM_TOKEN`           | Токен Telegram-бота от @BotFather | Да           |
| `GITHUB_TOKEN`             | GitHub personal access token      | Да           |
| `STACKOVERFLOW_KEY`        | StackOverflow API key             | Нет          |
| `STACKOVERFLOW_ACCESS_KEY` | StackOverflow access token        | Нет          |

## Запуск

### 1. Поднять инфраструктуру

```bash
docker-compose up -d
```

Запускает:

- **PostgreSQL 16** на порту `5432` (база `link_tracker`, пользователь `link_tracker`, пароль `link_tracker`)
- **Kafka KRaft-кластер** из 3 брокеров на портах `29092`, `29093`, `29094`
- **Kafka UI** на `http://localhost:8090` — веб-интерфейс для просмотра топиков и сообщений

Дождитесь, пока все брокеры пройдут healthcheck (обычно ~30 секунд):

```bash
docker-compose ps
```

### 2. Установить переменные окружения

Linux / macOS:

```bash
export $(cat .env | xargs)
```

Windows (PowerShell):

```powershell
Get-Content .env | ForEach-Object { $k, $v = $_ -split '=', 2; Set-Item "Env:$k" $v }
```

### 3. Собрать проект

```bash
mvn package -DskipTests
```

### 4. Запустить scrapper (порт 8081)

```bash
java -jar scrapper/target/scrapper-0.0.1.jar
```

Scrapper при старте автоматически применяет Liquibase-миграции и создаёт Kafka-топик `link-updates` (3 партиции, RF=3, min.isr=2).

### 5. Запустить bot (порт 8080)

```bash
java -jar bot/target/bot-0.0.1.jar
```

Bot подписывается на топик `link-updates` и пересылает уведомления в Telegram.

## Архитектура уведомлений

```text
Scrapper  →  Kafka topic "link-updates"  →  Bot  →  Telegram
```

- `app.notification.transport: kafka` (по умолчанию) — scrapper публикует `LinkUpdate` в Kafka
- `app.notification.transport: http` — scrapper отправляет напрямую по HTTP (устаревший режим)

Топик `link-updates`: 3 партиции, replication-factor=3, min.insync.replicas=2, retention=7 дней.

При ошибке обработки bot повторяет попытку до 3 раз (backoff 1 с), затем отправляет сообщение в DLQ-топик `link-updates.DLT`.

## Конфигурация

### scrapper (`scrapper/src/main/resources/application.yaml`)

|             Параметр             |  По умолчанию  |                     Описание                      |
|----------------------------------|----------------|---------------------------------------------------|
| `app.access-type`                | `SQL`          | Реализация репозитория: `SQL`, `ORM`, `IN_MEMORY` |
| `app.notification.transport`     | `kafka`        | Транспорт уведомлений: `kafka` или `http`         |
| `app.scrapper.check-interval-ms` | `60000`        | Интервал проверки ссылок (мс)                     |
| `app.scrapper.batch-size`        | `100`          | Размер батча (50–500)                             |
| `app.scrapper.threads`           | `4`            | Потоков для параллельной обработки                |
| `app.kafka.topic.name`           | `link-updates` | Имя Kafka-топика                                  |

### bot (`bot/src/main/resources/application.yaml`)

|               Параметр                |  По умолчанию  |           Описание            |
|---------------------------------------|----------------|-------------------------------|
| `app.kafka.consumer.topic`            | `link-updates` | Топик для подписки            |
| `app.kafka.consumer.max-retries`      | `3`            | Попыток перед DLQ             |
| `app.kafka.consumer.retry-backoff-ms` | `1000`         | Задержка между попытками (мс) |

## Запуск тестов

Требуется запущенный Docker (Testcontainers поднимает PostgreSQL и Kafka автоматически).

```bash
mvn test
```

### Проверка интеграции Scraper → Kafka → Bot

**Тест 1 — Scraper публикует в Kafka** (`KafkaNotificationSenderTest`):

```bash
mvn test -pl scrapper -Dtest=KafkaNotificationSenderTest
```

Поднимает Testcontainers Kafka, вызывает `KafkaNotificationSender.sendUpdate()` и проверяет, что сообщение появляется в топике с корректными ключом и телом.

**Тест 2 — Bot потребляет из Kafka** (`LinkUpdateConsumerIntegrationTest`):

```bash
mvn test -pl bot -Dtest=LinkUpdateConsumerIntegrationTest
```

Поднимает Testcontainers Kafka, публикует `LinkUpdate` через `KafkaTemplate`, проверяет, что бот вызывает `TelegramBot.execute(SendMessage)` для каждого chatId из сообщения.

Оба теста вместе покрывают полный путь Scraper → Kafka → Bot.
