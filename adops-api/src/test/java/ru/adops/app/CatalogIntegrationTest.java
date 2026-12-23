package ru.adops.app;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.containers.PostgreSQLContainer;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.mock.web.MockHttpSession;
import java.nio.file.Path;

@Testcontainers(disabledWithoutDocker=true)
@SpringBootTest(properties={"ADOPS_DEV_ROLE=VIEWER","ADOPS_DEV_USERNAME=s0-test-viewer","ADOPS_DEV_PASSWORD=test-password-1234"})
@ActiveProfiles("test")
@AutoConfigureMockMvc
class CatalogIntegrationTest {
    @Container static PostgreSQLContainer<?> pg=new PostgreSQLContainer<>("postgres:17.7-alpine");
    @DynamicPropertySource static void properties(DynamicPropertyRegistry r) {
        r.add("SPRING_DATASOURCE_URL",pg::getJdbcUrl);
        r.add("SPRING_DATASOURCE_USERNAME",pg::getUsername);
        r.add("SPRING_DATASOURCE_PASSWORD",pg::getPassword);
        r.add("adops.catalog.path",()->Path.of("../catalog/rules.json").toAbsolutePath().normalize().toString());
    }
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Test void authenticatedCatalogReadAndImmutableRows() throws Exception {
        mvc.perform(get("/api/v1/catalog/versions/current/rules")).andExpect(status().isUnauthorized());
        mvc.perform(post("/login").param("username","s0-test-viewer").param("password","test-password-1234"))
          .andExpect(status().isForbidden());
        var session=(MockHttpSession)mvc.perform(formLogin().user("s0-test-viewer").password("test-password-1234"))
            .andExpect(status().is3xxRedirection()).andReturn().getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/api/v1/me").session(session)).andExpect(status().isOk())
          .andExpect(jsonPath("$.username").value("s0-test-viewer")).andExpect(jsonPath("$.roles[0]").value("VIEWER"));
        mvc.perform(get("/api/v1/catalog/versions/current/rules").session(session)).andExpect(status().isOk())
          .andExpect(jsonPath("$.version").value("2026-12-23-v1"))
          .andExpect(jsonPath("$.rules.length()").value(184));
        assertEquals(184,db.queryForObject("SELECT count(*) FROM catalog_rule",Integer.class));
        assertThrows(org.springframework.dao.DataAccessException.class,()->db.update("UPDATE catalog_rule SET readiness='UNIMPLEMENTED'"));
    }
}
