package vn.syp.tms.feature;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.syp.tms.identity.SessionPrincipal;

@RestController
@RequestMapping("/api/v1/projects/{projectId}")
public class FeatureController {
    private final FeatureService service;
    public FeatureController(FeatureService service){this.service=service;}
    private String actor(Authentication auth){return ((SessionPrincipal)auth.getPrincipal()).id();}
    @PutMapping("/features/{id}/catalogue-selection") public Map<String,Object> selectCatalogues(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.CatalogueSelection input){return service.selectCatalogues(projectId,actor(auth),id,input);}
    @GetMapping("/features/{id}/test-environments") public java.util.List<Map<String,Object>> environments(Authentication auth,@PathVariable long projectId,@PathVariable long id){return service.testEnvironments(projectId,actor(auth),id);}
    @PostMapping("/features/{id}/test-environments") public ResponseEntity<Map<String,Object>> environment(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.CreateTestVersion input){return ResponseEntity.status(201).body(service.createTestEnvironment(projectId,actor(auth),id,input));}
    @DeleteMapping("/features/{id}/test-environments/{environmentId}") public ResponseEntity<Void> deleteEnvironment(Authentication auth,@PathVariable long projectId,@PathVariable long id,@PathVariable long environmentId){service.deleteTestEnvironment(projectId,actor(auth),id,environmentId);return ResponseEntity.noContent().build();}
    @PutMapping("/test-documents/{id}/rows/{rowId}/execution-context") public Map<String,Object> context(Authentication auth,@PathVariable long projectId,@PathVariable long id,@PathVariable long rowId,@Valid @RequestBody FeatureDtos.ExecutionContext input){return service.updateContext(projectId,actor(auth),id,rowId,input);}
    @GetMapping("/features")
    public Map<String,Object> list(Authentication auth,@PathVariable long projectId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,
            @RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="false") boolean archived,
            @RequestParam(required=false) String createdFrom,@RequestParam(required=false) String createdTo,
            @RequestParam(defaultValue="created-desc") String sort) {
        return service.list(projectId,actor(auth),page,size,keyword,archived,createdFrom,createdTo,sort);
    }
    @GetMapping("/features/{id}") public Map<String,Object> get(Authentication auth,@PathVariable long projectId,@PathVariable long id){return service.get(projectId,actor(auth),id);}
    @GetMapping("/features/{id}/test-versions") public java.util.List<Map<String,Object>> testVersions(Authentication auth,@PathVariable long projectId,@PathVariable long id){return service.testVersions(projectId,actor(auth),id);}
    @DeleteMapping("/features/{id}/test-versions/{versionId}") public ResponseEntity<Void> deleteTestVersion(Authentication auth,@PathVariable long projectId,@PathVariable long id,@PathVariable long versionId){service.deleteTestVersion(projectId,actor(auth),id,versionId);return ResponseEntity.noContent().build();}
    @PostMapping("/features/{id}/test-versions") public ResponseEntity<Map<String,Object>> createTestVersion(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.CreateTestVersion input){return ResponseEntity.status(201).body(service.createTestVersion(projectId,actor(auth),id,input));}
    @PostMapping("/features") public ResponseEntity<Map<String,Object>> create(Authentication auth,@PathVariable long projectId,@Valid @RequestBody FeatureDtos.Create input){var result=service.create(projectId,actor(auth),input);return ResponseEntity.created(Objects.requireNonNull(URI.create("/api/v1/projects/"+projectId+"/features/"+result.get("id")))).body(result);}
    @PutMapping("/features/{id}") public Map<String,Object> update(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.Update input){return service.update(projectId,actor(auth),id,input);}
    @PostMapping("/features/{id}/archive") public Map<String,Object> archive(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.Version input){return service.archive(projectId,actor(auth),id,input,true);}
    @PostMapping("/features/{id}/restore") public Map<String,Object> restore(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.Version input){return service.archive(projectId,actor(auth),id,input,false);}
    @GetMapping("/features/{id}/documents") public Map<String,Object> documents(Authentication auth,@PathVariable long projectId,@PathVariable long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="") String keyword,@RequestParam(defaultValue="false") boolean archived){return service.listDocuments(projectId,actor(auth),id,page,size,keyword,archived);}
    @PostMapping("/features/{featureId}/documents/{id}/archive") public Map<String,Object> archiveDocument(Authentication auth,@PathVariable long projectId,@PathVariable long featureId,@PathVariable long id,@Valid @RequestBody FeatureDtos.Version input){return service.hideDocument(projectId,actor(auth),featureId,id,input);}
    @PostMapping("/features/{featureId}/documents/{id}/restore") public Map<String,Object> restoreDocument(Authentication auth,@PathVariable long projectId,@PathVariable long featureId,@PathVariable long id,@Valid @RequestBody FeatureDtos.Version input){return service.restoreDocument(projectId,actor(auth),featureId,id,input);}
    @PostMapping(value="/features/{featureId}/import-previews",consumes="multipart/form-data") public Map<String,Object> preview(Authentication auth,@PathVariable long projectId,@PathVariable long featureId,@RequestParam MultipartFile file){return service.preview(projectId,actor(auth),featureId,file);}
    @GetMapping("/features/{featureId}/import-previews/{id}") public Map<String,Object> preview(Authentication auth,@PathVariable long projectId,@PathVariable long featureId,@PathVariable long id){return service.getPreview(projectId,actor(auth),featureId,id);}
    @PostMapping("/features/{featureId}/import-previews/{id}/commit") public Map<String,Object> commit(Authentication auth,@PathVariable long projectId,@PathVariable long featureId,@PathVariable long id){return service.commit(projectId,actor(auth),featureId,id);}
    @GetMapping("/test-documents/{id}/assignments") public Map<String,Object> assignments(Authentication auth,@PathVariable long projectId,@PathVariable long id){return service.assignments(projectId,actor(auth),id);}
    @PutMapping("/test-documents/{id}/assignments") public Map<String,Object> assignments(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.Assignments input){return service.assign(projectId,actor(auth),id,input);}
    @GetMapping("/test-documents/{id}/assignment-history") public Map<String,Object> history(Authentication auth,@PathVariable long projectId,@PathVariable long id,@RequestParam(defaultValue="0") long before){return service.history(projectId,actor(auth),id,before);}
    @PutMapping("/test-documents/{id}/self-assignment") public Map<String,Object> claim(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.SelfAssignment input){return service.claim(projectId,actor(auth),id,input);}
    @GetMapping("/test-documents/{id}/owners") public Map<String,Object> owners(Authentication auth,@PathVariable long projectId,@PathVariable long id){return service.owners(projectId,actor(auth),id);}
    @PutMapping("/test-documents/{id}/owners") public Map<String,Object> owners(Authentication auth,@PathVariable long projectId,@PathVariable long id,@Valid @RequestBody FeatureDtos.Owners input){return service.setOwners(projectId,actor(auth),id,input);}
}
