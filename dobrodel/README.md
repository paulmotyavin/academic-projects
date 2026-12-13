# ДоброДел

Мой дипломный проект (МПТ РЭУ им. Г. В. Плеханова, 2025). ДоброДел помогает волонтёрам находить мероприятия и записываться на них, а организаторам — публиковать проекты и учитывать участие. Система состоит из Android-приложения, Telegram-бота и общего GraphQL API с PostgreSQL.

## Возможности

- Волонтёр ищет проекты по категориям, тегам, датам и местоположению, записывается на мероприятия и следит за участием. В профиле доступны достижения, баллы, награды и история начислений.
- Организатор публикует и редактирует проекты, управляет заявками, отмечает посещение по QR-коду и просматривает статистику.
- В Telegram можно найти проекты с помощью фильтров и обратиться в поддержку. У модераторов есть инструменты для проверки организаций, отзывов и обращений.

## Интерфейс и архитектура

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

Экраны из дипломного руководства 2025 года. В профиле использованы демонстрационные данные, фотография обезличена. Картографическая подложка — Яндекс Карты; сторонние фотографии и иллюстрации принадлежат их правообладателям. Разрешение на распространение этих материалов требует подтверждения.

## Дипломные материалы

- [Пояснительная записка](docs/diploma-report.pdf)
- [Сценарии и результаты тестовых испытаний](docs/diploma-tests.pdf)
- [Руководство пользователя](docs/diploma-user-guide.pdf)
- [Редактируемые схемы, бизнес-процессы и примечания к PDF](docs/guide.md)

## Структура

| Каталог | Содержимое |
| --- | --- |
| [backend](backend) | FastAPI, Strawberry GraphQL, SQLAlchemy, asyncpg |
| [bot](bot) | aiogram 3, GraphQL-клиент, хранение состояний в PostgreSQL |
| [android](android) | Kotlin, Jetpack Compose, Apollo, Hilt, Yandex MapKit |
| [database](database) | DDL приложения и отдельные синтетические данные |
| [docs](docs) | Схемы, бизнес-процессы, руководство и сценарии испытаний |

## Локальный запуск на Windows

Эта версия предназначена для работы с тестовыми данными. Перед открытым развёртыванием требуется доработать авторизацию и безопасность API, включая проверку прав на операции GraphQL и объекты S3.

Для Python-компонентов использовался Python 3.10.6. Подготовьте PostgreSQL 15 с установленными PostGIS и pgcrypto. Для Android нужны JDK 17 или 21, Android SDK Platform 35, Gradle Wrapper 8.10.2. Проект использует AGP 8.8.0, Kotlin 2.0.0, SDK 26–35 и целевой байткод JVM 11. Проверка выполнялась с JDK 21.

### База данных

Создайте отдельную пустую БД `dobrodel_local` и локальную роль `dobrodel` с паролем. Роль должна владеть этой БД. Установите PostGIS и pgcrypto в неё от администратора PostgreSQL. Из корня репозитория выполните команды ниже, указав свой порт, если он отличается.

```powershell
$env:PGCLIENTENCODING = 'UTF8'
psql -X -h 127.0.0.1 -p 5432 -U dobrodel -d dobrodel_local -v ON_ERROR_STOP=1 -1 -f database/schema.sql -f database/seed.sql
```

`schema.sql` рассчитан на пустую БД. `seed.sql` добавляет синтетические записи. Пользователя для ручной проверки можно зарегистрировать через приложение.

### API

Выполните из корня в отдельном терминале. В `backend/.env` укажите локальный пароль и при необходимости порт. Пример настроен на локальный API и тестовый адрес S3, поэтому список проектов и авторизацию можно проверить без запуска S3.

```powershell
py -3.10 -m venv .venv-api
.\.venv-api\Scripts\python.exe -m pip install -r backend/requirements.txt
Copy-Item backend/.env.example backend/.env
# Заполните backend/.env перед следующей командой.
.\scripts\Import-Env.ps1 backend/.env
Push-Location backend
..\.venv-api\Scripts\python.exe -m uvicorn main:app --host 127.0.0.1 --port 8000
```

GraphQL доступен по адресу `http://127.0.0.1:8000/graphql`. Из другого терминала запустите `py -3.10 checks/smoke.py`. Проверка создаёт синтетического пользователя и обращение в локальной БД.

### Telegram-бот

