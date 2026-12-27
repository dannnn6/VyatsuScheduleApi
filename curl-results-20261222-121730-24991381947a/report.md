# Результаты проверки REST API через curl

Адрес: `http://localhost:8080`. Метка тестовых записей: `24991381947a`.
Пройдено: **54 из 54**. Выполнено основных проверок: 54. Остальные не запускались после ошибки.

| № | Сценарий | Метод | Ожидалось | Получено | Результат | Ответ |
|---|---|---|---|---|---|---|
| 01 | Создать преподавателя 1 | POST | 201 | 201 | Пройдено | [01](responses\01.json) |
| 02 | Создать преподавателя 2 | POST | 201 | 201 | Пройдено | [02](responses\02.json) |
| 03 | Все преподаватели | GET | 200 | 200 | Пройдено | [03](responses\03.json) |
| 04 | Преподаватель по ID | GET | 200 | 200 | Пройдено | [04](responses\04.json) |
| 05 | Поиск по фамилии | GET | 200 | 200 | Пройдено | [05](responses\05.json) |
| 06 | Изменить преподавателя по ID | PUT | 200 | 200 | Пройдено | [06](responses\06.json) |
| 07 | Изменить по фамилии | PUT | 200 | 200 | Пройдено | [07](responses\07.json) |
| 08 | Создать группу 1 | POST | 201 | 201 | Пройдено | [08](responses\08.json) |
| 09 | Создать группу 2 | POST | 201 | 201 | Пройдено | [09](responses\09.json) |
| 10 | Все группы | GET | 200 | 200 | Пройдено | [10](responses\10.json) |
| 11 | Группа по ID | GET | 200 | 200 | Пройдено | [11](responses\11.json) |
| 12 | Поиск группы по названию | GET | 200 | 200 | Пройдено | [12](responses\12.json) |
| 13 | Изменить группу по ID | PUT | 200 | 200 | Пройдено | [13](responses\13.json) |
| 14 | Изменить группу по названию | PUT | 200 | 200 | Пройдено | [14](responses\14.json) |
| 15 | Создать общую лекцию | POST | 201 | 201 | Пройдено | [15](responses\15.json) |
| 16 | Создать второе занятие | POST | 201 | 201 | Пройдено | [16](responses\16.json) |
| 17 | Все занятия | GET | 200 | 200 | Пройдено | [17](responses\17.json) |
| 18 | Занятие по ID | GET | 200 | 200 | Пройдено | [18](responses\18.json) |
| 19 | Поиск занятия по названию | GET | 200 | 200 | Пройдено | [19](responses\19.json) |
| 20 | Поиск занятий по дате | GET | 200 | 200 | Пройдено | [20](responses\20.json) |
| 21 | Изменение по ID: убрать группу | PUT | 200 | 200 | Пройдено | [21](responses\21.json) |
| 22 | Изменение по названию: вернуть группу | PUT | 200 | 200 | Пройдено | [22](responses\22.json) |
| 23 | Создать сведения о лекции | POST | 201 | 201 | Пройдено | [23](responses\23.json) |
| 24 | Создать сведения о семинаре | POST | 201 | 201 | Пройдено | [24](responses\24.json) |
| 25 | Все сведения | GET | 200 | 200 | Пройдено | [25](responses\25.json) |
| 26 | Сведения по ID | GET | 200 | 200 | Пройдено | [26](responses\26.json) |
| 27 | Поиск по аудитории | GET | 200 | 200 | Пройдено | [27](responses\27.json) |
| 28 | Изменить сведения по ID | PUT | 200 | 200 | Пройдено | [28](responses\28.json) |
| 29 | Изменить сведения по аудитории | PUT | 200 | 200 | Пройдено | [29](responses\29.json) |
| 30 | Связь 1:1: сведения занятия | GET | 200 | 200 | Пройдено | [30](responses\30.json) |
| 31 | Назначить первого преподавателя второму занятию | PUT | 200 | 200 | Пройдено | [31](responses\31.json) |
| 32 | Связь 1:N: два занятия преподавателя | GET | 200 | 200 | Пройдено | [32](responses\32.json) |
| 33 | Вернуть преподавателя семинара | PUT | 200 | 200 | Пройдено | [33](responses\33.json) |
| 34 | Связь M:N: группы занятия | GET | 200 | 200 | Пройдено | [34](responses\34.json) |
| 35 | Связь M:N: расписание группы | GET | 200 | 200 | Пройдено | [35](responses\35.json) |
| 36 | Дубликат преподавателя | POST | 409 | 409 | Пройдено | [36](responses\36.json) |
| 37 | Отсутствует обязательная фамилия | POST | 400 | 400 | Пройдено | [37](responses\37.json) |
| 38 | Несуществующий преподаватель | GET | 404 | 404 | Пройдено | [38](responses\38.json) |
| 39 | Запрет удаления преподавателя с занятиями | DELETE | 409 | 409 | Пройдено | [39](responses\39.json) |
| 40 | Нарушение связи 1:1 | POST | 409 | 409 | Пройдено | [40](responses\40.json) |
| 41 | Создать однофамильца | POST | 201 | 201 | Пройдено | [41](responses\41.json) |
| 42 | Неоднозначное изменение по фамилии | PUT | 409 | 409 | Пройдено | [42](responses\42.json) |
| 43 | Неоднозначное удаление по фамилии | DELETE | 409 | 409 | Пройдено | [43](responses\43.json) |
| 44 | Удалить однофамильца | DELETE | 204 | 204 | Пройдено | [44](responses\44.json) |
| 45 | Удалить сведения по ID | DELETE | 204 | 204 | Пройдено | [45](responses\45.json) |
| 46 | Удалить сведения по аудитории | DELETE | 204 | 204 | Пройдено | [46](responses\46.json) |
| 47 | Удалить занятие по ID | DELETE | 204 | 204 | Пройдено | [47](responses\47.json) |
| 48 | Удалить занятие по названию | DELETE | 204 | 204 | Пройдено | [48](responses\48.json) |
| 49 | Удалить группу по ID | DELETE | 204 | 204 | Пройдено | [49](responses\49.json) |
| 50 | Удалить группу по названию | DELETE | 204 | 204 | Пройдено | [50](responses\50.json) |
| 51 | Удалить преподавателя по ID | DELETE | 204 | 204 | Пройдено | [51](responses\51.json) |
| 52 | Удалить преподавателя по фамилии | DELETE | 204 | 204 | Пройдено | [52](responses\52.json) |
| 53 | Проверить удаление преподавателя | GET | 404 | 404 | Пройдено | [53](responses\53.json) |
| 54 | Проверить удаление занятия | GET | 404 | 404 | Пройдено | [54](responses\54.json) |

