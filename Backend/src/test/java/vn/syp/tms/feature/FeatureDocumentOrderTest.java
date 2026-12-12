package vn.syp.tms.feature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.jdbc.core.JdbcTemplate;
import vn.syp.tms.identity.IdentityService;
import vn.syp.tms.project.ProjectService;
import vn.syp.tms.testcase.TestCaseWorkbook;
import vn.syp.tms.testcase.TestDocumentService;

class FeatureDocumentOrderTest {
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void ordersByImportCompletionOldestFirstBeforePaging(boolean archived) {
        var db = mock(JdbcTemplate.class);
        var projects = mock(ProjectService.class);
        var service = new FeatureService(db, projects, mock(IdentityService.class),
                new ObjectMapper(), mock(TestCaseWorkbook.class), mock(TestDocumentService.class));
        when(db.queryForList(contains("FROM testing_features"), any(Object[].class)))
                .thenReturn(List.of(Map.of("id", 15L)));
        when(db.queryForObject(anyString(), eq(Boolean.class), any(Object[].class))).thenReturn(true);
        when(projects.isGlobalAdmin("admin")).thenReturn(true);
        when(db.queryForObject(contains("COUNT(*)"), eq(Long.class), any(Object[].class))).thenReturn(6L);
        when(db.queryForList(contains("FROM import_batches"), any(Object[].class))).thenAnswer(call -> {
            String sql = call.getArgument(0);
            assertEquals(true, sql.contains("ORDER BY committed_at ASC,id ASC LIMIT ? OFFSET ?"),
                    "Sort all imports oldest first with a stable ID tie-break before slicing pages");
            Object[] args = call.getArguments();
            assertEquals(5, args[args.length - 2]);
            assertEquals(5L, args[args.length - 1]);
            return List.of();
        });

        var result = service.listDocuments(9L, "admin", 15L, 1, 5, "", archived);
        assertEquals(2L, result.get("totalPages"));
        verify(projects).requireReadAccess(9L, "admin");
    }
}
