package ru.skillfitbox.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.skillfitbox.entity.Locker;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LockerRepository extends JpaRepository<Locker, Long> {

    Optional<Locker> findByLockerNumber(String lockerNumber);

    boolean existsByLockerNumber(String lockerNumber);

    List<Locker> findByStatus(Locker.LockerStatus status);

    List<Locker> findByHasKey(boolean hasKey);

    List<Locker> findByLocationContainingIgnoreCase(String location);

    Page<Locker> findByStatus(Locker.LockerStatus status, Pageable pageable);

    Page<Locker> findByHasKey(boolean hasKey, Pageable pageable);

    Page<Locker> findByLocationContainingIgnoreCase(String location, Pageable pageable);

    long countByStatus(Locker.LockerStatus status);

    long countByHasKey(boolean hasKey);

    long countByLocationContainingIgnoreCase(String location);


    @Query("SELECT l FROM Locker l WHERE l.status = 'AVAILABLE'")
    List<Locker> findAvailableLockers();

    @Query("SELECT l FROM Locker l WHERE l.status = 'OCCUPIED'")
    List<Locker> findOccupiedLockers();

    @Query("SELECT l FROM Locker l WHERE l.status = 'RESERVED'")
    List<Locker> findReservedLockers();

    @Query("SELECT l FROM Locker l WHERE l.status = 'MAINTENANCE'")
    List<Locker> findMaintenanceLockers();

    @Query("SELECT l FROM Locker l WHERE l.status = 'OUT_OF_SERVICE'")
    List<Locker> findOutOfServiceLockers();

    @Query("SELECT l FROM Locker l LEFT JOIN FETCH l.client WHERE l.id = :id")
    Optional<Locker> findByIdWithClient(@Param("id") Long id);

    @Query("SELECT l FROM Locker l LEFT JOIN FETCH l.client")
    List<Locker> findAllWithClient();


    @Query("SELECT l FROM Locker l WHERE " +
            "(:search IS NULL OR LOWER(l.lockerNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.location) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:status IS NULL OR l.status = :status) AND " +
            "(:hasKey IS NULL OR l.hasKey = :hasKey) AND " +
            "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    List<Locker> searchLockers(@Param("search") String search,
                               @Param("status") Locker.LockerStatus status,
                               @Param("hasKey") Boolean hasKey,
                               @Param("location") String location);


    @Query("SELECT l FROM Locker l WHERE " +
            "(:search IS NULL OR LOWER(l.lockerNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.location) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:status IS NULL OR l.status = :status) AND " +
            "(:hasKey IS NULL OR l.hasKey = :hasKey) AND " +
            "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    Page<Locker> searchLockers(@Param("search") String search,
                               @Param("status") Locker.LockerStatus status,
                               @Param("hasKey") Boolean hasKey,
                               @Param("location") String location,
                               Pageable pageable);

    @Query("SELECT l FROM Locker l WHERE l.status = 'AVAILABLE' AND l.size = :size")
    List<Locker> findAvailableBySize(@Param("size") String size);

    @Query("SELECT l FROM Locker l WHERE l.status = 'AVAILABLE' AND l.size = :size AND l.location = :location")
    List<Locker> findAvailableBySizeAndLocation(@Param("size") String size, @Param("location") String location);

    @Query("SELECT l FROM Locker l WHERE l.status = 'OCCUPIED' AND l.rentEndDate < CURRENT_TIMESTAMP")
    List<Locker> findLockersWithExpiredRental();

    @Query("SELECT l FROM Locker l WHERE l.monthlyRate IS NOT NULL ORDER BY l.monthlyRate DESC")
    List<Locker> findMostExpensiveLockers();

    @Query("SELECT l FROM Locker l WHERE l.client.id = :clientId")
    List<Locker> findByClientId(@Param("clientId") Long clientId);


    @Query("SELECT CASE WHEN l.status = 'AVAILABLE' THEN true ELSE false END FROM Locker l WHERE l.id = :id")
    boolean isLockerAvailable(@Param("id") Long id);

    @Query("SELECT CASE WHEN l.status = 'OCCUPIED' THEN true ELSE false END FROM Locker l WHERE l.id = :id")
    boolean isLockerOccupied(@Param("id") Long id);


    @Query("SELECT l FROM Locker l WHERE l.status = 'AVAILABLE' AND l.hasKey = true")
    List<Locker> findAvailableWithKey();

    @Query("SELECT l FROM Locker l WHERE l.status = 'AVAILABLE' AND l.hasKey = false")
    List<Locker> findAvailableWithoutKey();


    @Query("SELECT l FROM Locker l WHERE l.status = 'AVAILABLE' AND " +
            "l.dailyRate >= :minPrice AND l.dailyRate <= :maxPrice")
    List<Locker> findAvailableByPriceRange(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);


    @Query("SELECT CONCAT(l.status, ': ', COUNT(l)) FROM Locker l GROUP BY l.status ORDER BY COUNT(l) DESC")
    List<String> getStatusStatistics();


    @Query("SELECT COUNT(l) FROM Locker l WHERE l.status = 'AVAILABLE'")
    long countAvailableLockers();


    @Query("SELECT COUNT(l) FROM Locker l WHERE l.status = 'OCCUPIED'")
    long countOccupiedLockers();


    @Query("SELECT l FROM Locker l WHERE l.status = 'OCCUPIED' AND " +
            "l.rentEndDate BETWEEN CURRENT_TIMESTAMP AND :futureDate")
    List<Locker> findLockersWithEndingRental(@Param("futureDate") LocalDateTime futureDate);


    @Query("SELECT l FROM Locker l WHERE l.status = 'AVAILABLE' AND " +
            "(:gender = 'M' AND l.size IN ('L', 'XL')) OR " +
            "(:gender = 'F' AND l.size IN ('S', 'M')) OR " +
            "(:gender = 'O' AND l.size IS NOT NULL)")
    List<Locker> findAvailableByGender(@Param("gender") String gender);

    @Query("SELECT l FROM Locker l WHERE " +
            "LOWER(l.lockerNumber) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(l.location) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(l.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(l.size) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Locker> searchLockers(@Param("query") String query);


    @Query("SELECT l FROM Locker l WHERE " +
            "(:lockerNumber IS NULL OR LOWER(l.lockerNumber) LIKE LOWER(CONCAT('%', :lockerNumber, '%'))) AND " +
            "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "(:status IS NULL OR l.status = :status) AND " +
            "(:size IS NULL OR l.size = :size) AND " +
            "(:hasKey IS NULL OR l.hasKey = :hasKey)")
    List<Locker> findLockersByCriteria(@Param("lockerNumber") String lockerNumber,
                                       @Param("location") String location,
                                       @Param("status") Locker.LockerStatus status,
                                       @Param("size") String size,
                                       @Param("hasKey") Boolean hasKey);


    @Query("SELECT COUNT(l) FROM Locker l WHERE " +
            "(:lockerNumber IS NULL OR LOWER(l.lockerNumber) LIKE LOWER(CONCAT('%', :lockerNumber, '%'))) AND " +
            "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "(:status IS NULL OR l.status = :status) AND " +
            "(:size IS NULL OR l.size = :size) AND " +
            "(:hasKey IS NULL OR l.hasKey = :hasKey)")
    long countByCriteria(@Param("lockerNumber") String lockerNumber,
                         @Param("location") String location,
                         @Param("status") Locker.LockerStatus status,
                         @Param("size") String size,
                         @Param("hasKey") Boolean hasKey);


    @Query("SELECT l FROM Locker l WHERE l.updatedAt < :dateThreshold")
    List<Locker> findStaleLockers(@Param("dateThreshold") LocalDateTime dateThreshold);


    @Query("SELECT l.location, COUNT(l) FROM Locker l GROUP BY l.location ORDER BY COUNT(l) DESC")
    List<Object[]> getLocationDistribution();


    @Query("SELECT l.location, AVG(l.monthlyRate) FROM Locker l WHERE l.monthlyRate IS NOT NULL GROUP BY l.location")
    List<Object[]> getAveragePriceByLocation();


    @Query("SELECT l, (COUNT(CASE WHEN l.status = 'OCCUPIED' THEN 1 END) * 100.0 / COUNT(*)) as occupancyRate " +
            "FROM Locker l GROUP BY l.location ORDER BY occupancyRate DESC")
    List<Object[]> getOccupancyRatesByLocation();
}