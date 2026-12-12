package vn.syp.tms.reporting;

import static org.assertj.core.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class TestAnalyticsTest {
    @Test void dailyTrendIncludesPendingAndNaUsingFinalResultPerCaseAndDay() {
        var events=List.<Map<String,Object>>of(
            Map.of("day","2026-12-01","rowId",1L,"status","OK"),
            Map.of("day","2026-12-01","rowId",1L,"status","P"),
            Map.of("day","2026-12-01","rowId",1L,"status","P"),
            Map.of("day","2026-12-01","rowId",2L,"status","P"),
            Map.of("day","2026-12-01","rowId",2L,"status","NA"),
            Map.of("day","2026-12-01","rowId",3L,"status","NA"),
            Map.of("day","2026-12-01","rowId",3L,"status","UNEXECUTED"),
            Map.of("day","2026-12-02","rowId",1L,"status","OK"));
        var result=TestAnalyticsService.trend(events,List.of(Map.of("day","2026-12-03","bugs",2L)));
        assertThat(result).containsExactly(
            Map.of("day","2026-12-01","ok",0L,"ng",0L,"pending",1L,"na",1L,"bugs",0L),
            Map.of("day","2026-12-02","ok",1L,"ng",0L,"pending",0L,"na",0L,"bugs",0L),
            Map.of("day","2026-12-03","ok",0L,"ng",0L,"pending",0L,"na",0L,"bugs",2L));
    }
    @Test void dailyTrendUsesLastResultPerCaseAcrossActorsAndCountsBugsSeparately() {
        var events=List.<Map<String,Object>>of(
            Map.of("day","2026-12-01","rowId",1L,"status","OK"),
            Map.of("day","2026-12-01","rowId",1L,"status","NG"),
            Map.of("day","2026-12-01","rowId",1L,"status","NG"),
            Map.of("day","2026-12-01","rowId",2L,"status","NG"),
            Map.of("day","2026-12-01","rowId",2L,"status","OK"),
            Map.of("day","2026-12-01","rowId",2L,"status","OK"),
            Map.of("day","2026-12-02","rowId",1L,"status","OK"));
        var trend=TestAnalyticsService.trend(events,List.of(Map.of("day","2026-12-02","bugs",3L),Map.of("day","2026-12-03","bugs",2L)));
        assertThat(trend).hasSize(3);
        assertThat(trend.get(0)).containsEntry("day","2026-12-01").containsEntry("ok",1L).containsEntry("ng",1L).containsEntry("bugs",0L);
        assertThat(trend.get(1)).containsEntry("ok",1L).containsEntry("ng",0L).containsEntry("bugs",3L);
        assertThat(trend.get(2)).containsEntry("ok",0L).containsEntry("ng",0L).containsEntry("bugs",2L);
    }
    @Test void rejectsInvalidDates() {
        var day=java.time.LocalDate.of(2026,12,1);
        assertThatThrownBy(()->TestAnalyticsService.validateRange(day,day.minusDays(1))).isInstanceOf(vn.syp.tms.shared.web.BusinessException.class);
        assertThatCode(()->TestAnalyticsService.validateRange(java.time.LocalDate.of(1000,1,1),day)).doesNotThrowAnyException();
        assertThatCode(()->TestAnalyticsService.validateRange(day,day.plusDays(365))).doesNotThrowAnyException();
    }
    @Test void deniesGuestsAndNonMembersBeforeReadingAnalytics() {
        var db=org.mockito.Mockito.mock(vn.syp.tms.workitem.WorkItemStore.class);
        var projects=org.mockito.Mockito.mock(vn.syp.tms.project.ProjectService.class);
        var identity=org.mockito.Mockito.mock(vn.syp.tms.identity.IdentityService.class);
        var service=new TestAnalyticsService(db,projects,identity);
        var day=java.time.LocalDate.of(2026,12,1);
        org.mockito.Mockito.when(identity.current("guest")).thenReturn(new vn.syp.tms.identity.IdentityUser("guest","Guest","unused","GUEST"));
        assertThatThrownBy(()->service.read(9,"guest",null,day,day)).isInstanceOf(vn.syp.tms.shared.web.BusinessException.class);
        org.mockito.Mockito.when(identity.current("user")).thenReturn(new vn.syp.tms.identity.IdentityUser("user","User","unused","USER"));
        org.mockito.Mockito.doThrow(new vn.syp.tms.shared.web.BusinessException(404,"NOT_FOUND","No membership")).when(projects).requireMembership(9L,"user");
        assertThatThrownBy(()->service.read(9,"user",null,day,day)).isInstanceOf(vn.syp.tms.shared.web.BusinessException.class);
        org.mockito.Mockito.verifyNoInteractions(db);
    }
    @Test void distinguishesReopenedFixedFromVerifierRejectionAndIgnoresComments() {
        assertThat(TestAnalyticsService.returnKind("CLOSED","FIXED","NEW","tester","tester")).isEqualTo("reopened");
        assertThat(TestAnalyticsService.returnKind("CLOSED","FIXED","IN_PROGRESS","pm","tester")).isEqualTo("reopened");
        assertThat(TestAnalyticsService.returnKind("WAITING_CONFIRM",null,"NEW","tester","tester")).isEqualTo("rejected");
        assertThat(TestAnalyticsService.returnKind("CLOSED","PROCESSED","NEW","tester","tester")).isEqualTo("rejected");
        assertThat(TestAnalyticsService.returnKind("WAITING_CONFIRM",null,"NEW","pm","tester")).isNull();
        assertThat(TestAnalyticsService.returnKind("CLOSED","FIXED","CLOSED","tester","tester")).isNull();
        assertThat(TestAnalyticsService.returnKind("NEW",null,"IN_PROGRESS","dev","tester")).isNull();
    }
    @Test void countsEachTestedCaseOncePerActorAndKeepsRedCountWithinTotal() {
        var result=TestAnalyticsService.activity(List.of(
            event("a",1,"OK",false),event("a",1,"NG",true),event("a",2,"OK",false),
            event("b",1,"NG",true),event("a",3,"OK",false),event("a",3,"UNEXECUTED",false)));
        assertThat(result).hasSize(2);
        assertThat(result.getFirst()).containsEntry("tested",2L).containsEntry("defective",1L);
        assertThat(result.get(1)).containsEntry("tested",1L).containsEntry("defective",1L);
    }
    private Map<String,Object> event(String actor,long row,String status,boolean bug) {
        return Map.of("actorId",actor,"actorName",actor,"rowId",row,"status",status,"hasBug",bug);
    }
}
