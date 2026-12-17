# Лабораторная работа 4. Spring Data JPA и PostgreSQL

Артемов А.В., группа 12002408.

Задачи сохраняются через JPA. Таблица tasks содержит дату создания, категорию, приоритет, срок и ссылку на автора. Таблица sub_task связывает подзадачи с родителями. В app_user хранятся имя пользователя, email, хеш BCrypt и роль. Успешная аутентификация записывается в login_history с IP-адресом. Триггер PostgreSQL ведёт task_history со снимками строк при добавлении, изменении и удалении. Запись об удалённой задаче сохраняет её исходный идентификатор.

## Запуск

В каталоге проекта с JDK 21 и Maven выполнить:

```sh
export DB_URL=jdbc:postgresql://localhost:5432/tasks
export DB_USER=tasks
read -rs -p "Пароль PostgreSQL: " DB_PASSWORD; export DB_PASSWORD
mvn spring-boot:run
```

## Проверка

Требуется PostgreSQL 14+ и пустая база, в которой DB_USER может создавать таблицы. Схема создаётся при запуске. Учебные аккаунты: `user / user-demo`, `moderator / mod-demo`, `planner / plan-demo`. Проверены CRUD в браузерных маршрутах, права ролей, REST API и появление записей в обеих таблицах истории на PostgreSQL 16.
