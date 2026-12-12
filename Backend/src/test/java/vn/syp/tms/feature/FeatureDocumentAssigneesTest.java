package vn.syp.tms.feature;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import vn.syp.tms.identity.IdentityService;
import vn.syp.tms.project.ProjectService;
import vn.syp.tms.testcase.TestCaseWorkbook;
import vn.syp.tms.testcase.TestDocumentService;

class FeatureDocumentAssigneesTest {
    @Test void listsCurrentCaseAssigneesEvenWhenTheFileHasNoOwners() {
        var db=mock(JdbcTemplate.class);var projects=mock(ProjectService.class);
        var service=new FeatureService(db,projects,mock(IdentityService.class),new ObjectMapper(),mock(TestCaseWorkbook.class),mock(TestDocumentService.class));
        when(db.queryForList(contains("FROM testing_features"),any(Object[].class))).thenReturn(List.of(Map.of("id",15L)));
        when(db.queryForObject(anyString(),eq(Boolean.class),any(Object[].class))).thenReturn(true);
        when(db.queryForObject(contains("COUNT(*)"),eq(Long.class),any(Object[].class))).thenReturn(1L);
        when(db.queryForList(contains("FROM import_batches"),any(Object[].class))).thenReturn(List.of(new LinkedHashMap<>(Map.of("id",33L))));
        when(db.queryForMap(anyString(),any(Object[].class))).thenAnswer(call->new LinkedHashMap<>(Map.of("caseCount",193L,"testedCaseCount",2L)));
        var current=List.<Map<String,Object>>of(Map.of("userId","tester-id","name","Minh Anh"));
        when(db.queryForList(contains("FROM test_document_assignments"),any(Object[].class))).thenReturn(current);
        var result=service.listDocuments(9L,"pm",15L,0,5,"");
        var file=(Map<?,?>)((List<?>)result.get("items")).getFirst();
        assertThat(file.get("assignees")).isEqualTo(List.of());
        assertThat(file.get("caseAssignees")).isEqualTo(current);
        verify(projects).requireReadAccess(9L,"pm");
    }
}
