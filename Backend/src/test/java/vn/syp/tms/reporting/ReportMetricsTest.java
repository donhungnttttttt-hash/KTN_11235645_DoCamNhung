package vn.syp.tms.reporting;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class ReportMetricsTest {
    @Test void fixedCountsAsTestedButNotPassedOrUnexecutedAcrossGroups() {
        var metrics=ReportMetrics.calculate(List.of(Map.of("resultCode","FIXED"),Map.of("resultCode","OK"),Map.of("resultCode","UNEXECUTED")));
        assertThat(metrics).containsEntry("fixed",1L).containsEntry("tested",2L).containsEntry("notRun",1L).containsEntry("executionPercent",66.67).containsEntry("passPercent",33.33);
        assertThat(ReportMetrics.aggregate(List.of(metrics,metrics))).containsEntry("fixed",2L).containsEntry("tested",4L).containsEntry("notRun",2L);
    }
}
