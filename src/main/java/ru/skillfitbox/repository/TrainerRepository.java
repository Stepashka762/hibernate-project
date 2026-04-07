package ru.skillfitbox.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.skillfitbox.entity.Trainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {

    Optional<Trainer> findByEmail(String email);
    Optional<Trainer> findByPhone(String phone);


    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);


    List<Trainer> findByStatus(Trainer.TrainerStatus status);
    List<Trainer> findByActive(boolean active);
    List<Trainer> findByStatusAndActive(Trainer.TrainerStatus status, boolean active);

    @Query("SELECT t FROM Trainer t WHERE t.status = 'WORKING' AND t.active = true ORDER BY t.surname, t.name")
    List<Trainer> findAvailableTrainers();

    List<Trainer> findBySpecializationContainingIgnoreCase(String specialization);


    List<Trainer> findAllByOrderBySurnameAsc();


    @Query("SELECT t FROM Trainer t WHERE " +
            "LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.surname) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.patronymic) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.phone) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Trainer> searchTrainers(@Param("query") String query);


    @Query("SELECT t FROM Trainer t WHERE t.experienceYears >= :minExperience")
    List<Trainer> findByMinExperience(@Param("minExperience") Integer minExperience);


    @Query("SELECT t FROM Trainer t WHERE t.hourlyRate BETWEEN :minRate AND :maxRate")
    List<Trainer> findByHourlyRateRange(@Param("minRate") Double minRate, @Param("maxRate") Double maxRate);


    List<Trainer> findByHireDateBetween(LocalDate startDate, LocalDate endDate);


    @Query("SELECT COUNT(t) FROM Trainer t")
    long countAllTrainers();

    @Query("SELECT COUNT(t) FROM Trainer t WHERE t.status = 'WORKING'")
    long countWorkingTrainers();

    @Query("SELECT COUNT(t) FROM Trainer t WHERE t.status = :status")
    long countByStatus(@Param("status") Trainer.TrainerStatus status);

    @Query("SELECT COUNT(t) FROM Trainer t WHERE t.active = :active")
    long countByActive(@Param("active") boolean active);


    @Query("SELECT t FROM Trainer t WHERE t.specialization IS NULL OR t.specialization = ''")
    List<Trainer> findWithoutSpecialization();


    @Query("SELECT t FROM Trainer t ORDER BY t.experienceYears DESC")
    List<Trainer> findMostExperiencedTrainers();


    @Query("SELECT t FROM Trainer t WHERE t.hourlyRate IS NOT NULL ORDER BY t.hourlyRate DESC")
    List<Trainer> findHighestPaidTrainers();


    @Query("SELECT t FROM Trainer t ORDER BY SIZE(t.clients) ASC")
    List<Trainer> findTrainersWithFewestClients();


    @Query("SELECT t.id, t.surname, t.name, COUNT(c) as clientCount FROM Trainer t " +
            "LEFT JOIN t.clients c " +
            "GROUP BY t.id, t.surname, t.name " +
            "ORDER BY clientCount DESC")
    List<Object[]> findTrainersWithClientCount();


    @Query("SELECT AVG(t.experienceYears) FROM Trainer t WHERE t.experienceYears IS NOT NULL")
    Double getAverageExperience();

    @Query("SELECT AVG(t.hourlyRate) FROM Trainer t WHERE t.hourlyRate IS NOT NULL")
    Double getAverageHourlyRate();

    @Query("SELECT SUM(t.hourlyRate * 160) FROM Trainer t WHERE t.hourlyRate IS NOT NULL AND t.status = 'WORKING'")
    Double getEstimatedMonthlySalaryCost();


    @Query("SELECT t FROM Trainer t WHERE t.active = :active ORDER BY t.createdAt DESC")
    List<Trainer> findByActiveOrderByCreatedAtDesc(@Param("active") boolean active);


    @Query("SELECT t FROM Trainer t LEFT JOIN FETCH t.clients WHERE t.id = :id")
    Optional<Trainer> findByIdWithClients(@Param("id") Long id);

    @Query("SELECT t FROM Trainer t WHERE MONTH(t.birthday) = MONTH(CURRENT_DATE)")
    List<Trainer> findTrainersWithBirthdaysThisMonth();


    @Query("SELECT t FROM Trainer t WHERE MONTH(t.birthday) = MONTH(CURRENT_DATE) AND DAY(t.birthday) = DAY(CURRENT_DATE)")
    List<Trainer> findTrainersWithBirthdayToday();


    @Query("SELECT t FROM Trainer t WHERE t.rating >= 4.5 ORDER BY t.rating DESC")
    List<Trainer> findHighlyRatedTrainers();


    @Query("SELECT t FROM Trainer t WHERE t.certifications LIKE %:certification%")
    List<Trainer> findByCertification(@Param("certification") String certification);


    @Query("SELECT t FROM Trainer t WHERE t.active = true ORDER BY t.surname, t.name")
    List<Trainer> findActiveTrainersWithLimit(@Param("limit") int limit);


    @Query("SELECT t FROM Trainer t WHERE t.status IN :statuses")
    List<Trainer> findByStatuses(@Param("statuses") List<Trainer.TrainerStatus> statuses);

    @Query("SELECT t FROM Trainer t WHERE LOWER(t.specialization) IN :specializations")
    List<Trainer> findBySpecializations(@Param("specializations") List<String> specializations);

    @Query("SELECT t FROM Trainer t WHERE t.hireDate BETWEEN :startDate AND :endDate ORDER BY t.hireDate DESC")
    List<Trainer> findByHireDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT t.status, COUNT(t) FROM Trainer t GROUP BY t.status")
    List<Object[]> getStatusDistribution();


    @Query("SELECT t.specialization, COUNT(t) FROM Trainer t WHERE t.specialization IS NOT NULL GROUP BY t.specialization")
    List<Object[]> getSpecializationDistribution();

    @Query("SELECT AVG(t.rating) FROM Trainer t WHERE t.rating IS NOT NULL")
    Double getAverageRating();


    @Query("SELECT t FROM Trainer t WHERE t.rating IS NOT NULL ORDER BY t.rating DESC")
    List<Trainer> findTopRatedTrainers(@Param("limit") int limit);
}