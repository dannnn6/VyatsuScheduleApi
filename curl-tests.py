"""Проверка лабораторной 6 через установленный curl, без сторонних Python-пакетов."""
import csv
import json
from datetime import datetime
from pathlib import Path
import shutil
import subprocess
import sys
from urllib.parse import urlencode
from uuid import uuid4


BASE = "http://localhost:8080"
CURL = shutil.which("curl.exe") or shutil.which("curl")
TOKEN = uuid4().hex[:12]
OUT = Path(f"curl-results-{datetime.now():%Y%m%d-%H%M%S}-{TOKEN}").resolve()
RESULTS = []
CREATED = {"details": set(), "lessons": set(), "groups": set(), "teachers": set()}


def query(resource, field, value):
    return f"/api/{resource}?{urlencode({field: value})}"


def matches(**fields):
    return lambda data: isinstance(data, dict) and all(data.get(k) == v for k, v in fields.items())


def contains_ids(*ids):
    return lambda data: isinstance(data, list) and set(ids).issubset({x["id"] for x in data})


def group_ids(*ids):
    return lambda data: isinstance(data, dict) and {x["id"] for x in data["groups"]} == set(ids)


def teacher_id(id_):
    return lambda data: isinstance(data, dict) and data["teacher"]["id"] == id_


def ps_quote(value):
    return "'" + str(value).replace("'", "''") + "'"


def register(resource, data):
    # Запоминаем только идентификаторы из ответов POST 201 текущего запуска.
    if isinstance(data, dict) and isinstance(data.get("id"), int) and data["id"] > 0:
        CREATED[resource].add(data["id"])
        return True
    return False


def request(label, method, path, expected, body=None, verify=None, created=None, removed=None):
    number = len(RESULTS) + 1
    stem = f"{number:02d}"
    response_path = OUT / "responses" / f"{stem}.json"
    headers_path = OUT / "responses" / f"{stem}.headers.txt"
    args = [CURL, "--silent", "--show-error", "--max-time", "60", "--noproxy", "localhost,127.0.0.1",
            "--request", method, "--dump-header", str(headers_path), "--output", str(response_path),
            "--write-out", "%{http_code}"]
    request_path = None
    if body is not None:
        request_path = OUT / "requests" / f"{stem}.json"
        request_path.write_text(json.dumps(body, ensure_ascii=False, indent=2), encoding="utf-8")
        args.extend(["--header", "Content-Type: application/json", "--data-binary", "@" + str(request_path)])
    args.append(BASE + path)

    code = None
    data = None
    error = ""
    try:
        process = subprocess.run(args, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=70)
        status = process.stdout.strip()
        code = int(status) if status.isdigit() else None
        if response_path.exists() and response_path.stat().st_size:
            try:
                data = json.loads(response_path.read_text(encoding="utf-8"))
            except (UnicodeError, json.JSONDecodeError):
                pass
        if code == 201 and created and not register(created, data):
            error = "У созданной записи нет корректного ID"
        if code == 204 and removed:
            resource, id_ = removed
            CREATED[resource].discard(id_)
        if process.returncode:
            error = f"curl exit {process.returncode}: {process.stderr.strip()}"
        elif code not in expected:
            error = f"Ожидался HTTP {expected}, получен {code}"
        elif verify is not None:
            try:
                if not verify(data):
                    error = "HTTP-статус верен, но содержимое ответа не соответствует ожиданию"
            except (KeyError, TypeError, ValueError, AttributeError) as ex:
                error = f"Ошибка проверки ответа: {ex}"
    except (OSError, subprocess.TimeoutExpired) as ex:
        error = str(ex)

    RESULTS.append({"number": stem, "name": label, "method": method, "url": BASE + path,
                    "expected": "/".join(map(str, expected)), "actual": code,
                    "result": "Не пройдено" if error else "Пройдено", "error": error,
                    "request": str(request_path.relative_to(OUT)) if request_path else "",
                    "response": str(response_path.relative_to(OUT)), "headers": str(headers_path.relative_to(OUT)),
                    "command": "& " + " ".join(ps_quote(arg) for arg in args)})
    print(f"{stem}. {label}: {code if code is not None else 'нет ответа'} — {RESULTS[-1]['result']}")
    if error:
        raise RuntimeError(error)
    return data


