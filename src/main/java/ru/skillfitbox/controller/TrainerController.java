package ru.skillfitbox.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillfitbox.entity.Trainer;
import ru.skillfitbox.service.TrainerService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/trainers")
@RequiredArgsConstructor
public class TrainerController {

    private final TrainerService trainerService;

    @GetMapping
    public ResponseEntity<List<Trainer>> getAllTrainers() {
        return ResponseEntity.ok(trainerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trainer> getTrainerById(@PathVariable Long id) {
        return trainerService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Trainer> createTrainer(@RequestBody Trainer trainer) {
        Trainer createdTrainer = trainerService.save(trainer);
        return ResponseEntity.ok(createdTrainer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Trainer> updateTrainer(@PathVariable Long id, @RequestBody Trainer trainer) {
        trainer.setId(id);
        Trainer updatedTrainer = trainerService.save(trainer);
        return ResponseEntity.ok(updatedTrainer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrainer(@PathVariable Long id) {
        trainerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/stats")
    public ResponseEntity<?> getTrainerStats() {
        long totalTrainers = trainerService.countAllTrainers();
        long workingTrainers = trainerService.countByStatus(Trainer.TrainerStatus.WORKING);
        long vacationTrainers = trainerService.countByStatus(Trainer.TrainerStatus.VACATION);
        long sickLeaveTrainers = trainerService.countByStatus(Trainer.TrainerStatus.SICK_LEAVE);
        long firedTrainers = trainerService.countByStatus(Trainer.TrainerStatus.FIRED);

        var stats = new Object() {
            public final long total = totalTrainers;
            public final long working = workingTrainers;
            public final long vacation = vacationTrainers;
            public final long sickLeave = sickLeaveTrainers;
            public final long fired = firedTrainers;
            public final Double averageExperience = trainerService.getAverageExperience();
            public final Double averageHourlyRate = trainerService.getAverageHourlyRate();
            public final Double estimatedMonthlySalaryCost = trainerService.getEstimatedMonthlySalaryCost();
        };

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/with-client-count")
    public ResponseEntity<List<Object[]>> getAllTrainersWithClientCount() {
        return ResponseEntity.ok(trainerService.getAllTrainersWithClientCount());
    }


    @GetMapping("/search")
    public ResponseEntity<List<Trainer>> searchTrainers(@RequestParam String query) {
        return ResponseEntity.ok(trainerService.searchTrainers(query));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Trainer>> getTrainersByStatus(@PathVariable Trainer.TrainerStatus status) {
        return ResponseEntity.ok(trainerService.findByStatus(status));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Trainer>> getActiveTrainers() {
        return ResponseEntity.ok(trainerService.getActiveTrainers());
    }

    @GetMapping("/status/{status}/count")
    public ResponseEntity<Long> countTrainersByStatus(@PathVariable Trainer.TrainerStatus status) {
        return ResponseEntity.ok(trainerService.countByStatus(status));
    }


    @PutMapping("/{id}/status/working")
    public ResponseEntity<Trainer> setWorkingStatus(@PathVariable Long id) {
        Trainer updatedTrainer = trainerService.updateTrainerStatus(id, Trainer.TrainerStatus.WORKING);
        return ResponseEntity.ok(updatedTrainer);
    }

    @PutMapping("/{id}/status/vacation")
    public ResponseEntity<Trainer> setVacationStatus(@PathVariable Long id) {
        Trainer updatedTrainer = trainerService.updateTrainerStatus(id, Trainer.TrainerStatus.VACATION);
        return ResponseEntity.ok(updatedTrainer);
    }

    @PutMapping("/{id}/status/sick-leave")
    public ResponseEntity<Trainer> setSickLeaveStatus(@PathVariable Long id) {
        Trainer updatedTrainer = trainerService.updateTrainerStatus(id, Trainer.TrainerStatus.SICK_LEAVE);
        return ResponseEntity.ok(updatedTrainer);
    }

    @PutMapping("/{id}/status/fired")
    public ResponseEntity<Trainer> setFiredStatus(@PathVariable Long id) {
        Trainer updatedTrainer = trainerService.updateTrainerStatus(id, Trainer.TrainerStatus.FIRED);
        return ResponseEntity.ok(updatedTrainer);
    }


    @GetMapping("/email/{email}")
    public ResponseEntity<Trainer> getTrainerByEmail(@PathVariable String email) {
        return trainerService.getTrainerByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<Trainer> getTrainerByPhone(@PathVariable String phone) {
        return trainerService.getTrainerByPhone(phone)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<List<Trainer>> getTrainersBySpecialization(@PathVariable String specialization) {
        return ResponseEntity.ok(trainerService.getTrainersBySpecialization(specialization));
    }

    @GetMapping("/experience/min/{minExperience}")
    public ResponseEntity<List<Trainer>> getTrainersByMinExperience(@PathVariable Integer minExperience) {
        return ResponseEntity.ok(trainerService.getTrainersByMinExperience(minExperience));
    }

    @GetMapping("/rate/range")
    public ResponseEntity<List<Trainer>> getTrainersByHourlyRateRange(
            @RequestParam Double minRate,
            @RequestParam Double maxRate) {
        return ResponseEntity.ok(trainerService.getTrainersByHourlyRateRange(minRate, maxRate));
    }

    @GetMapping("/most-experienced")
    public ResponseEntity<List<Trainer>> getMostExperiencedTrainers() {
        return ResponseEntity.ok(trainerService.getMostExperiencedTrainers());
    }

    @GetMapping("/highest-paid")
    public ResponseEntity<List<Trainer>> getHighestPaidTrainers() {
        return ResponseEntity.ok(trainerService.getHighestPaidTrainers());
    }

    @GetMapping("/fewest-clients")
    public ResponseEntity<List<Trainer>> getTrainersWithFewestClients() {
        return ResponseEntity.ok(trainerService.getTrainersWithFewestClients());
    }

    @GetMapping("/without-specialization")
    public ResponseEntity<List<Trainer>> getTrainersWithoutSpecialization() {
        return ResponseEntity.ok(trainerService.getTrainersWithoutSpecialization());
    }


    @GetMapping("/exists/email/{email}")
    public ResponseEntity<Boolean> existsByEmail(@PathVariable String email) {
        return ResponseEntity.ok(trainerService.existsByEmail(email));
    }

    @GetMapping("/exists/phone/{phone}")
    public ResponseEntity<Boolean> existsByPhone(@PathVariable String phone) {
        return ResponseEntity.ok(trainerService.existsByPhone(phone));
    }
}