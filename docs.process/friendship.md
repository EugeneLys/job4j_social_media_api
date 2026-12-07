PlantUML
@startuml
actor Alice  order 1
actor Boris  order 3
participant Social_Media_API as API order 2

Alice -> Boris: заявка в друзья
API -> API: создан FriendRequiest
API -> API: FrendRequest is PENDING
API --> Alice: вы подписались
alt
Boris --> Alice: принял заявку
API -> API: FriendREquest is ACCEPTED
API -> API: создана Дружба
API --> Boris: вы подписались
else
Boris --> Alice: отклонил заявку
API -> API: FriendRequest is REJECTED
@enduml

Инварианты:
нельзя отправить заявку самому себе;
нельзя создать две активные заявки одной направленности;
дружба не может существовать только для одной стороны;
принятие заявки должно создать дружбу и обратную подписку атомарно;
отклонение заявки не отменяет подписку инициатора;
повтор команды не должен создавать дублирующие связи.

Схема и таблица:


![Схема](uml.png)

![Таблица](table.png)