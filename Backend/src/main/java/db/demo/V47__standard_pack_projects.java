package db.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.Savepoint;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

public final class V47__standard_pack_projects extends BaseJavaMigration {
    private static final String PASSWORD = "TmsDemo47!2026";
    private static final String[] PROJECT_NAMES = {
        "[DEMO47] Bản vẽ — Chuẩn bị kiểm thử", "[DEMO47] Ảnh công trình — Đang kiểm thử",
        "[DEMO47] Tài liệu — Xử lý lỗi và QA", "[DEMO47] Checklist — Kiểm tra trước bàn giao",
        "[DEMO47] Thao tác chung — Hoàn thành và lưu trữ"
    };
    private static final List<String> FIELDS = List.of("sourceId", "sourceNo", "titleVi", "preconditionsVi", "stepsVi", "viewpoint", "confirmation", "expectedVi", "designNote");
    private static final String DEMO_NOTE = "Dữ liệu minh họa DEMO47 dựa trên tài liệu test case được cung cấp; kết quả, lỗi, phân công và mốc thời gian là giả lập, không phải kết quả kiểm thử hay nghiệm thu thật.";
    private final ObjectMapper mapper = new ObjectMapper();
    private Connection connection;
    private Instant anchor;
    private String administrator;

    private record SourceCase(int rowNumber, String sourceId, String reference, String title, String preconditions,
            String steps, String expected, Map<String, Object> raw) {}
    private record WorkbookData(JsonNode manifest, byte[] bytes, List<SourceCase> cases) {}
    private record SeedCase(long row, long testCase, long revision, SourceCase source, String result, boolean retested) {}
    private record SeedDocument(long id, long feature, String featureName, String name, long firstVersion, long secondVersion,
            long qaEnvironment, long uatEnvironment, List<SeedCase> cases) {}
    private record SeedProject(long id, int scenario, String code, String pm, Map<String, Long> members,
            long milestone, List<SeedDocument> documents) {}

    @Override public Integer getChecksum() {
        try { return ByteBuffer.wrap(MessageDigest.getInstance("SHA-256").digest(resource("manifest.json"))).getInt(); }
        catch (Exception failure) { throw new IllegalStateException("Cannot verify DEMO47 manifest", failure); }
    }

    @Override public void migrate(Context context) throws Exception {
        connection = Objects.requireNonNull(context.getConnection());
        anchor = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        var workbooks = readWorkbooks();
        boolean ownsTransaction = connection.getAutoCommit();
        if (ownsTransaction) connection.setAutoCommit(false);
        Savepoint savepoint = ownsTransaction ? null : connection.setSavepoint();
        try {
            if (count("SELECT COUNT(*) FROM projects WHERE code LIKE 'TMS-DEMO47-%'") != 0
                    || count("SELECT COUNT(*) FROM identity_users WHERE username LIKE 'syp.demo47.%'") != 0)
                throw new IllegalStateException("DEMO47 namespace is occupied; existing data was preserved.");
            administrator = administrator();
            createUsers();
            var projects = new ArrayList<SeedProject>();
            for (int scenario = 0; scenario < PROJECT_NAMES.length; scenario++) projects.add(createProject(scenario, workbooks));
            createInventory(projects);
            archive(projects.getLast());
            if (ownsTransaction) connection.commit();
            else connection.releaseSavepoint(Objects.requireNonNull(savepoint));
        } catch (Exception failure) {
            try {
                if (ownsTransaction) connection.rollback();
                else connection.rollback(Objects.requireNonNull(savepoint));
            } catch (Exception rollbackFailure) { failure.addSuppressed(rollbackFailure); }
            throw failure;
        } finally {
            if (ownsTransaction) connection.setAutoCommit(true);
        }
    }

