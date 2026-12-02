package com.example.demo;

import com.example.demo.dto.request.RegisterRequest;
import com.example.demo.service.UserService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;
import javax.sql.DataSource;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "demo.classroom-admin.enabled=false",
    "spring.datasource.url=jdbc:h2:mem:student_access;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
    "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Execution(ExecutionMode.SAME_THREAD)
class DemoApplicationTests {
    @Autowired WebApplicationContext context;
    @Autowired @Qualifier("springSecurityFilterChain") Filter security;
    @Autowired UserService users;
    @Autowired DataSource dataSource;
    @Autowired JdbcTemplate sql;
    @Autowired ObjectMapper json;
    MockMvc mvc;
    Long adminId;
    Long teacherId;
    Long studentUserId;
    static final String PASSWORD = "TrainingPass123";

    // The PostgreSQL runner creates, migrates and owns a unique schema for this test run.
    // Setting a JDBC URL alone can never redirect the destructive test fixtures.
    private static final String POSTGRES_SCHEMA = System.getenv("DEMO_OWNERSHIP_TEST_SCHEMA");

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry properties) {
        if (POSTGRES_SCHEMA == null) return;
        if (!POSTGRES_SCHEMA.matches("demo_ownership_test_[a-f0-9]{32}")) {
            throw new IllegalStateException("Invalid private PostgreSQL test schema");
        }
        properties.add("spring.datasource.url", () -> "jdbc:postgresql://" + System.getenv("PGHOST") + ":"
            + System.getenv("PGPORT") + "/" + System.getenv("PGDATABASE") + "?currentSchema=" + POSTGRES_SCHEMA);
        properties.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        properties.add("spring.datasource.username", () -> System.getenv("PGUSER"));
        properties.add("spring.datasource.password", () -> System.getenv("PGPASSWORD"));
        properties.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    private void verifyTestSchema() {
        if (POSTGRES_SCHEMA != null) {
            assertThat(sql.queryForObject("select current_schema()", String.class)).isEqualTo(POSTGRES_SCHEMA);
        }
    }

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(security).build();
        verifyTestSchema();
        if (sql.queryForObject("select count(*) from roles", Integer.class) == 0) {
            new ResourceDatabasePopulator(new FileSystemResource("db/migrations/001_default_access.sql"),
                new FileSystemResource("db/migrations/002_mapping_permissions.sql")).execute(dataSource);
        }
        adminId = account("admin");
        teacherId = account("teacher");
        studentUserId = account("student");
        users.assignRoles(adminId, Set.of("ADMIN"));
        users.assignRoles(teacherId, Set.of("TEACHER"));
    }

    @AfterEach
    void clearTestDatabase() {
        verifyTestSchema();
        // Each HTTP request opens and commits its own service transaction.
        for (String table : List.of("student_link_requests", "students", "user_roles", "role_permissions", "users", "roles", "permissions")) {
            sql.update("delete from " + table);
        }
    }

    Long account(String username) {
        return users.registerUser(new RegisterRequest(username, username + "@school.test", PASSWORD)).id();
    }

    @Test
    void classroomSeederBootstrapsOnceAndRejectsAnUnverifiedAccount() throws Exception {
        sql.update("delete from user_roles where user_id = ?", adminId);
        assertThatThrownBy(() -> users.seedFirstAdmin(
            new RegisterRequest("student", "student@school.test", "WrongPassword123")))
            .isInstanceOf(IllegalStateException.class);
        assertThat(users.get(studentUserId).roles()).containsExactly("STUDENT");

        var account = new RegisterRequest("classroom_admin", "classroom-admin@example.test", PASSWORD);
        users.seedFirstAdmin(account);
        Long id = users.ownProfile(account.username()).id();
        users.seedFirstAdmin(account);
        assertThat(users.ownProfile(account.username()).id()).isEqualTo(id);
        assertThat(users.get(id).roles()).containsExactly("ADMIN");
        mvc.perform(as(get("/api/users"), account.username())).andExpect(status().isOk());
    }

    MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request, String username) {
        return request.header("Authorization", "Basic " + Base64.getEncoder().encodeToString(
            (username + ":" + PASSWORD).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    }
    MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request) throws Exception {
        MvcResult response = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        var token = json.readTree(response.getResponse().getContentAsString());
        var session = (MockHttpSession) response.getRequest().getSession(false);
        return request.session(session).header(token.get("headerName").asText(), token.get("token").asText());
    }
    ResultActions write(MockHttpServletRequestBuilder method, String name, String body) throws Exception {
        return mvc.perform(withCsrf(as(method, name).contentType("application/json").content(body)));
    }
    static String academic(int id) {
        return """
            {"id":%d,"name":"Arun","department":"CSE","rollNumber":"CSE%d"}
            """.formatted(id, id);
    }

    @Test
    void publicRegistrationHashesCredentialsAndCannotGrantRoles() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("home"));
        mvc.perform(head("/")).andExpect(status().isOk());
        mvc.perform(get("/api/exception/divide?a=8&b=2")).andExpect(status().isOk()).andExpect(content().string("4"));
        mvc.perform(get("/api/exception/divide?a=8&b=0")).andExpect(status().isBadRequest());
        mvc.perform(as(get("/test"), "student")).andExpect(status().isOk());
        String registration = """
            {"username":"  ARUN  ","email":"ARUN@school.test","password":"TrainingPass123","roles":["ADMIN"],"enabled":false}
            """;
        mvc.perform(post("/api/auth/register").contentType("application/json").content(registration))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.username").value("arun"))
            .andExpect(jsonPath("$.email").value("arun@school.test")).andExpect(jsonPath("$.roles.length()").value(1))
            .andExpect(jsonPath("$.role").value("STUDENT")).andExpect(jsonPath("$.enabled").value(true))
            .andExpect(jsonPath("$.password").doesNotExist());
        String hash = sql.queryForObject("select password from users where username='arun'", String.class);
        assertThat(hash).startsWith("$2").hasSize(60);
        mvc.perform(as(get("/api/profile/account"), "ARUN")).andExpect(status().isOk());
        mvc.perform(post("/api/auth/register").contentType("application/json").content(registration)).andExpect(status().isConflict());
        mvc.perform(get("/api/students")).andExpect(status().isUnauthorized())
            .andExpect(header().exists("WWW-Authenticate"));
        mvc.perform(get("/api/profile/account").header("X-Requested-With", "XMLHttpRequest"))
            .andExpect(status().isUnauthorized()).andExpect(header().doesNotExist("WWW-Authenticate"));
        mvc.perform(get("/api/profile/account").accept("text/html"))
            .andExpect(status().isUnauthorized()).andExpect(header().doesNotExist("WWW-Authenticate"));
        mvc.perform(as(get("/api/profile"), "unknown")).andExpect(status().isUnauthorized());
        mvc.perform(as(get("/api/users"), "student")).andExpect(status().isForbidden());
        mvc.perform(as(patch("/api/profile"), "student").contentType("application/json").content("{}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void preservesStudentCrudAndChecksBulkPermissionsIndependently() throws Exception {
        write(post("/api/students"), "teacher", academic(101)).andExpect(status().isCreated());
        for (String path : List.of("/api/students","/api/student?id=101","/api/students/101",
             "/api/students/filter?department=cse","/api/students/search?department=CSE&minId=100&maxId=103",
             "/api/departments/cse/students/101","/api/departments/CSE/students?name=Arun")) {
            mvc.perform(as(get(path), "teacher")).andExpect(status().isOk());
            mvc.perform(as(get(path), "student")).andExpect(status().isForbidden());
        }
        write(put("/api/students/101"), "teacher", academic(101)).andExpect(status().isOk());
        write(patch("/api/students/101"), "teacher", "{\"name\":\"Anu\"}").andExpect(jsonPath("$.name").value("Anu"));
        write(post("/api/students"), "teacher", academic(101)).andExpect(status().isConflict());
        write(post("/api/students/bulk"), "teacher", "[]").andExpect(status().isForbidden());
        write(post("/api/students/bulk"), "admin", "[" + academic(102) + "," + academic(101) + "]")
            .andExpect(status().isConflict());
        mvc.perform(as(get("/api/students/102"), "teacher")).andExpect(status().isNotFound());
        write(post("/api/students/bulk"), "admin", "[" + academic(102) + "]").andExpect(status().isCreated());
        write(delete("/api/students/101"), "teacher", "").andExpect(status().isForbidden());
        write(delete("/api/students/bulk?ids=101,102"), "teacher", "").andExpect(status().isForbidden());
        write(delete("/api/students/bulk?ids=102"), "admin", "").andExpect(status().isNoContent());
        write(delete("/api/students/101"), "admin", "").andExpect(status().isNoContent());
    }

    @Test
    void studentsRequestTheirOwnProfileAndOnlyAnAdminCanApproveAMatchingRecord() throws Exception {
        String submit = "/api/profile/link-requests";
        String review = "/api/admin/student-link-requests";
        write(post("/api/students"), "admin", academic(101)).andExpect(status().isCreated());
        write(post("/api/students"), "admin", academic(102)).andExpect(status().isCreated());
        write(post(submit), "teacher", "{\"rollNumber\":\"CSE101\"}").andExpect(status().isForbidden());
        write(post(submit), "student", "{\"rollNumber\":\" \"}").andExpect(status().isBadRequest());
        var submitted = write(post(submit), "student", "{\"rollNumber\":\" CSE101 \"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PENDING")).andReturn();
        long requestId = json.readTree(submitted.getResponse().getContentAsString()).get("id").asLong();
        write(post(submit), "student", "{\"rollNumber\":\"cse101\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(requestId));
        write(post(submit), "student", "{\"rollNumber\":\"CSE102\"}").andExpect(status().isConflict());
        mvc.perform(as(get(review), "student")).andExpect(status().isForbidden());
        mvc.perform(as(get(review), "admin")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(as(get("/api/profile/account"), "student"))
            .andExpect(jsonPath("$.linkRequest.rollNumber").value("CSE101"));
        write(put(review + "/" + requestId + "/approve"), "student", "{\"studentId\":101}")
            .andExpect(status().isForbidden());
        write(put(review + "/" + requestId + "/approve"), "admin", "{\"studentId\":102}")
            .andExpect(status().isConflict());
        write(put(review + "/" + requestId + "/reject"), "admin", "").andExpect(status().isNoContent());
        mvc.perform(as(get("/api/profile/account"), "student"))
            .andExpect(jsonPath("$.linkRequest.status").value("REJECTED"));

        var resubmitted = write(post(submit), "student", "{\"rollNumber\":\"CSE101\"}")
            .andExpect(status().isOk()).andReturn();
        long newId = json.readTree(resubmitted.getResponse().getContentAsString()).get("id").asLong();
        assertThat(newId).isNotEqualTo(requestId);
        for (int attempt = 0; attempt < 2; attempt++) {
            write(put(review + "/" + newId + "/approve"), "admin", "{\"studentId\":101}")
                .andExpect(status().isNoContent());
        }
        mvc.perform(as(get(review), "admin")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(as(get("/api/profile/account"), "student"))
            .andExpect(jsonPath("$.academicProfile.id").value(101));
        write(post(submit), "student", "{\"rollNumber\":\"CSE102\"}").andExpect(status().isConflict());
    }

    @Test
    void academicLinksAreUniqueAndProfilesAreLimitedToTheSignedInUser() throws Exception {
        String studentPath = "/api/users/" + studentUserId + "/student";
        write(post("/api/students"), "admin", academic(101)).andExpect(status().isCreated());
        mvc.perform(as(get("/api/profile/account"), "student")).andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(studentUserId))
            .andExpect(jsonPath("$.canReadDirectory").value(false))
            .andExpect(jsonPath("$.academicProfile").value(org.hamcrest.Matchers.nullValue()));
        write(put(studentPath + "/101"), "student", "").andExpect(status().isForbidden());
        write(put(studentPath + "/101"), "admin", "").andExpect(status().isNoContent());
        write(put("/api/users/" + teacherId + "/student/101"), "admin", "").andExpect(status().isConflict());
        mvc.perform(as(get("/api/profile/student"), "student")).andExpect(jsonPath("$.id").value(101))
            .andExpect(jsonPath("$.user").doesNotExist());
        mvc.perform(as(get("/api/profile/account"), "student"))
            .andExpect(jsonPath("$.academicProfile.id").value(101));
        mvc.perform(as(get("/api/profile/account"), "teacher"))
            .andExpect(jsonPath("$.canReadDirectory").value(true))
            .andExpect(jsonPath("$.academicProfile").value(org.hamcrest.Matchers.nullValue()));
        mvc.perform(as(get("/api/profile/student"), "teacher")).andExpect(status().isNotFound());
        write(patch("/api/profile"), "student", "{\"email\":\"new@school.test\",\"id\":" + adminId + "}")
            .andExpect(jsonPath("$.id").value(studentUserId)).andExpect(jsonPath("$.email").value("new@school.test"));
        write(delete(studentPath), "admin", "").andExpect(status().isNoContent());
        mvc.perform(as(get("/api/profile/student"), "student")).andExpect(status().isNotFound());
        mvc.perform(as(get("/api/students/101"), "admin")).andExpect(status().isOk());
    }

    @Test
    void lastAdminAndPublicRegistrationRoleAreProtected() throws Exception {
        write(put("/api/users/" + adminId + "/enabled"), "admin", "{\"enabled\":false}").andExpect(status().isConflict());
        write(put("/api/users/" + adminId + "/roles"), "admin", "{\"roles\":[\"STUDENT\"]}").andExpect(status().isConflict());
        write(put("/api/roles/STUDENT/permissions"), "admin", "{\"permissions\":[\"USER_DISABLE\"]}")
            .andExpect(status().isConflict());
        write(put("/api/users/" + studentUserId + "/roles"), "teacher", "{\"roles\":[\"ADMIN\"]}")
            .andExpect(status().isForbidden());
        mvc.perform(as(get("/api/permissions"), "admin")).andExpect(jsonPath("$.length()").value(19));
        write(post("/api/roles"), "admin", "{\"name\":\"READER\",\"description\":\"Reads records\"}")
            .andExpect(status().isCreated());
        write(put("/api/roles/READER/permissions"), "admin", "{\"permissions\":[\"STUDENT_READ\"]}")
            .andExpect(status().isOk());
        write(put("/api/users/" + studentUserId + "/roles"), "admin", "{\"roles\":[\"STUDENT\",\"READER\"]}")
            .andExpect(jsonPath("$.roles.length()").value(2));
        mvc.perform(as(get("/api/students"), "student")).andExpect(status().isForbidden());
        write(post("/api/students"), "student", academic(101)).andExpect(status().isForbidden());
    }

    @Test
    void cachedBasicCredentialsCannotRestoreABrowserSessionAfterLogout() throws Exception {
        MockHttpSession session = login("admin");
        mvc.perform(as(get("/api/profile/account"), "teacher")
                .session(session).header("X-Requested-With", "XMLHttpRequest"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("admin"));

        var csrf = mvc.perform(get("/api/auth/csrf").session(session))
            .andExpect(status().isOk()).andReturn();
        var token = json.readTree(csrf.getResponse().getContentAsString());
        mvc.perform(post("/logout").session(session).header("X-Requested-With", "XMLHttpRequest")
                .param(token.get("parameterName").asText(), token.get("token").asText()))
            .andExpect(status().isNoContent());

        mvc.perform(as(get("/api/profile/account"), "admin").header("X-Requested-With", "XMLHttpRequest"))
            .andExpect(status().isUnauthorized()).andExpect(header().doesNotExist("WWW-Authenticate"));
        mvc.perform(as(get("/api/profile/account"), "admin").accept("text/html"))
            .andExpect(status().isUnauthorized()).andExpect(header().doesNotExist("WWW-Authenticate"));
        mvc.perform(as(get("/api/profile/account"), "admin")).andExpect(status().isOk());
    }

    @Test
    void formSessionsLoseAccessWhenPrivilegesChangeOrAccountIsDisabled() throws Exception {
        MockHttpSession session = login("teacher");
        mvc.perform(get("/api/students").session(session)).andExpect(status().isOk());
        users.assignRoles(teacherId, Set.of("STUDENT"));
        mvc.perform(get("/api/students").session(session)).andExpect(status().isUnauthorized());
        mvc.perform(as(get("/api/students"), "teacher")).andExpect(status().isForbidden());

        session = login("teacher");
        users.setEnabled(teacherId, false);
        mvc.perform(get("/api/profile").session(session)).andExpect(status().isUnauthorized());
        mvc.perform(as(get("/api/profile/account"), "teacher")).andExpect(status().isUnauthorized());
    }

    @Test
    void accountAndPermissionAdministrationUseSeparateGrants() throws Exception {
        String registration = """
            {"username":"lecturer","email":"lecturer@school.test","password":"TrainingPass123"}
            """;
        var created = write(post("/api/users"), "admin", registration)
            .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("STUDENT")).andReturn();
        long id = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        write(patch("/api/users/" + id), "admin", "{\"email\":\"instructor@school.test\"}")
            .andExpect(jsonPath("$.email").value("instructor@school.test"));
        write(put("/api/users/" + id + "/roles"), "admin", "{\"roles\":[\"UNKNOWN\"]}")
            .andExpect(status().isBadRequest());
        mvc.perform(as(get("/api/users/" + id), "admin")).andExpect(jsonPath("$.roles[0]").value("STUDENT"));

        String definition = "{\"name\":\"REPORT_READ\",\"description\":\"Read class reports\"}";
        write(post("/api/permissions"), "teacher", definition).andExpect(status().isForbidden());
        write(post("/api/permissions"), "admin", definition).andExpect(status().isCreated());
        write(post("/api/permissions"), "admin", definition).andExpect(status().isConflict());
        mvc.perform(as(get("/api/permissions"), "admin")).andExpect(jsonPath("$.length()").value(20));
        mvc.perform(as(get("/api/roles"), "student")).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/roles"), "admin")).andExpect(jsonPath("$.length()").value(3));

        write(put("/api/users/" + id + "/enabled"), "admin", "{\"enabled\":false}")
            .andExpect(jsonPath("$.enabled").value(false));
        mvc.perform(as(get("/api/profile/account"), "lecturer")).andExpect(status().isUnauthorized());
        write(put("/api/users/" + id + "/enabled"), "admin", "{\"enabled\":true}")
            .andExpect(jsonPath("$.enabled").value(true));
        mvc.perform(as(get("/api/profile/account"), "lecturer")).andExpect(status().isOk());
    }

    @Test
    void editingRolePermissionsRevokesAnExistingSession() throws Exception {
        MockHttpSession session = login("teacher");
        write(put("/api/roles/TEACHER/permissions"), "admin", "{\"permissions\":[\"PROFILE_READ\"]}")
            .andExpect(status().isOk());
        mvc.perform(get("/api/students").session(session)).andExpect(status().isUnauthorized());
        mvc.perform(as(get("/api/students"), "teacher")).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/profile/account"), "teacher")).andExpect(status().isOk());
    }


    private String link(int academicId, long accountId) {
        return "/api/admin/students/" + academicId + "/link-user/" + accountId;
    }

    @Test
    void candidatesEligibilityMissingRecordsAndIdempotence() throws Exception {
        Long other = account("second");
        Long disabled = account("disabled");
        users.setEnabled(disabled, false);
        write(post("/api/students/bulk"), "admin", "[" + academic(101) + "," + academic(205) + "]")
            .andExpect(status().isCreated());

        mvc.perform(as(get("/api/admin/users/unlinked"), "admin")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].username").value("second"))
            .andExpect(jsonPath("$[0].password").doesNotExist());
        mvc.perform(as(get("/api/admin/students/unlinked"), "admin")).andExpect(jsonPath("$.length()").value(2));
        write(put(link(101, -1)), "admin", "").andExpect(status().isNotFound());
        write(put(link(-1, studentUserId)), "admin", "").andExpect(status().isNotFound());
        write(put(link(101, teacherId)), "admin", "").andExpect(status().isConflict());
        write(put(link(101, disabled)), "admin", "").andExpect(status().isConflict());

        write(put(link(101, studentUserId)), "admin", "").andExpect(status().isNoContent());
        write(put(link(101, studentUserId)), "admin", "").andExpect(status().isNoContent());
        write(put(link(205, studentUserId)), "admin", "").andExpect(status().isConflict());
        write(put(link(101, other)), "admin", "").andExpect(status().isConflict());
        mvc.perform(as(get("/api/admin/students/unlinked"), "admin")).andExpect(jsonPath("$[0].id").value(205));
        mvc.perform(as(get("/api/admin/users/unlinked"), "admin")).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(other));

        String unlink = "/api/admin/students/101/link-user";
        write(delete(unlink), "admin", "").andExpect(status().isNoContent());
        write(delete(unlink), "admin", "").andExpect(status().isNoContent());
        write(put(link(101, other)), "admin", "").andExpect(status().isNoContent());
        mvc.perform(as(get("/api/profile"), "student")).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("PROFILE_NOT_LINKED"));
    }

    @Test
    void registrationAndCrudCannotSetOwnershipAndPrincipalSelectsTheProfile() throws Exception {
        String suppliedOwnership = ",\"user_id\":" + studentUserId + ",\"userId\":" + studentUserId
            + ",\"user\":{\"id\":" + studentUserId + "}";
        String payload = academic(101).strip().replace("}", suppliedOwnership + "}");
        write(post("/api/students"), "teacher", payload).andExpect(status().isCreated());
        write(post("/api/students"), "teacher", academic(205)).andExpect(status().isCreated());
        String registration = """
            {"username":"Arun","email":"a@school.test","password":"TrainingPass123","studentId":101,"userId":1}
            """;
        mvc.perform(post("/api/auth/register").contentType("application/json").content(registration))
            .andExpect(status().isCreated());
        mvc.perform(as(get("/api/profile"), "arun")).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("PROFILE_NOT_LINKED"));
        assertThat(sql.queryForObject("select count(*) from students", Integer.class)).isEqualTo(2);
        assertThat(sql.queryForObject("select count(user_id) from students", Integer.class)).isZero();
        Long other = account("other");
        write(put(link(101, studentUserId)), "admin", "").andExpect(status().isNoContent());
        write(put(link(205, other)), "admin", "").andExpect(status().isNoContent());
        String reassignment = academic(101).strip().replace("}", ",\"user_id\":" + other
            + ",\"userId\":" + other + ",\"user\":{\"id\":" + other + "}}");
        write(put("/api/students/101"), "teacher", reassignment).andExpect(status().isOk());
        write(patch("/api/students/101"), "teacher", "{\"name\":\"Anu\",\"user\":null,\"user_id\":null}")
            .andExpect(status().isOk());
        mvc.perform(as(get("/api/profile?studentId=205&userId=" + other), "student"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(101))
            .andExpect(jsonPath("$.name").value("Anu")).andExpect(jsonPath("$.user").doesNotExist());
        mvc.perform(as(get("/api/profile"), "other")).andExpect(jsonPath("$.id").value(205));
        mvc.perform(as(get("/api/students/205"), "student")).andExpect(status().isForbidden());
    }

    @Test
    void administrativeRoleAndSeparatePermissionsAreRequiredIncludingOnOlderUrls() throws Exception {
        write(post("/api/students"), "admin", academic(101)).andExpect(status().isCreated());
        for (String route : List.of("/api/admin/users/unlinked", "/api/admin/students/unlinked")) {
            mvc.perform(get(route)).andExpect(status().isUnauthorized());
            mvc.perform(as(get(route), "student")).andExpect(status().isForbidden());
        }
        // A custom permission grant alone cannot turn a teacher into an administrator.
        sql.update("""
            insert into role_permissions(role_id,permission_id)
            select r.id,p.id from roles r cross join permissions p
            where r.name='TEACHER' and p.name in ('STUDENT_ACCOUNT_LINK','STUDENT_ACCOUNT_UNLINK','USER_UPDATE')
            """);
        write(put(link(101, studentUserId)), "teacher", "").andExpect(status().isForbidden());
        write(put("/api/users/" + studentUserId + "/student/101"), "teacher", "").andExpect(status().isForbidden());
        write(delete("/api/users/" + studentUserId + "/student"), "teacher", "").andExpect(status().isForbidden());
        write(put(link(101, studentUserId)), "admin", "").andExpect(status().isNoContent());
        sql.update("""
            delete from role_permissions where role_id=(select id from roles where name='ADMIN')
            and permission_id=(select id from permissions where name='STUDENT_ACCOUNT_UNLINK')
            """);
        write(delete("/api/admin/students/101/link-user"), "admin", "").andExpect(status().isForbidden());
        mvc.perform(as(get("/api/profile"), "student")).andExpect(jsonPath("$.id").value(101));
    }

    @Test
    void disablingRetainsOwnershipAndRoleRemovalRequiresExplicitUnlink() throws Exception {
        write(post("/api/students"), "admin", academic(101)).andExpect(status().isCreated());
        write(put(link(101, studentUserId)), "admin", "").andExpect(status().isNoContent());
        String rolesPath = "/api/users/" + studentUserId + "/roles";
        write(put(rolesPath), "admin", "{\"roles\":[\"TEACHER\"]}").andExpect(status().isConflict());
        users.setEnabled(studentUserId, false);
        mvc.perform(as(get("/api/profile"), "student")).andExpect(status().isUnauthorized());
        write(put(link(101, studentUserId)), "admin", "").andExpect(status().isNoContent());
        users.setEnabled(studentUserId, true);
        mvc.perform(as(get("/api/profile"), "student")).andExpect(jsonPath("$.id").value(101));
        write(delete("/api/students/101"), "admin", "").andExpect(status().isNoContent());
        mvc.perform(as(get("/api/profile/account"), "student")).andExpect(status().isOk());
        mvc.perform(as(get("/api/profile"), "student")).andExpect(jsonPath("$.code").value("PROFILE_NOT_LINKED"));
        write(put(rolesPath), "admin", "{\"roles\":[\"TEACHER\"]}").andExpect(status().isOk());
    }

    @Test
    void competingMappingsCommitOneOwnerAndIdenticalRequestsConverge() throws Exception {
        write(post("/api/students/bulk"), "admin", "[" + academic(101) + "," + academic(205) + "]")
            .andExpect(status().isCreated());
        Long other = account("other");
        assertThat(race(link(101, studentUserId), link(101, other))).containsExactlyInAnyOrder(204, 409);
        write(delete("/api/admin/students/101/link-user"), "admin", "").andExpect(status().isNoContent());
        assertThat(race(link(101, studentUserId), link(205, studentUserId))).containsExactlyInAnyOrder(204, 409);
        write(delete("/api/users/" + studentUserId + "/student"), "admin", "").andExpect(status().isNoContent());
        assertThat(race(link(101, studentUserId), link(101, studentUserId))).containsExactly(204, 204);
        assertThat(sql.queryForObject("select count(user_id) from students", Integer.class)).isOne();
    }

    private List<Integer> race(String left, String right) throws Exception {
        var start = new java.util.concurrent.CyclicBarrier(2);
        try (var workers = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var futures = new ArrayList<java.util.concurrent.Future<Integer>>();
            for (String url : List.of(left, right)) {
                var request = withCsrf(as(put(url), "admin"));
                futures.add(workers.submit(() -> {
                    start.await(10, java.util.concurrent.TimeUnit.SECONDS);
                    return mvc.perform(request).andReturn().getResponse().getStatus();
                }));
            }
            var statuses = new ArrayList<Integer>();
            for (var future : futures) statuses.add(future.get(20, java.util.concurrent.TimeUnit.SECONDS));
            return statuses;
        }
    }

    MockHttpSession login(String username) throws Exception {
        MvcResult result = mvc.perform(withCsrf(post("/login").param("username", username).param("password", PASSWORD)))
            .andExpect(status().is3xxRedirection()).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
