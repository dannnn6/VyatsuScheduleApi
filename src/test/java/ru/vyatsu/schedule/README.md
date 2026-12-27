# Автоматизированные тесты

В тестах используются привычные этапы Arrange, Act, Assert: подготовка данных, вызов проверяемого метода, проверка результата. В тестах HTTP дополнительно проверяются реальные записи в изолированной H2.

| Раздел | Классы |
| --- | --- |
| Контекст | ScheduleApplicationTests |
| [model](model) | LessonTest |
| [service](service) | ApiChecksTest, DtoMapperTest, ScheduleParserServiceTest, ScheduleImportServiceTest |
| [controller](controller) | ParserImportControllerTest |
| [parser](parser) | GroupCatalogParserTest, LessonNormalizerTest, PdfScheduleParserTest, VyatsuDownloaderTest |
| [integration](integration) | RestApiTest, ScheduleImportWriterTest, OfflineImportTest |

Всего в исходниках 71 тестовый метод: 69 обычных и 2 параметризованных (5 и 4 набора данных). Ожидается 78 запусков при полном выполнении. Реальные числа берутся из Surefire после запуска, а не из этой таблицы.

## Как проверяются уровни приложения

- Модульные тесты не поднимают Spring и не подключают БД.
- Тесты контроллеров с MockMvc проверяют преобразование параметров запроса, HTTP-статусы и JSON.
- Интеграционные тесты запускают контекст Spring и настоящие репозитории. Транзакции сервисов выполняются действительно, поэтому можно проверить их откат по количеству и содержимому строк.
- Сквозной тест использует настоящий парсер и настоящий Hibernate. Только получение байтов HTML/PDF заменено заранее подготовленными файлами.

Все тесты: `.\mvnw.cmd clean verify`.
