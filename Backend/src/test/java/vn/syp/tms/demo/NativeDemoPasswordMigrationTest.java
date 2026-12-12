package vn.syp.tms.demo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Map;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.migration.Context;
import org.flywaydb.core.api.migration.JavaMigration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

@EnabledIfEnvironmentVariable(named="TMS_DEMO47_FRESH", matches="tms_demo47_test_[a-f0-9]{12}")
class NativeDemoPasswordMigrationTest {
    private static final String SEEDS = "SELECT subject_id FROM identity_audit WHERE event_code='DEMO_SEED' AND request_id IN ('flyway-v34-local','flyway-v47-local')";
    private final Pbkdf2PasswordEncoder encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();

    @Test void correctsDefaultsPreservesCustomPasswordsAndRevokesOnlyAffectedSessions() throws Exception {
        String host=System.getenv("TMS_TEST_DB_HOST"), port=System.getenv("TMS_TEST_DB_PORT");
        if (!"127.0.0.1".equals(host) || !port.matches("[0-9]{1,5}")) throw new IllegalArgumentException("Local isolated schema required");
        String url="jdbc:mysql://"+host+":"+port+"/"+System.getenv("TMS_DEMO47_FRESH")+"?connectionTimeZone=UTC&allowPublicKeyRetrieval=true&sslMode=DISABLED";
        try (Connection c=DriverManager.getConnection(url,System.getenv("TMS_TEST_DB_USER"),System.getenv("TMS_TEST_DB_PASSWORD"))) {
            c.setAutoCommit(false);
            try {
                var db=new JdbcTemplate(new SingleConnectionDataSource(c,true));
                assertThat(db.queryForObject("SELECT COUNT(*) FROM identity_users WHERE id IN ("+SEEDS+")",Integer.class)).isEqualTo(20);
                // Recreate historical defaults only inside this rolled-back isolated fixture.
                for(var account:db.queryForList("SELECT subject_id,request_id FROM identity_audit WHERE event_code='DEMO_SEED' AND request_id IN ('flyway-v34-local','flyway-v47-local')")) {
                    db.update("UPDATE identity_users SET password_hash=? WHERE id=?",hash(account.get("request_id").equals("flyway-v34-local")?"TmsDemo34!2026":"TmsDemo47!2026"),account.get("subject_id"));
                }
                int auditBefore=db.queryForObject("SELECT COUNT(*) FROM identity_audit WHERE request_id='flyway-v51-local'",Integer.class);
                db.update("UPDATE identity_users SET password_hash=? WHERE username='syp.demo47.tester01'", hash("UserChosen!2026"));
                db.update("UPDATE identity_users SET password_hash=? WHERE username='syp.lab.pm01'", hash("TmsDemo47!2026"));
                db.update("UPDATE identity_users SET enabled=FALSE WHERE username='syp.demo47.guest5'");
                for (String name : new String[]{"syp.demo47.pm1","syp.demo47.tester01","syp.lab.pm01"}) {
                    db.update("INSERT INTO SPRING_SESSION(PRIMARY_ID,SESSION_ID,CREATION_TIME,LAST_ACCESS_TIME,MAX_INACTIVE_INTERVAL,EXPIRY_TIME,PRINCIPAL_NAME) SELECT UUID(),UUID(),0,0,1800,9999999999999,id FROM identity_users WHERE username=?",name);
                }
                var before=db.queryForList("SELECT * FROM identity_users ORDER BY id");
                var business=db.queryForList("CHECKSUM TABLE projects,project_memberships,import_batches,import_rows,work_items,work_item_history");
                var context=mock(Context.class);when(context.getConnection()).thenReturn(c);
                JavaMigration migration=(JavaMigration)Class.forName("db.demo.V51__normalize_demo_passwords").getConstructor().newInstance();
                migration.migrate(context);
                var after=db.queryForList("SELECT * FROM identity_users ORDER BY id");
                int changed=0;
                var hashes=new java.util.HashSet<String>();
                for(int i=0;i<before.size();i++) {
                    Map<String,Object> old=before.get(i), now=after.get(i);
                    if(old.get("password_hash").equals(now.get("password_hash"))) { assertThat(now).isEqualTo(old); continue; }
                    changed++;
                    assertThat(encoder.matches("@test1234",now.get("password_hash").toString().substring(13))).isTrue();
                    hashes.add(now.get("password_hash").toString());
                    assertThat(((Number)now.get("lock_version")).longValue()).isEqualTo(((Number)old.get("lock_version")).longValue()+1);
                    for(String field:old.keySet()) if(!java.util.Set.of("password_hash","lock_version").contains(field)) assertThat(now.get(field)).isEqualTo(old.get(field));
                }
                assertThat(changed).isEqualTo(19);assertThat(hashes).hasSize(19);
                assertThat(db.queryForObject("SELECT COUNT(*) FROM SPRING_SESSION s JOIN identity_users u ON u.id=s.PRINCIPAL_NAME WHERE u.username='syp.demo47.pm1'",Integer.class)).isZero();
                assertThat(db.queryForObject("SELECT COUNT(*) FROM SPRING_SESSION s JOIN identity_users u ON u.id=s.PRINCIPAL_NAME WHERE u.username IN ('syp.demo47.tester01','syp.lab.pm01')",Integer.class)).isGreaterThanOrEqualTo(2);
                assertThat(db.queryForObject("SELECT COUNT(*) FROM identity_audit WHERE event_code='USER_PASSWORD_RESET' AND request_id='flyway-v51-local'",Integer.class)).isEqualTo(auditBefore+19);
                assertThat(db.queryForList("CHECKSUM TABLE projects,project_memberships,import_batches,import_rows,work_items,work_item_history")).isEqualTo(business);
                migration.migrate(context);
                assertThat(db.queryForList("SELECT * FROM identity_users ORDER BY id")).isEqualTo(after);
                assertThat(db.queryForObject("SELECT COUNT(*) FROM identity_audit WHERE request_id='flyway-v51-local'",Integer.class)).isEqualTo(auditBefore+19);
                var release=Flyway.configure().dataSource(url,System.getenv("TMS_TEST_DB_USER"),System.getenv("TMS_TEST_DB_PASSWORD")).locations("classpath:db/migration").load();
                assertThat(java.util.Arrays.stream(release.info().pending()).anyMatch(x->"51".equals(x.getVersion().toString()))).isFalse();
            } finally { c.rollback(); }
        }
    }
    private String hash(String text) { return "{pbkdf2-v5_8}"+encoder.encode(text); }
}
