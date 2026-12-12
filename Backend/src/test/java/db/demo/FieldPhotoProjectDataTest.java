package db.demo;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class FieldPhotoProjectDataTest {
    @Test void addsUnequalBugStatesAndNeverChangesPasswordsOrExistingCaseResults() throws Exception {
        var db=mock(JdbcTemplate.class);
        when(db.queryForList(anyString())).thenReturn(List.of(Map.of("id",9L)));
        when(db.queryForList(anyString(),any(Object[].class))).thenAnswer(c->{
            if(c.getArgument(0).toString().contains("FROM testing_features"))return List.of(Map.of("id",13L,"name","A"),Map.of("id",14L,"name","B"),Map.of("id",15L,"name","C"));
            return List.of("pm2","tester01","tester02","tester03","tester04","tester05","tester06","dev01","reviewer","guest2").stream().map(n->Map.<String,Object>of("id",n,"username","syp.demo47."+n,"membership",100L)).toList();
        });
        when(db.queryForObject(anyString(),eq(Long.class),any(Object[].class))).thenReturn(200L);
        when(db.queryForObject(anyString(),eq(Long.class))).thenReturn(201L);
        new V56__field_photo_project_data().seed(db);
        var writes=mockingDetails(db).getInvocations().stream().filter(i->i.getMethod().getName().equals("update")).map(i->i.getArguments()).toList();
        assertThat(writes.stream().filter(a->a[0].toString().startsWith("INSERT INTO work_items"))).hasSize(77);
        var contexts=writes.stream().filter(a->a[0].toString().startsWith("INSERT INTO work_item_feature_context")).toList();
        assertThat(contexts.stream().filter(a->a[5].equals("NEW"))).hasSize(52);
        assertThat(contexts.stream().filter(a->a[5].equals("IN_PROGRESS"))).hasSize(15);
        assertThat(contexts.stream().filter(a->a[5].equals("WAITING_CONFIRM"))).hasSize(7);
        assertThat(contexts.stream().filter(a->a[5].equals("CLOSED"))).hasSize(3);
        assertThat(writes).allSatisfy(a->assertThat(a[0].toString()).doesNotContain("password_hash","UPDATE import_rows","DELETE "));
    }
    @Test void skipsDatabasesWithoutSourceProject() throws Exception {
        var db=mock(JdbcTemplate.class);when(db.queryForList(anyString())).thenReturn(List.of());
        new V56__field_photo_project_data().seed(db);verify(db).queryForList(anyString());verifyNoMoreInteractions(db);
    }
}
