package ru.skillfitbox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.skillfitbox.entity.Client;
import ru.skillfitbox.entity.Trainer;
import ru.skillfitbox.entity.MembershipType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {


    Optional<Client> findByEmail(String email);
    Optional<Client> findByPhone(String phone);


    List<Client> findByActive(Boolean active);
    List<Client> findByActiveTrue();
    List<Client> findByActiveOrderByCreatedAtDesc(Boolean active);
    List<Client> findByActiveOrderBySurnameAscNameAsc(boolean active);
    List<Client> findByActiveTrueOrderBySurnameAscNameAsc();


    List<Client> findByTrainer(Trainer trainer);
    List<Client> findByTrainerId(Long trainerId);
    List<Client> findByTrainerIsNull();
    long countByTrainerId(Long trainerId);
    long countByTrainerNotNull();
    long countByTrainerIsNull();
    long countByTrainerNull();

    default long countByTrainerIsNotNull() {
        return countByTrainerNotNull();
    }

    List<Client> findAllByOrderByCreatedAtDesc();
    List<Client> findAllByOrderByTotalVisitsDesc();
    List<Client> findAllByOrderByLoyaltyPointsDesc();
    List<Client> findAllByOrderBySurnameAsc();
    List<Client> findAllByOrderBySurnameAscNameAsc();

    List<Client> findByMembershipType(MembershipType membershipType);
    List<Client> findByMembershipTypeNotNull();
    List<Client> findByMembershipTypeNotNullAndActiveTrue();

    List<Client> findByAddressContainingIgnoreCase(String address);


    @Query("SELECT c FROM Client c WHERE c.active = true")
    List<Client> findActiveClients();

    @Query("SELECT COUNT(c) FROM Client c WHERE c.active = true")
    long countActiveClients();

    @Query("SELECT COUNT(c) FROM Client c")
    long countAllClients();

    @Query("SELECT c FROM Client c LEFT JOIN FETCH c.trainer WHERE c.id = :id")
    Optional<Client> findDetailById(@Param("id") Long id);

    @Query("SELECT c FROM Client c LEFT JOIN FETCH c.trainer t WHERE t.id = :trainerId")
    List<Client> findByTrainerIdWithDetails(@Param("trainerId") Long trainerId);

    @Query("SELECT COUNT(c) FROM Client c WHERE c.trainer.id = :trainerId")
    long countClientsByTrainerId(@Param("trainerId") Long trainerId);


    long countByActive(Boolean active);

    @Query("SELECT COUNT(c) FROM Client c WHERE c.active = :active")
    long countByActiveQuery(@Param("active") Boolean active);

    @Query("SELECT AVG(YEAR(CURRENT_DATE) - YEAR(c.birthday)) FROM Client c WHERE c.birthday IS NOT NULL")
    Double getAverageClientAge();

    @Query("SELECT SUM(c.totalVisits) FROM Client c")
    Long getTotalVisits();

    @Query("SELECT SUM(c.loyaltyPoints) FROM Client c")
    Long getTotalLoyaltyPoints();


    @Query("SELECT c FROM Client c WHERE " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(c.surname) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Client> searchByNameOrSurname(@Param("query") String query);

    @Query("SELECT c FROM Client c WHERE " +
            "LOWER(c.surname) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.patronymic) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "c.phone LIKE CONCAT('%', :keyword, '%') OR " +
            "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Client> searchByKeyword(@Param("keyword") String keyword);


    @Query("SELECT c FROM Client c WHERE c.membershipEndDate < CURRENT_DATE AND c.membershipEndDate IS NOT NULL")
    List<Client> findExpiredMemberships();


    @Query("SELECT c FROM Client c WHERE c.membershipEndDate IS NOT NULL AND c.membershipEndDate < CURRENT_DATE")
    List<Client> findClientsWithExpiredMembership();

    @Query("SELECT c FROM Client c WHERE DAY(c.birthday) = DAY(CURRENT_DATE) AND MONTH(c.birthday) = MONTH(CURRENT_DATE)")
    List<Client> findClientsWithBirthdayToday();


    @Query("SELECT c FROM Client c WHERE c.membershipEndDate BETWEEN CURRENT_DATE AND CURRENT_DATE + 7")
    List<Client> findClientsWithExpiringMemberships();


    @Query("SELECT c FROM Client c WHERE c.membershipEndDate IS NOT NULL AND c.membershipEndDate <= CURRENT_DATE + 7")
    List<Client> findClientsWithExpiringMembership();

    List<Client> findByMembershipEndDateBetween(LocalDate startDate, LocalDate endDate);
    List<Client> findByMembershipEndDateBetweenAndActiveTrue(LocalDate startDate, LocalDate endDate);
    List<Client> findByMembershipEndDateBefore(LocalDate date);
    List<Client> findByMembershipEndDateBeforeAndActiveTrue(LocalDate date);
    List<Client> findByMembershipEndDateAfter(LocalDate date);
    List<Client> findByMembershipEndDateAfterAndActiveTrue(LocalDate date);

    @Query("SELECT c FROM Client c WHERE c.membershipEndDate IS NOT NULL AND " +
            "c.membershipEndDate <= :thresholdDate")
    List<Client> findClientsWithMembershipExpiringBefore(@Param("thresholdDate") LocalDate thresholdDate);


    @Query("SELECT c FROM Client c WHERE c.membershipType IS NOT NULL")
    List<Client> findClientsWithMembership();

    @Query("SELECT c FROM Client c WHERE MONTH(c.birthday) = MONTH(CURRENT_DATE)")
    List<Client> findClientsWithBirthdaysThisMonth();

    @Query("SELECT c FROM Client c ORDER BY c.totalVisits DESC")
    List<Client> findMostActiveClients();

    @Query("SELECT c FROM Client c ORDER BY c.loyaltyPoints DESC")
    List<Client> findClientsWithMostLoyaltyPoints();

    @Query("SELECT c FROM Client c WHERE c.lastVisitDate >= :weekAgo")
    List<Client> findClientsWithRecentVisits(@Param("weekAgo") LocalDate weekAgo);

    @Query("SELECT DISTINCT c FROM Client c JOIN c.services s WHERE s IS NOT NULL")
    List<Client> findClientsWithServices();

    @Query("SELECT DISTINCT c FROM Client c LEFT JOIN c.services s WHERE s IS NULL")
    List<Client> findClientsWithoutServices();

    @Query("SELECT c FROM Client c WHERE YEAR(CURRENT_DATE) - YEAR(c.birthday) BETWEEN :minAge AND :maxAge")
    List<Client> findClientsByAgeRange(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);

    @Query("SELECT c FROM Client c WHERE YEAR(CURRENT_DATE) - YEAR(c.birthday) >= :minAge")
    List<Client> findClientsByMinAge(@Param("minAge") Integer minAge);

    @Query("SELECT c FROM Client c WHERE YEAR(CURRENT_DATE) - YEAR(c.birthday) <= :maxAge")
    List<Client> findClientsByMaxAge(@Param("maxAge") Integer maxAge);

    @Query("SELECT c FROM Client c ORDER BY c.createdAt DESC")
    List<Client> findRecentlyAddedClients();

    @Query(value = "SELECT * FROM clients c WHERE c.is_active = true ORDER BY c.created_at DESC LIMIT :limit", nativeQuery = true)
    List<Client> findRecentActiveClients(@Param("limit") int limit);

    @Query("SELECT t, COUNT(c) as clientCount FROM Trainer t LEFT JOIN t.clients c GROUP BY t ORDER BY clientCount DESC")
    List<Object[]> findTopTrainersByClientCount();

    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);


    @Query("SELECT c FROM Client c WHERE c.loyaltyPoints >= :minPoints AND c.loyaltyPoints <= :maxPoints")
    List<Client> findByLoyaltyPointsRange(@Param("minPoints") Integer minPoints, @Param("maxPoints") Integer maxPoints);


    @Query("SELECT c FROM Client c WHERE c.totalVisits > (SELECT AVG(c2.totalVisits) FROM Client c2)")
    List<Client> findClientsWithAboveAverageVisits();


    @Query("SELECT c FROM Client c WHERE c.active = :active AND c.membershipType = :membershipType")
    List<Client> findByActiveAndMembershipType(@Param("active") Boolean active,
                                               @Param("membershipType") MembershipType membershipType);

    @Query("SELECT c FROM Client c WHERE c.lastVisitDate < :date")
    List<Client> findClientsWithLastVisitBefore(@Param("date") LocalDate date);


    @Query("SELECT COUNT(c) FROM Client c WHERE c.createdAt BETWEEN :startDate AND :endDate")
    long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                                 @Param("endDate") LocalDateTime endDate);

    @Query("SELECT c FROM Client c WHERE c.registrationDate >= :startDate")
    List<Client> findClientsAddedAfter(@Param("startDate") LocalDate startDate);

    @Query("SELECT c FROM Client c WHERE c.active = true AND c.registrationDate >= :startDate")
    List<Client> findActiveClientsAddedAfter(@Param("startDate") LocalDate startDate);

    @Query("SELECT c FROM Client c WHERE c.birthday IS NOT NULL AND " +
            "MONTH(c.birthday) = MONTH(CURRENT_DATE) AND " +
            "DAY(c.birthday) = DAY(CURRENT_DATE)")
    List<Client> findWithBirthdayToday();

    @Query("SELECT c FROM Client c WHERE c.birthday IS NOT NULL AND " +
            "MONTH(c.birthday) = MONTH(CURRENT_DATE) AND " +
            "DAY(c.birthday) BETWEEN DAY(CURRENT_DATE) AND DAY(CURRENT_DATE + 7)")
    List<Client> findWithBirthdayThisWeek();

    @Query("SELECT c FROM Client c LEFT JOIN FETCH c.trainer LEFT JOIN FETCH c.services WHERE c.id = :id")
    Optional<Client> findByIdWithDetails(@Param("id") Long id);


    @Query("SELECT c FROM Client c WHERE c.locker IS NOT NULL")
    List<Client> findClientsWithLocker();


    default List<Client> findWithLocker() {
        return findClientsWithLocker();
    }

    @Query("SELECT c FROM Client c WHERE c.locker IS NULL")
    List<Client> findClientsWithoutLocker();


    default List<Client> findWithoutLocker() {
        return findClientsWithoutLocker();
    }

    @Query("SELECT c FROM Client c WHERE EXTRACT(MONTH FROM c.birthday) = :month AND EXTRACT(DAY FROM c.birthday) = :day")
    List<Client> findByBirthdayMonthAndDay(@Param("month") int month, @Param("day") int day);

    @Query("SELECT COUNT(c) FROM Client c WHERE c.membershipType = :type")
    long countByMembershipType(@Param("type") MembershipType type);

    @Query("SELECT COUNT(c) FROM Client c WHERE c.trainer IS NOT NULL")
    long countWithTrainer();

    @Query("SELECT COUNT(c) FROM Client c WHERE c.membershipType IS NOT NULL")
    long countWithMembership();

    long countByActiveTrue();
    long countByActiveFalse();

    @Query("SELECT c FROM Client c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
            "AND LOWER(c.surname) LIKE LOWER(CONCAT('%', :surname, '%'))")
    List<Client> findByNameAndSurname(@Param("name") String name, @Param("surname") String surname);


    @Query("SELECT c FROM Client c WHERE c.active = :active AND c.membershipType = :type")
    List<Client> findByActiveAndMembershipTypeQuery(@Param("active") boolean active,
                                                    @Param("type") MembershipType type);


    @Query("SELECT c FROM Client c WHERE c.membershipEndDate < CURRENT_DATE " +
            "AND c.membershipEndDate IS NOT NULL AND c.trainer IS NULL")
    List<Client> findExpiredMembershipsWithoutTrainer();


    @Query("SELECT c.membershipType, COUNT(c) FROM Client c WHERE c.active = true AND c.membershipType IS NOT NULL GROUP BY c.membershipType")
    List<Object[]> getMembershipTypeStatistics();


    @Query("SELECT c, SUM(s.price) as totalSpent FROM Client c JOIN c.services s GROUP BY c ORDER BY totalSpent DESC")
    List<Object[]> findClientsByTotalSpent();

    @Query("SELECT c FROM Client c WHERE c.registrationDate >= :date ORDER BY c.registrationDate DESC")
    List<Client> findRecentlyRegistered(@Param("date") LocalDate date);


    default List<Client> findRecentlyAddedClients(int limit) {
        return findRecentlyAddedClients().stream()
                .limit(limit)
                .toList();
    }


    default List<Client> findMostActiveClients(int limit) {
        return findMostActiveClients().stream()
                .limit(limit)
                .toList();
    }

    default List<Client> findClientsWithMostLoyaltyPoints(int limit) {
        return findClientsWithMostLoyaltyPoints().stream()
                .limit(limit)
                .toList();
    }


    default List<Object[]> findTopTrainersByClientCount(int limit) {
        return findTopTrainersByClientCount().stream()
                .limit(limit)
                .toList();
    }


    default List<Client> findClientsWithRecentVisits() {
        LocalDate weekAgo = LocalDate.now().minusDays(7);
        return findClientsWithRecentVisits(weekAgo);
    }


    default List<Client> searchClients(String query) {
        return searchByKeyword(query);
    }


    default List<Client> findClientsWithoutTrainer() {
        return findByTrainerIsNull();
    }

    default void restoreClient(Client client) {
        client.restore();
    }
}