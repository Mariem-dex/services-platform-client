package tn.services.client.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.ServiceCardResponse;
import tn.services.client.repository.ReviewRepository;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.ProviderProfile;
import tn.services.client.sharedstub.domain.ServiceOffering;
import tn.services.client.sharedstub.repository.ProviderAvailabilityRepository;
import tn.services.client.sharedstub.repository.ServiceCategoryRepository;
import tn.services.client.sharedstub.repository.ServiceOfferingRepository;

@Service
public class ServiceCatalogService {
    private final ServiceOfferingRepository services;
    private final ReviewRepository reviews;
    private final ServiceCategoryRepository categories;
    private final ProviderAvailabilityRepository availabilityWindows;

    public ServiceCatalogService(
            ServiceOfferingRepository services,
            ReviewRepository reviews,
            ServiceCategoryRepository categories,
            ProviderAvailabilityRepository availabilityWindows) {
        this.services = services;
        this.reviews = reviews;
        this.categories = categories;
        this.availabilityWindows = availabilityWindows;
    }

    @Transactional(readOnly = true)
    public List<ServiceCardResponse> search(
            String category,
            String zone,
            Boolean available,
            Double minRating,
            String sort,
            Double latitude,
            Double longitude,
            LocalDate availableOn) {
        return search(category, zone, available, minRating, sort, latitude, longitude, availableOn, null);
    }

    @Transactional(readOnly = true)
    public List<ServiceCardResponse> search(
            String category,
            String zone,
            Boolean available,
            Double minRating,
            String sort,
            Double latitude,
            Double longitude,
            LocalDate availableOn,
            String providerId) {
        if (minRating != null && (minRating < 0 || minRating > 5)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_RATING_FILTER",
                    "Minimum rating must be between 0 and 5.");
        }
        if (latitude != null && (latitude < -90 || latitude > 90)
                || longitude != null && (longitude < -180 || longitude > 180)
                || (latitude == null) != (longitude == null)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_COORDINATES",
                    "Provide both latitude and longitude within valid geographic ranges.");
        }
        String normalizedSort = normalize(sort);
        if (!List.of("relevance", "rating", "proximity").contains(normalizedSort)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_SORT",
                    "Sort must be relevance, rating, or proximity.");
        }
        String normalizedCategory = normalize(category);
        String normalizedZone = normalize(zone);
        Map<String, Double> ratings = new HashMap<>();
        List<ServiceCardResponse> result = services.findAll().stream()
                .filter(service -> service.getProvider().getUser().getAccountStatus() == AccountStatus.APPROVED)
                .filter(service -> providerId == null || providerId.isBlank()
                        || service.getProvider().getId().equals(providerId))
                .filter(service -> normalizedCategory.isEmpty()
                        || service.getCategory().getName().toLowerCase(Locale.ROOT).contains(normalizedCategory))
                .filter(service -> normalizedZone.isEmpty()
                        || service.getZone().toLowerCase(Locale.ROOT).contains(normalizedZone))
                .filter(service -> available == null || service.isAvailable() == available)
                .filter(service -> availableOn == null || hasAvailabilityOn(service, availableOn))
                .map(service -> toCard(service, ratings))
                .filter(card -> minRating == null || card.averageRating() >= minRating)
                .toList();

        Comparator<ServiceCardResponse> comparator = comparator(normalizedSort, normalizedZone, latitude, longitude);
        return result.stream().sorted(comparator).toList();
    }

    @Transactional(readOnly = true)
    public ServiceCardResponse get(String serviceId) {
        ServiceOffering service = services.findById(serviceId)
                .filter(item -> item.getProvider().getUser().getAccountStatus() == AccountStatus.APPROVED)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND,
                        "SERVICE_NOT_FOUND", "Service was not found."));
        return toCard(service, new HashMap<>());
    }

    @Transactional(readOnly = true)
    public List<String> categories() {
        return categories.findAllByActiveTrueOrderByNameAsc().stream()
                .map(tn.services.client.sharedstub.domain.ServiceCategory::getName)
                .toList();
    }

    private ServiceCardResponse toCard(ServiceOffering service, Map<String, Double> ratings) {
        ProviderProfile provider = service.getProvider();
        double average = ratings.computeIfAbsent(provider.getId(), id -> {
            Double value = reviews.averageRatingForProvider(id);
            return value == null ? 0.0 : value;
        });
        return new ServiceCardResponse(service.getId(), service.getTitle(), service.getDescription(),
                service.getCategory().getName(), service.getZone(), service.getPrice(), service.isAvailable(),
                provider.getId(), provider.getUser().getName(), provider.getDomain(),
                provider.getLatitude(), provider.getLongitude(), average);
    }

    private boolean hasAvailabilityOn(ServiceOffering service, LocalDate date) {
        var dayStart = date.atStartOfDay().toInstant(ZoneOffset.UTC);
        var dayEnd = date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        return availabilityWindows.existsByProvider_IdAndStartsAtLessThanAndEndsAtGreaterThan(
                service.getProvider().getId(), dayEnd, dayStart);
    }

    private Comparator<ServiceCardResponse> comparator(
            String sort, String targetZone, Double latitude, Double longitude) {
        String normalizedSort = normalize(sort);
        if ("rating".equals(normalizedSort)) {
            return Comparator.comparingDouble(ServiceCardResponse::averageRating).reversed()
                    .thenComparing(ServiceCardResponse::title, String.CASE_INSENSITIVE_ORDER);
        }
        if ("proximity".equals(normalizedSort) && latitude != null && longitude != null) {
            return Comparator.comparingDouble(card -> distance(
                    latitude, longitude, card.latitude(), card.longitude()));
        }
        if ("proximity".equals(normalizedSort) && !targetZone.isEmpty()) {
            return Comparator.comparing(
                            (ServiceCardResponse card) -> !card.zone().toLowerCase(Locale.ROOT).contains(targetZone))
                    .thenComparing(ServiceCardResponse::title, String.CASE_INSENSITIVE_ORDER);
        }
        return Comparator.comparingDouble(ServiceCardResponse::averageRating).reversed()
                .thenComparing(ServiceCardResponse::title, String.CASE_INSENSITIVE_ORDER);
    }

    private double distance(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat2 == null || lon2 == null) {
            return Double.MAX_VALUE;
        }
        double latitudeDistance = Math.toRadians(lat2 - lat1);
        double longitudeDistance = Math.toRadians(lon2 - lon1);
        double haversine = Math.sin(latitudeDistance / 2) * Math.sin(latitudeDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(longitudeDistance / 2) * Math.sin(longitudeDistance / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
