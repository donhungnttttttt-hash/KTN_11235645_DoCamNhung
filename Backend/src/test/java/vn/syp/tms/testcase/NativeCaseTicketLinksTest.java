package vn.syp.tms.testcase;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static vn.syp.tms.support.MockMvcContracts.csrf;
import com.fasterxml.jackson.databind.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import vn.syp.tms.identity.*;

/** Seeded disposable demo schema only; every test mutation is rolled back. */
@SpringBootTest @AutoConfigureMockMvc @Transactional
@EnabledIfEnvironmentVariable(named="TMS_DEMO47_FRESH",matches="tms_demo47_test_[a-f0-9]{12}")
class NativeCaseTicketLinksTest {
 @DynamicPropertySource static void database(DynamicPropertyRegistry r){
  String host=System.getenv("TMS_TEST_DB_HOST"),port=System.getenv("TMS_TEST_DB_PORT"),schema=System.getenv("TMS_DEMO47_FRESH");
  if(!"127.0.0.1".equals(host)||!port.matches("[0-9]{1,5}")||!schema.matches("tms_demo47_test_[a-f0-9]{12}"))throw new IllegalStateException("Disposable local schema required");
  String url="jdbc:mysql://"+host+":"+port+"/"+schema+"?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
  r.add("spring.datasource.url",()->url);r.add("TMS_DB_URL",()->url);
  r.add("spring.datasource.username",()->System.getenv("TMS_TEST_DB_USER"));r.add("spring.datasource.password",()->System.getenv("TMS_TEST_DB_PASSWORD"));
  for(String key:List.of("spring.flyway.enabled","tms.bootstrap.enabled","TMS_BOOTSTRAP_ENABLED","spring.task.scheduling.enabled","TMS_REDMINE_ENABLED"))r.add(key,()->"false");
  r.add("spring.session.jdbc.initialize-schema",()->"never");r.add("spring.session.jdbc.cleanup-cron",()->"-");
  r.add("TMS_ATTACHMENT_ROOT",()->"./target/case-ticket-links-evidence");
 }
 @Autowired MockMvc mvc;@Autowired ObjectMapper json;@Autowired JdbcTemplate db;@Autowired IdentityUserRepository users;@Autowired jakarta.persistence.EntityManager entities;
 @Autowired vn.syp.tms.execution.ExecutionService executions;
 long p,f,d,row;IdentityUser pm;
 @BeforeEach void fixture(){
  pm=users.findByUsername("syp.demo34.pm").orElseThrow();
  var scope=db.queryForMap("SELECT b.project_id,b.feature_id,b.id,ir.id AS row_id FROM import_batches b JOIN import_rows ir ON ir.project_id=b.project_id AND ir.batch_id=b.id JOIN project_memberships m ON m.project_id=b.project_id WHERE m.user_id=? AND b.mapping_version='INTERNAL_V1' AND b.feature_id IS NOT NULL AND b.status='COMMITTED' AND b.archived_at IS NULL ORDER BY b.id,ir.id LIMIT 1",pm.getId());
  p=num(scope,"project_id");f=num(scope,"feature_id");d=num(scope,"id");row=num(scope,"row_id");
 }
 long num(Map<String,Object> m,String key){return ((Number)m.get(key)).longValue();}
 RequestPostProcessor actor(){return authentication(new UsernamePasswordAuthenticationToken(new SessionPrincipal(pm.getId(),pm.getVersion()),null,List.of(new SimpleGrantedAuthority("ROLE_PM"))));}
 String base(){return "/api/v1/projects/"+p;}
 String scope(){return "featureId="+f+"&documentId="+d+"&rowId="+row;}
 JsonNode getJson(String path)throws Exception{return json.readTree(mvc.perform(get(base()+path).with(actor())).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());}
 void result(String status,int expected)throws Exception{
  long version=db.queryForObject("SELECT result_version FROM import_rows WHERE project_id=? AND id=?",Long.class,p,row);
  var versions=db.queryForList("SELECT id FROM feature_test_versions WHERE project_id=? AND feature_id=? ORDER BY id LIMIT 1",Long.class,p,f);
  long contextVersion=db.queryForObject("SELECT COALESCE((SELECT context_version FROM test_document_case_contexts WHERE project_id=? AND row_id=?),0)",Long.class,p,row);
  var input=new HashMap<String,Object>(Map.of("status",status,"expectedVersion",version,"requestKey",UUID.randomUUID(),"executedOn","2026-11-21","expectedContextVersion",contextVersion));
  if(!versions.isEmpty())input.put("testVersionId",versions.getFirst());
  mvc.perform(put(base()+"/test-documents/"+d+"/rows/"+row+"/result").with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(input))).andExpect(status().is(expected));
 }
 @Test void fixedPersistsAfterPendingAndBeforeNaWithHistory()throws Exception{
  for(String state:List.of("P","FIXED","NA","UNEXECUTED")){
   result(state,200);assertThat(getJson("/test-documents/"+d).path("rows").get(0).path("resultStatus").asText()).isEqualTo(state);
   var metrics=new vn.syp.tms.ai.FeatureFacts(new vn.syp.tms.workitem.WorkItemStore(db,json)).metrics(p,f);
   long fixed=db.queryForObject("SELECT COUNT(*) FROM import_rows r JOIN import_batches b ON b.project_id=r.project_id AND b.id=r.batch_id WHERE r.project_id=? AND b.feature_id=? AND b.archived_at IS NULL AND b.status='COMMITTED' AND r.result_status='FIXED'",Long.class,p,f);
   assertThat(metrics).containsEntry("fixed",fixed);
   assertThat(((Number)metrics.get("tested")).longValue()+((Number)metrics.get("notRun")).longValue()).isEqualTo(((Number)metrics.get("total")).longValue());
  }
  assertThat(getJson("/test-documents/"+d+"/rows/"+row+"/result-history").toString()).contains("FIXED");
 }
 @Test void openQaBlocksOkAndOkBlocksCreatingLinkingOrReopeningQa()throws Exception{
  db.update("UPDATE import_rows SET result_status='UNEXECUTED' WHERE project_id=? AND id=?",p,row);
  long qa=db.queryForObject("SELECT w.id FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id WHERE w.project_id=? AND w.item_type='QA' AND x.deleted_at IS NULL ORDER BY w.id LIMIT 1",Long.class,p);
  db.update("UPDATE work_item_feature_context SET ticket_state='SPEC_CONFIRM',closure_reason=NULL WHERE project_id=? AND work_item_id=?",p,qa);
  var link=json.writeValueAsString(Map.of("featureId",f,"documentId",d,"rowId",row,"ticketIds",List.of(qa)));
  mvc.perform(post(base()+"/issues/case-links").with(actor()).with(csrf()).contentType("application/json").content(link)).andExpect(status().isOk());
  result("OK",409);assertThat(db.queryForObject("SELECT result_status FROM import_rows WHERE project_id=? AND id=?",String.class,p,row)).isEqualTo("UNEXECUTED");
  db.update("UPDATE work_item_feature_context SET ticket_state='CLOSED',closure_reason='UNSUPPORTED' WHERE project_id=? AND work_item_id=?",p,qa);
  result("OK",200);
  assertThat(getJson("/issues/case-links?"+scope()).path("caseResultStatus").asText()).isEqualTo("OK");
  long membership=db.queryForObject("SELECT id FROM project_memberships WHERE project_id=? AND user_id=?",Long.class,p,pm.getId());
  mvc.perform(post(base()+"/issues").with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(Map.of("type","QA","featureId",f,"documentId",d,"rowId",row,"title","QA on OK","description","Question","assigneeMembershipId",membership,"requestKey",UUID.randomUUID())))).andExpect(status().isConflict());
  long version=db.queryForObject("SELECT lock_version FROM work_items WHERE project_id=? AND id=?",Long.class,p,qa);
  mvc.perform(post(base()+"/issues/"+qa+"/actions").with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(Map.of("state","SPEC_CONFIRM","body","Reopen question","expectedVersion",version,"requestKey",UUID.randomUUID())))).andExpect(status().isConflict());
  db.update("UPDATE work_item_feature_context SET ticket_state='SPEC_CONFIRM',closure_reason=NULL WHERE project_id=? AND work_item_id=?",p,qa);
  mvc.perform(post(base()+"/issues/case-links").with(actor()).with(csrf()).contentType("application/json").content(link)).andExpect(status().isConflict());
 }
 @Test void originalQaBlocksManualOkAndExecutionMirroring()throws Exception{
  long qa=db.queryForObject("SELECT w.id FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id WHERE w.project_id=? AND w.item_type='QA' AND x.deleted_at IS NULL ORDER BY w.id LIMIT 1",Long.class,p);
  db.update("UPDATE work_item_feature_context SET feature_id=?,document_id=?,row_id=?,ticket_state='SPEC_CONFIRM',closure_reason=NULL WHERE project_id=? AND work_item_id=?",f,d,row,p,qa);
  db.update("UPDATE import_rows SET result_status='P' WHERE project_id=? AND id=?",p,row);
  result("OK",409);
  long caseId=db.queryForObject("SELECT target_case_id FROM import_rows WHERE project_id=? AND id=?",Long.class,p,row);
  long version=db.queryForObject("SELECT result_version FROM import_rows WHERE project_id=? AND id=?",Long.class,p,row);
  db.queryForObject("SELECT id FROM projects WHERE id=? FOR UPDATE",Long.class,p);
  Object service=org.springframework.test.util.AopTestUtils.getTargetObject(executions);
  assertThatThrownBy(()->org.springframework.test.util.ReflectionTestUtils.invokeMethod(service,"updateDocumentResults",p,pm.getId(),caseId,"OK"))
   .isInstanceOfSatisfying(vn.syp.tms.shared.web.BusinessException.class,e->assertThat(e.status()).isEqualTo(409));
  assertThat(db.queryForObject("SELECT result_status FROM import_rows WHERE project_id=? AND id=?",String.class,p,row)).isEqualTo("P");
  assertThat(db.queryForObject("SELECT result_version FROM import_rows WHERE project_id=? AND id=?",Long.class,p,row)).isEqualTo(version);
 }
 @Test void customerWorkbookMissingOptionalColumnsGetsEditableCanonicalAndSupplementalCells()throws Exception{
  byte[] bytes;try(var book=new org.apache.poi.xssf.usermodel.XSSFWorkbook();var out=new java.io.ByteArrayOutputStream()){
   var sheet=book.createSheet("TestCases");String[] headers={"ID","Đối tượng test","Các bước test","Kết quả mong đợi"},values={"OPTIONAL-1","Test title","Steps","Expected"};
   for(int i=0;i<headers.length;i++){if(i==0){sheet.createRow(0);sheet.createRow(1);}sheet.getRow(0).createCell(i).setCellValue(headers[i]);sheet.getRow(1).createCell(i).setCellValue(values[i]);}book.write(out);bytes=out.toByteArray();
  }
  var preview=json.readTree(mvc.perform(multipart(base()+"/features/"+f+"/import-previews").file(new org.springframework.mock.web.MockMultipartFile("file","optional.xlsx","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",bytes)).with(actor()).with(csrf())).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
  d=preview.path("id").asLong();mvc.perform(post(base()+"/features/"+f+"/import-previews/"+d+"/commit").with(actor()).with(csrf())).andExpect(status().isOk());
  var detail=getJson("/test-documents/"+d);row=detail.path("rows").get(0).path("rowId").asLong();
  for(String field:List.of("preconditionsVi","viewpoint","confirmation","designNote")){
   int column=detail.path("columns").path(field).asInt(-1);assertThat(column).isGreaterThanOrEqualTo(14);
   mvc.perform(put(base()+"/test-documents/"+d+"/rows/"+row+"/cells/"+column).with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(Map.of("value","Optional "+field,"expectedVersion",0,"expectedRevisionId",detail.path("rows").get(0).path("revisionId").asLong())))).andExpect(status().isOk());
   // HTTP normally commits here; flush the outer rollback-only test fixture before JDBC reads.
   entities.flush();entities.clear();
   detail=getJson("/test-documents/"+d);assertThat(detail.path("rows").get(0).path("cells").get(column).asText()).isEqualTo("Optional "+field);
  }
 }
 @Test void rejectsReadOnlyAndOutsideProjectActors()throws Exception{
  long ticket=db.queryForObject("SELECT work_item_id FROM work_item_feature_context WHERE project_id=? LIMIT 1",Long.class,p);
  var body=json.writeValueAsString(Map.of("featureId",f,"documentId",d,"rowId",row,"ticketIds",List.of(ticket)));
  for(String role:List.of("GUEST","PM")){
   var u=users.findById(db.queryForObject("SELECT u.id FROM identity_users u WHERE u.enabled=TRUE AND u.role_code=? AND NOT EXISTS(SELECT 1 FROM project_memberships m WHERE m.project_id=? AND m.user_id=u.id AND m.active=TRUE) LIMIT 1",String.class,role,p)).orElseThrow();
   var auth=authentication(new UsernamePasswordAuthenticationToken(new SessionPrincipal(u.getId(),u.getVersion()),null,List.of(new SimpleGrantedAuthority("ROLE_"+role))));
   int denied=role.equals("GUEST")?403:404;
   mvc.perform(post(base()+"/issues/case-links").with(auth).with(csrf()).contentType("application/json").content(body)).andExpect(status().is(denied));
  }
 }
 @Test void missingContentCellsCanBeSavedReloadedAndAudited()throws Exception{
  var detail=getJson("/test-documents/"+d);var target=detail.get("rows").get(0);
  for(String field:List.of("viewpoint","confirmation","designNote")){
   assertThat(detail.path("columns").has(field)).as(field+" must have a persisted cell").isTrue();
   int col=detail.path("columns").path(field).asInt();
   String path=base()+"/test-documents/"+d+"/rows/"+row+"/cells/"+col;
   var input=Map.of("value","Nội dung "+field,"expectedVersion",0,"expectedRevisionId",target.path("revisionId").asLong());
   mvc.perform(put(path).with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(input))).andExpect(status().isOk());
   var saved=getJson("/test-documents/"+d);assertThat(saved.path("rows").get(0).path("cells").get(col).asText()).isEqualTo("Nội dung "+field);
   assertThat(getJson("/test-documents/"+d+"/rows/"+row+"/cells/"+col+"/history").size()).isEqualTo(1);
   mvc.perform(put(path).with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(input))).andExpect(status().isConflict());
  }
  try(var book=new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(mvc.perform(get(base()+"/test-documents/"+d+"/export").with(actor())).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray()))){
   var first=book.getSheetAt(0).getRow(1);assertThat(first.getCell(5).getStringCellValue()).isEqualTo("Nội dung viewpoint");assertThat(first.getCell(8).getStringCellValue()).isEqualTo("Nội dung designNote");
  }
 }
 @Test void linksMultipleTicketsWithoutMovingTheirSourceAndCountsOnlyUnfinished()throws Exception{
  var ids=db.queryForList("SELECT w.id FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id WHERE w.project_id=? AND x.deleted_at IS NULL AND (x.row_id IS NULL OR x.row_id<>?) ORDER BY w.id LIMIT 2",Long.class,p,row);
  assertThat(ids).hasSize(2);var original=db.queryForList("SELECT * FROM work_item_feature_context WHERE project_id=? AND work_item_id IN (?,?) ORDER BY work_item_id",p,ids.get(0),ids.get(1));
  var before=getJson("/issues/case-links?"+scope());
  var body=Map.of("featureId",f,"documentId",d,"rowId",row,"ticketIds",ids);
  for(int i=0;i<2;i++)mvc.perform(post(base()+"/issues/case-links").with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isOk());
  assertThat(db.queryForList("SELECT * FROM work_item_feature_context WHERE project_id=? AND work_item_id IN (?,?) ORDER BY work_item_id",p,ids.get(0),ids.get(1))).isEqualTo(original);
  var linked=getJson("/issues/case-links?"+scope());assertThat(linked.path("totalItems").asLong()).isEqualTo(before.path("totalItems").asLong()+2);
  db.update("UPDATE work_item_feature_context SET ticket_state='CLOSED',closure_reason='PROCESSED' WHERE project_id=? AND work_item_id IN (?,?)",p,ids.get(0),ids.get(1));
  long pending=getJson("/issues/case-links?"+scope()+"&size=1").path("openItems").asLong();
  db.update("UPDATE work_item_feature_context SET closure_reason='FIXED' WHERE project_id=? AND work_item_id=?",p,ids.get(0));
  var finished=getJson("/issues/case-links?"+scope()+"&size=1");assertThat(finished.path("openItems").asLong()).isEqualTo(pending-1);assertThat(finished.path("totalItems")).isEqualTo(linked.path("totalItems"));
  long foreign=db.queryForObject("SELECT id FROM work_items WHERE project_id<>? LIMIT 1",Long.class,p);
  var invalid=Map.of("featureId",f,"documentId",d,"rowId",row,"ticketIds",List.of(foreign));
  mvc.perform(post(base()+"/issues/case-links").with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(invalid))).andExpect(status().isNotFound());
  assertThat(getJson("/issues/case-links?"+scope()).path("totalItems")).isEqualTo(linked.path("totalItems"));
  assertThat(db.queryForObject("SELECT COUNT(*) FROM work_item_feature_history WHERE project_id=? AND work_item_id IN (?,?) AND event_type='LINK_CASE'",Long.class,p,ids.get(0),ids.get(1))).isEqualTo(2);
  // An invalid mixed request must not partially add its valid Ticket.
  long unused=db.queryForObject("SELECT w.id FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id WHERE w.project_id=? AND x.deleted_at IS NULL AND w.id NOT IN (?,?) AND NOT EXISTS (SELECT 1 FROM test_case_ticket_links l WHERE l.project_id=w.project_id AND l.work_item_id=w.id AND l.row_id=?) LIMIT 1",Long.class,p,ids.get(0),ids.get(1),row);
  mvc.perform(post(base()+"/issues/case-links").with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(Map.of("featureId",f,"documentId",d,"rowId",row,"ticketIds",List.of(unused,foreign))))).andExpect(status().isNotFound());
  assertThat(db.queryForObject("SELECT COUNT(*) FROM test_case_ticket_associations WHERE project_id=? AND row_id=? AND work_item_id=?",Long.class,p,row,unused)).isZero();
  db.update("UPDATE import_batches SET archived_at=UTC_TIMESTAMP(6) WHERE project_id=? AND id=?",p,d);
  mvc.perform(post(base()+"/issues/case-links").with(actor()).with(csrf()).contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().isConflict());
 }
}
