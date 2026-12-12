package vn.syp.tms.reporting;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import vn.syp.tms.identity.IdentityService;
import vn.syp.tms.identity.IdentityUser;
import vn.syp.tms.project.*;
import vn.syp.tms.workitem.WorkItemStore;
import vn.syp.tms.shared.web.BusinessException;

class ManagementReportServiceTest {
    final ProjectService projects=mock(ProjectService.class);
    final IdentityService identity=mock(IdentityService.class);
    final WorkItemStore db=mock(WorkItemStore.class);
    final ManagementReportService service=new ManagementReportService(db,projects,identity,mock(ProjectAudit.class));
    @Test void userReadsSavedReportsThroughActiveProjectMembership() {
        when(identity.current("user")).thenReturn(new IdentityUser("user","User","unused","USER"));
        when(db.row(anyString(),eq(1L),eq(7L))).thenReturn(java.util.Map.of("id",7L,"markdown","Report"));
        assertThat(service.get(1,"user",7)).containsEntry("markdown","Report");
        verify(projects).requireMembership(1L,"user");
        verify(projects,never()).lockWritableProject(anyLong(),anyString());
    }
    @Test void userOutsideProjectIsDeniedBeforeReadingData() {
        when(identity.current("user")).thenReturn(new IdentityUser("user","User","unused","USER"));
        doThrow(new BusinessException(404,"NOT_FOUND","No membership")).when(projects).requireMembership(9L,"user");
        assertThatThrownBy(()->service.get(9,"user",7)).isInstanceOfSatisfying(BusinessException.class,error->assertThat(error.status()).isEqualTo(404));
        verifyNoInteractions(db);
    }
    @Test void userCannotGenerateOrPublishReports() {
        doThrow(new BusinessException(403,"FORBIDDEN","Read only")).when(projects).lockWritableProject(1L,"user");
        assertThatThrownBy(()->service.previewContext(1,"user",null)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(()->service.publish(1,"user",7,0L)).isInstanceOf(BusinessException.class);
        verifyNoInteractions(db);
    }
    @Test void fabricatedProjectIsDeniedBeforeAnyReportCanBeRead() {
        when(identity.current("outside")).thenReturn(new IdentityUser("outside","Outside","unused","PM"));
        doThrow(new BusinessException(404,"NOT_FOUND","No grant")).when(projects).requireReportingAccess(9L,"outside");
        assertThatThrownBy(()->service.get(9,"outside",1)).isInstanceOfSatisfying(BusinessException.class,error->assertThat(error.status()).isEqualTo(404));
    }
}