def test(label, method, path, code, body=None, verify=None, created=None, removed=None):
    return request(label, method, path, (code,), body, verify, created, removed)


def run_tests():
    surname1, surname2 = f"CurlTestA-{TOKEN}", f"CurlTestB-{TOKEN}"
    group1, group2 = f"CurlGroupA-{TOKEN}", f"CurlGroupB-{TOKEN}"
    title1, title2 = f"CurlLessonA-{TOKEN}", f"CurlLessonB-{TOKEN}"
    room1, room2, room3 = f"CurlRoomA-{TOKEN}", f"CurlRoomB-{TOKEN}", f"CurlRoomC-{TOKEN}"
    day = datetime.now().date().isoformat()
    teacher1 = {"surname": surname1, "initials": "И.И."}
    teacher2 = {"surname": surname2, "initials": "А.А."}
    s1 = query("teachers/by-surname", "surname", surname1)
    s2 = query("teachers/by-surname", "surname", surname2)
    g1 = query("groups/by-name", "name", group1)
    g2 = query("groups/by-name", "name", group2)
    t1 = query("lessons/by-title", "title", title1)
    t2 = query("lessons/by-title", "title", title2)
    r1 = query("details/by-room", "room", room1)
    r2 = query("details/by-room", "room", room2)
    r3 = query("details/by-room", "room", room3)

    a = test("Создать преподавателя 1", "POST", "/api/teachers", 201, teacher1, matches(**teacher1), "teachers")["id"]
    b = test("Создать преподавателя 2", "POST", "/api/teachers", 201, teacher2, matches(**teacher2), "teachers")["id"]
    test("Все преподаватели", "GET", "/api/teachers", 200, verify=contains_ids(a, b))
    test("Преподаватель по ID", "GET", f"/api/teachers/{a}", 200, verify=matches(id=a, **teacher1))
    test("Поиск по фамилии", "GET", s1, 200, verify=contains_ids(a))
    test("Изменить преподавателя по ID", "PUT", f"/api/teachers/{a}", 200, {**teacher1, "initials": "А.И."}, matches(id=a, initials="А.И."))
    test("Изменить по фамилии", "PUT", s1, 200, teacher1, matches(id=a, **teacher1))

    x = test("Создать группу 1", "POST", "/api/groups", 201, {"name": group1}, matches(name=group1), "groups")["id"]
    y = test("Создать группу 2", "POST", "/api/groups", 201, {"name": group2}, matches(name=group2), "groups")["id"]
    test("Все группы", "GET", "/api/groups", 200, verify=contains_ids(x, y))
    test("Группа по ID", "GET", f"/api/groups/{x}", 200, verify=matches(id=x, name=group1))
    test("Поиск группы по названию", "GET", g1, 200, verify=contains_ids(x))
    renamed = group1 + "-new"
    test("Изменить группу по ID", "PUT", f"/api/groups/{x}", 200, {"name": renamed}, matches(id=x, name=renamed))
    test("Изменить группу по названию", "PUT", query("groups/by-name", "name", renamed), 200, {"name": group1}, matches(id=x, name=group1))

    lesson1 = {"title": title1, "lessonType": "Лекция", "lessonDate": day, "startTime": "08:20", "endTime": "09:50", "teacherId": a, "groupIds": [x, y]}
    lesson2 = {"title": title2, "lessonType": "Семинар", "lessonDate": day, "startTime": "10:00", "endTime": "11:30", "teacherId": b, "groupIds": [x]}
    l = test("Создать общую лекцию", "POST", "/api/lessons", 201, lesson1, group_ids(x, y), "lessons")["id"]
    m = test("Создать второе занятие", "POST", "/api/lessons", 201, lesson2, group_ids(x), "lessons")["id"]
    test("Все занятия", "GET", "/api/lessons", 200, verify=contains_ids(l, m))
    test("Занятие по ID", "GET", f"/api/lessons/{l}", 200, verify=matches(id=l, title=title1, imported=False))
    test("Поиск занятия по названию", "GET", t1, 200, verify=contains_ids(l))
    test("Поиск занятий по дате", "GET", query("lessons/by-date", "date", day), 200, verify=contains_ids(l, m))
    test("Изменение по ID: убрать группу", "PUT", f"/api/lessons/{l}", 200, {**lesson1, "groupIds": [x]}, group_ids(x))
    test("Изменение по названию: вернуть группу", "PUT", t1, 200, lesson1, group_ids(x, y))

    details1 = {"lessonId": l, "room": room1, "subgroup": None, "note": "Потоковая лекция"}
    details2 = {"lessonId": m, "room": room2, "subgroup": "01", "note": "Тестовая запись"}
    d = test("Создать сведения о лекции", "POST", "/api/details", 201, details1, matches(lessonId=l, room=room1), "details")["id"]
    e = test("Создать сведения о семинаре", "POST", "/api/details", 201, details2, matches(lessonId=m, room=room2, subgroup="01"), "details")["id"]
    test("Все сведения", "GET", "/api/details", 200, verify=contains_ids(d, e))
    test("Сведения по ID", "GET", f"/api/details/{d}", 200, verify=matches(id=d, lessonId=l))
    test("Поиск по аудитории", "GET", r1, 200, verify=contains_ids(d))
    test("Изменить сведения по ID", "PUT", f"/api/details/{d}", 200, {**details1, "room": room3}, matches(id=d, room=room3))
    test("Изменить сведения по аудитории", "PUT", r3, 200, details1, matches(id=d, room=room1))

    test("Связь 1:1: сведения занятия", "GET", f"/api/lessons/{l}/details", 200, verify=matches(id=d, lessonId=l))
    test("Назначить первого преподавателя второму занятию", "PUT", f"/api/lessons/{m}", 200, {**lesson2, "teacherId": a}, teacher_id(a))
    test("Связь 1:N: два занятия преподавателя", "GET", f"/api/teachers/{a}/lessons", 200, verify=contains_ids(l, m))
    test("Вернуть преподавателя семинара", "PUT", f"/api/lessons/{m}", 200, lesson2, teacher_id(b))
    test("Связь M:N: группы занятия", "GET", f"/api/lessons/{l}/groups", 200, verify=contains_ids(x, y))
    test("Связь M:N: расписание группы", "GET", f"/api/groups/{x}/schedule?start={day}&end={day}", 200, verify=contains_ids(l, m))

    test("Дубликат преподавателя", "POST", "/api/teachers", 409, teacher1, created="teachers")
    test("Отсутствует обязательная фамилия", "POST", "/api/teachers", 400, {"initials": "И.И."}, created="teachers")
    test("Несуществующий преподаватель", "GET", "/api/teachers/9223372036854775807", 404)
    test("Запрет удаления преподавателя с занятиями", "DELETE", f"/api/teachers/{a}", 409)
    test("Нарушение связи 1:1", "POST", "/api/details", 409, {"lessonId": l, "room": room3}, created="details")
    c = test("Создать однофамильца", "POST", "/api/teachers", 201, {**teacher1, "initials": "О.О."}, matches(surname=surname1, initials="О.О."), "teachers")["id"]
    test("Неоднозначное изменение по фамилии", "PUT", s1, 409, {**teacher1, "initials": "Б.Б."})
    test("Неоднозначное удаление по фамилии", "DELETE", s1, 409)
    test("Удалить однофамильца", "DELETE", f"/api/teachers/{c}", 204, removed=("teachers", c))

    test("Удалить сведения по ID", "DELETE", f"/api/details/{d}", 204, removed=("details", d))
    test("Удалить сведения по аудитории", "DELETE", r2, 204, removed=("details", e))
    test("Удалить занятие по ID", "DELETE", f"/api/lessons/{l}", 204, removed=("lessons", l))
    test("Удалить занятие по названию", "DELETE", t2, 204, removed=("lessons", m))
    test("Удалить группу по ID", "DELETE", f"/api/groups/{x}", 204, removed=("groups", x))
    test("Удалить группу по названию", "DELETE", g2, 204, removed=("groups", y))
    test("Удалить преподавателя по ID", "DELETE", f"/api/teachers/{a}", 204, removed=("teachers", a))
    test("Удалить преподавателя по фамилии", "DELETE", s2, 204, removed=("teachers", b))
    test("Проверить удаление преподавателя", "GET", f"/api/teachers/{a}", 404)
    test("Проверить удаление занятия", "GET", f"/api/lessons/{l}", 404)


