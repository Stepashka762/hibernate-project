package ru.skillfitbox.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfitbox.entity.Trainer;
import ru.skillfitbox.repository.TrainerRepository;
import ru.skillfitbox.service.TrainerService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TrainerServiceImpl implements TrainerService {

    private final TrainerRepository trainerRepository;

    @Override
    @Transactional
    public Trainer createTrainer(Trainer trainer) {
        if (trainer.getPhone() != null) {
            trainer.normalizePhone();
        }
        return trainerRepository.save(trainer);
    }

    @Override
    public Optional<Trainer> getTrainerById(Long id) {
        return trainerRepository.findById(id);
    }

    @Override
    public List<Trainer> getAllTrainers() {
        return trainerRepository.findAll();
    }

    @Override
    @Transactional
    public Trainer updateTrainer(Trainer trainer) {
        return trainerRepository.save(trainer);
    }

    @Override
    @Transactional
    public void deleteTrainer(Long id) {
        trainerRepository.deleteById(id);
    }

    @Override
    public List<Trainer> getActiveTrainers() {
        return trainerRepository.findByActive(true);
    }

    @Override
    public List<Trainer> getTrainersByStatus(Trainer.TrainerStatus status) {
        return trainerRepository.findByStatus(status);
    }

    @Override
    public List<Trainer> getAvailableTrainers() {
        return trainerRepository.findAvailableTrainers();
    }

    @Override
    public long countAllTrainers() {
        return trainerRepository.count();
    }

    @Override
    public long countWorkingTrainers() {
        return trainerRepository.countWorkingTrainers();
    }

    @Override
    public long countTrainersByStatus(Trainer.TrainerStatus status) {
        return trainerRepository.countByStatus(status);
    }

    @Override
    public long countTrainersByActive(Boolean active) {
        if (active == null) {
            return trainerRepository.count();
        }
        return trainerRepository.countByActive(active);
    }

    @Override
    public List<Trainer> searchTrainers(String query) {
        return trainerRepository.searchTrainers(query);
    }

    @Override
    public Optional<Trainer> getTrainerByEmail(String email) {
        return trainerRepository.findByEmail(email);
    }

    @Override
    public Optional<Trainer> getTrainerByPhone(String phone) {
        return trainerRepository.findByPhone(phone);
    }

    @Override
    public List<Trainer> getTrainersBySpecialization(String specialization) {
        return trainerRepository.findBySpecializationContainingIgnoreCase(specialization);
    }

    @Override
    public boolean existsByEmail(String email) {
        return trainerRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return trainerRepository.existsByPhone(phone);
    }

    @Override
    public List<Object[]> getTrainersWithClientCount() {
        return trainerRepository.findTrainersWithClientCount();
    }

    @Override
    public long getTotalClientsCount() {
        List<Trainer> allTrainers = trainerRepository.findAll();
        return allTrainers.stream()
                .mapToInt(trainer -> trainer.getClients() != null ? trainer.getClients().size() : 0)
                .sum();
    }

    @Override
    public Optional<Trainer> getTrainerByIdWithClients(Long id) {
        return trainerRepository.findByIdWithClients(id);
    }

    @Override
    public List<Trainer> getTrainersByMinExperience(Integer minExperience) {
        return trainerRepository.findByMinExperience(minExperience != null ? minExperience : 0);
    }

    @Override
    public List<Trainer> getTrainersByHourlyRateRange(Double minRate, Double maxRate) {
        return trainerRepository.findByHourlyRateRange(
                minRate != null ? minRate : 0.0,
                maxRate != null ? maxRate : Double.MAX_VALUE
        );
    }

    @Override
    public List<Trainer> getMostExperiencedTrainers() {
        return trainerRepository.findMostExperiencedTrainers();
    }

    @Override
    public List<Trainer> getHighestPaidTrainers() {
        return trainerRepository.findHighestPaidTrainers();
    }

    @Override
    public List<Trainer> getTrainersWithFewestClients() {
        return trainerRepository.findTrainersWithFewestClients();
    }

    @Override
    public Double getAverageExperience() {
        return trainerRepository.getAverageExperience();
    }

    @Override
    public Double getAverageHourlyRate() {
        return trainerRepository.getAverageHourlyRate();
    }

    @Override
    public Double getEstimatedMonthlySalaryCost() {
        return trainerRepository.getEstimatedMonthlySalaryCost();
    }

    @Override
    public List<Trainer> getTrainersSortedBySurname() {
        return trainerRepository.findAllByOrderBySurnameAsc();
    }

    @Override
    public List<Trainer> getRecentlyAddedTrainers(boolean activeOnly) {
        return trainerRepository.findByActiveOrderByCreatedAtDesc(activeOnly);
    }

    @Override
    public List<Trainer> getTrainersByHireDateBetween(LocalDate startDate, LocalDate endDate) {
        return trainerRepository.findByHireDateBetween(startDate, endDate);
    }

    @Override
    public List<Trainer> getTrainersWithoutSpecialization() {
        return trainerRepository.findWithoutSpecialization();
    }

    @Override
    public List<Trainer> getTrainersByActivityStatus(Boolean active) {
        if (active == null) {
            return trainerRepository.findAll();
        }
        return trainerRepository.findByActive(active);
    }


    @Override
    public List<Trainer> findAll() {
        return getAllTrainers();
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        return getTrainerById(id);
    }

    @Override
    @Transactional
    public Trainer save(Trainer trainer) {
        if (trainer.getId() == null) {
            return createTrainer(trainer);
        } else {
            return updateTrainer(trainer);
        }
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        deleteTrainer(id);
    }

    @Override
    public List<Object[]> getAllTrainersWithClientCount() {
        return getTrainersWithClientCount();
    }

    @Override
    @Transactional
    public Trainer updateTrainerStatus(Long id, Trainer.TrainerStatus status) {
        return getTrainerById(id).map(trainer -> {
            trainer.setStatus(status);
            return updateTrainer(trainer);
        }).orElseThrow(() -> new IllegalArgumentException("Тренер не найден"));
    }

    @Override
    public List<Trainer> findByStatus(Trainer.TrainerStatus status) {
        return getTrainersByStatus(status);
    }

    @Override
    public long countByStatus(Trainer.TrainerStatus status) {
        return countTrainersByStatus(status);
    }



    @Transactional
    public void assignTrainerToClient(Long clientId, Long trainerId) {
        Optional<Trainer> trainerOpt = getTrainerById(trainerId);
        if (trainerOpt.isPresent()) {
            Trainer trainer = trainerOpt.get();
            log.info("Assigning trainer {} to client {}", trainerId, clientId);
        }
    }

    @Transactional
    public void removeTrainerFromClient(Long clientId) {
        log.info("Removing trainer from client {}", clientId);
    }
}