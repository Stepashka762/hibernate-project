package ru.skillfitbox.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfitbox.entity.Locker;
import ru.skillfitbox.entity.Client;
import ru.skillfitbox.repository.LockerRepository;
import ru.skillfitbox.repository.ClientRepository;
import ru.skillfitbox.service.LockerService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LockerServiceImpl implements LockerService {

    private final LockerRepository lockerRepository;
    private final ClientRepository clientRepository;


    @Override
    @Transactional
    public Locker createLocker(Locker locker) {
        log.info("Creating new locker: {}", locker.getLockerNumber());
        if (locker.getStatus() == null) {
            locker.setStatus(Locker.LockerStatus.AVAILABLE);
        }
        return lockerRepository.save(locker);
    }

    @Override
    public Optional<Locker> getLockerById(Long id) {
        return lockerRepository.findById(id);
    }

    @Override
    public Optional<Locker> getLockerByIdWithClient(Long id) {
        return lockerRepository.findByIdWithClient(id);
    }

    @Override
    public Optional<Locker> getLockerByNumber(String lockerNumber) {
        return lockerRepository.findByLockerNumber(lockerNumber);
    }

    @Override
    public List<Locker> getAllLockers() {
        return lockerRepository.findAll();
    }

    @Override
    public List<Locker> getAllLockers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findAll(pageable).getContent();
    }

    @Override
    public Page<Locker> getAllLockersPage(Pageable pageable) {
        return lockerRepository.findAll(pageable);
    }

    @Override
    public List<Locker> getAllLockersWithClient() {
        return lockerRepository.findAllWithClient();
    }

    @Override
    @Transactional
    public Locker updateLocker(Locker locker) {
        log.info("Updating locker with id: {}", locker.getId());
        return lockerRepository.save(locker);
    }

    @Override
    @Transactional
    public void deleteLocker(Long id) {
        log.info("Deleting locker with id: {}", id);
        lockerRepository.deleteById(id);
    }


    @Override
    public List<Locker> getAvailableLockers() {
        return lockerRepository.findByStatus(Locker.LockerStatus.AVAILABLE);
    }

    @Override
    public List<Locker> getAvailableLockers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findByStatus(Locker.LockerStatus.AVAILABLE, pageable).getContent();
    }

    @Override
    public List<Locker> getOccupiedLockers() {
        return lockerRepository.findByStatus(Locker.LockerStatus.OCCUPIED);
    }

    @Override
    public List<Locker> getOccupiedLockers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("rentStartDate").descending());
        return lockerRepository.findByStatus(Locker.LockerStatus.OCCUPIED, pageable).getContent();
    }

    @Override
    public List<Locker> getReservedLockers() {
        return lockerRepository.findByStatus(Locker.LockerStatus.RESERVED);
    }

    @Override
    public List<Locker> getReservedLockers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findByStatus(Locker.LockerStatus.RESERVED, pageable).getContent();
    }

    @Override
    public List<Locker> getLockersByStatus(Locker.LockerStatus status) {
        return lockerRepository.findByStatus(status);
    }

    @Override
    public List<Locker> getLockersNeedingMaintenance() {
        return lockerRepository.findByStatus(Locker.LockerStatus.MAINTENANCE);
    }

    @Override
    public List<Locker> getLockersNeedingMaintenance(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findByStatus(Locker.LockerStatus.MAINTENANCE, pageable).getContent();
    }

    @Override
    public List<Locker> getLockersOutOfService() {
        return lockerRepository.findByStatus(Locker.LockerStatus.OUT_OF_SERVICE);
    }

    @Override
    public List<Locker> getLockersOutOfService(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findByStatus(Locker.LockerStatus.OUT_OF_SERVICE, pageable).getContent();
    }


    @Override
    @Transactional
    public Locker assignLockerToClient(Long lockerId, Long clientId) {
        return assignLockerToClient(lockerId, clientId, null);
    }

    @Override
    @Transactional
    public Locker assignLockerToClient(Long lockerId, Long clientId, LocalDateTime endDateTime) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);
        Optional<Client> clientOpt = clientRepository.findById(clientId);

        if (lockerOpt.isPresent() && clientOpt.isPresent()) {
            Locker locker = lockerOpt.get();
            Client client = clientOpt.get();

            if (locker.getStatus() == Locker.LockerStatus.AVAILABLE) {
                locker.assignToClient(client);
                locker.setStatus(Locker.LockerStatus.OCCUPIED);
                locker.setRentStartDate(LocalDateTime.now());
                locker.setRentEndDate(endDateTime);

                log.info("Assigned locker {} to client {}", locker.getLockerNumber(), client.getFullName());
                return lockerRepository.save(locker);
            } else {
                throw new IllegalStateException("Locker is not available. Current status: " + locker.getStatus());
            }
        }
        throw new IllegalArgumentException("Locker or client not found");
    }

    @Override
    @Transactional
    public void releaseLocker(Long lockerId) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();

            if (locker.getStatus() == Locker.LockerStatus.OCCUPIED) {
                locker.releaseFromClient();
                locker.setStatus(Locker.LockerStatus.AVAILABLE);
                locker.setRentStartDate(null);
                locker.setRentEndDate(null);

                log.info("Released locker {}", locker.getLockerNumber());
                lockerRepository.save(locker);
            } else {
                throw new IllegalStateException("Locker is not occupied. Current status: " + locker.getStatus());
            }
        } else {
            throw new IllegalArgumentException("Locker not found");
        }
    }


    @Override
    @Transactional
    public void reserveLocker(Long lockerId) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();

            if (locker.getStatus() == Locker.LockerStatus.AVAILABLE) {
                locker.setStatus(Locker.LockerStatus.RESERVED);
                locker.setRentStartDate(LocalDateTime.now());

                log.info("Reserved locker {}", locker.getLockerNumber());
                lockerRepository.save(locker);
            } else {
                throw new IllegalStateException("Locker is not available for reservation. Current status: " + locker.getStatus());
            }
        } else {
            throw new IllegalArgumentException("Locker not found");
        }
    }

    @Override
    @Transactional
    public void cancelReservation(Long lockerId) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();

            if (locker.getStatus() == Locker.LockerStatus.RESERVED) {
                locker.setStatus(Locker.LockerStatus.AVAILABLE);
                locker.setClient(null);
                locker.setRentStartDate(null);
                locker.setRentEndDate(null);

                log.info("Cancelled reservation for locker {}", locker.getLockerNumber());
                lockerRepository.save(locker);
            } else {
                throw new IllegalStateException("Locker is not reserved. Current status: " + locker.getStatus());
            }
        } else {
            throw new IllegalArgumentException("Locker not found");
        }
    }


    @Override
    @Transactional
    public void setLockerToMaintenance(Long lockerId) {
        setLockerMaintenance(lockerId);
    }

    @Override
    @Transactional
    public void setLockerMaintenance(Long lockerId) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();

            String previousStatus = locker.getStatus().name();
            locker.setStatus(Locker.LockerStatus.MAINTENANCE);

            String maintenanceNote = String.format(
                    "Maintenance: Previous status: %s, Date: %s",
                    previousStatus, LocalDateTime.now()
            );

            if (locker.getDescription() != null && !locker.getDescription().isEmpty()) {
                locker.setDescription(locker.getDescription() + "\n" + maintenanceNote);
            } else {
                locker.setDescription(maintenanceNote);
            }

            if (locker.getClient() != null) {
                locker.setClient(null);
                locker.setRentStartDate(null);
                locker.setRentEndDate(null);
            }

            log.info("Marked locker {} for maintenance", locker.getLockerNumber());
            lockerRepository.save(locker);
        } else {
            throw new IllegalArgumentException("Locker not found");
        }
    }

    @Override
    @Transactional
    public void repairLocker(Long lockerId) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();

            if (locker.getStatus() == Locker.LockerStatus.MAINTENANCE ||
                    locker.getStatus() == Locker.LockerStatus.OUT_OF_SERVICE) {

                locker.setStatus(Locker.LockerStatus.AVAILABLE);

                String repairNote = String.format(
                        "Repaired and returned to service. Date: %s",
                        LocalDateTime.now()
                );

                if (locker.getDescription() != null && !locker.getDescription().isEmpty()) {
                    locker.setDescription(locker.getDescription() + "\n" + repairNote);
                } else {
                    locker.setDescription(repairNote);
                }

                log.info("Repaired locker {}", locker.getLockerNumber());
                lockerRepository.save(locker);
            } else {
                throw new IllegalStateException("Locker is not under maintenance or out of service. Current status: " + locker.getStatus());
            }
        } else {
            throw new IllegalArgumentException("Locker not found");
        }
    }

    @Override
    @Transactional
    public void setLockerOutOfService(Long lockerId) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();
            locker.setStatus(Locker.LockerStatus.OUT_OF_SERVICE);

            String outOfServiceNote = String.format(
                    "Out of service. Date: %s",
                    LocalDateTime.now()
            );

            if (locker.getDescription() != null && !locker.getDescription().isEmpty()) {
                locker.setDescription(locker.getDescription() + "\n" + outOfServiceNote);
            } else {
                locker.setDescription(outOfServiceNote);
            }

            if (locker.getClient() != null) {
                locker.setClient(null);
                locker.setRentStartDate(null);
                locker.setRentEndDate(null);
            }

            log.info("Marked locker {} out of service", locker.getLockerNumber());
            lockerRepository.save(locker);
        } else {
            throw new IllegalArgumentException("Locker not found");
        }
    }


    @Override
    public long countAllLockers() {
        return lockerRepository.count();
    }

    @Override
    public long countAvailableLockers() {
        return lockerRepository.countByStatus(Locker.LockerStatus.AVAILABLE);
    }

    @Override
    public long countOccupiedLockers() {
        return lockerRepository.countByStatus(Locker.LockerStatus.OCCUPIED);
    }

    @Override
    public long countReservedLockers() {
        return lockerRepository.countByStatus(Locker.LockerStatus.RESERVED);
    }

    @Override
    public long countMaintenanceLockers() {
        return lockerRepository.countByStatus(Locker.LockerStatus.MAINTENANCE);
    }

    @Override
    public long countOutOfServiceLockers() {
        return lockerRepository.countByStatus(Locker.LockerStatus.OUT_OF_SERVICE);
    }

    @Override
    public long countByStatus(Locker.LockerStatus status) {
        return lockerRepository.countByStatus(status);
    }

    @Override
    public long countLockersWithKey() {
        return lockerRepository.countByHasKey(true);
    }

    @Override
    public long countLockersWithoutKey() {
        return lockerRepository.countByHasKey(false);
    }

    @Override
    public List<String> getStatusStatistics() {
        return lockerRepository.getStatusStatistics();
    }


    @Override
    public List<Locker> searchLockers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllLockers();
        }
        return lockerRepository.searchLockers(query);
    }

    @Override
    public List<Locker> searchLockers(String search, Locker.LockerStatus status, Boolean hasKey, String location, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        if (search != null || status != null || hasKey != null || location != null) {
            return lockerRepository.searchLockers(search, status, hasKey, location, pageable).getContent();
        }
        return lockerRepository.findAll(pageable).getContent();
    }

    @Override
    public boolean existsByLockerNumber(String lockerNumber) {
        return lockerRepository.existsByLockerNumber(lockerNumber);
    }


    @Override
    public boolean isLockerAvailable(Long lockerId) {
        Optional<Locker> locker = getLockerById(lockerId);
        return locker.isPresent() && locker.get().getStatus() == Locker.LockerStatus.AVAILABLE;
    }

    @Override
    public boolean isLockerOccupied(Long lockerId) {
        Optional<Locker> locker = getLockerById(lockerId);
        return locker.isPresent() && locker.get().getStatus() == Locker.LockerStatus.OCCUPIED;
    }

    @Override
    public boolean canAssignLocker(Long lockerId, Long clientId) {
        Optional<Locker> lockerOpt = getLockerById(lockerId);
        Optional<Client> clientOpt = clientRepository.findById(clientId);

        if (lockerOpt.isPresent() && clientOpt.isPresent()) {
            Locker locker = lockerOpt.get();
            Client client = clientOpt.get();

            boolean lockerAvailable = locker.isAvailable();
            boolean clientHasNoLocker = !client.hasLocker();
            boolean clientActive = client.isActive() && !client.getArchived();

            return lockerAvailable && clientHasNoLocker && clientActive;
        }

        return false;
    }


    @Override
    public List<Locker> getLockersByLocation(String location) {
        return lockerRepository.findByLocationContainingIgnoreCase(location);
    }

    @Override
    public List<Locker> getLockersByLocation(String location, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findByLocationContainingIgnoreCase(location, pageable).getContent();
    }

    @Override
    public List<Locker> getLockersWithKey() {
        return lockerRepository.findByHasKey(true);
    }

    @Override
    public List<Locker> getLockersWithKey(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findByHasKey(true, pageable).getContent();
    }

    @Override
    public List<Locker> getLockersWithoutKey() {
        return lockerRepository.findByHasKey(false);
    }

    @Override
    public List<Locker> getLockersWithoutKey(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lockerNumber").ascending());
        return lockerRepository.findByHasKey(false, pageable).getContent();
    }

    @Override
    public List<Locker> getAvailableLockersWithKey() {
        return lockerRepository.findAvailableWithKey();
    }

    @Override
    public List<Locker> getAvailableLockersWithoutKey() {
        return lockerRepository.findAvailableWithoutKey();
    }

    @Override
    public List<Locker> getAvailableLockersBySize(String size) {
        return lockerRepository.findAvailableBySize(size);
    }

    @Override
    public List<Locker> getAvailableLockersBySizeAndLocation(String size, String location) {
        return lockerRepository.findAvailableBySizeAndLocation(size, location);
    }

    @Override
    public List<Locker> getAvailableLockersByPriceRange(Double minPrice, Double maxPrice) {
        return lockerRepository.findAvailableByPriceRange(minPrice, maxPrice);
    }

    @Override
    public List<Locker> getLockersWithExpiredRental() {
        return lockerRepository.findLockersWithExpiredRental();
    }

    @Override
    public List<Locker> getMostExpensiveLockers() {
        return lockerRepository.findMostExpensiveLockers();
    }

    @Override
    public List<Locker> getLockersByClientId(Long clientId) {
        return lockerRepository.findByClientId(clientId);
    }

    @Override
    public List<Locker> getLockersNeedingAttention() {
        List<Locker> allLockers = getAllLockers();
        return allLockers.stream()
                .filter(l -> {
                    if (l.isRentalEndingSoon()) return true;
                    if (l.getStatus() == Locker.LockerStatus.OUT_OF_SERVICE) return true;
                    if (l.getStatus() == Locker.LockerStatus.MAINTENANCE) {
                        return l.getUpdatedAt() != null &&
                                l.getUpdatedAt().isBefore(LocalDateTime.now().minusDays(7));
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Locker> getMostOccupiedLockers(int limit) {
        return getOccupiedLockers().stream()
                .filter(l -> l.getRentStartDate() != null)
                .sorted((l1, l2) -> l2.getRentStartDate().compareTo(l1.getRentStartDate()))
                .limit(limit)
                .collect(Collectors.toList());
    }


    @Override
    @Transactional
    public Locker setRentalDates(Long lockerId, LocalDateTime startDate, LocalDateTime endDate) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();

            if (locker.getStatus() == Locker.LockerStatus.OCCUPIED ||
                    locker.getStatus() == Locker.LockerStatus.RESERVED) {

                locker.setRentStartDate(startDate);
                locker.setRentEndDate(endDate);

                log.info("Set rental dates for locker {}: {} to {}",
                        locker.getLockerNumber(), startDate, endDate);
                return lockerRepository.save(locker);
            } else {
                throw new IllegalStateException("Cannot set rental dates for locker with status: " + locker.getStatus());
            }
        }
        throw new IllegalArgumentException("Locker not found");
    }

    @Override
    @Transactional
    public Locker extendRental(Long lockerId, int additionalDays) {
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (lockerOpt.isPresent()) {
            Locker locker = lockerOpt.get();

            if (locker.getStatus() == Locker.LockerStatus.OCCUPIED &&
                    locker.getRentEndDate() != null) {

                LocalDateTime newEndDate = locker.getRentEndDate().plusDays(additionalDays);
                locker.setRentEndDate(newEndDate);

                log.info("Extended rental for locker {} by {} days. New end date: {}",
                        locker.getLockerNumber(), additionalDays, newEndDate);
                return lockerRepository.save(locker);
            } else {
                throw new IllegalStateException("Cannot extend rental for locker with status: " + locker.getStatus());
            }
        }
        throw new IllegalArgumentException("Locker not found");
    }


    @Override
    public String generateLockerReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== ОТЧЕТ ПО ШКАФЧИКАМ ===\n");
        report.append("Всего шкафчиков: ").append(countAllLockers()).append("\n");
        report.append("Свободных: ").append(countAvailableLockers()).append("\n");
        report.append("Занятых: ").append(countOccupiedLockers()).append("\n");
        report.append("Забронированных: ").append(countReservedLockers()).append("\n");
        report.append("На обслуживании: ").append(countMaintenanceLockers()).append("\n");
        report.append("Неисправных: ").append(countOutOfServiceLockers()).append("\n");
        report.append("С ключами: ").append(countLockersWithKey()).append("\n");
        report.append("Без ключей: ").append(countLockersWithoutKey()).append("\n");
        report.append("Прогнозируемый месячный доход: $").append(String.format("%.2f", calculateEstimatedRevenue())).append("\n");
        report.append("========================");

        return report.toString();
    }

    @Override
    public void printLockerReport() {
        log.info("=== LOCKER REPORT ===");
        log.info("Status: {}", String.join(", ", getStatusStatistics()));
        log.info("Total estimated monthly revenue: ${}", calculateEstimatedRevenue());
        log.info("=== END REPORT ===");
    }

    @Override
    public Double calculateEstimatedRevenue() {
        List<Locker> occupiedLockers = getOccupiedLockers();
        double revenue = 0.0;

        for (Locker locker : occupiedLockers) {
            if (locker.getMonthlyRate() != null) {
                revenue += locker.getMonthlyRate();
            }
        }

        return revenue;
    }


    @Override
    public int getTotalPages(int size) {
        long total = countAllLockers();
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getAvailablePages(int size) {
        long total = countAvailableLockers();
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getOccupiedPages(int size) {
        long total = countOccupiedLockers();
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getReservedPages(int size) {
        long total = countReservedLockers();
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getMaintenancePages(int size) {
        long total = countMaintenanceLockers();
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getOutOfServicePages(int size) {
        long total = countOutOfServiceLockers();
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getLocationPages(String location, int size) {
        long total = lockerRepository.countByLocationContainingIgnoreCase(location);
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getWithKeyPages(int size) {
        long total = countLockersWithKey();
        return (int) Math.ceil((double) total / size);
    }

    @Override
    public int getWithoutKeyPages(int size) {
        long total = countLockersWithoutKey();
        return (int) Math.ceil((double) total / size);
    }


    @Override
    public Map<String, Long> getLockersByLocationDistribution() {
        List<Locker> allLockers = getAllLockers();
        return allLockers.stream()
                .collect(Collectors.groupingBy(
                        Locker::getLocation,
                        Collectors.counting()
                ));
    }

    @Override
    public Double getAverageDailyRate() {
        List<Locker> allLockers = getAllLockers();
        return allLockers.stream()
                .filter(l -> l.getDailyRate() != null)
                .mapToDouble(Locker::getDailyRate)
                .average()
                .orElse(0.0);
    }

    @Override
    public Double getAverageMonthlyRate() {
        List<Locker> allLockers = getAllLockers();
        return allLockers.stream()
                .filter(l -> l.getMonthlyRate() != null)
                .mapToDouble(Locker::getMonthlyRate)
                .average()
                .orElse(0.0);
    }


    @Override
    public String generateNextLockerNumber(String prefix) {
        List<Locker> lockers = getAllLockers();
        long maxNumber = lockers.stream()
                .map(Locker::getLockerNumber)
                .filter(num -> num.startsWith(prefix))
                .map(num -> num.substring(prefix.length()))
                .filter(num -> num.matches("\\d+"))
                .mapToLong(Long::parseLong)
                .max()
                .orElse(0L);

        return prefix + (maxNumber + 1);
    }


    @Override
    @Transactional
    public void releaseAllExpiredLockers() {
        List<Locker> expiredLockers = getLockersWithExpiredRental();

        for (Locker locker : expiredLockers) {
            try {
                releaseLocker(locker.getId());
                log.info("Released expired locker: {}", locker.getLockerNumber());
            } catch (Exception e) {
                log.error("Error releasing locker {}: {}", locker.getLockerNumber(), e.getMessage());
            }
        }
    }
}