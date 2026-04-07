package ru.skillfitbox.service;

import ru.skillfitbox.entity.Trainer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TrainerService {


    Trainer createTrainer(Trainer trainer);
    Optional<Trainer> getTrainerById(Long id);
    List<Trainer> getAllTrainers();
    Trainer updateTrainer(Trainer trainer);
    void deleteTrainer(Long id);


    List<Trainer> getActiveTrainers();
    List<Trainer> getTrainersByStatus(Trainer.TrainerStatus status);


    List<Trainer> getAvailableTrainers();


    long countAllTrainers();
    long countWorkingTrainers();
    long countTrainersByStatus(Trainer.TrainerStatus status);
    long countTrainersByActive(Boolean active);


    List<Trainer> searchTrainers(String query);
    Optional<Trainer> getTrainerByEmail(String email);
    Optional<Trainer> getTrainerByPhone(String phone);
    List<Trainer> getTrainersBySpecialization(String specialization);


    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);


    List<Object[]> getTrainersWithClientCount();
    long getTotalClientsCount();
    Optional<Trainer> getTrainerByIdWithClients(Long id);


    List<Trainer> getTrainersByMinExperience(Integer minExperience);
    List<Trainer> getTrainersByHourlyRateRange(Double minRate, Double maxRate);
    List<Trainer> getMostExperiencedTrainers();
    List<Trainer> getHighestPaidTrainers();
    List<Trainer> getTrainersWithFewestClients();


    Double getAverageExperience();
    Double getAverageHourlyRate();
    Double getEstimatedMonthlySalaryCost();


    List<Trainer> getTrainersSortedBySurname();
    List<Trainer> getRecentlyAddedTrainers(boolean activeOnly);
    List<Trainer> getTrainersByHireDateBetween(LocalDate startDate, LocalDate endDate);
    List<Trainer> getTrainersWithoutSpecialization();
    List<Trainer> getTrainersByActivityStatus(Boolean active);


    default List<Trainer> findAll() {
        return getAllTrainers();
    }

    default Optional<Trainer> findById(Long id) {
        return getTrainerById(id);
    }

    default Trainer save(Trainer trainer) {
        if (trainer.getId() == null) {
            return createTrainer(trainer);
        } else {
            return updateTrainer(trainer);
        }
    }

    default void deleteById(Long id) {
        deleteTrainer(id);
    }

    default List<Object[]> getAllTrainersWithClientCount() {
        return getTrainersWithClientCount();
    }


    default Trainer updateTrainerStatus(Long id, Trainer.TrainerStatus status) {
        return getTrainerById(id).map(trainer -> {
            trainer.setStatus(status);
            return updateTrainer(trainer);
        }).orElseThrow(() -> new IllegalArgumentException("Тренер не найден"));
    }

    default List<Trainer> findByStatus(Trainer.TrainerStatus status) {
        return getTrainersByStatus(status);
    }


    default long countByStatus(Trainer.TrainerStatus status) {
        return countTrainersByStatus(status);
    }
}