Для запуска в Telegram подготовьте [ресурсы бота](#локальные-ресурсы-интерфейса). В новом терминале из корня создайте отдельное окружение бота. Укажите тот же PostgreSQL в `bot/.env`. Токен нужен для запуска поллинга. Команда проверки с флагом `--bot` работает с локальными API и БД.

```powershell
py -3.10 -m venv .venv-bot
.\.venv-bot\Scripts\python.exe -m pip install -r bot/requirements.txt
Copy-Item bot/.env.example bot/.env
# Заполните bot/.env перед следующей командой.
.\scripts\Import-Env.ps1 bot/.env
.\.venv-bot\Scripts\python.exe checks/smoke.py --bot
```

Для запуска поллинга заполните `BOT_TOKEN` в `bot/.env` и повторно загрузите конфигурацию.

```powershell
.\scripts\Import-Env.ps1 bot/.env
Push-Location bot
..\.venv-bot\Scripts\python.exe main.py
```

Режим `--bot` проверяет штатный GraphQL-клиент и запись состояний в реальную тестовую БД. Telegram для этой проверки не нужен.

### Android

Перед сборкой подготовьте [ресурсы Android](#локальные-ресурсы-интерфейса). Укажите `JAVA_HOME` и `ANDROID_HOME` или откройте каталог `android/` в Android Studio. При необходимости задайте параметры из `android/gradle.properties.example` в пользовательском `gradle.properties` или через `-P`. Для стандартного Android Emulator API по умолчанию доступен через `10.0.2.2:8000`. Для физического устройства используйте `adb reverse tcp:8000 tcp:8000` и `-PdobrodelApiUrl=http://127.0.0.1:8000`. Для установки APK требуется устройство или образ с поддержкой ARM ABI, заданных в дипломном проекте.

```powershell
Push-Location android
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

APK появится в `android/app/build/outputs/apk/debug/app-debug.apk`. Сборка использует схему GraphQL из репозитория.

### Локальные ресурсы интерфейса

Код Android и бота сохраняет исходные имена ресурсов. Для сборки Android и запуска бота из чистой копии добавьте файлы, на использование которых у вас есть права.

| Путь | Ресурсы |
| --- | --- |
| `android/app/src/main/res/font/` | `stolzl_book.otf`, `stolzl_bold.otf`, `stolzl_light.otf`, `stolzl_medium.otf`, `stolzl_regular.otf`, `stolzl_thin.otf` |
| `android/app/src/main/res/raw/` | `splashscreen.json` для экрана запуска |
| `android/app/src/main/res/drawable/` | `telegram_logo.png` для кнопки перехода в Telegram |
| `bot/resources/imgs/` | PNG оформления меню с именами, указанными в обработчиках бота |

API, SQL и локальная проверка клиентского кода бота используют файлы из репозитория. Шрифты Montserrat, Fira Sans и Exo 2 включены с [уведомлениями SIL OFL](docs/OFL.txt). [Условия использования Stolzl](https://fonts.adobe.com/fonts/stolzl).

### Внешние сервисы и параметры

Для локальной проверки входа и каталога нужны запущенные PostgreSQL и API. Для проверки клиентского кода бота дополнительно нужно окружение Python из раздела выше. Команды установки требуют доступного индекса Python-пакетов, а первая сборка Android — доступных репозиториев Gradle и Maven.

| Сервис | Когда нужен | Конфигурация |
| --- | --- | --- |
| Telegram Bot API | Для поллинга и сообщений в Telegram. | `BOT_TOKEN` нового тестового бота. Бот обращается к `API_URL` и использует ту же БД. Запуск через поллинг обходится без webhook и публичного адреса. |
| S3-совместимое хранилище | Для загрузки изображений и документов, выдачи сертификатов и скачивания APK через бота. | `BUCKET_NAME`, `ENDPOINT_URL`, `REGION_NAME`, `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`. Нужны существующий бакет, доступный клиентам URL, адресация path-style и поддержка S3 SigV4. Загрузки используют ACL `public-read`. Скачивание APK использует подписанную ссылку на существующий объект `other/dobrodel_v1.apk`. |
| P1SMS | Для отправки кода восстановления пароля. | `SMS_KEY` тестовой учётной записи провайдера. Дипломный код использует канал `telegram_auth` и имя отправителя `VIRTA`. Оба параметра должны быть разрешены у провайдера. |
| Yandex MapKit | Для экранов, использующих карту, геопоиск или выбор адреса, в том числе карточки проекта. | Собственный ключ `dobrodelMapKitKey`. Вход и список проектов проверены без ключа. |
| Firebase | Для подключения сохранённой зависимости Messaging к собственному проекту. | Собственный `android/app/google-services.json` для `com.example.dobrodel`. Плагин Google Services подключается при наличии файла. В исходниках нет обработчика сообщений приложения. |

В `backend/.env.example` указаны локальный адрес S3 и условные учётные данные. Оставьте их для проверки входа и каталога без хранилища. Для проверки реальной загрузки используйте отдельный тестовый бакет и синтетические файлы.

Для ссылок на свой бот и веб-карточки мероприятий задайте `dobrodelTelegramUrl`, `dobrodelProjectPublicUrl` и `PROJECT_PUBLIC_URL` у бота. `dobrodelSchemaUrl` задаёт адрес API для ручного обновления схемы Apollo.

[Изменения в опубликованной версии](docs/changes.md) · [Результаты проверок](docs/verification.md) · [Руководство и дипломные материалы](docs/guide.md)