## Выполненные команды

Команды сохранены как доказательство запуска; не повторять их с удалёнными ID.

### 01. Создать преподавателя 1

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\01.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\01.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\01.json' 'http://localhost:8080/api/teachers'
```

Тело запроса:
```json
{
  "surname": "CurlTestA-24991381947a",
  "initials": "И.И."
}
```

### 02. Создать преподавателя 2

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\02.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\02.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\02.json' 'http://localhost:8080/api/teachers'
```

Тело запроса:
```json
{
  "surname": "CurlTestB-24991381947a",
  "initials": "А.А."
}
```

### 03. Все преподаватели

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\03.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\03.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers'
```

### 04. Преподаватель по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\04.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\04.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/17'
```

### 05. Поиск по фамилии

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\05.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\05.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/by-surname?surname=CurlTestA-24991381947a'
```

### 06. Изменить преподавателя по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\06.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\06.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\06.json' 'http://localhost:8080/api/teachers/17'
```

Тело запроса:
```json
{
  "surname": "CurlTestA-24991381947a",
  "initials": "А.И."
}
```

### 07. Изменить по фамилии

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\07.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\07.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\07.json' 'http://localhost:8080/api/teachers/by-surname?surname=CurlTestA-24991381947a'
```

Тело запроса:
```json
{
  "surname": "CurlTestA-24991381947a",
  "initials": "И.И."
}
```

### 08. Создать группу 1

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\08.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\08.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\08.json' 'http://localhost:8080/api/groups'
```

Тело запроса:
```json
{
  "name": "CurlGroupA-24991381947a"
}
```

### 09. Создать группу 2

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\09.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\09.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\09.json' 'http://localhost:8080/api/groups'
```

Тело запроса:
```json
{
  "name": "CurlGroupB-24991381947a"
}
```

### 10. Все группы

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\10.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\10.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/groups'
```

### 11. Группа по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\11.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\11.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/groups/5'
```

### 12. Поиск группы по названию

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\12.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\12.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/groups/by-name?name=CurlGroupA-24991381947a'
```

