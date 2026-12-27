# VyatsuScheduleApi

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F)
![PostgreSQL](https://img.shields.io/badge/Database-PostgreSQL-336791)
![Testing](https://img.shields.io/badge/Tests-JUnit%20%2B%20Mockito-blue)
[![Coverage](https://img.shields.io/badge/Coverage-JaCoCo-blue)](https://dannnn6.github.io/VyatsuScheduleApi/)

Лабораторная работа № 6. REST API расписания ВятГУ: преподаватели, учебные группы, занятия, дополнительные сведения, загрузка HTML и PDF, импорт в PostgreSQL.

## Структура

Основной код находится в `src/main/java/ru/vyatsu/schedule`.

| Пакет | Назначение |
| --- | --- |
| [model](src/main/java/ru/vyatsu/schedule/model) | Сущности JPA и связи |
| [repository](src/main/java/ru/vyatsu/schedule/repository) | Запросы к БД |
| [dto](src/main/java/ru/vyatsu/schedule/dto) | Входные и выходные данные API |
| [controller](src/main/java/ru/vyatsu/schedule/controller) | HTTP-запросы |
| [service](src/main/java/ru/vyatsu/schedule/service) | Бизнес-логика и транзакции |
| [parser](src/main/java/ru/vyatsu/schedule/parser) | Получение и разбор HTML/PDF |

Обычный запуск производится через `ScheduleApplication`. Для него по-прежнему используется PostgreSQL; настройки в `src/main/resources/application.properties` не менялись.

## Тестирование

Тесты написаны на JUnit Jupiter. Mockito подменяет сетевые зависимости, MockMvc проверяет HTTP-запросы, а интеграционные тесты используют отдельную H2 в памяти.

Доступность сайта ВятГУ, запуск отдельного сервера и пароль от PostgreSQL для тестов не требуются. H2 используется **только** в тестах.

| Раздел | Что проверяется |
| --- | --- |
| [model](src/test/java/ru/vyatsu/schedule/model) | Двусторонние связи и замена зависимой записи |
| [service](src/test/java/ru/vyatsu/schedule/service) | DTO, проверки, выбор периода, обработка сбоя источника |
| [controller](src/test/java/ru/vyatsu/schedule/controller) | HTTP-методы, параметры и коды ошибок парсера/импорта |
| [parser](src/test/java/ru/vyatsu/schedule/parser) | Каталог, регулярные выражения, реальный разбор локального PDF |
| [integration](src/test/java/ru/vyatsu/schedule/integration) | CRUD, связи, транзакции, дедупликация и сквозной импорт |
| ScheduleApplicationTests | Загрузка Spring с тестовой БД |

Тестовые файлы: [src/test/resources](src/test/resources). Подробнее: [описание тестов](src/test/java/ru/vyatsu/schedule/README.md).

### Запуск

В PowerShell из корня проекта с JDK 25:

```powershell
.\mvnw.cmd clean verify
```

Или, если Maven установлен отдельно:

```powershell
mvn clean verify
```

- `clean` удаляет предыдущие результаты сборки.
- `test` запускает тесты через Maven Surefire (входит в `verify`).
- `verify` также формирует отчёт JaCoCo.

Только один класс:

```powershell
.\mvnw.cmd "-Dtest=RestApiTest" test
```

## Результаты и покрытие

| Файл | Назначение |
| --- | --- |
| `target/surefire-reports/` | Отчёты о выполнении тестов |
| `target/jacoco.exec` | Данные о выполнении байткода |
| `target/site/jacoco/index.html` | Интерактивный HTML-отчёт покрытия |
| `target/site/jacoco/jacoco.xml` | Машиночитаемый отчёт |
| `target/site/jacoco/jacoco.csv` | Табличные данные покрытия |

Открытие HTML-отчёта после успешного `verify`:

```powershell
Start-Process .\target\site\jacoco\index.html
```

В JaCoCo строка зелёного цвета означает выполненный код, красная — невыполненный, жёлтая — частично покрытую строку/ветвление. Можно перейти в конкретный пакет и класс.

Не задаётся искусственный порог покрытия: сначала нужно получить фактический результат. Сгенерированные Lombok методы отмечаются `@lombok.Generated`, чтобы автоматически созданные геттеры и сеттеры не искажали оценку написанной вручную логики.

## GitHub Actions

[.github/workflows/ci.yml](.github/workflows/ci.yml) — автоматическая сборка и проверка на JDK 25 по аналогии с лабораторной № 5. Запуск при push и pull request в ветку `main`, также вручную.

В разделе Actions доступны:
- таблица с количеством тестов и фактическими процентами покрытия;
- артефакт `test-reports`;
- артефакт `coverage-report`, содержащий полный HTML-отчёт.

### Публикация покрытия на GitHub Pages (необязательно)

1. В репозитории открыть Settings → Pages → Build and deployment → Source → GitHub Actions.
2. Добавить переменную репозитория Settings → Secrets and variables → Actions → Variables: `PUBLISH_COVERAGE=true`.
3. Запустить workflow Java CI (Run workflow) в ветке `main`.

В результате HTML-отчёт публикуется по адресу, который GitHub покажет в задаче Publish coverage report. После публикации ссылку можно добавить в README. По умолчанию публикация отключена, CI и артефакты работают отдельно.

## Ограничения

Интеграционные тесты проверяют работу Hibernate и связей с H2, а не все специфические особенности PostgreSQL. Парсер проверяется на специально составленных локальных HTML/PDF, а внешние сетевые ошибки имитируются Mockito. Ранее выполненные curl-тесты реального PostgreSQL остаются в исходном проекте.

Фактические результаты нового набора необходимо получить запуском Maven на JDK 25. В окружении подготовки JDK 21 и Maven Wrapper не смог загрузить Maven.
