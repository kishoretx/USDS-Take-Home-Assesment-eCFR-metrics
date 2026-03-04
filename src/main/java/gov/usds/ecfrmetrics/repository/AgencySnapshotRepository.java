// src/main/java/gov/usds/ecfrmetrics/repository/AgencySnapshotRepository.java
package gov.usds.ecfrmetrics.repository;

import gov.usds.ecfrmetrics.model.Agency;
import gov.usds.ecfrmetrics.model.AgencySnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AgencySnapshotRepository extends JpaRepository<AgencySnapshot, Long> {

    Optional<AgencySnapshot> findTopByAgencyOrderBySnapshotDateDesc(Agency agency);

    List<AgencySnapshot> findByAgencyOrderBySnapshotDateAsc(Agency agency);

    List<AgencySnapshot> findByAgencyAndSnapshotDateBetweenOrderBySnapshotDateAsc(
            Agency agency,
            LocalDate from,
            LocalDate to
    );
}
