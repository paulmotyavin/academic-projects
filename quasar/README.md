# Квазар

Курсовой проект 2024 года. Сделал систему кинотеатра с двумя приложениями: Android для зрителей и билетёров, WPF для администратора. Оба приложения работают с общей Firebase Realtime Database.

В мобильном приложении зритель выбирает фильм, сеанс и место в зале, после чего получает билет с QR-кодом. Билетёр сканирует код и проверяет посадочное место. Для администратора сделал управление фильмами, сеансами, залами и учётными записями сотрудников. Покупка билета в проекте моделируется, без платёжной интеграции.

**Стек:** [Kotlin, Android XML](android), [C#, WPF, .NET Framework](desktop), Firebase Realtime Database, FireSharp.

## Экраны проекта

### Android · зритель

| Репертуар | Карточка фильма | Выбор места |
| --- | --- | --- |
| ![Репертуар](docs/images/showcase-repertoire-original.png) | ![Карточка фильма](docs/images/showcase-film-original.png) | ![Выбор места](docs/images/android-seats.png) |

| Купленные билеты | Окно QR-кода |
| --- | --- |
| ![Купленные билеты](docs/images/showcase-purchased-tickets.png) | ![Окно QR-кода](docs/images/showcase-ticket-qr.png) |

### Android · билетёр

| Список сеансов | Результат проверки билета |
| --- | --- |
| ![Список сеансов](docs/images/android-usher.png) | ![Результат проверки билета](docs/images/showcase-scan-result.png) |

### WPF · администратор

| Управление фильмами | Управление сеансами |
| --- | --- |
| ![Управление фильмами](docs/images/showcase-films-original.png) | ![Управление сеансами](docs/images/desktop-sessions.png) |

| Управление залами | Учётные записи сотрудников |
| --- | --- |
| ![Управление залами](docs/images/desktop-halls.png) | ![Учётные записи сотрудников](docs/images/showcase-employees.png) |

### Модель данных

![Логическая модель данных](docs/images/database-model.png)

Скриншоты из курсовой работы, данные сотрудников и QR-коды обезличены.

[Курсовые материалы](docs/coursework.md) · [Технические заметки](TECHNICAL.md)
