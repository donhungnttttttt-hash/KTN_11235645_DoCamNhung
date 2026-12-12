package vn.syp.tms.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Runs only against the explicitly prepared, disposable V47 demo test schema. */
@EnabledIfEnvironmentVariable(named = "TMS_DEMO47_FRESH", matches = "tms_demo47_test_[a-f0-9]{12}")
class NativeQaBugMigrationUpgradeTest {
    @Test void upgradesSeededV47WithoutChangingItsHistoryOrBusinessData() throws Exception {
        var schema = Objects.requireNonNull(System.getenv("TMS_DEMO47_FRESH"));
        var host = System.getenv("TMS_TEST_DB_HOST");
        var port = System.getenv("TMS_TEST_DB_PORT");
        if (!schema.matches("tms_demo47_test_[a-f0-9]{12}")
                || !("127.0.0.1".equals(host) || "localhost".equals(host))
                || port == null || !port.matches("[0-9]{1,5}")) {
            throw new IllegalArgumentException("Only the isolated local demo test schema is allowed");
        }
        var url = "jdbc:mysql://" + host + ":" + port + "/" + schema
                + "?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&allowPublicKeyRetrieval=true&sslMode=DISABLED";
        var user = System.getenv("TMS_TEST_DB_USER");
        var password = System.getenv("TMS_TEST_DB_PASSWORD");
        try (var connection = DriverManager.getConnection(url, user, password)) {
            assertThat(connection.getCatalog()).isEqualTo(schema);
            assertThat(count(connection, "SELECT COUNT(*) FROM flyway_schema_history WHERE version='47' AND type='JDBC' AND success=1")).isEqualTo(1);
            assertThat(count(connection, "SELECT COUNT(*) FROM projects WHERE code LIKE 'TMS-DEMO47-%'")).isEqualTo(5);
            var history = history47(connection);
            var before = checksums(connection);
            var flyway = Flyway.configure().dataSource(url, user, password)
                    .locations("classpath:db/migration", "classpath:db/demo").target("48").cleanDisabled(true).load();
            flyway.migrate();
            assertThat(count(connection, "SELECT COUNT(*) FROM flyway_schema_history WHERE version='48' AND success=1")).isEqualTo(1);
            assertThat(history47(connection)).isEqualTo(history);
            assertThat(checksums(connection)).isEqualTo(before);
            assertThat(count(connection, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name='ticket_qa_bug_links'")).isEqualTo(1);
            assertThat(count(connection, "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='ticket_commands' AND column_name='result_work_item_id'")).isEqualTo(1);
            flyway.validate();
            assertThat(flyway.migrate().migrationsExecuted).isZero();
        }
    }

    private String history47(Connection connection) throws Exception {
        try (var statement = connection.createStatement(); var rows = statement.executeQuery(
                "SELECT CONCAT_WS('|',installed_rank,version,description,type,script,checksum,installed_on,success) FROM flyway_schema_history WHERE version='47'")) {
            assertThat(rows.next()).isTrue();
            return rows.getString(1);
        }
    }

    private Map<String, String> checksums(Connection connection) throws Exception {
        var result = new TreeMap<String, String>();
        try (var statement = connection.createStatement(); var rows = statement.executeQuery(
                "CHECKSUM TABLE identity_users,projects,project_memberships,import_batches,import_rows,test_cases,test_case_revisions,work_items,work_item_feature_context,project_management_reports,device_assets,device_allocations")) {
            while (rows.next()) {
                assertThat(rows.getString(2)).isNotNull();
                result.put(rows.getString(1), rows.getString(2));
            }
        }
        assertThat(result).hasSize(12);
        return result;
    }

    private long count(Connection connection, String query) throws Exception {
        try (var statement = connection.createStatement(); var rows = statement.executeQuery(query)) {
            assertThat(rows.next()).isTrue();
            return rows.getLong(1);
        }
    }
}