    private List<WorkbookData> readWorkbooks() throws Exception {
        var result = new ArrayList<WorkbookData>();
        var formatter = new DataFormatter(java.util.Locale.ROOT);
        for (var entry : mapper.readTree(resource("manifest.json"))) {
            byte[] bytes = resource(entry.path("prepared").asText());
            if (!hash(bytes).equals(entry.path("preparedSha256").asText())
                    || !hash(resource(entry.path("original").asText())).equals(entry.path("originalSha256").asText()))
                throw new IllegalStateException("DEMO47 workbook checksum mismatch");
            var cases = new ArrayList<SourceCase>();
            var columns = new LinkedHashMap<String, Integer>();
            for (int column = 0; column < FIELDS.size(); column++) columns.put(FIELDS.get(column), column);
            try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
                var sheet = Objects.requireNonNull(workbook.getSheet(entry.path("sheet").asText()));
                String previousTitle = "";
                for (var row : sheet) {
                    if (row.getRowNum() == 0) continue;
                    var cells = new ArrayList<>(Collections.nCopies(14, ""));
                    for (int column = 0; column < 9; column++) cells.set(column, formatter.formatCellValue(row.getCell(column)));
                    if (cells.stream().allMatch(String::isBlank)) continue;
                    String sourceId = cells.getFirst().trim();
                    if (sourceId.isBlank()) throw new IllegalStateException("DEMO47 prepared row has no ID");
                    if (!cells.get(2).isBlank()) previousTitle = cells.get(2);
                    var raw = new LinkedHashMap<String, Object>();
                    raw.put("rowNumber", row.getRowNum() + 1); raw.put("caseNo", sourceId); raw.put("suiteCode", "");
                    raw.put("titleVi", previousTitle); raw.put("preconditionsVi", cells.get(3));
                    raw.put("stepsVi", cells.get(4)); raw.put("expectedVi", cells.get(7));
                    for (String key : List.of("titleJp", "preconditionsJp", "stepsJp", "expectedJp", "sourceReference")) raw.put(key, "");
                    raw.put("sourceCells", List.copyOf(cells)); raw.put("sourceColumns", columns);
                    cases.add(new SourceCase(row.getRowNum() + 1, sourceId, cells.get(1).isBlank() ? sourceId : cells.get(1),
                        previousTitle, cells.get(3), cells.get(4), cells.get(7), raw));
                }
            }
            if (cases.size() != entry.path("rows").asInt()) throw new IllegalStateException("DEMO47 row count mismatch");
            result.add(new WorkbookData(entry, bytes, List.copyOf(cases)));
        }
        if (result.size() != 13 || result.stream().mapToInt(book -> book.cases().size()).sum() != 1807)
            throw new IllegalStateException("DEMO47 incomplete fixture");
        return List.copyOf(result);
    }

    private String administrator() throws Exception {
        try (var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT u.id FROM identity_users u LEFT JOIN system_admin_registry r ON r.user_id=u.id WHERE u.role_code='ADMIN' AND u.enabled=TRUE ORDER BY r.slot IS NULL,r.slot,u.id LIMIT 1")) {
            if (!rows.next()) throw new IllegalStateException("DEMO47 local migration needs an existing administrator; no admin is created or replaced.");
            return rows.getString(1);
        }
    }

    private void createUsers() throws Exception {
        var encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        var names = new ArrayList<String>(List.of("tester01", "tester02", "dev01", "reviewer"));
        for (int number = 1; number <= 5; number++) { names.add("pm" + number); names.add("guest" + number); }
        for (String name : names) {
            String role = name.startsWith("pm") ? "PM" : name.startsWith("guest") ? "GUEST" : "USER";
            update("INSERT INTO identity_users(id,username,display_name,password_hash,role_code,enabled,can_create_users,created_at) VALUES(?,?,?,?,?,TRUE,FALSE,?)",
                user(name), "syp.demo47." + name, "[DEMO47] " + name + " · " + role, "{pbkdf2-v5_8}" + encoder.encode(PASSWORD), role, time(-50));
            update("INSERT INTO identity_audit(id,actor_id,subject_id,event_code,request_id,occurred_at) VALUES(?,?,?,'DEMO_SEED','flyway-v47-local',?)",
                key("audit/" + name), administrator, user(name), time(-50));
        }
    }

    private SeedProject createProject(int scenario, List<WorkbookData> workbooks) throws Exception {
        String code = "TMS-DEMO47-0" + (scenario + 1), pm = "pm" + (scenario + 1);
        long project = insert("INSERT INTO projects(code,name,description,created_at,created_by,updated_at,updated_by) VALUES(?,?,?,?,?,?,?)",
            code, PROJECT_NAMES[scenario], DEMO_NOTE, time(-45), administrator, time(-2), user(pm));
        var members = new LinkedHashMap<String, Long>();
        for (String name : List.of(pm, "tester01", "tester02", "dev01", "reviewer", "guest" + (scenario + 1))) {
            String role = name.startsWith("pm") ? "PM" : name.startsWith("guest") ? "GUEST" : "USER";
            long member = insert("INSERT INTO project_memberships(project_id,user_id,project_role,created_at,updated_at) VALUES(?,?,?,?,?)", project, user(name), role, time(-44), time(-44));
            members.put(name, member);
            audit(project, administrator, "MEMBERSHIP", member, "DEMO_SEED", -44);
        }
        update("INSERT INTO ticket_responsibilities(project_id,membership_id,spec_reviewer,bug_coordinator) VALUES(?,?,TRUE,FALSE)", project, members.get("reviewer"));
        update("INSERT INTO ticket_responsibilities(project_id,membership_id,spec_reviewer,bug_coordinator) VALUES(?,?,FALSE,TRUE)", project, members.get(pm));
        audit(project, administrator, "PROJECT", project, "DEMO_SEED", -45);
        long milestone = insert("INSERT INTO milestones(project_id,code,name,starts_on,due_on,created_at,updated_at) VALUES(?,'DEMO47-RELEASE','Mốc bàn giao minh họa DEMO47',?,?,?,?)",
            project, date(-30), date(scenario == 4 ? -2 : scenario == 2 ? -1 : 10), time(-40), time(-40));
        var documents = new ArrayList<SeedDocument>();
        for (var workbook : workbooks) if (workbook.manifest().path("project").asInt() == scenario)
            documents.add(createDocument(project, scenario, pm, members, workbook));
        var seeded = new SeedProject(project, scenario, code, pm, members, milestone, List.copyOf(documents));
        createTickets(seeded);
        createReports(seeded);
        return seeded;
    }

    private SeedDocument createDocument(long project, int scenario, String pm, Map<String, Long> members, WorkbookData workbook) throws Exception {
        var entry = workbook.manifest();
        long feature = insert("INSERT INTO testing_features(project_id,name,environment,description,created_by,updated_by,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?)",
            project, entry.path("feature").asText(), "QA/UAT giả lập · iPad/Tablet", DEMO_NOTE, user(pm), user(pm), time(-35), time(-2));
        long version1 = insert("INSERT INTO feature_test_versions(project_id,feature_id,name,created_by,created_at) VALUES(?,?,'DEMO47 1.0.0',?,?)", project, feature, user(pm), time(-34));
        long version2 = insert("INSERT INTO feature_test_versions(project_id,feature_id,name,created_by,created_at) VALUES(?,?,'DEMO47 1.0.1',?,?)", project, feature, user(pm), time(-12));
        long qa = insert("INSERT INTO feature_test_environments(project_id,feature_id,name,created_by,created_at) VALUES(?,?,'QA DEMO47',?,?)", project, feature, user(pm), time(-34));
        long uat = insert("INSERT INTO feature_test_environments(project_id,feature_id,name,created_by,created_at) VALUES(?,?,'UAT DEMO47',?,?)", project, feature, user(pm), time(-34));
        String fileName = entry.path("fileName").asText();
        long document = insert("INSERT INTO import_batches(project_id,feature_id,file_name,file_checksum,status,mapping_version,total_rows,valid_rows,error_rows,staged_expires_at,committed_at,imported_by,created_at,sheet_name,source_workbook) VALUES(?,?,?,?,'COMMITTED','CUSTOMER_V1',?,?,0,?,?,?,?,?,?)",
            project, feature, fileName, hash(workbook.bytes()), workbook.cases().size(), workbook.cases().size(), time(-29), time(-30), user(pm), time(-30), entry.path("sheet").asText(), workbook.bytes());
        long suite = insert("INSERT INTO test_suites(project_id,code,name,description,sort_order,created_at,updated_at) VALUES(?,?,?,'Test case nguồn trong bộ DEMO47',0,?,?)",
            project, "XLSX-" + document, entry.path("feature").asText(), time(-30), time(-30));
        for (String owner : List.of("tester01", "tester02")) update("INSERT INTO test_document_owners(project_id,document_id,membership_id) VALUES(?,?,?)", project, document, members.get(owner));
        var seededCases = new ArrayList<SeedCase>();
        int index = 0;
        for (var source : workbook.cases()) {
            String result = result(scenario, index);
            boolean executed = !"UNEXECUTED".equals(result), retested = "OK".equals(result) && scenario >= 3 && index % 10 == 0;
            String tester = index % 2 == 0 ? "tester01" : "tester02";
            long testCase = insert("INSERT INTO test_cases(project_id,case_no,suite_id,owning_document_id,created_at,updated_at) VALUES(?,?,?,?,?,?)", project, "XLSX-" + document + "-" + source.rowNumber(), suite, document, time(-30), time(-30));
            long revision = insert("INSERT INTO test_case_revisions(project_id,test_case_id,revision_no,title_vi,preconditions_vi,steps_vi,expected_vi,title_jp,preconditions_jp,steps_jp,expected_jp,source_reference,created_by,created_by_user_id,created_at) VALUES(?,?,1,?,?,?,?,'','','','','',?,?,?)",
                project, testCase, source.title(), source.preconditions(), source.steps(), source.expected(), members.get(pm), user(pm), time(-30));
            update("UPDATE test_cases SET current_revision_id=? WHERE project_id=? AND id=?", revision, project, testCase);
            long row = insert("INSERT INTO import_rows(project_id,batch_id,owning_document_id,source_row_number,source_case_key,suite_code,raw_data_json,target_case_id,is_valid,created_at,result_status,result_version,result_updated_by,result_updated_at,result_request_key) VALUES(?,?,?,?,?,?,?,?,TRUE,?,?,?,?,?,?)",
                project, document, document, source.rowNumber(), source.sourceId(), "XLSX-" + document, json(source.raw()), testCase, time(-30), result, executed ? retested ? 2 : 1 : 0,
                executed ? user(retested ? "tester02" : tester) : null, executed ? time(retested ? -3 : -8) : null, executed ? key("result/" + document + "/" + source.sourceId()) : null);
            boolean assigned = scenario != 0 || index % 3 != 0;
            update("INSERT INTO test_document_assignments(project_id,document_id,row_id,assignee_membership_id,assignee_user_id,first_tester_membership_id,first_tester_user_id,latest_tester_membership_id) VALUES(?,?,?,?,?,?,?,?)",
                project, document, row, assigned ? members.get(tester) : null, assigned ? user(tester) : null, executed ? members.get(tester) : null,
                executed ? user(tester) : null, retested ? members.get("tester02") : null);
            if (assigned) update("INSERT INTO test_document_assignment_changes(project_id,document_id,row_id,new_membership_id,new_user_id,actor_id,changed_at,document_version,request_key) VALUES(?,?,?,?,?,?,?,0,?)",
                project, document, row, members.get(tester), user(tester), user(tester), time(-25), key("assignment/" + document + "/" + source.sourceId()));
            update("INSERT INTO test_document_case_contexts(project_id,feature_id,document_id,row_id,test_version_id,environment_id,context_version) VALUES(?,?,?,?,?,?,1)",
                project, feature, document, row, retested ? version2 : version1, retested ? uat : qa);
            if (retested) execution(project, feature, document, row, 1, version1, qa, tester, "UNEXECUTED", "NG", -8);
            if (executed) execution(project, feature, document, row, retested ? 2 : 1, retested ? version2 : version1, retested ? uat : qa,
                retested ? "tester02" : tester, retested ? "NG" : "UNEXECUTED", result, retested ? -3 : -8);
            seededCases.add(new SeedCase(row, testCase, revision, source, result, retested));
            index++;
        }
        audit(project, user(pm), "TEST_DOCUMENT", document, "DEMO_SEED", -30);
        return new SeedDocument(document, feature, entry.path("feature").asText(), fileName, version1, version2, qa, uat, List.copyOf(seededCases));
    }

    private String result(int scenario, int index) {
        int bucket = index % 20;
        return switch (scenario) {
            case 0 -> "UNEXECUTED";
            case 1 -> bucket < 10 ? "OK" : bucket < 13 ? "NG" : bucket < 15 ? "P" : bucket == 15 ? "NA" : "UNEXECUTED";
            case 2 -> bucket < 8 ? "OK" : bucket < 13 ? "NG" : bucket < 16 ? "P" : bucket == 16 ? "NA" : "UNEXECUTED";
            case 3 -> bucket < 17 ? "OK" : bucket == 17 ? "NA" : bucket == 18 ? "P" : "UNEXECUTED";
            case 4 -> "OK";
            default -> throw new IllegalArgumentException("Unknown demo scenario");
        };
    }

    private void execution(long project, long feature, long document, long row, int version, long testVersion, long environment, String tester, String before, String after, int day) throws Exception {
        long audit = audit(project, user(tester), "TEST_DOCUMENT_ROW", row, "RESULT_" + before + "_" + after, day);
        update("INSERT INTO test_document_result_executions(project_id,feature_id,document_id,row_id,result_version,test_version_id,environment_id,executed_on,audit_id) VALUES(?,?,?,?,?,?,?,?,?)",
            project, feature, document, row, version, testVersion, environment, date(day), audit);
    }

    private void createTickets(SeedProject project) throws Exception {
        int number = 0;
        if (project.scenario() != 0) {
            for (var document : project.documents()) {
                for (var source : document.cases()) if ("NG".equals(source.result()) || source.retested()) {
                    String state = source.retested() ? "CLOSED" : switch (number % 4) { case 0 -> "NEW"; case 1 -> "IN_PROGRESS"; case 2 -> "WAITING_CONFIRM"; default -> "CLOSED"; };
                    ticket(project, document, source, ++number, "BUG", state, source.retested() ? "FIXED" : "CLOSED".equals(state) ? "PROCESSED" : null, false);
                }
                var source = document.cases().getFirst();
                ticket(project, document, source, ++number, "QA", project.scenario() == 4 ? "CLOSED" : "SPEC_CONFIRM", project.scenario() == 4 ? "UNSUPPORTED" : null, false);
            }
            if (project.scenario() == 2) {
                var document = project.documents().getFirst();
                for (String reason : List.of("FIXED", "CANNOT_REPRODUCE", "WONT_FIX")) {
                    var source = document.cases().get(number % 8);
                    ticket(project, document, source, ++number, "BUG", "CLOSED", reason, false);
                }
                ticket(project, document, document.cases().getFirst(), ++number, "QA", "CLOSED", "UNSUPPORTED", false);
                ticket(project, document, document.cases().getFirst(), ++number, "BUG", "NEW", null, true);
            }
        }
        update("INSERT INTO project_counters(project_id,counter_code,next_value) VALUES(?,'WORK_ITEM',?)", project.id(), number + 1);
    }

    private void ticket(SeedProject project, SeedDocument document, SeedCase source, int number, String type, String state, String reason, boolean monkey) throws Exception {
        boolean bug = "BUG".equals(type), finalized = "CLOSED".equals(state) && !"PROCESSED".equals(reason);
        String legacy = "SPEC_CONFIRM".equals(state) || "NEW".equals(state) ? "open" : "IN_PROGRESS".equals(state) ? "progress" : "WAITING_CONFIRM".equals(state) ? "recheck" : "FIXED".equals(reason) || "UNSUPPORTED".equals(reason) ? "closed" : "CANNOT_REPRODUCE".equals(reason) ? "unreproducible" : "WONT_FIX".equals(reason) ? "wontfix" : "resolved";
        String title = "[" + shorten(source.source().title(), 65) + "][" + shorten(document.name(), 110) + "][" + source.source().reference() + "] " + (bug ? "[DEMO] Đối chiếu kết quả" : "[DEMO] Xác nhận cách xử lý");
        String assignee = bug ? "NEW".equals(state) ? project.pm() : "WAITING_CONFIRM".equals(state) || "PROCESSED".equals(reason) || finalized ? "tester02" : "dev01" : "reviewer";
        String actual = bug ? "[DEMO] Kết quả giả lập chưa khớp kỳ vọng; dùng để thực hành xử lý và kiểm thử lại." : "[DEMO] Cần làm rõ kỳ vọng trước khi thực hiện.";
        String steps = source.source().steps().isBlank() ? "[DEMO] Mở chức năng và đối chiếu case tham chiếu." : source.source().steps();
        String expected = source.source().expected().isBlank() ? "[DEMO] Xử lý theo nội dung case đã thống nhất." : source.source().expected();
        String itemKey = project.code() + "-" + number;
        long item = insert("INSERT INTO work_items(project_id,item_no,item_key,item_type,title,description,status_code,priority_code,milestone_id,assignee_membership_id,lock_version,created_by,updated_by,created_at,updated_at,request_key,request_checksum) VALUES(?,?,?,?,?,?,?,?,?,?,1,?,?,?,?,?,?)",
            project.id(), number, itemKey, type, title, DEMO_NOTE, legacy, number % 3 == 0 ? "HIGH" : number % 3 == 1 ? "MEDIUM" : "LOW", project.milestone(), project.members().get(assignee), project.members().get("tester01"), project.members().get(project.pm()), time(-8), time(-3), key("ticket/" + itemKey), hash(itemKey.getBytes(StandardCharsets.UTF_8)));
        update("INSERT INTO work_item_feature_context(project_id,work_item_id,feature_id,document_id,row_id,monkey,created_by_user_id,ticket_state,closure_reason,coordinator_membership_id,verifier_user_id,preconditions,frequency,environment,device,test_version_id,test_version_name,executed_on,test_object,case_reference,start_on,due_on,estimated_hours,actual_hours) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
            project.id(), item, document.feature(), monkey ? null : document.id(), monkey ? null : source.row(), monkey, user("tester01"), state, reason, bug ? project.members().get(project.pm()) : null, user("tester02"), source.source().preconditions(), "3/3 · giả lập", "QA DEMO47", "iPad/Tablet giả lập", document.firstVersion(), "DEMO47 1.0.0", date(-8), source.source().title(), monkey ? null : source.source().reference(), date(-8), date(project.scenario() == 4 ? -2 : 4), 4, finalized ? 3 : 1);
        var snapshot = new LinkedHashMap<String, Object>();
        snapshot.put("featureId", document.feature()); snapshot.put("featureName", document.featureName());
        snapshot.put("fileName", document.name()); snapshot.put("testVersionId", document.firstVersion()); snapshot.put("testVersionName", "DEMO47 1.0.0");
        snapshot.put("testObject", source.source().title()); snapshot.put("caseReference", source.source().reference()); snapshot.put("executedOn", date(-8).toString());
        if (!monkey) { snapshot.put("documentId", document.id()); snapshot.put("rowId", source.row()); snapshot.put("testCaseId", source.testCase()); snapshot.put("revisionId", source.revision()); }
        snapshot.put("steps", steps); snapshot.put("expectedResult", expected); snapshot.put("actualResult", actual);
        if (bug) update("INSERT INTO bug_details(project_id,work_item_id,policy_version,steps,expected_result,actual_result,test_case_id,revision_id,standalone_reason,context_snapshot) VALUES(?,?,'INTERNAL_V1',?,?,?,?,?,?,?)",
            project.id(), item, steps, expected, actual, monkey ? null : source.testCase(), monkey ? null : source.revision(), monkey ? "[DEMO] Bug kiểm thử tự do trong đợt" : "", json(snapshot));
        else update("INSERT INTO qa_details(project_id,work_item_id,question,document_id,test_case_id,revision_id,context_snapshot) VALUES(?,?,?,?,?,?,?)",
            project.id(), item, "[DEMO] Cách xử lý tại case này cần được xác nhận với đầu mối spec.", document.id(), source.testCase(), source.revision(), json(snapshot));
        update("INSERT INTO ticket_milestones(project_id,work_item_id,milestone_id) VALUES(?,?,?)", project.id(), item, project.milestone());
        var initial = new LinkedHashMap<String, Object>();
        initial.put("key", itemKey); initial.put("title", title); initial.put("type", type); initial.put("ticketState", bug ? "NEW" : "SPEC_CONFIRM");
        initial.put("assigneeMembershipId", project.members().get(bug ? project.pm() : "reviewer"));
        history(project.id(), item, "CREATE", null, initial, "tester01", -8);
        var finalState = new LinkedHashMap<String, Object>(initial);
        finalState.put("ticketState", state); finalState.put("closureReason", reason); finalState.put("assigneeMembershipId", project.members().get(assignee));
        finalState.put("body", "[DEMO] Bản ghi trạng thái minh họa; không phải lịch sử xử lý thực tế của ứng dụng nguồn.");
        history(project.id(), item, "TICKET_ACTION", initial, finalState, project.pm(), -4);
        history(project.id(), item, "COMMENT", null, Map.of("body", finalized ? "[DEMO] Đã đối soát và kết thúc ticket theo kịch bản mẫu." : "[DEMO] Người được giao kiểm tra nội dung và cập nhật kết quả tại ticket.", "version", 1), "tester02", -3);
        update("INSERT INTO ticket_notifications(project_id,work_item_id,recipient_user_id,actor_user_id,message,created_at,read_at) VALUES(?,?,?,?,?,?,?)",
            project.id(), item, user(assignee), user(project.pm()), "[DEMO47] Ticket minh họa được giao cho bạn: " + itemKey, time(-3), finalized ? time(-2) : null);
        audit(project.id(), user("tester01"), "WORK_ITEM", item, "DEMO_SEED", -8);
    }

    private void createReports(SeedProject project) throws Exception {
        var counts = new LinkedHashMap<String, Long>();
        for (var document : project.documents()) for (var source : document.cases()) counts.merge(source.result(), 1L, Long::sum);
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        String content = "# " + PROJECT_NAMES[project.scenario()] + "\n\n" + DEMO_NOTE + "\n\n"
            + "Tổng số: " + total + " case. Đã ghi kết quả: " + (total - counts.getOrDefault("UNEXECUTED", 0L)) + "/" + total + ".\n\n"
            + "Phân bố: " + counts + ".\n\n"
            + (project.scenario() == 4 ? "Kịch bản đã hoàn thành: toàn bộ case OK, ticket đã kết thúc, thiết bị đã trả trước khi lưu trữ.\n\n" : "Tiếp tục phân công, thực thi các case và xử lý ticket theo kịch bản của dự án.\n\n")
            + "File Excel nguồn được đóng gói trong demo47; bản nhập giữ chín cột nội dung, bỏ kết quả/Redmine/người test cũ. Hai điều chỉnh ID được ghi trong manifest. Báo cáo là ảnh chụp lúc tạo bộ dữ liệu, không tự cập nhật theo chỉnh sửa sau đó.";
        update("INSERT INTO project_management_reports(project_id,title,markdown,created_by_user_id,updated_by_user_id,created_at,updated_at,published_title,published_markdown,published_at,published_version) VALUES(?,?,?,?,?,?,?,?,?,?,0)",
            project.id(), "Báo cáo mẫu DEMO47", content, user(project.pm()), user(project.pm()), time(-2), time(-2), "Báo cáo mẫu DEMO47", content, time(-2));
        update("INSERT INTO project_notes(project_id,title,body,created_by,updated_by,created_at,updated_at) VALUES(?,?,?,?,?,?,?)", project.id(), "Hướng dẫn dữ liệu mẫu DEMO47", content, user(project.pm()), user(project.pm()), time(-2), time(-2));
        long handbook = insert("INSERT INTO project_resources(project_id,code,resource_type,name,created_at,updated_at) VALUES(?,'DEMO47-GUIDE','GUIDE','Sổ tay bộ dữ liệu DEMO47',?,?)", project.id(), time(-30), time(-2));
        long revision = insert("INSERT INTO resource_revisions(project_id,resource_id,revision_no,content_html,visibility,edited_by,published_at,created_at) VALUES(?,?,1,?,'INTERNAL',?,?,?)", project.id(), handbook, DEMO_NOTE + "\nPM quản lý dự án; USER thực hiện kiểm thử hoặc xử lý Ticket; Khách xem tổng quan. Bản nhập không sử dụng kết quả kiểm thử cũ trong file Excel.", project.members().get(project.pm()), time(-30), time(-30));
        update("UPDATE project_resources SET current_revision_id=? WHERE project_id=? AND id=?", revision, project.id(), handbook);
    }

    private void createInventory(List<SeedProject> projects) throws Exception {
        for (int index = 0; index < 7; index++) {
            String type = index % 2 == 0 ? "IPAD" : "TABLET";
            String condition = index == 5 ? "MAINTENANCE" : index == 6 ? "RETIRED" : "AVAILABLE";
            long asset = insert("INSERT INTO device_assets(asset_code,type,model,serial,os_name,os_version,condition_code,notes,created_at,created_by,updated_at,updated_by) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",
                "TMS-DEMO47-0" + (index + 1), type, type + " giả lập DEMO47", "DEMO47-SERIAL-" + index, "IPAD".equals(type) ? "iPadOS" : "Android", "IPAD".equals(type) ? "18" : "15", condition, "Thiết bị minh họa, không phải tài sản thật", time(-40), administrator, time(-2), administrator);
            if (index < projects.size()) {
                var project = projects.get(index);
                boolean returned = project.scenario() == 4;
                update("INSERT INTO device_allocations(asset_id,project_id,recipient_membership_id,assigned_at,assigned_by,expected_return_on,handover_note,returned_at,returned_by,returned_condition,return_note) VALUES(?,?,?,?,?,?,?,?,?,?,?)",
                    asset, project.id(), project.members().get(project.pm()), time(-25), administrator, date(returned ? -2 : 12), "[DEMO47] Bàn giao cho PM phụ trách", returned ? time(-2) : null, returned ? administrator : null, returned ? "AVAILABLE" : null, returned ? "[DEMO47] Đã trả trước khi lưu trữ" : null);
            }
            audit(null, administrator, "DEVICE_ASSET", asset, "DEMO_SEED", -40);
        }
    }

    private void archive(SeedProject project) throws Exception {
        if (count("SELECT COUNT(*) FROM import_rows WHERE project_id=? AND result_status<>'OK'", project.id()) != 0
                || count("SELECT COUNT(*) FROM ticket_workflow_metrics WHERE project_id=? AND finalized=FALSE", project.id()) != 0
                || count("SELECT COUNT(*) FROM device_allocations WHERE project_id=? AND returned_at IS NULL", project.id()) != 0)
            throw new IllegalStateException("DEMO47 completed project still has outstanding work");
        String reason = "[DEMO47] Đã hoàn thành toàn bộ case, đối soát ticket và trả thiết bị. Lưu trữ kịch bản minh họa; không phải nghiệm thu khách hàng thật.";
        update("UPDATE projects SET archived_at=?,lock_version=1,updated_at=?,updated_by=? WHERE id=?", time(-1), time(-1), administrator, project.id());
        update("INSERT INTO project_lifecycle_decisions(project_id,action,reason,expected_version,result_version,request_key,payload_hash,actor_id,decided_at) VALUES(?,'ARCHIVE',?,0,1,?,?,?,?)",
            project.id(), reason, key("archive/" + project.code()), hash(json(List.of("ARCHIVE", 0, reason)).getBytes(StandardCharsets.UTF_8)), administrator, time(-1));
        audit(project.id(), administrator, "PROJECT", project.id(), "ARCHIVE", -1);
    }

    private void history(long project, long item, String event, Object before, Object after, String actor, int day) throws Exception {
        update("INSERT INTO work_item_feature_history(project_id,work_item_id,event_type,before_json,after_json,actor_user_id,created_at) VALUES(?,?,?,?,?,?,?)", project, item, event, before == null ? null : json(before), json(after), user(actor), time(day));
    }

    private long audit(Long project, String actor, String entity, long id, String action, int day) throws Exception {
        return insert("INSERT INTO project_audit(project_id,actor_id,entity_type,entity_id,action,occurred_at) VALUES(?,?,?,?,?,?)", project, actor, entity, id, action, time(day));
    }

    private static String shorten(String value, int length) { return value.length() <= length ? value : value.substring(0, length - 1) + "…"; }
    private static String user(String name) { return key("user/" + name); }
    private static String key(String value) { return UUID.nameUUIDFromBytes(("tms-local-demo-v47/" + value).getBytes(StandardCharsets.UTF_8)).toString(); }
    private Timestamp time(int days) { return Timestamp.from(anchor.plus(days, ChronoUnit.DAYS)); }
    private java.sql.Date date(int days) { return java.sql.Date.valueOf(anchor.atZone(ZoneOffset.UTC).toLocalDate().plusDays(days)); }
    private String json(Object value) throws Exception { return mapper.writeValueAsString(value); }
    private static String hash(byte[] bytes) throws Exception { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
    private static byte[] resource(String name) throws Exception {
        try (var stream = Objects.requireNonNull(V47__standard_pack_projects.class.getResourceAsStream("/demo47/" + name))) { return stream.readAllBytes(); }
    }

    private void update(String sql, Object... values) throws Exception {
        try (var statement = connection.prepareStatement(sql)) { bind(statement, values); statement.executeUpdate(); }
    }

    private long insert(String sql, Object... values) throws Exception {
        try (var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, values); statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new IllegalStateException("Missing DEMO47 generated ID");
                return keys.getLong(1);
            }
        }
    }

    private long count(String sql, Object... values) throws Exception {
        try (var statement = connection.prepareStatement(sql)) {
            bind(statement, values);
            try (var rows = statement.executeQuery()) { if (!rows.next()) throw new IllegalStateException("Missing DEMO47 count"); return rows.getLong(1); }
        }
    }

    private static void bind(java.sql.PreparedStatement statement, Object[] values) throws Exception {
        for (int index = 0; index < values.length; index++) statement.setObject(index + 1, values[index]);
    }
}
