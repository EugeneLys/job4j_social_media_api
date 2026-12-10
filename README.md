Проект Social media API представляет собой социальную сеть, 
в которой пользователи могут общаться и следить за активностью друг друга.

Основная механика процесса:
пользователь отправляет заявку в друзья
→ становится подписчиком
→ второй пользователь принимает заявку
→ создаётся дружба
→ оба пользователя становятся подписчиками друг друга
→ система отправляет уведомления

Social Media API включает в себя следующие технологии и возможности:

REST API и OpenAPI-контракт;
PostgreSQL и управляемые миграции;
Spring Data JPA и транзакции;
аутентификацию через Keycloak;
модульные, интеграционные и сценарные тесты;
структурные логи в Loki;
метрики для Prometheus и Grafana;
трассы OpenTelemetry в Jaeger;
асинхронные уведомления;
воспроизводимое развертывание через Docker Compose.

Команда для запуска из консоли Windows PowerShell:
mvn spring-boot:run

После этого в браузере по ссылке http://localhost:8080/ping
получить ответ:
{
"status": "ok",
"service": "social-media-api"
}

Подключение к Базе данных через файл application.yml

**Команды запуска БД в Windows PowerShell:**
Copy-**Item .env.example .env
docker compose up -d
./mvnw test
./mvnw spring-boot:run
docker compose down

**Для запуска тестов:**
1. Запустите Docker
2. В Windows PowerShell перейдите в папку проекта 
и введите команду ./mvnw.cmd test


**Ссылка на API-контракт:**
docs/api/openapi.yaml