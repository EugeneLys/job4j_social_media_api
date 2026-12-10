API для создания предложения дружбы.


# **POST /api/offer-friendships/create**
Content-Type: application/json

Контракт:

**actor**	Пользователь-инициатор с идентификатором fromUserId (integer).
**target**	Пользователь-получатель с идентификатором toUserId (integer).
**preconditions**	• fromUserId и toUserId переданы, являются положительными целыми числами (> 0)
и не равны друг другу (fromUserId != toUserId).
• Пользователи с ID fromUserId и toUserId существуют в системе и активны.
• Между fromUserId и toUserId нет активной дружбы.
• Между этими пользователями нет активной (нерассмотренной) заявки в статусе PENDING.
• Ни один из пользователей не заблокировал другого.
**result**	• В БД создана запись о предложении дружбы с уникальным id (integer).
• Заявка получила статус PENDING и метку времени создания (createdAt).
• Клиенту возвращён объект созданной заявки (включая id, fromUserId, toUserId, status, createdAt).
**errors**	• 400 Bad Request (INVALID_INPUT / SELF_REQUEST) — некорректный тип/значение ID или попытка отправить
заявку самому себе (fromUserId == toUserId).
• 403 Forbidden (USER_BLOCKED) — один из пользователей добавил другого в чёрный список.
• 404 Not Found (USER_NOT_FOUND) — пользователь fromUserId или toUserId не найден.
• 204 No Content (ALREADY_FRIENDS / REQUEST_ALREADY_EXISTS) — пользователи уже друзья или активная заявка уже создана.

**side effects**	• Отправка уведомления (push / in-app) пользователю toUserId о новом предложении дружбы.
• Обновление счётчика входящих заявок у toUserId.
• Публикация события FriendRequestCreated в шину событий / брокер сообщений.

**Тело запроса:**
{
"fromUserId": 1,
"toUserId": 2
}

**Успешный ответ (201 Created):**
json
{
"id": 105,
"fromUserId": 1,
"toUserId": 2,
"status": "PENDING",
"createdAt": "2026-12-10T05:52:00Z"
}

**Пример ответа с ошибкой (409 Conflict):**
json
{
"code": "REQUEST_ALREADY_EXISTS",
"message": "Предложение дружбы между пользователями 1 и 2 уже существует"
}

# **POST /api/offer-friendships/accept**
Content-Type: application/json

**actor**	Пользователь-получатель заявки (toUserId), который принимает предложение дружбы 
(или текущий авторизованный пользователь, совпадающий с toUserId).
**target**	Существующее предложение дружбы (offerId / id) и пара пользователей (fromUserId, toUserId), 
между которыми устанавливается связь.
**preconditions**	• Заявка с указанным offerId существует в системе. 
• Заявка находится в статусе PENDING (ещё не принята, не отклонена и не отменена). 
• Действие выполняет именно получатель заявки (actor == toUserId). 
• Оба пользователя (fromUserId и toUserId) активны, и между ними нет взаимной блокировки (ЧС).
**result**	• Статус заявки изменён с PENDING на ACCEPTED, зафиксировано время ответа (respondedAt / updatedAt). 
• В системе создана двусторонняя запись о дружбе между fromUserId и toUserId. 
• Клиенту возвращён обновлённый объект заявки (или созданной дружбы) со статусом ACCEPTED.
**errors**	• 400 Bad Request (INVALID_INPUT) — не передан или некорректно задан offerId. 
• 403 Forbidden (ACCESS_DENIED / USER_BLOCKED) — попытка принять чужую заявку (выполняет не toUserId) 
или один из пользователей заблокирован. 
• 404 Not Found (OFFER_NOT_FOUND) — предложение дружбы с таким offerId не найдено. 
• 204 No Content (INVALID_OFFER_STATUS / ALREADY_FRIENDS) — заявка уже была обработана ранее 
(статус не PENDING) или пользователи уже друзья.
• 409 Conflict (OFFER_FRIENDSHIP_ALREADY_REJECTED) — предложение дружбы уже отклонено.
**side effects**	• Отправка уведомления пользователю fromUserId о том, что его заявка в друзья принята. 
• Уменьшение счётчика непрочитанных входящих заявок у toUserId и обновление счётчиков друзей у обоих пользователей. 
• Публикация события OfferFriendshipAccepted / FriendshipCreated в брокер сообщений 
(для обновления лент, рекомендаций, чатов).

• Тело запроса (application/json):
json
{
"offerId": 105,
"userId": 2
}

• Успешный ответ (200 OK):
json
{
"id": 105,
"fromUserId": 1,
"toUserId": 2,
"status": "ACCEPTED",
"createdAt": "2026-12-10T05:52:00Z",
"acceptedAt": "2026-12-10T06:00:00Z"
}


• Пример ответа с ошибкой (409 Conflict):
json
{
"code": "INVALID_OFFER_STATUS",
"message": "Невозможно принять заявку 105: текущий статус ACCEPTED"
}

# POST /api/offer-friendships/reject

