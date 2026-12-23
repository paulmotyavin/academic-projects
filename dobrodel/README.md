# ДоброДел

Дипломный проект, 2025 год. Сделал сервис, где волонтёры находят мероприятия и записываются на них, а организаторы публикуют свои проекты и ведут учёт участников.

Разработал Android-приложение и Telegram-бота с общим GraphQL API. Основные возможности связаны с поиском мероприятий, заявками и подтверждением участия по QR-коду. Для волонтёров добавил достижения, баллы и историю участия; для организаторов — управление заявками и статистику. Есть модерация организаций и отзывов.

## Технологии и код

- [Backend](backend): Python, FastAPI, Strawberry GraphQL, SQLAlchemy, asyncpg.
- [Telegram-бот](bot): aiogram 3, GraphQL-клиент, FSM в PostgreSQL.
- [Android](android): Kotlin, Jetpack Compose, Apollo, Hilt, Yandex MapKit.
- [База данных](database): PostgreSQL и PostGIS.

## Экраны проекта

### Вход и поиск проектов

| Авторизация | Каталог проектов | Поиск и сортировка | Карточка проекта |
| --- | --- | --- | --- |
| ![Авторизация](docs/images/showcase-authorization.png) | ![Каталог проектов](docs/images/showcase-catalog.png) | ![Поиск и сортировка](docs/images/showcase-project-search.png) | ![Карточка проекта](docs/images/showcase-project-card.png) |

### Профиль, награды и статистика

| Профиль волонтёра | Достижения | История баллов | Статистика проектов |
| --- | --- | --- | --- |
| ![Профиль волонтёра](docs/images/showcase-volunteer-profile.png) | ![Достижения](docs/images/showcase-achievements.png) | ![История баллов](docs/images/android-points.png) | ![Статистика проектов](docs/images/android-statistics.png) |

### Геоданные и Telegram-бот

| Выбор точки на карте | Обращение в поддержку | Категории в боте | Результаты поиска |
| --- | --- | --- | --- |
| ![Выбор точки на карте](docs/images/showcase-project-map.png) | ![Обращение в поддержку](docs/images/showcase-telegram-support.png) | ![Категории в боте](docs/images/telegram-filters.png) | ![Результаты поиска](docs/images/telegram-results.png) |

### Данные и процессы

| Логическая схема PostgreSQL | Регистрация на проект после автоматизации |
| --- | --- |
| ![Логическая схема PostgreSQL](docs/images/database-logical.png) | ![Регистрация на проект после автоматизации](docs/images/process-to-be.png) |

Скриншоты из дипломного проекта. В них использованы демонстрационные данные.

## Дипломные материалы

[Пояснительная записка](docs/diploma-report.pdf) · [Руководство](docs/diploma-user-guide.pdf) · [Испытания](docs/diploma-tests.pdf) · [Схемы и бизнес-процессы](docs/guide.md)

Дипломная версия предназначена для тестовой среды. [Технические заметки](TECHNICAL.md).
