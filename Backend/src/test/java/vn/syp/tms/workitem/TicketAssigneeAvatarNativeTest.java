package vn.syp.tms.workitem;

import static org.assertj.core.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import vn.syp.tms.identity.*;
import com.fasterxml.jackson.databind.*;

/** Disposable seeded MySQL only; all test writes roll back. */
@SpringBootTest @AutoConfigureMockMvc @Transactional
@EnabledIfEnvironmentVariable(named="TMS_DEMO47_FRESH",matches="tms_demo47_test_[a-f0-9]{12}")
class TicketAssigneeAvatarNativeTest {
    @DynamicPropertySource static void database(DynamicPropertyRegistry r){
        String host=System.getenv("TMS_TEST_DB_HOST"),port=System.getenv("TMS_TEST_DB_PORT"),schema=System.getenv("TMS_DEMO47_FRESH");
        if(!"127.0.0.1".equals(host)||!port.matches("[0-9]{1,5}")||!schema.matches("tms_demo47_test_[a-f0-9]{12}"))throw new IllegalStateException("Disposable local schema required");
        r.add("spring.datasource.url",()->"jdbc:mysql://"+host+":"+port+"/"+schema+"?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        r.add("spring.datasource.username",()->System.getenv("TMS_TEST_DB_USER"));r.add("spring.datasource.password",()->System.getenv("TMS_TEST_DB_PASSWORD"));
        for(String key:List.of("spring.flyway.enabled","tms.bootstrap.enabled","TMS_BOOTSTRAP_ENABLED","spring.task.scheduling.enabled","TMS_REDMINE_ENABLED"))r.add(key,()->"false");
        r.add("spring.session.jdbc.initialize-schema",()->"never");r.add("spring.session.jdbc.cleanup-cron",()->"-");
    }
    @Autowired MockMvc mvc;@Autowired ObjectMapper json;@Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;@Autowired IdentityUserRepository users;
    private static final byte[] PNG=Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+aE1sAAAAASUVORK5CYII=");
    private IdentityUser worker,pm;
    private long p,member,ticket;
    private String path,avatar;
    private RequestPostProcessor actor(IdentityUser user){return authentication(new UsernamePasswordAuthenticationToken(new SessionPrincipal(user.getId(),user.getVersion()),null,List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole()))));}
    private org.springframework.mock.web.MockHttpServletResponse read(String url,IdentityUser user)throws Exception{return mvc.perform(get("/api/v1"+url).with(actor(user))).andReturn().getResponse();}
    private JsonNode item()throws Exception{return json.readTree(read(path,pm).getContentAsString());}
    @BeforeEach void prepare(){
        pm=users.findByUsername("syp.demo34.pm").orElseThrow();
        var row=jdbc.queryForMap("SELECT w.project_id,w.id,w.assignee_membership_id,m.user_id FROM work_items w JOIN work_item_feature_context x ON x.project_id=w.project_id AND x.work_item_id=w.id JOIN project_memberships m ON m.project_id=w.project_id AND m.id=w.assignee_membership_id JOIN project_memberships pm ON pm.project_id=w.project_id WHERE pm.user_id=? AND w.item_type='BUG' AND x.deleted_at IS NULL AND m.project_role='USER' AND m.active=TRUE ORDER BY w.id LIMIT 1",pm.getId());
        p=((Number)row.get("project_id")).longValue();ticket=((Number)row.get("id")).longValue();member=((Number)row.get("assignee_membership_id")).longValue();worker=users.findById(row.get("user_id").toString()).orElseThrow();
        jdbc.update("DELETE FROM identity_profiles WHERE user_id=?",worker.getId());
        path="/projects/"+p+"/issues/"+ticket;avatar=path+"/assignee-avatar?membershipId="+member;
    }
    private void addPhoto(){jdbc.update("INSERT INTO identity_profiles(user_id,avatar,profile_version,updated_at) VALUES (?,?,7,UTC_TIMESTAMP(6))",worker.getId(),PNG);}
    @Test void projectReaderSeesTheAssignedPersonsPhotoWithPrivateHeaders() throws Exception {
        addPhoto();var item=json.readTree(read(path,worker).getContentAsString());
        assertThat(item.path("assigneeAvatarUrl").asText()).isEqualTo("/api/v1"+avatar+"&v=7");
        assertThat(item.has("avatar")).isFalse();assertThat(item.has("_assigneeAvatarVersion")).isFalse();
        var photo=read(avatar,worker);
        assertThat(photo.getStatus()).as(photo.getContentAsString()).isEqualTo(200);
        assertThat(Optional.ofNullable(photo.getContentType())).contains("image/png");
        assertThat(photo.getHeader("Cache-Control")).contains("no-store","private");
        assertThat(Optional.ofNullable(photo.getHeader("X-Content-Type-Options"))).contains("nosniff");
        assertThat(photo.getContentAsByteArray()).isEqualTo(PNG);
    }
    @Test void noPhotoHasNoUrlAndUnassignedTicketsDoNotExposePreviousPhoto() throws Exception {
        assertThat(item().get("assigneeAvatarUrl").isNull()).isTrue();
        assertThat(read(avatar,worker).getStatus()).isEqualTo(404);
        addPhoto();jdbc.update("UPDATE work_items SET assignee_membership_id=NULL WHERE project_id=? AND id=?",p,ticket);
        assertThat(item().get("assigneeAvatarUrl").isNull()).isTrue();
        assertThat(read(avatar,worker).getStatus()).isEqualTo(404);
    }
    @Test void reassignmentChangesTheImageUrlAndRejectsStaleMembership() throws Exception {
        addPhoto();var next=jdbc.queryForMap("SELECT id,user_id FROM project_memberships WHERE project_id=? AND id<>? AND active=TRUE AND project_role='USER' LIMIT 1",p,member);long nextMember=((Number)next.get("id")).longValue();
        jdbc.update("DELETE FROM identity_profiles WHERE user_id=?",next.get("user_id"));
        jdbc.update("INSERT INTO identity_profiles(user_id,avatar,profile_version,updated_at) VALUES (?,?,8,UTC_TIMESTAMP(6))",next.get("user_id"),PNG);
        jdbc.update("UPDATE work_items SET assignee_membership_id=? WHERE project_id=? AND id=?",nextMember,p,ticket);
        assertThat(item().path("assigneeAvatarUrl").asText()).isEqualTo("/api/v1"+path+"/assignee-avatar?membershipId="+nextMember+"&v=8");
        assertThat(read(avatar,worker).getStatus()).isEqualTo(404);
    }
    @Test void deniesAnonymousOutsiderGuestWrongProjectAndDeletedTicket() throws Exception {
        addPhoto();assertThat(mvc.perform(get("/api/v1"+avatar)).andReturn().getResponse().getStatus()).isEqualTo(401);
        var outsider=users.saveAndFlush(new IdentityUser("av."+UUID.randomUUID().toString().substring(0,8),"Outsider","not-login","USER"));
        assertThat(read(avatar,outsider).getStatus()).isEqualTo(404);
        var guest=users.saveAndFlush(new IdentityUser("av."+UUID.randomUUID().toString().substring(0,8),"Guest","not-login","GUEST"));
        assertThat(read(avatar,guest).getStatus()).isEqualTo(403);
        assertThat(read("/projects/999999/issues/"+ticket+"/assignee-avatar?membershipId="+member,pm).getStatus()).isEqualTo(404);
        jdbc.update("UPDATE work_item_feature_context SET deleted_at=UTC_TIMESTAMP(6) WHERE project_id=? AND work_item_id=?",p,ticket);
        assertThat(read(avatar,pm).getStatus()).isEqualTo(404);
    }
}