### 13. Изменить группу по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\13.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\13.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\13.json' 'http://localhost:8080/api/groups/5'
```

Тело запроса:
```json
{
  "name": "CurlGroupA-24991381947a-new"
}
```

### 14. Изменить группу по названию

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\14.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\14.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\14.json' 'http://localhost:8080/api/groups/by-name?name=CurlGroupA-24991381947a-new'
```

Тело запроса:
```json
{
  "name": "CurlGroupA-24991381947a"
}
```

### 15. Создать общую лекцию

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\15.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\15.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\15.json' 'http://localhost:8080/api/lessons'
```

Тело запроса:
```json
{
  "title": "CurlLessonA-24991381947a",
  "lessonType": "Лекция",
  "lessonDate": "2026-12-22",
  "startTime": "08:20",
  "endTime": "09:50",
  "teacherId": 17,
  "groupIds": [
    5,
    6
  ]
}
```

### 16. Создать второе занятие

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\16.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\16.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\16.json' 'http://localhost:8080/api/lessons'
```

Тело запроса:
```json
{
  "title": "CurlLessonB-24991381947a",
  "lessonType": "Семинар",
  "lessonDate": "2026-12-22",
  "startTime": "10:00",
  "endTime": "11:30",
  "teacherId": 18,
  "groupIds": [
    5
  ]
}
```

### 17. Все занятия

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\17.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\17.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons'
```

### 18. Занятие по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\18.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\18.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/42'
```

### 19. Поиск занятия по названию

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\19.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\19.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/by-title?title=CurlLessonA-24991381947a'
```

### 20. Поиск занятий по дате

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\20.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\20.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/by-date?date=2026-12-22'
```

### 21. Изменение по ID: убрать группу

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\21.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\21.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\21.json' 'http://localhost:8080/api/lessons/42'
```

Тело запроса:
```json
{
  "title": "CurlLessonA-24991381947a",
  "lessonType": "Лекция",
  "lessonDate": "2026-12-22",
  "startTime": "08:20",
  "endTime": "09:50",
  "teacherId": 17,
  "groupIds": [
    5
  ]
}
```

### 22. Изменение по названию: вернуть группу

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\22.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\22.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\22.json' 'http://localhost:8080/api/lessons/by-title?title=CurlLessonA-24991381947a'
```

Тело запроса:
```json
{
  "title": "CurlLessonA-24991381947a",
  "lessonType": "Лекция",
  "lessonDate": "2026-12-22",
  "startTime": "08:20",
  "endTime": "09:50",
  "teacherId": 17,
  "groupIds": [
    5,
    6
  ]
}
```

### 23. Создать сведения о лекции

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\23.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\23.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\23.json' 'http://localhost:8080/api/details'
```

Тело запроса:
```json
{
  "lessonId": 42,
  "room": "CurlRoomA-24991381947a",
  "subgroup": null,
  "note": "Потоковая лекция"
}
```

### 24. Создать сведения о семинаре

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\24.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\24.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\24.json' 'http://localhost:8080/api/details'
```

Тело запроса:
```json
{
  "lessonId": 43,
  "room": "CurlRoomB-24991381947a",
  "subgroup": "01",
  "note": "Тестовая запись"
}
```

### 25. Все сведения

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\25.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\25.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/details'
```

### 26. Сведения по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\26.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\26.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/details/42'
```

### 27. Поиск по аудитории

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\27.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\27.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/details/by-room?room=CurlRoomA-24991381947a'
```

### 28. Изменить сведения по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\28.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\28.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\28.json' 'http://localhost:8080/api/details/42'
```

Тело запроса:
```json
{
  "lessonId": 42,
  "room": "CurlRoomC-24991381947a",
  "subgroup": null,
  "note": "Потоковая лекция"
}
```

### 29. Изменить сведения по аудитории

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\29.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\29.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\29.json' 'http://localhost:8080/api/details/by-room?room=CurlRoomC-24991381947a'
```

Тело запроса:
```json
{
  "lessonId": 42,
  "room": "CurlRoomA-24991381947a",
  "subgroup": null,
  "note": "Потоковая лекция"
}
```

### 30. Связь 1:1: сведения занятия

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\30.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\30.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/42/details'
```

