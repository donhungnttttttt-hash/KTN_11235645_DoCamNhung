package vn.syp.tms.migration;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Data repair is tested only against the previously prepared disposable demo schema. */
@EnabledIfEnvironmentVariable(named = "TMS_DEMO47_FRESH", matches = "tms_demo47_test_[a-f0-9]{12}")
class NativeLegacyBugReconciliationTest {
    @Test void reconcilesOnlyUnmappedDemoBugsAndPreservesHistoryAndOtherTickets() throws Exception {
        String schema = System.getenv("TMS_DEMO47_FRESH");
        String host = System.getenv("TMS_TEST_DB_HOST"), port = System.getenv("TMS_TEST_DB_PORT");
        if (!schema.matches("tms_demo47_test_[a-f0-9]{12}")
                || !("127.0.0.1".equals(host) || "localhost".equals(host))
                || port == null || !port.matches("[0-9]{1,5}")) {
            throw new IllegalArgumentException("Only the isolated local demo test schema is allowed");
        }
        String url = "jdbc:mysql://" + host + ":" + port + "/" + schema
                + "?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&allowPublicKeyRetrieval=true&sslMode=DISABLED";
        String user = System.getenv("TMS_TEST_DB_USER"), password = System.getenv("TMS_TEST_DB_PASSWORD");
        try (var connection = DriverManager.getConnection(url, user, password)) {
            assertThat(connection.getCatalog()).isEqualTo(schema);
            var before = tickets(connection);
            var candidates = new HashMap<Long, Map<String, String>>();
            for (var entry : before.entrySet()) {
                var row = entry.getValue();
                if ("BUG".equals(row.get("item_type")) && row.get("ticket_state") == null
                        && Set.of("TMS-DEMO34-MOBILE", "TMS-DEMO34-WEB").contains(row.get("project_code"))) {
                    candidates.put(entry.getKey(), row);
                }
            }
            assertThat(candidates).as("V48 demo fixture must still contain the eight legacy Bugs").hasSize(8);
            var historyBefore = checksums(connection);
            var flyway = Flyway.configure().dataSource(url, user, password)
                    .locations("classpath:db/migration", "classpath:db/demo").target("49").cleanDisabled(true).load();
            assertThat(flyway.migrate().migrationsExecuted).isEqualTo(1);
            var after = tickets(connection);
            assertThat(after.keySet()).isEqualTo(before.keySet());
            int waiting = 0, newlyOpen = 0;
            for (var entry : before.entrySet()) {
                var original = entry.getValue();
                var actual = after.get(entry.getKey());
                if (!candidates.containsKey(entry.getKey())) {
                    assertThat(actual).as("Unrelated Ticket %s", original.get("item_key")).isEqualTo(original);
                    continue;
                }
                boolean needsConfirmation = Set.of("closed", "resolved", "recheck").contains(original.get("status_code"));
                assertThat(actual.get("ticket_state")).isEqualTo(needsConfirmation ? "WAITING_CONFIRM" : "NEW");
                assertThat(actual.get("status_code")).isEqualTo(needsConfirmation ? "recheck" : "open");
                assertThat(actual.get("closure_reason")).isNull();
                assertThat(Long.parseLong(actual.get("lock_version"))).isEqualTo(Long.parseLong(original.get("lock_version")) + 1);
                if (needsConfirmation) waiting++; else newlyOpen++;
                for (var field : original.entrySet()) {
                    if (!Set.of("ticket_state", "status_code", "lock_version", "updated_at").contains(field.getKey())) {
                        assertThat(actual.get(field.getKey())).as("Preserve %s / %s", original.get("item_key"), field.getKey()).isEqualTo(field.getValue());
                    }
                }
            }
            assertThat(newlyOpen).isEqualTo(6);
            assertThat(waiting).isEqualTo(2);
            assertThat(checksums(connection)).isEqualTo(historyBefore);
            flyway.validate();
            assertThat(flyway.migrate().migrationsExecuted).isZero();
            assertThat(tickets(connection)).isEqualTo(after);
        }
    }

    private Map<Long, Map<String, String>> tickets(Connection connection) throws Exception {
        var rowsById = new LinkedHashMap<Long, Map<String, String>>();
        try (var statement = connection.createStatement(); var rows = statement.executeQuery(
                "SELECT w.*,x.*,p.code AS project_code FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id JOIN projects p ON p.id=w.project_id ORDER BY w.id")) {
            var metadata = rows.getMetaData();
            while (rows.next()) {
                var row = new LinkedHashMap<String, String>();
                for (int i = 1; i <= metadata.getColumnCount(); i++) row.put(metadata.getColumnLabel(i), rows.getString(i));
                rowsById.put(rows.getLong("id"), row);
            }
        }
        return rowsById;
    }

    private List<String> checksums(Connection connection) throws Exception {
        var checksums = new ArrayList<String>();
        try (var statement = connection.createStatement(); var rows = statement.executeQuery(
                "CHECKSUM TABLE work_item_feature_history,work_item_history,work_item_comments,ticket_commands,ticket_notifications,bug_details,qa_details,projects,project_memberships,import_batches,import_rows")) {
            while (rows.next()) {
                assertThat(rows.getString(2)).isNotNull();
                checksums.add(rows.getString(1) + "=" + rows.getString(2));
            }
        }
        assertThat(checksums).hasSize(11);
        return checksums;
    }
}
