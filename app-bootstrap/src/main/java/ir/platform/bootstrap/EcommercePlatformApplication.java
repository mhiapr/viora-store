package ir.platform.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "ir.platform")
@EnableScheduling
public class EcommercePlatformApplication {

    public static void main(String[] args) {
        System.out.println();
        System.out.println("======================================================");
        System.out.println("           ECOMMERCE PLATFORM STARTUP");
        System.out.println("======================================================");
        System.out.println();
        System.out.println("Environment Variables");
        System.out.println("--------------------------------------");
        System.out.println("ORACLE_DB_URL          = " + System.getenv("ORACLE_DB_URL"));
        System.out.println("ORACLE_DB_USERNAME     = " + System.getenv("ORACLE_DB_USERNAME"));
        System.out.println("SPRING_PROFILES_ACTIVE = " + System.getenv("SPRING_PROFILES_ACTIVE"));
        System.out.println();

        try {
            ConfigurableApplicationContext context =
                    SpringApplication.run(EcommercePlatformApplication.class, args);

            Environment env = context.getEnvironment();

            System.out.println();
            System.out.println("Spring Configuration");
            System.out.println("--------------------------------------");
            System.out.println("Active Profiles     : " + String.join(", ", env.getActiveProfiles()));
            System.out.println("Datasource URL      : " + env.getProperty("spring.datasource.url"));
            System.out.println("Datasource Username : " + env.getProperty("spring.datasource.username"));
            System.out.println("Datasource Driver   : " + env.getProperty("spring.datasource.driver-class-name"));
            System.out.println("Hibernate DDL       : " + env.getProperty("spring.jpa.hibernate.ddl-auto"));
            System.out.println("Hibernate Dialect   : " + env.getProperty("spring.jpa.properties.hibernate.dialect"));
            System.out.println("Flyway Enabled      : " + env.getProperty("spring.flyway.enabled"));
            System.out.println("Flyway Locations    : " + env.getProperty("spring.flyway.locations"));
            System.out.println("Baseline On Migrate : " + env.getProperty("spring.flyway.baseline-on-migrate"));
            System.out.println("Validate On Migrate : " + env.getProperty("spring.flyway.validate-on-migrate"));
            System.out.println();
            System.out.println("======================================================");
            System.out.println("Application started successfully.");
            System.out.println("======================================================");

        } catch (Throwable ex) {
            System.out.println();
            System.out.println("======================================================");
            System.out.println("            APPLICATION STARTUP FAILED");
            System.out.println("======================================================");
            System.out.println();

            Throwable root = ex;
            while (root.getCause() != null) {
                root = root.getCause();
            }

            System.out.println("Exception Type");
            System.out.println("--------------------------------------");
            System.out.println(root.getClass().getName());
            System.out.println();
            System.out.println("Message");
            System.out.println("--------------------------------------");
            System.out.println(root.getMessage());
            System.out.println();
            System.out.println("Complete Stack Trace");
            System.out.println("--------------------------------------");
            ex.printStackTrace();

            System.exit(1);
        }
    }
}
