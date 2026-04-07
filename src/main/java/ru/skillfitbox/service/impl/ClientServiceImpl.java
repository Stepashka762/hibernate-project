package ru.skillfitbox.service.impl;

import java.util.Map;
import java.util.HashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfitbox.entity.AdditionalService;
import ru.skillfitbox.entity.Client;
import ru.skillfitbox.entity.Locker;
import ru.skillfitbox.entity.Trainer;
import ru.skillfitbox.entity.MembershipType;
import ru.skillfitbox.repository.AdditionalServiceRepository;
import ru.skillfitbox.repository.ClientRepository;
import ru.skillfitbox.repository.LockerRepository;
import ru.skillfitbox.repository.TrainerRepository;
import ru.skillfitbox.service.ClientService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final TrainerRepository trainerRepository;
    private final AdditionalServiceRepository additionalServiceRepository;
    private final LockerRepository lockerRepository;


    @Override
    @Transactional
    public Client createClient(Client client) {
        log.info("Creating new client: {}", client.getFullName());
        return clientRepository.save(client);
    }

    @Override
    public Optional<Client> getClientById(Long id) {
        return clientRepository.findById(id);
    }

    @Override
    public Optional<Client> getClientDetailById(Long id) {
        return clientRepository.findDetailById(id);
    }


    @Override
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Override
    public Page<Client> getAllClients(Pageable pageable) {
        return clientRepository.findAll(pageable);
    }

    @Override
    @Transactional
    public Client updateClient(Client client) {
        log.info("Updating client with id: {}", client.getId());
        return clientRepository.save(client);
    }

    @Override
    @Transactional
    public void deleteClient(Long id) {
        log.info("Deleting client with id: {}", id);
        clientRepository.deleteById(id);
    }


    @Override
    public long countAllClients() {
        return clientRepository.countAllClients();
    }

    @Override
    public long countActiveClients() {
        return clientRepository.countActiveClients();
    }

    @Override
    public long countInactiveClients() {
        return clientRepository.countByActive(false);
    }


    @Override
    public long countClientsWithTrainer() {
        return clientRepository.countByTrainerIsNotNull();
    }

    @Override
    public long countClientsWithoutTrainer() {
        return clientRepository.countByTrainerIsNull();
    }

    @Override
    public long countClientsByMembershipType(MembershipType membershipType) {
        return clientRepository.countByMembershipType(membershipType);
    }

    @Override
    public long countByActive(boolean active) {
        return clientRepository.countByActive(active);
    }


    @Override
    public List<Client> searchClients(String query) {
        return clientRepository.searchByNameOrSurname(query);
    }

    @Override
    public boolean existsByEmail(String email) {
        return clientRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return clientRepository.existsByPhone(phone);
    }

    @Override
    public Optional<Client> getClientByEmail(String email) {
        return clientRepository.findByEmail(email);
    }

    @Override
    public Optional<Client> getClientByPhone(String phone) {
        return clientRepository.findByPhone(phone);
    }


    @Override
    @Transactional
    public void assignTrainerToClient(Long clientId, Long trainerId) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);
        Optional<Trainer> trainerOpt = trainerRepository.findById(trainerId);

        if (clientOpt.isEmpty()) {
            throw new IllegalArgumentException("Клиент не найден с ID: " + clientId);
        }
        if (trainerOpt.isEmpty()) {
            throw new IllegalArgumentException("Тренер не найден с ID: " + trainerId);
        }

        Client client = clientOpt.get();
        Trainer trainer = trainerOpt.get();

        if (client.getTrainer() != null && client.getTrainer().getId().equals(trainerId)) {
            throw new IllegalStateException("Клиент уже имеет этого тренера");
        }

        if (!trainer.isActive() || trainer.getStatus() != Trainer.TrainerStatus.WORKING) {
            throw new IllegalStateException("Тренер не доступен для назначения");
        }

        client.setTrainer(trainer);
        clientRepository.save(client);

        log.info("Назначен тренер {} клиенту {}", trainer.getFullName(), client.getFullName());
    }

    @Override
    @Transactional
    public void removeTrainerFromClient(Long clientId) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);

        if (clientOpt.isEmpty()) {
            throw new IllegalArgumentException("Клиент не найден с ID: " + clientId);
        }

        Client client = clientOpt.get();

        if (client.getTrainer() == null) {
            throw new IllegalStateException("У клиента нет назначенного тренера");
        }

        String trainerName = client.getTrainer().getFullName();
        client.setTrainer(null);
        clientRepository.save(client);

        log.info("Отвязан тренер {} от клиента {}", trainerName, client.getFullName());
    }

    @Override
    public List<Client> getClientsByTrainerId(Long trainerId) {
        return clientRepository.findByTrainerId(trainerId);
    }

    @Override
    public List<Client> getClientsWithoutTrainer() {
        return clientRepository.findByTrainerIsNull();
    }


    @Override
    public List<Client> getClientsWithMembership() {
        try {
            return clientRepository.findByMembershipTypeNotNullAndActiveTrue();
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов с абонементами", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Client> getClientsWithExpiringMembership() {
        try {
            LocalDate today = LocalDate.now();
            LocalDate weekFromNow = today.plusDays(7);
            return clientRepository.findByMembershipEndDateBetweenAndActiveTrue(today, weekFromNow);
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов с истекающими абонементами", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Client> getClientsWithExpiringMembership(int daysBefore) {
        try {
            LocalDate today = LocalDate.now();
            LocalDate targetDate = today.plusDays(daysBefore);
            return clientRepository.findByMembershipEndDateBetweenAndActiveTrue(today, targetDate);
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов с истекающими абонементами за {} дней", daysBefore, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Client> getClientsWithExpiredMembership() {
        try {
            return clientRepository.findByMembershipEndDateBeforeAndActiveTrue(LocalDate.now());
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов с просроченными абонементами", e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public void updateMembership(Long clientId, MembershipType membershipType) {
        Optional<Client> clientOpt = getClientById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.setMembership(membershipType);
            updateClient(client);
            log.info("Updated membership for client {} to {}", client.getFullName(), membershipType);
        }
    }

    @Override
    @Transactional
    public void extendMembership(Long clientId, int days) {
        Optional<Client> clientOpt = getClientById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.extendMembership(days);
            updateClient(client);
            log.info("Extended membership for client {} by {} days", client.getFullName(), days);
        }
    }

    @Override
    public boolean isMembershipExpired(Long clientId) {
        Optional<Client> client = clientRepository.findById(clientId);
        return client.map(Client::isMembershipExpired).orElse(false);
    }

    @Override
    public boolean isMembershipExpiringSoon(Long clientId) {
        Optional<Client> client = clientRepository.findById(clientId);
        return client.map(Client::isMembershipExpiringSoon).orElse(false);
    }

    @Override
    public long getDaysUntilMembershipExpiry(Long clientId) {
        Optional<Client> client = clientRepository.findById(clientId);
        if (client.isPresent() && client.get().getMembershipEndDate() != null) {
            return ChronoUnit.DAYS.between(
                    LocalDate.now(),
                    client.get().getMembershipEndDate()
            );
        }
        return -1;
    }


    @Override
    @Transactional
    public void activateClient(Long id) {
        clientRepository.findById(id).ifPresent(client -> {
            client.setActive(true);
            clientRepository.save(client);
            log.info("Client activated: {}", client.getFullName());
        });
    }

    @Override
    @Transactional
    public void deactivateClient(Long id) {
        clientRepository.findById(id).ifPresent(client -> {
            client.setActive(false);
            clientRepository.save(client);
            log.info("Client deactivated: {}", client.getFullName());
        });
    }

    @Override
    @Transactional
    public void archiveClient(Long clientId) {
        Optional<Client> clientOpt = getClientById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.archive();
            updateClient(client);
            log.info("Archived client {}", client.getFullName());
        }
    }

    @Override
    @Transactional
    public void restoreClient(Long clientId) {
        Optional<Client> clientOpt = getClientById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.restore();
            updateClient(client);
            log.info("Restored client {}", client.getFullName());
        }
    }

    @Override
    @Transactional
    public void activateClients(List<Long> clientIds) {
        for (Long clientId : clientIds) {
            activateClient(clientId);
        }
        log.info("Activated {} clients", clientIds.size());
    }

    @Override
    @Transactional
    public void deactivateClients(List<Long> clientIds) {
        for (Long clientId : clientIds) {
            deactivateClient(clientId);
        }
        log.info("Deactivated {} clients", clientIds.size());
    }

    @Override
    public List<Client> getClientsByActivityStatus(Boolean active) {
        if (active == null) {
            return clientRepository.findAll();
        }
        return clientRepository.findByActive(active);
    }

    @Override
    public List<Client> getActiveClients() {
        try {
            return clientRepository.findActiveClients();
        } catch (Exception e) {
            log.error("Ошибка при получении активных клиентов", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Client> getInactiveClients(int daysThreshold) {
        LocalDate thresholdDate = LocalDate.now().minusDays(daysThreshold);
        return clientRepository.findAll().stream()
                .filter(client -> client.getLastVisitDate() != null)
                .filter(client -> client.getLastVisitDate().isBefore(thresholdDate))
                .collect(Collectors.toList());
    }


    @Override
    public List<Client> getClientsWithBirthdayToday() {
        return clientRepository.findClientsWithBirthdayToday();
    }

    @Override
    public List<Client> getBirthdayClients() {
        return clientRepository.findWithBirthdayToday();
    }

    @Override
    public List<Client> getClientsWithBirthdayThisMonth() {
        return clientRepository.findClientsWithBirthdaysThisMonth();
    }


    @Override
    @Transactional
    public Client addClientVisit(Long clientId) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);

        if (clientOpt.isEmpty()) {
            throw new IllegalArgumentException("Клиент не найден с ID: " + clientId);
        }

        Client client = clientOpt.get();

        if (!client.isActive()) {
            throw new IllegalStateException("Невозможно добавить посещение неактивному клиенту: " + client.getFullName());
        }

        client.setTotalVisits((client.getTotalVisits() != null ? client.getTotalVisits() : 0) + 1);
        client.setLastVisitDate(LocalDate.now());
        client.setLoyaltyPoints((client.getLoyaltyPoints() != null ? client.getLoyaltyPoints() : 0) + 1);

        Client savedClient = clientRepository.save(client);

        log.info("Добавлено посещение для клиента {} (всего посещений: {}, баллы лояльности: {})",
                client.getFullName(), savedClient.getTotalVisits(), savedClient.getLoyaltyPoints());

        return savedClient;
    }

    @Override
    @Transactional
    public Client addLoyaltyPoints(Long clientId, Integer points) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);

        if (clientOpt.isEmpty()) {
            throw new IllegalArgumentException("Клиент не найден с ID: " + clientId);
        }

        Client client = clientOpt.get();

        if (points == null || points <= 0) {
            throw new IllegalArgumentException("Количество баллов должно быть положительным числом");
        }

        client.setLoyaltyPoints((client.getLoyaltyPoints() != null ? client.getLoyaltyPoints() : 0) + points);

        Client savedClient = clientRepository.save(client);

        log.info("Добавлено {} баллов лояльности клиенту {} (всего: {})",
                points, client.getFullName(), savedClient.getLoyaltyPoints());

        return savedClient;
    }

    @Override
    public List<Client> getFrequentVisitors(int visitThreshold) {
        return clientRepository.findAll().stream()
                .filter(client -> client.getTotalVisits() != null && client.getTotalVisits() >= visitThreshold)
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> getClientsWithAboveAverageVisits() {
        try {
            return clientRepository.findClientsWithAboveAverageVisits();
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов с посещениями выше среднего", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Client> getHighLoyaltyClients(int threshold) {
        return clientRepository.findAll().stream()
                .filter(client -> client.getLoyaltyPoints() != null && client.getLoyaltyPoints() >= threshold)
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> getClientsByLoyaltyPointsRange(Integer minPoints, Integer maxPoints) {
        try {
            return clientRepository.findByLoyaltyPointsRange(minPoints, maxPoints);
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов по диапазону баллов", e);
            return new ArrayList<>();
        }
    }


    @Override
    public List<Client> getAllClientsSortedBySurname() {
        return clientRepository.findAllByOrderBySurnameAsc();
    }

    @Override
    public List<Client> getRecentlyAddedClients(boolean activeOnly) {
        if (activeOnly) {
            return clientRepository.findByActiveOrderByCreatedAtDesc(true);
        } else {
            return clientRepository.findAllByOrderByCreatedAtDesc();
        }
    }


    @Override
    public List<Client> getClientsByMembershipType(MembershipType membershipType) { // ИЗМЕНЕНО
        if (membershipType == null) {
            return clientRepository.findByMembershipTypeNotNull();
        }
        return clientRepository.findByMembershipType(membershipType);
    }


    @Override
    public List<Client> getClientsWithLocker() {
        try {
            return clientRepository.findWithLocker();
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов со шкафчиками", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Client> getClientsWithoutLocker() {
        try {
            return clientRepository.findWithoutLocker();
        } catch (Exception e) {
            log.error("Ошибка при получении клиентов без шкафчиков", e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public Client assignLockerToClient(Long clientId, Long lockerId) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);
        Optional<Locker> lockerOpt = lockerRepository.findById(lockerId);

        if (clientOpt.isEmpty() || lockerOpt.isEmpty()) {
            throw new IllegalArgumentException("Клиент или шкафчик не найден");
        }

        Client client = clientOpt.get();
        Locker locker = lockerOpt.get();


        if (!locker.isAvailable()) {
            throw new IllegalStateException("Шкафчик " + locker.getLockerNumber() + " недоступен. Статус: " + locker.getStatusDisplay());
        }


        if (client.getLocker() != null) {
            throw new IllegalStateException("У клиента " + client.getFullName() + " уже есть шкафчик");
        }


        if (!client.isActive()) {
            throw new IllegalStateException("Клиент " + client.getFullName() + " неактивен");
        }

        if (client.getLocker() != null) {
            Locker currentLocker = client.getLocker();
            currentLocker.setClient(null);
            currentLocker.setStatus(Locker.LockerStatus.AVAILABLE);
            currentLocker.setRentStartDate(null);
            currentLocker.setRentEndDate(null);
            lockerRepository.save(currentLocker);
        }


        client.assignLocker(locker);
        locker.setClient(client);
        locker.setStatus(Locker.LockerStatus.OCCUPIED);
        locker.setRentStartDate(LocalDateTime.now());

        clientRepository.save(client);
        lockerRepository.save(locker);

        log.info("Назначен шкафчик {} клиенту {}", locker.getLockerNumber(), client.getFullName());
        return client;
    }

    @Override
    @Transactional
    public void removeLockerFromClient(Long clientId) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);

        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();

            if (client.getLocker() != null) {
                Locker locker = client.getLocker();
                client.removeLocker();
                locker.setClient(null);
                locker.setStatus(Locker.LockerStatus.AVAILABLE);
                locker.setRentStartDate(null);
                locker.setRentEndDate(null);

                clientRepository.save(client);
                lockerRepository.save(locker);

                log.info("Удален шкафчик у клиента {}", client.getFullName());
            }
        }
    }


    @Override
    public String getClientStatistics() {
        long total = countAllClients();
        long active = countActiveClients();
        long inactive = countInactiveClients();
        long withTrainer = countClientsWithTrainer();
        long withoutTrainer = countClientsWithoutTrainer();
        Long totalVisits = getTotalVisits();
        Long totalPoints = getTotalLoyaltyPoints();

        return String.format(
                "Всего клиентов: %d | Активных: %d | Неактивных: %d | " +
                        "С тренером: %d | Без тренера: %d | " +
                        "Всего посещений: %d | Всего баллов: %d",
                total, active, inactive, withTrainer, withoutTrainer, totalVisits, totalPoints
        );
    }

    @Override
    public Double getAverageAge() {
        return getAverageClientAge();
    }

    @Override
    public Long getTotalVisits() {
        Long total = clientRepository.getTotalVisits();
        return total != null ? total : 0L;
    }

    @Override
    public Long getTotalLoyaltyPoints() {
        Long total = clientRepository.getTotalLoyaltyPoints();
        return total != null ? total : 0L;
    }

    @Override
    public double getAverageVisitsPerWeek(Long clientId) {
        Optional<Client> clientOpt = getClientById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            return client.getAverageVisitsPerWeek() != null ? client.getAverageVisitsPerWeek() : 0.0;
        }
        return 0.0;
    }

    @Override
    public double getTotalRevenueFromClient(Long clientId) {
        Optional<Client> clientOpt = getClientById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            return client.getTotalServicesCostWithDiscount();
        }
        return 0.0;
    }


    public Double getAverageClientAge() {
        return clientRepository.getAverageClientAge();
    }

    public long countClientsByTrainerId(Long trainerId) {
        return clientRepository.countClientsByTrainerId(trainerId);
    }

    public List<Object[]> getTopTrainersByClientCount(int limit) {
        return clientRepository.findTopTrainersByClientCount(limit);
    }

    public List<Client> getRecentlyAddedClients(int limit) {
        return clientRepository.findRecentlyAddedClients(limit);
    }

    public List<Client> getMostActiveClients() {
        return clientRepository.findMostActiveClients(10);
    }

    public List<Client> getClientsWithMostLoyaltyPoints() {
        return clientRepository.findClientsWithMostLoyaltyPoints(10);
    }

    public List<Client> getClientsWithRecentVisits() {
        return clientRepository.findClientsWithRecentVisits();
    }

    public List<Client> getClientsWithServices() {
        return clientRepository.findClientsWithServices();
    }

    public List<Client> getClientsWithoutServices() {
        return clientRepository.findClientsWithoutServices();
    }

    public List<Client> getClientsByAgeRange(Integer minAge, Integer maxAge) {
        if (minAge == null && maxAge == null) {
            return clientRepository.findAll();
        } else if (minAge != null && maxAge != null) {
            return clientRepository.findClientsByAgeRange(minAge, maxAge);
        } else if (minAge != null) {
            return clientRepository.findClientsByMinAge(minAge);
        } else {
            return clientRepository.findClientsByMaxAge(maxAge);
        }
    }

    public List<Client> getClientsByMinAge(Integer minAge) {
        return clientRepository.findClientsByMinAge(minAge);
    }

    public List<Client> getClientsByMaxAge(Integer maxAge) {
        return clientRepository.findClientsByMaxAge(maxAge);
    }

    @Transactional
    public void addServiceToClient(Long clientId, Long serviceId) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);
        Optional<AdditionalService> serviceOpt = additionalServiceRepository.findById(serviceId);

        if (clientOpt.isPresent() && serviceOpt.isPresent()) {
            Client client = clientOpt.get();
            AdditionalService service = serviceOpt.get();

            if (!client.hasService(service)) {
                client.addService(service);
                clientRepository.save(client);
                log.info("Added service {} to client {}", service.getName(), client.getFullName());
            }
        }
    }

    @Transactional
    public void removeServiceFromClient(Long clientId, Long serviceId) {
        Optional<Client> clientOpt = clientRepository.findById(clientId);
        Optional<AdditionalService> serviceOpt = additionalServiceRepository.findById(serviceId);

        if (clientOpt.isPresent() && serviceOpt.isPresent()) {
            Client client = clientOpt.get();
            AdditionalService service = serviceOpt.get();

            if (client.hasService(service)) {
                client.removeService(service);
                clientRepository.save(client);
                log.info("Removed service {} from client {}", service.getName(), client.getFullName());
            }
        }
    }

    public List<Client> getClientsByTrainer(Trainer trainer) {
        return clientRepository.findByTrainer(trainer);
    }

    public boolean existsById(Long id) {
        return clientRepository.existsById(id);
    }

    public List<Client> searchClientsByAddress(String addressQuery) {
        return clientRepository.findByAddressContainingIgnoreCase(addressQuery);
    }

    public void printMembershipStatistics() {
        for (MembershipType type : MembershipType.values()) {
            long count = countClientsByMembershipType(type);
            log.info("{}: {} клиентов", type.getDisplayName(), count);
        }
    }

    public List<Client> getClientsByActiveAndMembershipType(boolean active, MembershipType membershipType) {
        return clientRepository.findByActiveAndMembershipType(active, membershipType);
    }

    public List<Client> getClientsWithLastVisitBefore(LocalDate date) {
        return clientRepository.findClientsWithLastVisitBefore(date);
    }

    public long countClientsByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return clientRepository.countByCreatedAtBetween(startDate, endDate);
    }

    public List<Client> getClientsWithExpiringMemberships(int limit) {
        List<Client> all = getClientsWithExpiringMembership();
        return all.stream().limit(limit).collect(Collectors.toList());
    }

    public List<Client> getClientsWithExpiredMemberships(int limit) {
        List<Client> all = getClientsWithExpiredMembership();
        return all.stream().limit(limit).collect(Collectors.toList());
    }

    public List<Client> getClientsWithBirthdayToday(int limit) {
        List<Client> all = getClientsWithBirthdayToday();
        return all.stream().limit(limit).collect(Collectors.toList());
    }

    public long[] getMembershipTypeCounts() {
        MembershipType[] types = MembershipType.values();
        long[] counts = new long[types.length];

        for (int i = 0; i < types.length; i++) {
            counts[i] = countClientsByMembershipType(types[i]);
        }

        return counts;
    }

    public long[] getAgeGroupCounts() {
        long[] ageGroups = new long[5];

        List<Client> allClients = getAllClients();
        for (Client client : allClients) {
            if (client.getBirthday() != null) {
                int age = LocalDate.now().getYear() - client.getBirthday().getYear();
                if (age < 20) ageGroups[0]++;
                else if (age < 30) ageGroups[1]++;
                else if (age < 40) ageGroups[2]++;
                else if (age < 50) ageGroups[3]++;
                else ageGroups[4]++;
            }
        }

        return ageGroups;
    }

    public List<Client> getClientsWithRecentVisits(int days) {
        LocalDate sinceDate = LocalDate.now().minusDays(days);
        return clientRepository.findAll().stream()
                .filter(client -> client.getLastVisitDate() != null)
                .filter(client -> client.getLastVisitDate().isAfter(sinceDate))
                .collect(Collectors.toList());
    }

    public boolean clientHasLocker(Long clientId) {
        Optional<Client> client = getClientById(clientId);
        return client.map(c -> c.getLocker() != null).orElse(false);
    }

    public Locker getClientLocker(Long clientId) {
        Optional<Client> client = getClientById(clientId);
        return client.map(Client::getLocker).orElse(null);
    }

    public List<Client> getAllClientsSortedBySurnameAndName() {
        try {
            return clientRepository.findAllByOrderBySurnameAscNameAsc();
        } catch (Exception e) {
            log.error("Ошибка при получении отсортированных клиентов", e);
            return new ArrayList<>();
        }
    }

    public List<Client> getRecentlyAddedActiveClients(boolean activeOnly) {
        try {
            LocalDate monthAgo = LocalDate.now().minusMonths(1);
            List<Client> recentClients = clientRepository.findRecentlyRegistered(monthAgo);

            if (activeOnly) {
                return recentClients.stream()
                        .filter(Client::isActive)
                        .collect(Collectors.toList());
            }
            return recentClients;
        } catch (Exception e) {
            log.error("Ошибка при получении недавно добавленных клиентов", e);
            return new ArrayList<>();
        }
    }

    @Transactional
    public Client createTestClient() {
        Client client = new Client();
        client.setName("Тест");
        client.setSurname("Клиент");
        client.setPhone("+79991234567");
        client.setEmail("test@example.com");
        client.setActive(true);
        return createClient(client);
    }

    @Transactional
    public void deleteAllClients() {
        clientRepository.deleteAll();
        log.info("All clients deleted");
    }

    @Transactional
    public void generateTestClients(int count) {
        String[] names = {"Иван", "Петр", "Сергей", "Алексей", "Дмитрий", "Анна", "Мария", "Елена", "Ольга", "Наталья"};
        String[] surnames = {"Иванов", "Петров", "Сидоров", "Смирнов", "Кузнецов", "Попов", "Васильев", "Соколов", "Михайлов", "Новиков"};

        for (int i = 0; i < count; i++) {
            Client client = new Client();
            client.setName(names[i % names.length]);
            client.setSurname(surnames[i % surnames.length]);
            client.setPhone("+7999" + (1000000 + i));
            client.setEmail("client" + i + "@example.com");
            client.setActive(i % 4 != 0);
            client.setTotalVisits(i * 3);
            client.setLoyaltyPoints(i * 10);
            clientRepository.save(client);
        }
        log.info("Generated {} test clients", count);
    }


    @Transactional
    public Client assignLockerToClientViaLockerService(Long clientId, Long lockerId) {
        return assignLockerToClient(clientId, lockerId);
    }

    public Page<Client> getActiveClients(Pageable pageable) {
        List<Client> activeClients = clientRepository.findByActive(true);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), activeClients.size());

        return new PageImpl<>(
                activeClients.subList(start, end),
                pageable,
                activeClients.size()
        );
    }


    public List<AdditionalService> getClientServices(Long clientId) {
        Optional<Client> clientOpt = getClientById(clientId);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            return client.getServices() != null ? new ArrayList<>(client.getServices()) : new ArrayList<>();
        }
        return new ArrayList<>();
    }

    public boolean clientHasService(Long clientId, Long serviceId) {
        Optional<Client> clientOpt = getClientById(clientId);
        Optional<AdditionalService> serviceOpt = additionalServiceRepository.findById(serviceId);

        if (clientOpt.isPresent() && serviceOpt.isPresent()) {
            return clientOpt.get().hasService(serviceOpt.get());
        }
        return false;
    }


    public Map<String, Long> getMembershipDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        for (MembershipType type : MembershipType.values()) { // ИЗМЕНЕНО
            distribution.put(type.getDisplayName(), countClientsByMembershipType(type));
        }
        return distribution;
    }

    public Map<String, Long> getAgeDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        List<Client> allClients = getAllClients();

        for (Client client : allClients) {
            if (client.getBirthday() != null) {
                int age = LocalDate.now().getYear() - client.getBirthday().getYear();
                String ageGroup = getAgeGroup(age);
                distribution.put(ageGroup, distribution.getOrDefault(ageGroup, 0L) + 1);
            }
        }

        return distribution;
    }

    private String getAgeGroup(int age) {
        if (age < 18) return "До 18";
        if (age < 25) return "18-24";
        if (age < 35) return "25-34";
        if (age < 45) return "35-44";
        if (age < 55) return "45-54";
        if (age < 65) return "55-64";
        return "65+";
    }
}