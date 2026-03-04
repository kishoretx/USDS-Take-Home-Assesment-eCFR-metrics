// src/main/java/gov/usds/ecfrmetrics/repository/AgencyHistoryPointRepository.java
package gov.usds.ecfrmetrics.repository;

import gov.usds.ecfrmetrics.model.Agency;
import gov.usds.ecfrmetrics.model.AgencyHistoryPoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AgencyHistoryPointRepository extends JpaRepository<AgencyHistoryPoint, Long> {

    List<AgencyHistoryPoint> findByAgencyOrderByEffectiveDateAsc(Agency agency);

    List<AgencyHistoryPoint> findByAgencyAndEffectiveDateBetweenOrderByEffectiveDateAsc(
            Agency agency,
            LocalDate from,
            LocalDate to
    );
}
