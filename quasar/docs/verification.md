# Проверка сборки

## Windows

MSBuild 17.9.5 из Visual Studio 2022 собрал `Kvazar.exe` для .NET Framework 4.7.2. При попытке восстановления из NuGet загрузка индекса `api.nuget.org` завершилась отказом соединения через прокси. Для проверки использована отдельная копия с точными версиями пакетов из локальных `packages` и архивов `.nupkg`. В частности, восстановлены сборки MaterialDesign для `net462`, LottieSharp и Newtonsoft.Json 13.0.3. Эти зависимости в Git и ZIP не включены.

MSBuild оставил предупреждение `MSB3274` о ссылке на сборку `System.Linq.Async` для .NET Framework 4.8. Целевой фреймворк и набор пакетов сохранены. При запуске зафиксировано создание окна `AuthWindow` при локальном адресе Firebase и пустом секрете. Проверка не выполняла вход или операции с Firebase.

## Android

Gradle 8.10.2 с JDK 21 и установленным SDK 34 дошёл до разрешения `debugCompileClasspath`. Технический запуск `:app:compileDebugKotlin :app:testDebugUnitTest -x :app:processDebugGoogleServices` остановился на отсутствии `com.journeyapps:zxing-android-embedded:3.0.2` в доступном кэше. Стандартную обработку старого Firebase JSON в этом запуске пропустили. Компиляция Kotlin и существующий JVM-тест не были выполнены. Версия зависимости и исходный QR-кодовый сценарий сохранены. После добавления свойства для локального Maven-источника команда :app:tasks в offline-режиме завершилась успешно.

Свойство `quasarLegacyMaven` разрешает указать путь к доверенному локальному Maven-источнику для этой зависимости. Остальные зависимости продолжают разрешаться через исходные репозитории. Полноценная сборка также требует собственного Firebase JSON и ресурсов, перечисленных ниже.

## Локальные ресурсы

Ресурсы, для которых не подтверждено право распространения, оставлены в исходных каталогах за пределами ZIP и Git. Разметка и код обращаются к исходным именам. При наличии прав восстановите их в соответствующих каталогах рабочей копии.

| Каталог | Что нужно для исходного оформления |
| --- | --- |
| `android/app/src/main/res/font/` | `helvetica_neue.ttf`, `helvetica_neue_regular.ttf`, `helvetica_neue_thin.ttf`, `neue_machina_ultrabold.ttf` |
| `android/app/src/main/res/drawable/` | `gift.jpg`, `happy_birthday.jpg`, `mir_pay.jpg`, `pushkin_card.jpg`, `sales.jpg` |
| `android/app/src/main/assets/` | `splash_screen.json` |
| `desktop/Kvazar/fonts/` | `helvetica Neue.ttf`, `neue-machina-ultrabold.ttf` |
| `desktop/Kvazar/imgs/` | `close-x-svgrepo-com.svg`, `close.svg`, `films.svg`, `fullscreen.svg`, `fullscreen1.svg`, `halls.svg`, `hide.svg`, `profileP.svg`, `profileUser.svg`, `sessions.svg`, `users.svg`, `wifi.svg`, `lottie.json` |
| `desktop/Kvazar/` | `lottie_sharp.ico` |

Старые шаблонные WebP-иконки Android также исключены. В манифесте указан собственный логотип проекта из `drawable`. Для шрифтов Helvetica Neue и Neue Machina разрешение на передачу оригинальных файлов в материалах не найдено. [Условия Pangram Pangram](https://pangrampangram.com/pages/eula), [варианты лицензирования Helvetica](https://www.myfonts.com/collections/helvetica-font-linotype?tab=licensing).

## Изменения копии

- Старый Firebase JSON и PFX исключены. Адрес и ключ FireSharp читаются из переменных окружения. Подпись ClickOnce отключена, ссылки на локальный сертификат удалены. Путь вывода ClickOnce задан относительно проекта.
- Убраны ссылки на зависимые файлы `protos/`, созданные пакетами NuGet. В приложении это были записи `None` для обозревателя проекта.
- Оригинальные Kotlin, C#, XAML и Android XML сохранены. Единственное изменение в файле приложения C# касается чтения параметров Firebase. Проверка использовала только локальные настройки. Если старый секрет Realtime Database ещё действителен, владельцу проекта нужно его отозвать.
