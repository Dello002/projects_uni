package de.fhwedel.pimpl.repos;

import de.fhwedel.pimpl.model.AdditionalServiceUsage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdditionalServiceUsageRepo extends JpaRepository<AdditionalServiceUsage, Integer> {
}
