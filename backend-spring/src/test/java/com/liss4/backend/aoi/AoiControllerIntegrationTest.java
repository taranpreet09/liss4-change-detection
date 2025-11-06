package com.liss4.backend.aoi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liss4.backend.aoi.dto.AoiRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AoiControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgis/postgis:16-3.4")
            .withDatabaseName("change_db")
            .withUsername("admin")
            .withPassword("admin");

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @LocalServerPort int port;
    @Autowired TestRestTemplate restTemplate;
    @Autowired ObjectMapper mapper;

    @Test
    void createAndListAoi() throws Exception {
        String base = "http://localhost:" + port;

        String polygon = "{\"type\":\"Polygon\",\"coordinates\":[[[77.0,28.6],[77.1,28.6],[77.1,28.7],[77.0,28.7],[77.0,28.6]]] }";
        String body = "{\"name\":\"Test AOI\",\"description\":\"Demo polygon\",\"geometry\":" + polygon + "}";

        ResponseEntity<Map> createResp = restTemplate.postForEntity(base + "/aoi", RequestEntity
                .post(base + "/aoi")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body), Map.class);

        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createResp.getBody()).isNotNull();
        assertThat(((Map)createResp.getBody().get("data")).get("id")).isNotNull();

        ResponseEntity<Map> listResp = restTemplate.getForEntity(base + "/aoi", Map.class);
        assertThat(listResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResp.getBody()).isNotNull();
    }
}