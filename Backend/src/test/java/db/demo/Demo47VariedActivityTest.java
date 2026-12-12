package db.demo;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class Demo47VariedActivityTest {
    @Test void addsUnequalVolumesAcrossThreeCyclesWithoutReplacingOldResults() {
        var db=mock(JdbcTemplate.class);
        when(db.queryForList(anyString())).thenReturn(List.of(Map.of("id",9L)));
        when(db.queryForObject(anyString(),eq(String.class),any(Object[].class))).thenReturn("pm");
        when(db.queryForObject(anyString(),eq(Long.class))).thenReturn(200L);
        when(db.queryForMap(anyString(),any(Object[].class))).thenAnswer(c->Map.of("id",c.getArguments()[2],"membership",100L));
        when(db.queryForList(anyString(),any(Object[].class))).thenAnswer(call->{
            Object[] args=call.getArguments();
            if(args[0].toString().contains("FROM testing_features"))return List.of(Map.of("id",13L),Map.of("id",14L),Map.of("id",15L));
            var rows=new ArrayList<Map<String,Object>>();int count=(int)args[5];
            for(int i=0;i<count;i++){
                var row=new HashMap<String,Object>();row.put("id",(long)i+1);row.put("batch_id",20L);row.put("feature_id",args[2]);row.put("result_status",args[3]);row.put("result_version",1L);row.put("lock_version",0L);row.put("test_version_id",1L);row.put("environment_id",2L);rows.add(row);
            }return rows;
        });
        new V55__demo47_varied_test_activity().seed(db);
        var writes=mockingDetails(db).getInvocations().stream().filter(i->i.getMethod().getName().equals("update")).map(i->i.getArguments()).toList();
        var updates=writes.stream().filter(a->a[0].toString().startsWith("UPDATE import_rows")).toList();
        assertThat(updates).hasSize(120);
        for(int i=3;i<=6;i++){String user="syp.demo47.tester0"+i;assertThat(updates.stream().filter(a->user.equals(a[2]))).hasSize(12*(i-2));}
        assertThat(updates).allSatisfy(a->assertThat(a[0].toString()).doesNotContain("result_status="));
        assertThat(writes).noneSatisfy(a->assertThat(a[0].toString()).contains("identity_users"));
        assertThat(writes.stream().filter(a->a[0].toString().startsWith("INSERT INTO test_document_result_executions"))).hasSize(120);
    }
    @Test void spreadsEveryMemberAcrossWeeksWithNoFutureDates() {
        for(int tester=0;tester<4;tester++){
            var dates=new TreeSet<java.time.LocalDate>();
            for(int i=0;i<12*(tester+1);i++)dates.add(V55__demo47_varied_test_activity.executionDay(tester,i));
            assertThat(dates.first()).hasToString("2026-11-11");assertThat(dates.last()).hasToString("2026-12-12");assertThat(dates.size()).isGreaterThanOrEqualTo(12);
        }
    }
}
