package db.demo;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

class Demo47AdditionalTestersTest {
    @Test void addsOnlyFourUsersAndBalancedRetestsWithoutChangingExistingStatusesOrFirstTester() {
        var db=mock(JdbcTemplate.class);
        when(db.queryForList(anyString())).thenReturn(List.of(Map.of("id",9L)));
        when(db.queryForObject(anyString(),eq(String.class),any(Object[].class))).thenReturn("pm");
        when(db.queryForObject(anyString(),eq(Long.class),any(Object[].class))).thenReturn(100L);
        when(db.queryForObject(anyString(),eq(Long.class))).thenReturn(200L);
        when(db.queryForList(anyString(),any(Object[].class))).thenAnswer(call->{
            Object[] args=call.getArguments();
            if(args[0].toString().contains("FROM testing_features"))return List.of(Map.of("id",13L),Map.of("id",14L),Map.of("id",15L));
            var rows=new ArrayList<Map<String,Object>>();int count=(int)args[4];
            for(int i=0;i<count;i++){
                var row=new HashMap<String,Object>();row.put("id",(long)i+1);row.put("batch_id",20L);row.put("feature_id",args[2]);row.put("result_status",args[3]);row.put("result_version",1L);row.put("lock_version",0L);row.put("test_version_id",1L);row.put("environment_id",2L);rows.add(row);
            }return rows;
        });
        new V54__demo47_add_testers().seed(db);
        var writes=mockingDetails(db).getInvocations().stream().filter(i->i.getMethod().getName().equals("update")).map(i->i.getArguments()).toList();
        var users=writes.stream().filter(a->a[0].toString().startsWith("INSERT INTO identity_users")).toList();
        assertThat(users).hasSize(4);
        var encoder=Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        for(var user:users){assertThat(user[0].toString()).contains("'USER',TRUE,FALSE");assertThat(encoder.matches("@test1234",user[4].toString().substring(13))).isTrue();}
        assertThat(writes.stream().filter(a->a[0].toString().startsWith("INSERT INTO test_document_result_executions"))).hasSize(96);
        assertThat(writes.stream().filter(a->a[0].toString().startsWith("UPDATE import_rows"))).allSatisfy(a->assertThat(a[0].toString()).doesNotContain("result_status="));
        assertThat(writes.stream().filter(a->a[0].toString().startsWith("UPDATE test_document_assignments"))).allSatisfy(a->assertThat(a[0].toString()).doesNotContain("first_tester"));
        assertThat(writes.stream().filter(a->a[0].toString().startsWith("UPDATE identity_users"))).isEmpty();
    }
    @Test void leavesOtherDatabasesUntouched() {
        var db=mock(JdbcTemplate.class);when(db.queryForList(anyString())).thenReturn(List.of());
        new V54__demo47_add_testers().seed(db);
        verify(db).queryForList(anyString());verifyNoMoreInteractions(db);
    }
    @Test void refusesUnexpectedCycleCountBeforeAnyWrites() {
        var db=mock(JdbcTemplate.class);when(db.queryForList(anyString())).thenReturn(List.of(Map.of("id",9L)));
        assertThatThrownBy(()->new V54__demo47_add_testers().seed(db)).isInstanceOf(IllegalStateException.class);
        verify(db,never()).update(anyString(),any(Object[].class));
    }
}
