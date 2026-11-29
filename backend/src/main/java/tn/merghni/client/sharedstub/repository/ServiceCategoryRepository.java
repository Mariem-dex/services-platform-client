package tn.merghni.client.sharedstub.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.sharedstub.domain.ServiceCategory;

public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, String> {
    Optional<ServiceCategory> findByNameIgnoreCase(String name);

    List<ServiceCategory> findAllByActiveTrueOrderByNameAsc();
}
