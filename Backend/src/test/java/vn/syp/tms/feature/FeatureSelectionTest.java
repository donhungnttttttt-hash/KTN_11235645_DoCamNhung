package vn.syp.tms.feature;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import vn.syp.tms.identity.*;
import vn.syp.tms.project.ProjectService;
import vn.syp.tms.shared.web.BusinessException;
import vn.syp.tms.testcase.*;

class FeatureSelectionTest {
    final JdbcTemplate db=mock(JdbcTemplate.class);
    final IdentityService identity=mock(IdentityService.class);
    final ProjectService projects=mock(ProjectService.class);
    final FeatureService service=new FeatureService(db,projects,identity,new ObjectMapper(),mock(TestCaseWorkbook.class),mock(TestDocumentService.class));
    void setup(String role) {
        var user=mock(IdentityUserRepository.CurrentAccount.class);
        when(user.getRole()).thenReturn(role);when(identity.lockCurrent("actor")).thenReturn(user);
        when(db.queryForList(contains("FROM projects"),any(Object[].class))).thenReturn(List.of(new HashMap<>()));
        when(db.queryForList(contains("FROM project_memberships"),any(Object[].class))).thenReturn(List.of(Map.of("id",4L,"project_role",role)));
        when(db.queryForList(contains("FROM testing_features"),any(Object[].class))).thenReturn(List.of(new HashMap<>(Map.of("id",15L,"version",3L))));
        when(db.queryForList(startsWith("SELECT id FROM feature_test_"),any(Object[].class))).thenReturn(List.of(Map.of("id",7L)));
    }
    @Test void persistsBothSelectionsForProjectPmWithOptimisticLock() {
        setup("PM");
        service.selectCatalogues(9,"actor",15,new FeatureDtos.CatalogueSelection(3L,7L,8L));
        verify(db).update(startsWith("UPDATE testing_features SET selected_environment_id=?"),eq(7L),eq(8L),eq("actor"),eq(9L),eq(15L));
        verify(db).queryForList(contains("FROM feature_test_environments WHERE project_id=? AND feature_id=? AND id=? AND deleted_at IS NULL"),eq(9L),eq(15L),eq(7L));
        verify(db).queryForList(contains("FROM feature_test_versions WHERE project_id=? AND feature_id=? AND id=? AND deleted_at IS NULL"),eq(9L),eq(15L),eq(8L));
    }
    @Test void rejectsStaleEdit() {
        setup("PM");
        assertEquals("VERSION_CONFLICT",assertThrows(BusinessException.class,()->service.selectCatalogues(9,"actor",15,new FeatureDtos.CatalogueSelection(2L,7L,8L))).code());
        verify(db,never()).update(anyString(),any(Object[].class));
    }
    @Test void rejectsDeletedOrOtherFeatureSelection() {
        setup("PM");when(db.queryForList(startsWith("SELECT id FROM feature_test_environments"),any(Object[].class))).thenReturn(List.of());
        assertThrows(BusinessException.class,()->service.selectCatalogues(9,"actor",15,new FeatureDtos.CatalogueSelection(3L,7L,8L)));
        verify(db,never()).update(anyString(),any(Object[].class));
    }
    @Test void rejectsTester() {
        setup("USER");
        assertEquals("FORBIDDEN",assertThrows(BusinessException.class,()->service.selectCatalogues(9,"actor",15,new FeatureDtos.CatalogueSelection(3L,7L,8L))).code());
        verify(db,never()).update(anyString(),any(Object[].class));
    }
    @Test void rejectsArchivedFeature() {
        setup("PM");
        when(db.queryForList(contains("FROM testing_features"),any(Object[].class)))
                .thenReturn(List.of(Map.of("id",15L,"version",3L,"archivedAt","2026-12-12")));
        assertEquals("ARCHIVED",assertThrows(BusinessException.class,()->service.selectCatalogues(9,"actor",15,new FeatureDtos.CatalogueSelection(3L,7L,8L))).code());
        verify(db,never()).update(anyString(),any(Object[].class));
    }
    @Test void rejectsUnavailableVersionBeforeUpdatingEitherSelection() {
        setup("PM");when(db.queryForList(startsWith("SELECT id FROM feature_test_versions"),any(Object[].class))).thenReturn(List.of());
        assertEquals("INVALID_TEST_VERSION",assertThrows(BusinessException.class,()->service.selectCatalogues(9,"actor",15,new FeatureDtos.CatalogueSelection(3L,7L,8L))).code());
        verify(db,never()).update(anyString(),any(Object[].class));
    }
    @Test void deletingSelectedCatalogueClearsOnlyItsFeatureSelection() {
        setup("PM");
        when(db.queryForList(startsWith("SELECT deleted_at FROM feature_test_"),any(Object[].class))).thenReturn(List.of(new HashMap<>()));
        service.deleteTestEnvironment(9,"actor",15,7);
        verify(db).update(startsWith("UPDATE testing_features SET selected_environment_id=NULL"),eq("actor"),eq(9L),eq(15L),eq(7L));
        service.deleteTestVersion(9,"actor",15,8);
        verify(db).update(startsWith("UPDATE testing_features SET selected_test_version_id=NULL"),eq("actor"),eq(9L),eq(15L),eq(8L));
        verify(db,never()).update(contains("test_document_case_contexts"),any(Object[].class));
    }
}
