package tn.merghni.client.sharedstub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.sharedstub.domain.ServiceOffering;

public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, String> {
}
