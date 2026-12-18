package ir.platform.migrator;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;

import java.util.List;

public final class DbMigratorMain {

    private static final List<SchemaTarget> TARGETS = List.of(
            new SchemaTarget("IAM", "1"),
            new SchemaTarget("VENDOR", "2"),
            new SchemaTarget("CATALOG", "1"),
            new SchemaTarget("INVENTORY", "1"),
            new SchemaTarget("PRICING", "1"),
            new SchemaTarget("CART", "1"),
            new SchemaTarget("ORDERS", "2"),
            new SchemaTarget("PAYMENT", "1"),
            new SchemaTarget("RETURNS", "1"),
            new SchemaTarget("WALLET", "1"),
            new SchemaTarget("REVIEW", "1"),
            new SchemaTarget("NOTIFICATION", "1")
    );

    private DbMigratorMain() {
    }

    public static void main(String[] args) {
        String requestedSchema = args.length > 0 ? args[0].trim().toUpperCase() : null;
        boolean repair = args.length > 1
                ? "repair".equalsIgnoreCase(args[1].trim())
                : "true".equalsIgnoreCase(System.getenv("MIGRATOR_REPAIR"));

        String url = System.getenv().getOrDefault(
                "ORACLE_DB_URL", "jdbc:oracle:thin:@localhost:1523/FREEPDB1");
        String migratorPassword = System.getenv("ORACLE_MIGRATOR_PASSWORD");

        if (migratorPassword == null || migratorPassword.isBlank()) {
            System.err.println(MigratorMessages.get("migrator.error.passwordMissing"));
            System.err.println(MigratorMessages.get("migrator.error.passwordExample"));
            System.exit(1);
            return;
        }

        List<SchemaTarget> targets = TARGETS;
        if (requestedSchema != null) {
            targets = TARGETS.stream()
                    .filter(t -> t.schemaName().equals(requestedSchema))
                    .toList();
            if (targets.isEmpty()) {
                System.err.println(MigratorMessages.get("migrator.error.invalidSchema", requestedSchema));
                System.err.println(MigratorMessages.get("migrator.error.allowedSchemas", TARGETS.stream().map(SchemaTarget::schemaName).toList()));
                System.exit(1);
                return;
            }
        }

        boolean allSucceeded = true;
        for (SchemaTarget target : targets) {
            System.out.println();
            System.out.println("=== Schema: " + target.schemaName()
                    + " (baselineVersion=" + target.baselineVersion() + ") ===");
            try {
                MigrateResult result = repair
                        ? repairSchema(target, url, migratorPassword)
                        : migrateSchema(target, url, migratorPassword);
                System.out.println(MigratorMessages.get("migrator.success", result.migrationsExecuted));
            } catch (Exception e) {
                allSucceeded = false;
                System.err.println(MigratorMessages.get("migrator.error.schema", target.schemaName(), e.getMessage()));
            }
        }

        if (!allSucceeded) {
            System.exit(1);
        }
    }

    private static MigrateResult migrateSchema(SchemaTarget target, String url, String migratorPassword) {
        return configureFlyway(target, url, migratorPassword).load().migrate();
    }

    private static MigrateResult repairSchema(SchemaTarget target, String url, String migratorPassword) {
        Flyway flyway = configureFlyway(target, url, migratorPassword).load();
        flyway.repair();
        return flyway.migrate();
    }

    private static org.flywaydb.core.api.configuration.FluentConfiguration configureFlyway(
            SchemaTarget target, String url, String migratorPassword) {
        String proxyUsername = "ECOMMERCE_MIGRATOR[" + target.schemaName() + "]";
        String location = "classpath:db/migration/" + target.schemaName().toLowerCase();

        return Flyway.configure()
                .dataSource(url, proxyUsername, migratorPassword)
                .schemas(target.schemaName())
                .locations(location)
                .baselineOnMigrate(true)
                .baselineVersion(target.baselineVersion())
                .baselineDescription("Objects created manually before Flyway adoption");
    }

    private record SchemaTarget(String schemaName, String baselineVersion) {
    }
}