def cleanup():
    # Если сценарий прервался, удаляем только записи с ID из ответов POST.
    for resource, ids in CREATED.items():
        for id_ in sorted(ids):
            try:
                request(f"Очистка: {resource}/{id_}", "DELETE", f"/api/{resource}/{id_}", (204, 404))
                ids.discard(id_)
            except RuntimeError as ex:
                print(f"Не удалось удалить тестовую запись {resource}/{id_}: {ex}")


def save_report():
    with (OUT / "results.csv").open("w", encoding="utf-8-sig", newline="") as file:
        writer = csv.DictWriter(file, fieldnames=list(RESULTS[0]) if RESULTS else ["number", "result"], delimiter=";")
        writer.writeheader()
        writer.writerows(RESULTS)
    main = [r for r in RESULTS if not r["name"].startswith("Очистка:")]
    passed = sum(r["result"] == "Пройдено" for r in main)
    lines = ["# Результаты проверки REST API через curl", "", f"Адрес: `{BASE}`. Метка тестовых записей: `{TOKEN}`.",
             f"Пройдено: **{passed} из 54**. Выполнено основных проверок: {len(main)}. Остальные не запускались после ошибки.",
             "", "| № | Сценарий | Метод | Ожидалось | Получено | Результат | Ответ |", "|---|---|---|---|---|---|---|"]
    for r in RESULTS:
        lines.append(f"| {r['number']} | {r['name']} | {r['method']} | {r['expected']} | {r['actual'] or '—'} | {r['result']} | [{r['number']}]({r['response']}) |")
    lines.extend(["", "## Выполненные команды", "", "Команды сохранены как доказательство запуска; не повторять их с удалёнными ID.", ""])
    for r in RESULTS:
        lines.extend([f"### {r['number']}. {r['name']}", "", "```powershell", r["command"], "```", ""])
        if r["request"]:
            lines.extend(["Тело запроса:", "```json", (OUT / r["request"]).read_text(encoding="utf-8"), "```", ""])
        if r["error"]:
            lines.extend([f"Причина: {r['error']}", ""])
    remaining = {resource: sorted(ids) for resource, ids in CREATED.items() if ids}
    lines.extend(["## Очистка", "", f"Известные неудалённые тестовые ID: `{json.dumps(remaining, ensure_ascii=False)}`.",
                  "При прерванном ответе POST запись могла создаться без известного ID. Проверь метку текущего запуска, если остались записи."])
    (OUT / "report.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    return passed == 54 and not remaining


def main():
    if CURL is None:
        print("Не найден curl. Проверь команду curl.exe --version.")
        return 1
    (OUT / "requests").mkdir(parents=True)
    (OUT / "responses").mkdir()
    try:
        run_tests()
    except (RuntimeError, KeyError, TypeError) as ex:
        print(f"Сценарий остановлен: {ex}")
    finally:
        cleanup()
        success = save_report()
        print(f"Результаты: {OUT}")
    return 0 if success else 1


if __name__ == "__main__":
    sys.exit(main())
