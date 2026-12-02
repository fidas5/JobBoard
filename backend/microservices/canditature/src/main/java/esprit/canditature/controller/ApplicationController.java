
package esprit.canditature.controller;

import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.entity.Application;
import esprit.canditature.service.ApplicationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/candidature/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<CandidatureResponse> create(
            @RequestBody CandidatureRequest request
    ) {
        CandidatureResponse response = applicationService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public List<Application> findAll(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId
    ) {
        return applicationService.findAll(candidateId, jobId);
    }

    @GetMapping("/{id}")
    public CandidatureResponse findById(@PathVariable Long id) {
        return applicationService.findById(id);
    }


    // PUT : modifier une candidature
    @PutMapping("/{id}")
    public ResponseEntity<CandidatureResponse> update(
            @PathVariable Long id,
            @RequestBody CandidatureRequest request
    ) {
        return ResponseEntity.ok(
                applicationService.update(id, request)
        );
    }

    // DELETE : supprimer une candidature
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);

        return ResponseEntity.noContent().build();
    }

}

