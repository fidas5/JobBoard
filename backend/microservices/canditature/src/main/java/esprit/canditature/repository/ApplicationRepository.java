package esprit.canditature.repository;

import esprit.canditature.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    // Vérifier si le candidat a déjà postulé au job
    boolean existsByCandidateIdAndJobId(
            Long candidateId,
            Long jobId
    );

    // Filtrer par candidat
    List<Application> findByCandidateId(Long candidateId);

    // Filtrer par job
    List<Application> findByJobId(Long jobId);

    // Filtrer par candidat et job
    List<Application> findByCandidateIdAndJobId(
            Long candidateId,
            Long jobId
    );
}
