package vn.syp.tms.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Objects;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.migration.JavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

@EnabledIfEnvironmentVariable(named = "TMS_DEMO47_FRESH", matches = "tms_demo47_test_[a-f0-9]{12}")
class NativeDemo47MigrationTest {
    private static final String SCOPE = "SELECT id FROM projects WHERE code LIKE 'TMS-DEMO47-%'";

    @Test void freshLocalMigrationSeedsPortableProjectsAndDoesNotRepeat() throws Exception {
        try (var connection = connect("TMS_DEMO47_FRESH")) {
            requireEmpty(connection);
            var flyway = flyway("TMS_DEMO47_FRESH", true, null);
            assertThat(java.util.Arrays.stream(flyway.info().all()).anyMatch(info -> "47".equals(info.getVersion().toString()))).isTrue();
            flyway.migrate();
            verifyDataset(connection);
            long audit = count(connection, "SELECT COUNT(*) FROM project_audit");
            assertThat(flyway.migrate().migrationsExecuted).isZero();
            assertThat(count(connection, "SELECT COUNT(*) FROM project_audit")).isEqualTo(audit);
        }
    }

    @Test void upgradePreservesExistingRowsAndRollsBackLateNamespaceCollisions() throws Exception {
        try (var connection = connect("TMS_DEMO47_UPGRADE")) {
            requireEmpty(connection);
            flyway("TMS_DEMO47_UPGRADE", true, "46").migrate();
            long projects = count(connection, "SELECT COUNT(*) FROM projects");
            long users = count(connection, "SELECT COUNT(*) FROM identity_users");
            long cases = count(connection, "SELECT COUNT(*) FROM import_rows");
            execute(connection, "INSERT INTO device_assets(asset_code,type,model,condition_code,created_at,created_by,updated_at,updated_by) SELECT 'TMS-DEMO47-01','IPAD','Collision fixture','AVAILABLE',UTC_TIMESTAMP(),id,UTC_TIMESTAMP(),id FROM identity_users ORDER BY id LIMIT 1");
            var migration = (JavaMigration) Class.forName("db.demo.V47__standard_pack_projects").getConstructor().newInstance();
            var context = mock(Context.class);
            when(context.getConnection()).thenReturn(connection);
            assertThatThrownBy(() -> migration.migrate(context)).isInstanceOf(Exception.class);
            assertThat(count(connection, "SELECT COUNT(*) FROM projects")).isEqualTo(projects);
            assertThat(count(connection, "SELECT COUNT(*) FROM identity_users")).isEqualTo(users);
            assertThat(count(connection, "SELECT COUNT(*) FROM import_rows")).isEqualTo(cases);
            execute(connection, "DELETE FROM device_assets WHERE asset_code='TMS-DEMO47-01'");
            flyway("TMS_DEMO47_UPGRADE", true, null).migrate();
            verifyDataset(connection);
            assertThat(count(connection, "SELECT COUNT(*) FROM projects")).isEqualTo(projects + 5);
            assertThat(count(connection, "SELECT COUNT(*) FROM identity_users")).isEqualTo(users + 14);
            assertThat(count(connection, "SELECT COUNT(*) FROM import_rows")).isEqualTo(cases + 1807);
        }
    }

    @Test void releaseLocationDoesNotInstallLocalDemo() throws Exception {
        try (var connection = connect("TMS_DEMO47_RELEASE")) {
            requireEmpty(connection);
            flyway("TMS_DEMO47_RELEASE", false, null).migrate();
            assertThat(count(connection, "SELECT COUNT(*) FROM projects WHERE code LIKE 'TMS-DEMO47-%'")).isZero();
            assertThat(count(connection, "SELECT COUNT(*) FROM identity_users WHERE username LIKE 'syp.demo47.%'")).isZero();
        }
    }

    private void verifyDataset(Connection connection) throws Exception {
        assertThat(count(connection, "SELECT COUNT(*) FROM projects WHERE code LIKE 'TMS-DEMO47-%'")).isEqualTo(5);
        assertThat(count(connection, "SELECT COUNT(*) FROM import_batches WHERE project_id IN (" + SCOPE + ") AND status='COMMITTED' AND source_workbook IS NOT NULL")).isEqualTo(13);
        assertThat(count(connection, "SELECT COUNT(*) FROM import_rows WHERE project_id IN (" + SCOPE + ")")).isEqualTo(1807);
        assertThat(count(connection, "SELECT COUNT(DISTINCT result_status) FROM import_rows WHERE project_id IN (" + SCOPE + ")")).isEqualTo(5);
        assertThat(count(connection, "SELECT COUNT(*) FROM projects WHERE code LIKE 'TMS-DEMO47-%' AND archived_at IS NOT NULL")).isEqualTo(1);
        assertThat(count(connection, "SELECT COUNT(*) FROM import_rows r JOIN projects p ON p.id=r.project_id WHERE p.code='TMS-DEMO47-05' AND r.result_status<>'OK'")).isZero();
        assertThat(count(connection, "SELECT COUNT(*) FROM ticket_workflow_metrics m JOIN projects p ON p.id=m.project_id WHERE p.code='TMS-DEMO47-05' AND m.finalized=FALSE")).isZero();
        assertThat(count(connection, "SELECT COUNT(*) FROM device_allocations a JOIN projects p ON p.id=a.project_id WHERE p.code='TMS-DEMO47-05' AND a.returned_at IS NULL")).isZero();
        assertThat(count(connection, "SELECT COUNT(*) FROM project_lifecycle_decisions WHERE project_id IN (" + SCOPE + ") AND action='ARCHIVE'")).isEqualTo(1);
        assertThat(count(connection, "SELECT COUNT(DISTINCT CONCAT(ticket_state,COALESCE(closure_reason,''))) FROM work_item_feature_context WHERE project_id IN (" + SCOPE + ")")).isEqualTo(9);
        assertThat(count(connection, "SELECT COUNT(*) FROM import_rows r LEFT JOIN work_item_feature_context x ON x.project_id=r.project_id AND x.row_id=r.id LEFT JOIN work_items w ON w.project_id=x.project_id AND w.id=x.work_item_id AND w.item_type='BUG' WHERE r.project_id IN (" + SCOPE + ") AND r.result_status='NG' AND w.id IS NULL")).isZero();
        assertThat(count(connection, "SELECT COUNT(*) FROM import_rows r LEFT JOIN test_document_result_executions e ON e.project_id=r.project_id AND e.row_id=r.id AND e.result_version=r.result_version WHERE r.project_id IN (" + SCOPE + ") AND r.result_status<>'UNEXECUTED' AND (e.audit_id IS NULL OR e.test_version_id IS NULL OR e.environment_id IS NULL)")).isZero();
        assertThat(count(connection, "SELECT COUNT(*) FROM project_management_reports WHERE project_id IN (" + SCOPE + ") AND published_at IS NOT NULL")).isEqualTo(5);
        assertThat(count(connection, "SELECT COUNT(*) FROM identity_users WHERE username LIKE 'syp.demo47.%' AND role_code='ADMIN'")).isZero();
        verifyDocumentReadsAndExports(connection);
    }

