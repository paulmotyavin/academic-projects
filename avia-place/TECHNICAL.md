# Технические заметки

Фрагменты рисунков 20, 24–26, 28, 7 и 16 оригинального руководства. Даты и цены на экранах относятся к демонстрации 2024 года. Сторонние иллюстрации и логотипы выборочно закрыты.

## Локальный запуск

1. Установите Visual Studio 2022 с пакетом разработки для .NET Framework 4.8 и подготовьте [разрешённые локальные ресурсы](docs/coursework.md#локальные-ресурсы). Для восстановления пакетов нужен доступ к NuGet или доверенный локальный источник версий из `AviaPlace/packages.config`.
2. В собственном тестовом экземпляре SQL Server создайте пустую БД `AviaPlace`. Для кириллических полей `varchar` используйте сопоставление `Cyrillic_General_100_CI_AS`. Из корня репозитория запустите следующие команды, указав свой экземпляр.

   ```powershell
   sqlcmd -S localhost -E -C -d AviaPlace -b -i database/schema.sql
   sqlcmd -S localhost -E -C -d AviaPlace -b -i database/reference-data.sql
   ```

3. При необходимости укажите экземпляр и имя БД в `AviaPlace/App.config`. По умолчанию используется `localhost` и учётная запись Windows. Сборку запускайте из Developer PowerShell for VS 2022.

   ```powershell
   msbuild AviaPlace/AviaPlace.csproj -restore -p:RestorePackagesConfig=true -p:Configuration=Debug -t:Build
   .\AviaPlace\bin\Debug\AviaPlace.exe
   ```

4. Зарегистрируйте тестового клиента. В выборке нет готовых аккаунтов. Исторический график рейсов при импорте переносится на ближайшие будущие даты с сохранением интервалов. Картинки самолётов и авиакомпаний задаются отдельно, если сценарий их использует.

WPF-приложение успешно собрано, окно входа открывается. Проверка сценариев с SQL Server не завершена из-за ошибки Windows-аутентификации (SSPI). Подробнее — в [курсовых материалах](docs/coursework.md#проверка).

[Исторический workflow](.github/workflows/pipeline.yaml). Проект установщика сохранён в `AviaPlace/Installator/`.
