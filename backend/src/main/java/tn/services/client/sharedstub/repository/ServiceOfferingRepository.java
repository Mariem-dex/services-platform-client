package tn.services.client.sharedstub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.services.client.sharedstub.domain.ServiceOffering;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, String> {
}
