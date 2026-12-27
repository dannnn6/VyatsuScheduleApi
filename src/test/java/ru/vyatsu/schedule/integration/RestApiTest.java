package ru.vyatsu.schedule.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RestApiTest extends IntegrationTestBase {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private long id(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.id");
        return id.longValue();
    }

    private long teacher(String surname, String initials) throws Exception {
        return id(mvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"surname":"%s","initials":"%s"}
                    """.formatted(surname, initials)))
            .andExpect(status().isCreated()).andReturn());
    }

    private long group(String name) throws Exception {
        return id(mvc.perform(post("/api/groups").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"%s"}
                    """.formatted(name)))
            .andExpect(status().isCreated()).andReturn());
    }

    private String lessonBody(String title, Long teacherId, String groups) {
        return """
            {"title":"%s","lessonType":"Лекция","lessonDate":"2026-12-07",
             "startTime":"08:20","endTime":"09:55","teacherId":%s,"groupIds":[%s]}
            """.formatted(title, teacherId, groups);
    }

    private long lesson(String title, long teacherId, String groups) throws Exception {
        return id(mvc.perform(post("/api/lessons").contentType(MediaType.APPLICATION_JSON)
                .content(lessonBody(title, teacherId, groups)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.imported").value(false)).andReturn());
    }

    private String detailsBody(long lessonId, String room) {
        return """
            {"lessonId":%d,"room":"%s","subgroup":"1","note":"Тест"}
            """.formatted(lessonId, room);
    }

    private long details(long lessonId, String room) throws Exception {
        return id(mvc.perform(post("/api/details").contentType(MediaType.APPLICATION_JSON)
                .content(detailsBody(lessonId, room)))
            .andExpect(status().isCreated()).andReturn());
    }

    @Test
    void teacherCrudByIdAndSurname() throws Exception {
        long first = teacher("Иванов", "и.и.");
        long second = teacher("Петров", "П.П.");

        mvc.perform(get("/api/teachers")).andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/teachers/{id}", first)).andExpect(status().isOk())
            .andExpect(jsonPath("$.initials").value("И.И."));
        mvc.perform(get("/api/teachers/by-surname").param("surname", "иванов"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(put("/api/teachers/{id}", first).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"surname":" Иванов ","initials":"А.А."}
                    """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.surname").value("Иванов"));
        mvc.perform(put("/api/teachers/by-surname").param("surname", "Петров")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"surname":"Сидоров","initials":"П.П."}
                    """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.surname").value("Сидоров"));
        assertEquals("Сидоров", jdbc.queryForObject("SELECT surname FROM teachers WHERE id = ?", String.class, second));

        mvc.perform(delete("/api/teachers/{id}", first)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/teachers/by-surname").param("surname", "Сидоров"))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/teachers/{id}", first)).andExpect(status().isNotFound());
        assertEquals(0, count("teachers"));
    }

    @Test
    void duplicateAndAmbiguousTeacherAreRejected() throws Exception {
        long first = teacher("Иванов", "И.И.");
        long second = teacher("Иванов", "А.А.");

        mvc.perform(post("/api/teachers").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"surname":"Иванов","initials":"И.И."}
                    """))
            .andExpect(status().isConflict());
        mvc.perform(put("/api/teachers/{id}", second).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"surname":"Иванов","initials":"И.И."}
                    """))
            .andExpect(status().isConflict());
        mvc.perform(get("/api/teachers/by-surname").param("surname", "Иванов"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(put("/api/teachers/by-surname").param("surname", "Иванов")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"surname":"Иванов","initials":"О.О."}
                    """))
            .andExpect(status().isConflict());
        mvc.perform(delete("/api/teachers/by-surname").param("surname", "Иванов"))
            .andExpect(status().isConflict());
        mvc.perform(delete("/api/teachers/by-surname").param("surname", "НетТакого"))
            .andExpect(status().isNotFound());
        assertEquals(2, count("teachers"));
        mvc.perform(get("/api/teachers/{id}", first)).andExpect(jsonPath("$.initials").value("И.И."));
    }

    @Test
    void groupCrudByIdAndName() throws Exception {
        long first = group("ФИб-3301-51-00");
        long second = group("ФИб-3301-52-00");

        mvc.perform(get("/api/groups")).andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/groups/{id}", first)).andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("ФИб-3301-51-00"));
        mvc.perform(get("/api/groups/by-name").param("name", "фиб-3301-51-00"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(put("/api/groups/{id}", first).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"ФИб-3301-51-00","externalId":"26248"}
                    """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.externalId").value("26248"));
        mvc.perform(put("/api/groups/by-name").param("name", "ФИб-3301-52-00")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"ФИб-3301-53-00"}
                    """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("ФИб-3301-53-00"));
        assertEquals("ФИб-3301-53-00", jdbc.queryForObject("SELECT name FROM study_groups WHERE id = ?", String.class, second));
        mvc.perform(delete("/api/groups/{id}", first)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/groups/by-name").param("name", "ФИб-3301-53-00"))
            .andExpect(status().isNoContent());
        assertEquals(0, count("study_groups"));
    }

    @Test
    void duplicateExternalIdAndAmbiguousNameAreRejected() throws Exception {
        long first = id(mvc.perform(post("/api/groups").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Группа","externalId":"26248"}
                    """)).andExpect(status().isCreated()).andReturn());
        long second = group("Группа");
        mvc.perform(post("/api/groups").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Другая группа","externalId":"26248"}
                    """)).andExpect(status().isConflict());
        mvc.perform(put("/api/groups/{id}", second).contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Другая группа","externalId":"26248"}
                    """)).andExpect(status().isConflict());
        mvc.perform(put("/api/groups/by-name").param("name", "Группа")
                .contentType(MediaType.APPLICATION_JSON).content("""
                    {"name":"Новое название"}
                    """)).andExpect(status().isConflict());
        mvc.perform(delete("/api/groups/by-name").param("name", "Группа"))
            .andExpect(status().isConflict());
        mvc.perform(get("/api/groups/{id}", first)).andExpect(jsonPath("$.externalId").value("26248"));
        assertEquals(2, count("study_groups"));
    }

    @Test
    void lessonCrudAndRelationships() throws Exception {
        long teacher = teacher("Иванов", "И.И.");
        long first = group("Группа А");
        long second = group("Группа Б");
        long lesson = lesson("Общая лекция", teacher, first + "," + second);
        long seminar = lesson("Семинар", teacher, Long.toString(first));

        mvc.perform(get("/api/lessons")).andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/lessons/{id}", lesson)).andExpect(status().isOk())
            .andExpect(jsonPath("$.teacher.surname").value("Иванов"))
            .andExpect(jsonPath("$.groups", hasSize(2)));
        mvc.perform(get("/api/lessons/by-title").param("title", "общая лекция"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/lessons/by-date").param("date", "2026-12-07"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/teachers/{id}/lessons", teacher)).andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/lessons/{id}/groups", lesson)).andExpect(status().isOk())
            .andExpect(jsonPath("$[*].name", containsInAnyOrder("Группа А", "Группа Б")));
        mvc.perform(get("/api/groups/{id}/schedule", first)
                .param("start", "2026-12-07").param("end", "2026-12-07"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        assertEquals(3, count("lesson_groups"));

        mvc.perform(put("/api/lessons/{id}", lesson).contentType(MediaType.APPLICATION_JSON)
                .content(lessonBody("Общая лекция", teacher, Long.toString(second))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.groups", hasSize(1)));
        assertEquals(2, count("lesson_groups"));
        mvc.perform(put("/api/lessons/by-title").param("title", "Общая лекция")
                .contentType(MediaType.APPLICATION_JSON).content(lessonBody("Общая лекция", teacher, first + "," + second)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.groups", hasSize(2)));
        assertEquals(3, count("lesson_groups"));

        details(lesson, "14-202");
        mvc.perform(delete("/api/lessons/{id}", lesson)).andExpect(status().isNoContent());
        assertEquals(0, count("lesson_details"));
        assertEquals(1, count("lesson_groups"));
        mvc.perform(delete("/api/lessons/by-title").param("title", "Семинар"))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/lessons/{id}", seminar)).andExpect(status().isNotFound());
        assertEquals(0, count("lessons"));
        assertEquals(0, count("lesson_groups"));
        assertEquals(1, count("teachers"));
        assertEquals(2, count("study_groups"));
    }

    @Test
    void detailsCrudAndOneToOneConstraint() throws Exception {
        long teacher = teacher("Иванов", "И.И.");
        long group = group("Группа");
        long first = lesson("Лекция", teacher, Long.toString(group));
        long second = lesson("Практика", teacher, Long.toString(group));

        mvc.perform(get("/api/lessons/{id}/details", first)).andExpect(status().isNotFound());
        long a = details(first, "14-201");
        long b = details(second, "14-202");
        mvc.perform(get("/api/details")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/details/{id}", a)).andExpect(status().isOk())
            .andExpect(jsonPath("$.room").value("14-201"));
        mvc.perform(get("/api/details/by-room").param("room", "14-202"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/lessons/{id}/details", first)).andExpect(status().isOk())
            .andExpect(jsonPath("$.room").value("14-201"));
        mvc.perform(post("/api/details").contentType(MediaType.APPLICATION_JSON)
                .content(detailsBody(first, "14-999"))).andExpect(status().isConflict());
        mvc.perform(put("/api/details/{id}", a).contentType(MediaType.APPLICATION_JSON)
                .content(detailsBody(second, "14-201"))).andExpect(status().isConflict());
        mvc.perform(put("/api/details/{id}", a).contentType(MediaType.APPLICATION_JSON)
                .content(detailsBody(first, "14-203"))).andExpect(status().isOk())
            .andExpect(jsonPath("$.room").value("14-203"));
        mvc.perform(put("/api/details/by-room").param("room", "14-202")
                .contentType(MediaType.APPLICATION_JSON).content(detailsBody(second, "14-204")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.room").value("14-204"));
        mvc.perform(delete("/api/details/{id}", a)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/details/by-room").param("room", "14-204"))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/details/{id}", b)).andExpect(status().isNotFound());
        assertEquals(0, count("lesson_details"));
        assertEquals(2, count("lessons"));
    }

    @Test
    void linkedTeacherAndGroupCannotBeDeleted() throws Exception {
        long teacher = teacher("Иванов", "И.И.");
        long group = group("Группа");
        lesson("Лекция", teacher, Long.toString(group));
        mvc.perform(delete("/api/teachers/{id}", teacher)).andExpect(status().isConflict());
        mvc.perform(delete("/api/groups/{id}", group)).andExpect(status().isConflict());
        assertEquals(1, count("teachers"));
        assertEquals(1, count("study_groups"));
        assertEquals(1, count("lessons"));
    }

    @Test
    void requestValidationRejectsInvalidJsonFields() throws Exception {
        mvc.perform(post("/api/teachers").contentType(MediaType.APPLICATION_JSON)
                .content("{\"initials\":\"И.И.\"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/groups").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Группа","externalId":"abc"}
                    """)).andExpect(status().isBadRequest());
        mvc.perform(post("/api/lessons").contentType(MediaType.APPLICATION_JSON)
                .content(lessonBody("Лекция", null, ""))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/details").contentType(MediaType.APPLICATION_JSON)
                .content("{\"lessonId\":0}")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/lessons/by-date").param("date", "invalid-date"))
            .andExpect(status().isBadRequest());
        assertEquals(0, count("teachers"));
        assertEquals(0, count("study_groups"));
        assertEquals(0, count("lessons"));
    }

    @Test
    void lessonAndScheduleValidateTimeAndReferences() throws Exception {
        long group = group("Группа");
        mvc.perform(post("/api/lessons").contentType(MediaType.APPLICATION_JSON)
                .content(lessonBody("Лекция", null, Long.toString(group)).replace("09:55", "07:00")))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/lessons").contentType(MediaType.APPLICATION_JSON)
                .content(lessonBody("Лекция", Long.MAX_VALUE, Long.toString(group))))
            .andExpect(status().isNotFound());
        mvc.perform(post("/api/lessons").contentType(MediaType.APPLICATION_JSON)
                .content(lessonBody("Лекция", null, Long.toString(Long.MAX_VALUE))))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/groups/{id}/schedule", group).param("start", "2026-12-08").param("end", "2026-12-07"))
            .andExpect(status().isBadRequest());
        mvc.perform(get("/api/groups/{id}/schedule", Long.MAX_VALUE).param("start", "2026-12-07").param("end", "2026-12-08"))
            .andExpect(status().isNotFound());
        mvc.perform(get("/api/teachers/{id}/lessons", Long.MAX_VALUE)).andExpect(status().isNotFound());
        mvc.perform(post("/api/details").contentType(MediaType.APPLICATION_JSON)
                .content(detailsBody(Long.MAX_VALUE, "14-202"))).andExpect(status().isNotFound());
        assertEquals(0, count("lessons"));
    }

    @Test
    void teacherIsOptionalAndEmptySearchReturnsList() throws Exception {
        long group = group("Группа");
        mvc.perform(post("/api/lessons").contentType(MediaType.APPLICATION_JSON)
                .content(lessonBody("Самостоятельная работа", null, Long.toString(group))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.teacher").value(nullValue()));
        mvc.perform(get("/api/teachers/by-surname").param("surname", "НетТакого"))
            .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        assertEquals(1, count("lessons"));
    }
}
