package ru.skillfitbox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.skillfitbox.entity.AdditionalService;

import java.util.List;
import java.util.Optional;

public interface AdditionalServiceRepository extends JpaRepository<AdditionalService, Long> {


    Optional<AdditionalService> findByName(String name);


    @Query("SELECT s FROM AdditionalService s WHERE s.active = :active")
    List<AdditionalService> findByActive(@Param("active") Boolean active);


    List<AdditionalService> findByServiceType(AdditionalService.ServiceType serviceType);


    boolean existsByName(String name);

    @Query("SELECT COUNT(s) FROM AdditionalService s WHERE s.active = :active")
    long countByActive(@Param("active") Boolean active);


    @Query("SELECT s FROM AdditionalService s WHERE " +
            "LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<AdditionalService> searchServices(@Param("query") String query);

    @Query("SELECT s FROM AdditionalService s WHERE s.active = true AND (s.maxCapacity IS NULL OR s.currentCapacity < s.maxCapacity)")
    List<AdditionalService> findAvailableServices();

    List<AdditionalService> findByPriceBetween(Double minPrice, Double maxPrice);


    @Query("SELECT s FROM AdditionalService s JOIN s.clients c GROUP BY s ORDER BY COUNT(c) DESC")
    List<AdditionalService> findPopularServices();

    @Query("SELECT s FROM AdditionalService s JOIN s.clients c WHERE c.id = :clientId")
    List<AdditionalService> findByClientId(@Param("clientId") Long clientId);

    @Query("SELECT COUNT(s) FROM AdditionalService s JOIN s.clients c WHERE c.id = :clientId")
    long countByClientId(@Param("clientId") Long clientId);


    @Query("SELECT COUNT(s) FROM AdditionalService s")
    long countAllServices();

    @Query("SELECT AVG(s.price) FROM AdditionalService s WHERE s.active = true")
    Double getAveragePrice();

    @Query("SELECT SUM(s.price * s.currentCapacity) FROM AdditionalService s WHERE s.active = true")
    Double getTotalRevenue();

    List<AdditionalService> findAllByOrderByNameAsc();

    @Query("SELECT s FROM AdditionalService s WHERE s.active = :active ORDER BY s.createdAt DESC")
    List<AdditionalService> findByActiveOrderByCreatedAtDesc(@Param("active") Boolean active);

    @Query("SELECT s FROM AdditionalService s WHERE s.serviceType = :serviceType AND s.active = :active")
    List<AdditionalService> findByServiceTypeAndActive(@Param("serviceType") AdditionalService.ServiceType serviceType,
                                                       @Param("active") Boolean active);

    @Query("SELECT s FROM AdditionalService s WHERE s.maxCapacity IS NOT NULL ORDER BY (s.currentCapacity * 1.0 / s.maxCapacity) DESC")
    List<AdditionalService> findMostFilledServices();

    @Query("SELECT s FROM AdditionalService s WHERE s.maxCapacity IS NOT NULL AND s.currentCapacity < s.maxCapacity ORDER BY (s.currentCapacity * 1.0 / s.maxCapacity) ASC")
    List<AdditionalService> findLeastFilledServices();

    @Query("SELECT s FROM AdditionalService s WHERE s.durationMinutes BETWEEN :minDuration AND :maxDuration")
    List<AdditionalService> findByDurationRange(@Param("minDuration") Integer minDuration,
                                                @Param("maxDuration") Integer maxDuration);

    List<AdditionalService> findByDurationType(AdditionalService.DurationType durationType);

    @Query("SELECT s, COUNT(c) as clientCount FROM AdditionalService s LEFT JOIN s.clients c GROUP BY s ORDER BY clientCount DESC")
    List<Object[]> findServicesWithClientCount();


    @Query("SELECT s FROM AdditionalService s WHERE s.createdAt BETWEEN :startDate AND :endDate")
    List<AdditionalService> findByCreatedAtBetween(@Param("startDate") java.time.LocalDateTime startDate,
                                                   @Param("endDate") java.time.LocalDateTime endDate);


    default boolean canAddClientToService(Long serviceId) {
        return findById(serviceId)
                .map(service -> service.isAvailable() && service.isActive())
                .orElse(false);
    }

    @Query("SELECT s FROM AdditionalService s ORDER BY s.createdAt DESC")
    List<AdditionalService> findAllByOrderByCreatedAtDesc();
}