### 31. Назначить первого преподавателя второму занятию

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\31.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\31.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\31.json' 'http://localhost:8080/api/lessons/43'
```

Тело запроса:
```json
{
  "title": "CurlLessonB-24991381947a",
  "lessonType": "Семинар",
  "lessonDate": "2026-12-22",
  "startTime": "10:00",
  "endTime": "11:30",
  "teacherId": 17,
  "groupIds": [
    5
  ]
}
```

### 32. Связь 1:N: два занятия преподавателя

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\32.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\32.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/17/lessons'
```

### 33. Вернуть преподавателя семинара

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\33.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\33.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\33.json' 'http://localhost:8080/api/lessons/43'
```

Тело запроса:
```json
{
  "title": "CurlLessonB-24991381947a",
  "lessonType": "Семинар",
  "lessonDate": "2026-12-22",
  "startTime": "10:00",
  "endTime": "11:30",
  "teacherId": 18,
  "groupIds": [
    5
  ]
}
```

### 34. Связь M:N: группы занятия

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\34.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\34.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/42/groups'
```

### 35. Связь M:N: расписание группы

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\35.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\35.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/groups/5/schedule?start=2026-12-22&end=2026-12-22'
```

### 36. Дубликат преподавателя

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\36.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\36.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\36.json' 'http://localhost:8080/api/teachers'
```

Тело запроса:
```json
{
  "surname": "CurlTestA-24991381947a",
  "initials": "И.И."
}
```

### 37. Отсутствует обязательная фамилия

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\37.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\37.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\37.json' 'http://localhost:8080/api/teachers'
```

Тело запроса:
```json
{
  "initials": "И.И."
}
```

### 38. Несуществующий преподаватель

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\38.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\38.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/9223372036854775807'
```

### 39. Запрет удаления преподавателя с занятиями

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\39.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\39.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/17'
```

### 40. Нарушение связи 1:1

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\40.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\40.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\40.json' 'http://localhost:8080/api/details'
```

Тело запроса:
```json
{
  "lessonId": 42,
  "room": "CurlRoomC-24991381947a"
}
```

### 41. Создать однофамильца

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'POST' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\41.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\41.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\41.json' 'http://localhost:8080/api/teachers'
```

Тело запроса:
```json
{
  "surname": "CurlTestA-24991381947a",
  "initials": "О.О."
}
```

### 42. Неоднозначное изменение по фамилии

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'PUT' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\42.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\42.json' '--write-out' '%{http_code}' '--header' 'Content-Type: application/json' '--data-binary' '@D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\requests\42.json' 'http://localhost:8080/api/teachers/by-surname?surname=CurlTestA-24991381947a'
```

Тело запроса:
```json
{
  "surname": "CurlTestA-24991381947a",
  "initials": "Б.Б."
}
```

### 43. Неоднозначное удаление по фамилии

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\43.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\43.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/by-surname?surname=CurlTestA-24991381947a'
```

### 44. Удалить однофамильца

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\44.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\44.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/19'
```

### 45. Удалить сведения по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\45.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\45.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/details/42'
```

### 46. Удалить сведения по аудитории

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\46.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\46.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/details/by-room?room=CurlRoomB-24991381947a'
```

### 47. Удалить занятие по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\47.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\47.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/42'
```

### 48. Удалить занятие по названию

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\48.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\48.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/by-title?title=CurlLessonB-24991381947a'
```

### 49. Удалить группу по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\49.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\49.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/groups/5'
```

### 50. Удалить группу по названию

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\50.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\50.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/groups/by-name?name=CurlGroupB-24991381947a'
```

### 51. Удалить преподавателя по ID

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\51.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\51.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/17'
```

### 52. Удалить преподавателя по фамилии

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'DELETE' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\52.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\52.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/by-surname?surname=CurlTestB-24991381947a'
```

### 53. Проверить удаление преподавателя

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\53.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\53.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/teachers/17'
```

### 54. Проверить удаление занятия

```powershell
& 'C:\WINDOWS\system32\curl.exe' '--silent' '--show-error' '--max-time' '60' '--noproxy' 'localhost,127.0.0.1' '--request' 'GET' '--dump-header' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\54.headers.txt' '--output' 'D:\Ucheba\Java\VyatsuScheduleApi\curl-results-20261222-121730-24991381947a\responses\54.json' '--write-out' '%{http_code}' 'http://localhost:8080/api/lessons/42'
```

## Очистка

Известные неудалённые тестовые ID: `{}`.
При прерванном ответе POST запись могла создаться без известного ID. Проверь метку текущего запуска, если остались записи.
