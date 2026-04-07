package ru.skillfitbox.service;

import ru.skillfitbox.entity.Client;
import ru.skillfitbox.entity.MembershipType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClientService {

    Client createClient(Client client);
    Optional<Client> getClientById(Long id);
    Optional<Client> getClientDetailById(Long id);
    List<Client> getAllClients();
    Page<Client> getAllClients(Pageable pageable);
    Client updateClient(Client client);
    void deleteClient(Long id);


    long countAllClients();
    long countActiveClients();
    long countInactiveClients();
    long countClientsWithTrainer();
    long countClientsWithoutTrainer();
    long countClientsByMembershipType(MembershipType membershipType);
    long countByActive(boolean active);


    List<Client> searchClients(String query);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    Optional<Client> getClientByEmail(String email);
    Optional<Client> getClientByPhone(String phone);


    void assignTrainerToClient(Long clientId, Long trainerId);
    void removeTrainerFromClient(Long clientId);
    List<Client> getClientsByTrainerId(Long trainerId);
    List<Client> getClientsWithoutTrainer();


    List<Client> getClientsWithMembership();
    List<Client> getClientsWithExpiringMembership();
    List<Client> getClientsWithExpiringMembership(int daysBefore);
    List<Client> getClientsWithExpiredMembership();
    void updateMembership(Long clientId, MembershipType membershipType);
    void extendMembership(Long clientId, int days);
    boolean isMembershipExpired(Long clientId);
    boolean isMembershipExpiringSoon(Long clientId);
    long getDaysUntilMembershipExpiry(Long clientId);


    void activateClient(Long id);
    void deactivateClient(Long id);
    void archiveClient(Long clientId);
    void restoreClient(Long clientId);
    void activateClients(List<Long> clientIds);
    void deactivateClients(List<Long> clientIds);
    List<Client> getClientsByActivityStatus(Boolean active);
    List<Client> getActiveClients();
    List<Client> getInactiveClients(int daysThreshold);


    List<Client> getClientsWithBirthdayToday();
    List<Client> getBirthdayClients();
    List<Client> getClientsWithBirthdayThisMonth();


    Client addClientVisit(Long clientId);
    Client addLoyaltyPoints(Long clientId, Integer points);
    List<Client> getFrequentVisitors(int visitThreshold);
    List<Client> getClientsWithAboveAverageVisits();
    List<Client> getHighLoyaltyClients(int threshold);
    List<Client> getClientsByLoyaltyPointsRange(Integer minPoints, Integer maxPoints);


    List<Client> getAllClientsSortedBySurname();
    List<Client> getRecentlyAddedClients(boolean activeOnly);


    List<Client> getClientsByMembershipType(MembershipType membershipType);


    List<Client> getClientsWithLocker();
    List<Client> getClientsWithoutLocker();
    Client assignLockerToClient(Long clientId, Long lockerId);
    void removeLockerFromClient(Long clientId);


    String getClientStatistics();
    Double getAverageAge();
    Long getTotalVisits();
    Long getTotalLoyaltyPoints();
    double getAverageVisitsPerWeek(Long clientId);
    double getTotalRevenueFromClient(Long clientId);
}