package tn.services.client.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.services.client.domain.Review;

public interface ReviewRepository extends JpaRepository<Review, String> {
    boolean existsByAppointmentId(String appointmentId);

    List<Review> findByProviderIdOrderByCreatedAtDesc(String providerId);

    List<Review> findByClientIdOrderByCreatedAtDesc(String clientId);

    boolean existsByIdAndProviderId(String id, String providerId);

    @Query("select avg(review.rating) from Review review where review.providerId = :providerId")
    Double averageRatingForProvider(String providerId);
}
