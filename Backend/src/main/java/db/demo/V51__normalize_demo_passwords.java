package db.demo;

import java.sql.Connection;
import java.sql.Savepoint;
import java.util.ArrayList;
import java.util.UUID;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

/** Correct historical public demo defaults once; never reset user-selected passwords. */
public class V51__normalize_demo_passwords extends BaseJavaMigration {
    private static final String PREFIX = "{pbkdf2-v5_8}";
    private static final String DEFAULT_PASSWORD = "@test1234";

    @Override public void migrate(Context context) throws Exception {
        Connection connection = context.getConnection();
        boolean ownTransaction = connection.getAutoCommit();
        if (ownTransaction) connection.setAutoCommit(false);
        Savepoint savepoint = connection.setSavepoint();
        try {
            var encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
            record Account(String id, String hash, String request) {}
            var accounts = new ArrayList<Account>();
            try (var statement = connection.prepareStatement("""
                    SELECT u.id,u.password_hash,a.request_id FROM identity_users u
                    JOIN identity_audit a ON a.subject_id=u.id
                    WHERE a.event_code='DEMO_SEED'
                    AND a.request_id IN ('flyway-v34-local','flyway-v47-local')
                    FOR UPDATE
                    """); var rows = statement.executeQuery()) {
                while (rows.next()) accounts.add(new Account(rows.getString(1),rows.getString(2),rows.getString(3)));
            }
            for (var account : accounts) {
                String previousDefault = account.request().equals("flyway-v34-local") ? "TmsDemo34!2026" : "TmsDemo47!2026";
                if (!account.hash().startsWith(PREFIX)
                        || !encoder.matches(previousDefault, account.hash().substring(PREFIX.length()))) continue;
                try (var update = connection.prepareStatement("UPDATE identity_users SET password_hash=?,lock_version=lock_version+1 WHERE id=? AND password_hash=?")) {
                    update.setString(1,PREFIX+encoder.encode(DEFAULT_PASSWORD));
                    update.setString(2,account.id());update.setString(3,account.hash());
                    if (update.executeUpdate()!=1) throw new IllegalStateException("Demo password changed concurrently");
                }
                try (var sessions = connection.prepareStatement("DELETE FROM SPRING_SESSION WHERE PRINCIPAL_NAME=?")) {
                    sessions.setString(1,account.id());sessions.executeUpdate();
                }
                try (var audit = connection.prepareStatement("INSERT INTO identity_audit(id,actor_id,subject_id,event_code,request_id,occurred_at) VALUES(?,NULL,?,'USER_PASSWORD_RESET','flyway-v51-local',UTC_TIMESTAMP(6))")) {
                    audit.setString(1,UUID.randomUUID().toString());audit.setString(2,account.id());audit.executeUpdate();
                }
            }
            connection.releaseSavepoint(savepoint);
            if (ownTransaction) connection.commit();
        } catch (Exception failure) {
            if (ownTransaction) connection.rollback(); else connection.rollback(savepoint);
            throw failure;
        } finally {
            if (ownTransaction) connection.setAutoCommit(true);
        }
    }
}
