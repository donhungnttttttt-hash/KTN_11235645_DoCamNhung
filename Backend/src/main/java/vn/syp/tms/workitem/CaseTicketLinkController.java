package vn.syp.tms.workitem;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import vn.syp.tms.identity.SessionPrincipal;

@RestController @RequestMapping("/api/v1/projects/{projectId}/issues/case-links")
public class CaseTicketLinkController {
    private final CaseTicketLinkService service;
    public CaseTicketLinkController(CaseTicketLinkService service){this.service=service;}
    private String actor(Authentication auth){return ((SessionPrincipal)auth.getPrincipal()).id();}
    @GetMapping public Object list(Authentication auth,@PathVariable long projectId,@RequestParam long featureId,@RequestParam long documentId,@RequestParam long rowId,
        @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){return service.list(projectId,actor(auth),featureId,documentId,rowId,page,size);}
    @PostMapping public Object add(Authentication auth,@PathVariable long projectId,@Valid @RequestBody FeatureIssueDtos.LinkCases input){return service.add(projectId,actor(auth),input);}
}
