package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(
            ApplicationRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient
    ) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public CandidatureResponse create(CandidatureRequest request) {

        // Règle 5 : date non future
        LocalDate date = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();

        if (date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date ne peut pas être dans le futur"
            );
        }

        // Vérification des champs obligatoires
        if (request.candidateId() == null ||
                request.jobId() == null ||
                request.motivation() == null ||
                request.motivation().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Champs obligatoires manquants"
            );
        }

        // Règle 1 : le candidat doit exister
        Candidate candidate =
                candidatClient.findById(request.candidateId());

        // Règle 2 : le job doit exister
        JobResponse job =
                jobClient.findById(request.jobId());

        // Règle 3 : le job doit être disponible
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Job indisponible"
            );
        }

        // Règle 4 : candidature unique
        if (repository.existsByCandidateIdAndJobId(
                request.candidateId(), request.jobId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vous avez déjà postulé à ce job"
            );
        }

        // Création
        Application application = new Application();
        application.setCandidateId(request.candidateId());
        application.setJobId(request.jobId());
        application.setMotivation(request.motivation());
        application.setApplicationDate(date);

        Application saved = repository.save(application);

        return new CandidatureResponse(
                saved.getId(),
                saved.getMotivation(),
                saved.getApplicationDate(),
                candidate,
                job
        );
    }

    public List<Application> findAll(Long candidateId, Long jobId) {
        if (candidateId != null && jobId != null) {
            return repository.findByCandidateIdAndJobId(candidateId, jobId);
        }
        if (candidateId != null) {
            return repository.findByCandidateId(candidateId);
        }
        if (jobId != null) {
            return repository.findByJobId(jobId);
        }
        return repository.findAll();
    }

    public CandidatureResponse findById(Long id) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        Candidate candidate =
                candidatClient.findById(application.getCandidateId());

        JobResponse job =
                jobClient.findById(application.getJobId());

        return new CandidatureResponse(
                application.getId(),
                application.getMotivation(),
                application.getApplicationDate(),
                candidate,
                job
        );
    }


    // Modifier une candidature
    public CandidatureResponse update(
            Long id,
            CandidatureRequest request
    ) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        // Modifier la motivation si elle est fournie
        if (request.motivation() != null) {
            if (request.motivation().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La motivation ne peut pas être vide"
                );
            }

            application.setMotivation(request.motivation());
        }

        // Modifier la date si elle est fournie
        if (request.applicationDate() != null) {
            if (request.applicationDate().isAfter(LocalDate.now())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La date ne peut pas être dans le futur"
                );
            }

            application.setApplicationDate(request.applicationDate());
        }

        Application updated = repository.save(application);

        // Récupérer les données avec OpenFeign
        Candidate candidate =
                candidatClient.findById(updated.getCandidateId());

        JobResponse job =
                jobClient.findById(updated.getJobId());

        return new CandidatureResponse(
                updated.getId(),
                updated.getMotivation(),
                updated.getApplicationDate(),
                candidate,
                job
        );
    }

    // Supprimer une candidature
    public void delete(Long id) {
        Application application = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        repository.delete(application);
    }

}
