package ru.skillfitbox.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillfitbox.entity.Locker;
import ru.skillfitbox.service.LockerService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/lockers")
@RequiredArgsConstructor
public class LockerController {

    private final LockerService lockerService;

    @GetMapping
    public ResponseEntity<List<Locker>> getAllLockers() {
        List<Locker> lockers = lockerService.getAllLockers();
        return ResponseEntity.ok(lockers);
    }

    @GetMapping("/available")
    public ResponseEntity<List<Locker>> getAvailableLockers() {
        List<Locker> lockers = lockerService.getAvailableLockers();
        return ResponseEntity.ok(lockers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Locker> getLockerById(@PathVariable Long id) {
        Optional<Locker> locker = lockerService.getLockerById(id);
        return locker.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{lockerNumber}")
    public ResponseEntity<Locker> getLockerByNumber(@PathVariable String lockerNumber) {
        Optional<Locker> locker = lockerService.getLockerByNumber(lockerNumber);
        return locker.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Locker>> getLockersByStatus(@PathVariable String status) {
        try {
            Locker.LockerStatus lockerStatus = Locker.LockerStatus.valueOf(status.toUpperCase());
            List<Locker> lockers = lockerService.getLockersByStatus(lockerStatus);
            return ResponseEntity.ok(lockers);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<Locker>> searchLockers(@RequestParam String query) {
        List<Locker> lockers = lockerService.searchLockers(query);
        return ResponseEntity.ok(lockers);
    }

    @PostMapping
    public ResponseEntity<Locker> createLocker(@RequestBody Locker locker) {
        try {
            Locker createdLocker = lockerService.createLocker(locker);
            return ResponseEntity.ok(createdLocker);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Locker> updateLocker(@PathVariable Long id, @RequestBody Locker locker) {
        try {
            locker.setId(id);
            Locker updatedLocker = lockerService.updateLocker(locker);
            return ResponseEntity.ok(updatedLocker);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocker(@PathVariable Long id) {
        try {
            lockerService.deleteLocker(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{lockerId}/assign/{clientId}")
    public ResponseEntity<Locker> assignLockerToClient(@PathVariable Long lockerId,
                                                       @PathVariable Long clientId) {
        try {
            Locker locker = lockerService.assignLockerToClient(lockerId, clientId);
            return ResponseEntity.ok(locker);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<Void> releaseLocker(@PathVariable Long id) {
        try {
            lockerService.releaseLocker(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<Void> reserveLocker(@PathVariable Long id) {
        try {
            lockerService.reserveLocker(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/cancel-reservation")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        try {
            lockerService.cancelReservation(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/maintenance")
    public ResponseEntity<Void> setLockerToMaintenance(@PathVariable Long id) {
        try {
            lockerService.setLockerToMaintenance(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/repair")
    public ResponseEntity<Void> repairLocker(@PathVariable Long id) {
        try {
            lockerService.repairLocker(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<String> getLockerStats() {
        try {
            String report = lockerService.generateLockerReport();
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countLockers() {
        long count = lockerService.countAllLockers();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/available")
    public ResponseEntity<Long> countAvailableLockers() {
        long count = lockerService.countAvailableLockers();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/occupied")
    public ResponseEntity<Long> countOccupiedLockers() {
        long count = lockerService.countOccupiedLockers();
        return ResponseEntity.ok(count);
    }
}