    private void verifyDocumentReadsAndExports(Connection connection) throws Exception {
        var jdbc = new org.springframework.jdbc.core.JdbcTemplate(new org.springframework.jdbc.datasource.SingleConnectionDataSource(connection, true));
        var service = new vn.syp.tms.testcase.TestDocumentService(jdbc, mock(vn.syp.tms.project.ProjectService.class), new com.fasterxml.jackson.databind.ObjectMapper());
        var formatter = new org.apache.poi.ss.usermodel.DataFormatter(java.util.Locale.ROOT);
        var manifest = new com.fasterxml.jackson.databind.ObjectMapper().readTree(getClass().getResourceAsStream("/demo47/manifest.json"));
        for (var entry : manifest) {
            var document = jdbc.queryForMap("SELECT id,project_id FROM import_batches WHERE project_id IN (" + SCOPE + ") AND file_name=?", entry.path("fileName").asText());
            long id = ((Number) document.get("id")).longValue(), project = ((Number) document.get("project_id")).longValue();
            var detail = service.get(project, "read-fixture", id);
            assertThat(detail.rows()).hasSize(entry.path("rows").asInt());
            byte[] source;
            try (var input = getClass().getResourceAsStream("/demo47/" + entry.path("prepared").asText())) { source = Objects.requireNonNull(input).readAllBytes(); }
            assertThat(service.export(project, "read-fixture", id, true).bytes()).isEqualTo(source);
            try (var workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(source));
                 var exported = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(service.export(project, "read-fixture", id, false).bytes()))) {
                assertThat(exported.getSheetAt(0).getLastRowNum()).isEqualTo(detail.rows().size());
                assertThat(exported.getSheetAt(0).getRow(0).getLastCellNum()).isEqualTo((short) 13);
                int exportedRow = 1;
                for (var row : detail.rows()) {
                    for (int column = 0; column < 9; column++) {
                        String value = formatter.formatCellValue(workbook.getSheetAt(0).getRow(row.rowNumber() - 1).getCell(column));
                        assertThat(row.sourceCells().get(column)).isEqualTo(value);
                        assertThat(formatter.formatCellValue(exported.getSheetAt(0).getRow(exportedRow).getCell(column))).isEqualTo(value);
                    }
                    exportedRow++;
                }
            }
        }
    }

    private Flyway flyway(String key, boolean demo, String target) {
        var configuration = Flyway.configure().dataSource(url(key), System.getenv("TMS_TEST_DB_USER"), System.getenv("TMS_TEST_DB_PASSWORD"))
            .locations(demo ? new String[]{"classpath:db/migration", "classpath:db/demo"} : new String[]{"classpath:db/migration"}).cleanDisabled(true);
        if (target != null) configuration.target(target);
        return configuration.load();
    }

    private String url(String key) {
        var schema = Objects.requireNonNull(System.getenv(key));
        if (!schema.matches("tms_demo47_test_[a-f0-9]{12}")) throw new IllegalArgumentException("Only isolated demo47 test schemas are permitted");
        var host = System.getenv("TMS_TEST_DB_HOST");
        var port = System.getenv("TMS_TEST_DB_PORT");
        if (!("127.0.0.1".equals(host) || "localhost".equals(host)) || port == null || !port.matches("[0-9]{1,5}")) throw new IllegalArgumentException("Invalid test endpoint");
        return "jdbc:mysql://" + host + ":" + port + "/" + schema + "?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&allowPublicKeyRetrieval=true&sslMode=DISABLED";
    }

    private Connection connect(String key) throws Exception {
        return DriverManager.getConnection(url(key), System.getenv("TMS_TEST_DB_USER"), System.getenv("TMS_TEST_DB_PASSWORD"));
    }

    private void requireEmpty(Connection connection) throws Exception {
        assertThat(count(connection, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE()")).isZero();
    }

    private long count(Connection connection, String sql) throws Exception {
        try (var statement = connection.createStatement(); var result = statement.executeQuery(sql)) {
            assertThat(result.next()).isTrue();
            return result.getLong(1);
        }
    }

    private void execute(Connection connection, String sql) throws Exception {
        try (var statement = connection.createStatement()) { statement.executeUpdate(sql); }
    }
}
