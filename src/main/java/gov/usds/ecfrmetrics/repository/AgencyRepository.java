// src/main/java/gov/usds/ecfrmetrics/repository/AgencyRepository.java
package gov.usds.ecfrmetrics.repository;

import gov.usds.ecfrmetrics.model.Agency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AgencyRepository extends JpaRepository<Agency, Long> {

    Optional<Agency> findByEcfrAgencyCode(String ecfrAgencyCode);
}
