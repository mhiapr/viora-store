package ir.platform.bootstrap;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RUN_INTEGRATION_TESTS", matches = "true")
class EcommercePlatformApplicationIntegrationTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private OpenAPI openAPI;

    @Test
    void contextLoadsWithAllModules() {
        assertThat(context.containsBean("catalogService")).isTrue();
        assertThat(context.containsBean("orderService")).isTrue();
        assertThat(context.containsBean("walletService")).isTrue();
        assertThat(context.containsBean("inventoryService")).isTrue();
    }

    @Test
    void openApiDocumentIsConfigured() {
        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Ecommerce Platform API");
        assertThat(openAPI.getComponents().getSecuritySchemes()).containsKey("bearerAuth");
    }
}
