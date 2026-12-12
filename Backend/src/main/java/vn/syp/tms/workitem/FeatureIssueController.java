package vn.syp.tms.workitem;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import vn.syp.tms.identity.SessionPrincipal;

@RestController @RequestMapping("/api/v1/projects/{projectId}/issues")
public class FeatureIssueController {
    private final FeatureIssueService service;
    public FeatureIssueController(FeatureIssueService service){this.service=service;}
    private String actor(Authentication auth){return ((SessionPrincipal)auth.getPrincipal()).id();}
    @GetMapping public Object list(Authentication a,@PathVariable long projectId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,
        @RequestParam(required=false) Long featureId,@RequestParam(required=false) Long documentId,@RequestParam(required=false) Long rowId,@RequestParam(defaultValue="") String type,@RequestParam(defaultValue="") String status,@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String column,@RequestParam(defaultValue="false") boolean deleted){return service.list(projectId,actor(a),new FeatureIssueDtos.Filter(page,size,featureId,documentId,rowId,type,status,keyword,column,deleted));}
    @GetMapping("/board") public Object board(Authentication a,@PathVariable long projectId,@RequestParam(required=false) Long featureId,@RequestParam(required=false) Long documentId,@RequestParam(required=false) Long rowId,@RequestParam(defaultValue="") String type,@RequestParam(defaultValue="") String status,@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="") String column){return service.board(projectId,actor(a),new FeatureIssueDtos.Filter(0,20,featureId,documentId,rowId,type,status,keyword,column));}
    @GetMapping("/context") public Object context(Authentication a,@PathVariable long projectId,@RequestParam long featureId,@RequestParam long documentId,@RequestParam long rowId){return service.context(projectId,actor(a),featureId,documentId,rowId);}
    @GetMapping("/{id}") public Object get(Authentication a,@PathVariable long projectId,@PathVariable long id){return service.get(projectId,actor(a),id);}
    @GetMapping("/{id}/assignee-avatar") public ResponseEntity<byte[]> assigneeAvatar(Authentication a,@PathVariable long projectId,@PathVariable long id,@RequestParam long membershipId){
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).cacheControl(CacheControl.noStore().cachePrivate()).header("X-Content-Type-Options","nosniff").body(service.assigneeAvatar(projectId,actor(a),id,membershipId));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Object create(Authentication a,@PathVariable long projectId,@Valid @RequestBody FeatureIssueDtos.Create input){return service.create(projectId,actor(a),input);}
    @PutMapping("/{id}") public Object update(Authentication a,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureIssueDtos.Update input){return service.update(projectId,actor(a),id,input);}
    @PutMapping("/{id}/status") public Object transition(Authentication a,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureIssueDtos.Status input){return service.transition(projectId,actor(a),id,input);}
    @PostMapping("/{id}/actions") public Object action(Authentication a,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureIssueDtos.Action input){return service.action(projectId,actor(a),id,input);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void remove(Authentication a,@PathVariable long projectId,@PathVariable long id,@RequestParam long expectedVersion){service.remove(projectId,actor(a),id,expectedVersion);}
    @PostMapping("/{id}/restore") public Object restore(Authentication a,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureIssueDtos.Restore input){return service.restore(projectId,actor(a),id,input);}
    @GetMapping("/{id}/history") public Object history(Authentication a,@PathVariable long projectId,@PathVariable long id){return service.history(projectId,actor(a),id);}
    @GetMapping("/{id}/comments") public Object comments(Authentication a,@PathVariable long projectId,@PathVariable long id){return service.comments(projectId,actor(a),id);}
    @PostMapping("/{id}/comments") @ResponseStatus(HttpStatus.CREATED) public Object comment(Authentication a,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureIssueDtos.Comment input){return service.comment(projectId,actor(a),id,input);}
}
