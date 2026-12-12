package org.misis.tp.lab6;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.net.URI;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GameApiTest {

    @TempDir
    static Path directory;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("game.save-file", () -> directory.resolve("heroes.json").toString());
    }

    @Autowired
    TestRestTemplate http;

    @Test
    @DisplayName("Созданного героя можно прочитать по адресу из Location")
    void readsCreatedHeroByLocation() {
        String name = "Маг Артур";
        var created = http.postForEntity(
                "/api/v1/heroes",
                Map.of("name", name, "heroClassCode", "mage"), JsonNode.class
        );

        assertEquals(201, created.getStatusCode().value());
        URI location = created.getHeaders().getLocation();
        assertNotNull(location);

        var found = http.getForEntity(URI.create(http.getRootUri()).resolve(location), JsonNode.class);

        assertEquals(200, found.getStatusCode().value());
        assertEquals(name, found.getBody().path("name").asText());
        assertEquals(created.getBody(), found.getBody());
    }

    @Test
    @DisplayName("При пустом имени клиент получает статус 400 и причину ошибки")
    void rejectsBlankName() {
        var request = Map.of("name", " ", "heroClassCode", "mage");

        var response = http.postForEntity("/api/v1/heroes", request, JsonNode.class);

        assertEquals(400, response.getStatusCode().value());
        assertEquals("VALIDATION_ERROR", response.getBody().path("code").asText());
    }

    @Test
    @DisplayName("Продажа по неверному индексу сохраняет предмет")
    void rejectsMissingInventoryItem() {
        String name = "Merlin";
        String path = "/api/v1/heroes/" + name;
        var created = http.postForEntity(
                "/api/v1/heroes",
                Map.of("name", name, "heroClassCode", "mage"), JsonNode.class
        );
        assertEquals(201, created.getStatusCode().value());

        var bought = http.postForEntity(path + "/purchases", Map.of("itemCode", "chainmail"), JsonNode.class);
        assertEquals(200, bought.getStatusCode().value());

        var sale = http.postForEntity(
                path + "/sales",
                Map.of("inventoryIndex", 1), JsonNode.class
        );

        assertEquals(400, sale.getStatusCode().value());
        assertEquals("INVALID_INVENTORY_INDEX", sale.getBody().path("code").asText());

        var current = http.getForEntity(path, JsonNode.class);
        assertEquals(200, current.getStatusCode().value());
        assertEquals(bought.getBody().path("hero"), current.getBody());
    }

}
