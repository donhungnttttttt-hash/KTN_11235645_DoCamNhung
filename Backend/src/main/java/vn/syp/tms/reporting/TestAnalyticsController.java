package vn.syp.tms.reporting;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import vn.syp.tms.identity.SessionPrincipal;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/management-reports/analytics")
public class TestAnalyticsController {
    private final TestAnalyticsService analytics;
    public TestAnalyticsController(TestAnalyticsService analytics){this.analytics=analytics;}
    @GetMapping public Object get(Authentication auth,@PathVariable long projectId,@RequestParam(required=false) Long featureId,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) {
        return analytics.read(projectId,((SessionPrincipal)auth.getPrincipal()).id(),featureId,from,to);
    }
}
