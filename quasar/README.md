# Квазар

Мой курсовой проект 2024 года (МПТ РЭУ им. Г. В. Плеханова). Система кинотеатра состоит из двух приложений с общей базой Firebase Realtime Database: Android для зрителей и билетёров, WPF для администратора.

## Возможности

- **Зритель** просматривает репертуар и расписание, выбирает место в зале, подтверждает покупку в интерфейсе, просматривает QR-код и может вернуть билет. Интеграции с платёжным сервисом в этой версии нет.
- **Билетёр** видит сеансы и сканирует QR-коды. Приложение показывает данные о посадке и записывает результат проверки.
- **Администратор** ведёт фильмы и сеансы, просматривает залы и управляет учётными записями сотрудников.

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

Экраны из курсового руководства 2024 года. QR-коды и имена сотрудников заменены демонстрационными данными. Постеры, рекламные иллюстрации и фоны принадлежат правообладателям; разрешение на распространение этих кадров требует подтверждения.

## Структура

| Каталог | Содержимое |
| --- | --- |
| [android](android) | Kotlin, Android Views и XML, Firebase SDK, Gradle Wrapper |
| [desktop](desktop) | C#, WPF, .NET Framework 4.7.2, FireSharp, MaterialDesignThemes |
| [docs](docs/coursework.md) | Курсовые материалы, схемы, скриншоты и сценарии проверки |

## Firebase

Оба клиента обращаются напрямую к Firebase Realtime Database. Для полного сценария нужен отдельный тестовый проект с совместимой моделью, правилами доступа и синтетическими записями. Экспорт исходной базы в репозиторий не входит. Исходный вход сверяет логин и хэш пароля с записями в базе, поэтому проверку следует проводить в изолированном контуре.

- **Android.** Зарегистрируйте в своём Firebase-проекте приложение `com.example.quasar`, настройте Realtime Database и положите собственный `google-services.json` в `android/app/`. Конфигурация должна содержать URL Realtime Database. [Документация Firebase о конфигурации Android](https://firebase.google.com/docs/android/google-services-plugin-and-file).
- **WPF.** Задайте `QUASAR_FIREBASE_DATABASE_URL` и `QUASAR_FIREBASE_AUTH_SECRET` в процессе запуска. FireSharp использует поля `BasePath` и `AuthSecret` исходной конфигурации, поэтому тестовый проект должен поддерживать совместимый способ авторизации. Секрет из исходников исключён.

[Модель базы, названия узлов и исходные сценарии](docs/coursework.md#модель-данных).

Android формирует репертуар из узлов `Sessions` и `Films` в Firebase Realtime Database. Приложение отбирает сеансы по дате и времени, затем сопоставляет их с фильмами. Карточка загружает фильм по идентификатору, показывает его сеансы на выбранную дату и получает постер по ссылке из записи фильма.

## Сборка и запуск

Чтобы сохранить исходный интерфейс, перед сборкой добавьте [локальные ресурсы с разрешённым использованием](docs/verification.md#локальные-ресурсы). Имена ресурсов в коде и разметке сохранены.

### Windows

Нужны Visual Studio 2022 с компонентом «Разработка классических приложений .NET», пакет разработки .NET Framework 4.7.2 и доступ к NuGet или полному локальному источнику пакетов из `desktop/Kvazar/packages.config`. Используйте `desktop/Quasar.sln`, которое содержит приложение WPF. В исходном `Kvazar.sln` также есть ссылка на отдельный проект установщика, не включённый в репозиторий.

Откройте Developer PowerShell for VS 2022 в корне репозитория.

```powershell
msbuild desktop/Quasar.sln -restore -p:RestorePackagesConfig=true -p:Configuration=Debug -t:Build
.\desktop\Kvazar\bin\Debug\Kvazar.exe
```

WPF-приложение собрано с исходными ресурсами и пакетами NuGet требуемых версий. Окно входа открывалось без подключения к Firebase. [Результаты сборки и запуска](docs/verification.md).

### Android

Нужны Android SDK Platform 34 и JDK 17 или 21. Gradle Wrapper использует версию 8.10.2. В проекте зафиксированы AGP 8.3.0, Kotlin 1.9.0, Firebase BoM 32.8.1 и `minSdk 24`.

```powershell
Push-Location android
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Для версии `com.journeyapps:zxing-android-embedded:3.0.2` может понадобиться локальный Maven-репозиторий с оригинальным артефактом. Укажите его через `-PquasarLegacyMaven=C:/путь/к/репозиторию`. При доступных ресурсах и конфигурации Firebase APK ожидается в `android/app/build/outputs/apk/debug/`. Сборка Android и установка на устройство пока не подтверждены. [Протокол проверки Android](docs/verification.md#android).