**actor**	Пользователь-получатель заявки (toUserId), который отклоняет входящее предложение дружбы.
**target**	Существующее предложение дружбы (offerId / id), адресованное пользователю toUserId.
preconditions	• Заявка с указанным offerId существует в системе. 
• Заявка находится в статусе PENDING (ещё не принята, не отклонена и не отозвана). 
• Действие выполняет именно получатель заявки (actor == toUserId).
**result**	• Статус заявки изменён с PENDING на REJECTED, зафиксировано время отклонения (rejectedAt / updatedAt). 
• Запись о дружбе между пользователями не создаётся (связь остаётся отсутствующей).
• Подписка отправителя заявки на получателя заявки остается.
• Клиенту возвращён обновлённый объект заявки со статусом REJECTED.
**errors**	• 400 Bad Request (INVALID_INPUT) — не передан или некорректно задан offerId / userId. 
• 403 Forbidden (ACCESS_DENIED) — попытка отклонить чужую входящую заявку (actor != toUserId). 
• 404 Not Found (OFFER_NOT_FOUND) — предложение дружбы с таким offerId не найдено. 
• 409 Conflict (INVALID_OFFER_STATUS) — заявка уже была принята ранее.
• 204 No Content - заявка уже была отклонена ранее.
**side effects**	• Уменьшение счётчика непрочитанных входящих заявок у toUserId. 
• Публикация события OfferFriendshipRejected в брокер сообщений.

Тело запроса (application/json):
json
{
"offerId": 105,
"userId": 2
}

Успешный ответ (200 OK):
json
{
"id": 105,
"fromUserId": 1,
"toUserId": 2,
"status": "REJECTED",
"createdAt": "2026-12-10T05:52:00Z",
"rejectedAt": "2026-12-10T06:05:00Z"
}

Пример ответа с ошибкой (403 Forbidden):
json
{
"code": "ACCESS_DENIED",
"message": "Пользователь 3 не может отклонить заявку 105, адресованную другому пользователю"
}

# GET /api/offer-friendships/incoming

**actor**	Пользователь-получатель (userId / toUserId), запрашивающий список своих входящих предложений дружбы.
**target**	Коллекция предложений дружбы, где toUserId == actor.
**preconditions**	• Идентификатор пользователя userId передан и является корректным положительным целым числом (> 0).
• Пользователь с указанным userId существует в системе и активен.
• Параметры пагинации и фильтрации (status, limit, offset/page) корректны, если переданы.
**result**	• Состояние системы не изменяется (идемпотентная операция чтения).
• Клиенту возвращён список входящих заявок, адресованных пользователю userId. 
Если заявок нет — возвращается пустой массив [].
**errors**	• 400 Bad Request (INVALID_INPUT) — не передан userId, 
либо переданы некорректные значения параметров (status, limit, page).
• 401 Unauthorized / 403 Forbidden (ACCESS_DENIED) — запрос чужого списка входящих заявок (если используется авторизация).
• 404 Not Found (USER_NOT_FOUND) — пользователь с указанным userId не найден.
**side effects**	• Отсутствуют (операция GET не модифицирует состояние БД, 
не отправляет уведомлений и не публикует доменных событий).

Успешный ответ (200 OK):
json
{
"items": [
{
"id": 105,
"fromUserId": 1,
"toUserId": 2,
"status": "PENDING",
"createdAt": "2026-12-10T05:52:00Z"
}
],
"total": 1
}

Пример ответа с ошибкой (400 Bad Request):
json
{
"code": "INVALID_INPUT",
"message": "Параметр userId обязателен и должен быть положительным целым числом"
}

# GET /api/offer-friendships/outgoing

**actor**	Пользователь-инициатор (userId / fromUserId), запрашивающий список отправленных им предложений дружбы.
**target**	Коллекция предложений дружбы, где fromUserId == actor 
(по умолчанию в статусе PENDING, опционально — с фильтрацией по статусу и пагинацией).
**preconditions**	• Идентификатор пользователя userId передан и является корректным положительным целым числом (> 0). 
• Пользователь с указанным userId существует в системе и активен. 
• Параметры фильтрации и пагинации (status, page, size) корректны, если переданы.
**result**	• Состояние системы не изменяется (идемпотентная операция чтения). 
• Клиенту возвращён список исходящих заявок, созданных пользователем userId, 
отсортированный по дате создания (от новых к старым). Если заявок нет — возвращается пустой массив [].
**errors**	• 400 Bad Request (INVALID_INPUT) — не передан userId, 
либо переданы некорректные значения параметров (status, page, size). 
• 401 Unauthorized / 403 Forbidden (ACCESS_DENIED) — попытка запросить список исходящих заявок другого пользователя. 
• 404 Not Found (USER_NOT_FOUND) — пользователь с указанным userId не найден.
**side effects**	• Отсутствуют (операция чтения не изменяет данные в БД, 
не отправляет уведомлений и не генерирует событий).


## Контракт HTTP API (REST)

• Метод и путь: GET /api/offer-friendships/outgoing?userId=1&status=PENDING
• Query-параметры:
• userId (integer, обязательный, если не извлекается из токена авторизации) — ID пользователя-инициатора.
• status (string, опциональный, по умолчанию PENDING) — фильтр по статусу заявки (PENDING, ACCEPTED, REJECTED).
• page / size (integer, опциональные) — параметры пагинации.

Успешный ответ (200 OK):
json
{
"items": [
{
"id": 105,
"fromUserId": 1,
"toUserId": 2,
"status": "PENDING",
"createdAt": "2026-12-10T05:52:00Z"
}
],
"total": 1
}

Пример ответа с ошибкой (404 Not Found):
json
{
"code": "USER_NOT_FOUND",
"message": "Пользователь с ID 1 не найден"
}