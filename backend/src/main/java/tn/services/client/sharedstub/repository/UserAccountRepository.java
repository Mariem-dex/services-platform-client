package tn.services.client.sharedstub.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.services.client.sharedstub.domain.UserAccount;

public interface UserAccountRepository extends JpaRepository<UserAccount, String> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);

    Optional<UserAccount> findByEmailIgnoreCaseOrPhone(String email, String phone);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);
}
