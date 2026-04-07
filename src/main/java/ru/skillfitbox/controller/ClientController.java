package ru.skillfitbox.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillfitbox.entity.Client;
import ru.skillfitbox.entity.MembershipType;
import ru.skillfitbox.service.ClientService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        List<Client> clients = clientService.getAllClients();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        return clientService.getClientById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<Client> getClientDetail(@PathVariable Long id) {
        return clientService.getClientDetailById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Client> createClient(@RequestBody Client client) {
        Client createdClient = clientService.createClient(client);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdClient);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable Long id, @RequestBody Client client) {
        try {
            client.setId(id);
            Client updatedClient = clientService.updateClient(client);
            return ResponseEntity.ok(updatedClient);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        try {
            clientService.deleteClient(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }


    @GetMapping("/search")
    public ResponseEntity<List<Client>> searchClients(@RequestParam String keyword) {
        List<Client> clients = clientService.searchClients(keyword);
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Client>> getActiveClients() {
        List<Client> clients = clientService.getClientsByActivityStatus(true);
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/inactive")
    public ResponseEntity<List<Client>> getInactiveClients() {
        List<Client> clients = clientService.getClientsByActivityStatus(false);
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/with-trainer")
    public ResponseEntity<List<Client>> getClientsWithTrainer() {
        List<Client> clients = clientService.getClientsByActivityStatus(true);
        List<Client> filtered = clients.stream()
                .filter(client -> client.getTrainer() != null)
                .toList();
        return ResponseEntity.ok(filtered);
    }

    @GetMapping("/without-trainer")
    public ResponseEntity<List<Client>> getClientsWithoutTrainer() {
        List<Client> clients = clientService.getClientsWithoutTrainer();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/trainer/{trainerId}")
    public ResponseEntity<List<Client>> getClientsByTrainer(@PathVariable Long trainerId) {
        List<Client> clients = clientService.getClientsByTrainerId(trainerId);
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/membership-type/{type}")
    public ResponseEntity<List<Client>> getClientsByMembershipType(@PathVariable MembershipType type) {
        List<Client> clients = clientService.getClientsByMembershipType(type);
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/sorted-by-name")
    public ResponseEntity<List<Client>> getClientsSortedByName() {
        List<Client> clients = clientService.getAllClientsSortedBySurname();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Client>> getRecentClients(@RequestParam(defaultValue = "true") boolean activeOnly) {
        List<Client> clients = clientService.getRecentlyAddedClients(activeOnly);
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getClientCount() {
        long count = clientService.countAllClients();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/active")
    public ResponseEntity<Long> getActiveClientCount() {
        long count = clientService.countActiveClients();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/inactive")
    public ResponseEntity<Long> getInactiveClientCount() {
        long count = clientService.countInactiveClients();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/check-phone/{phone}")
    public ResponseEntity<Boolean> checkPhoneExists(@PathVariable String phone) {
        boolean exists = clientService.existsByPhone(phone);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/check-email/{email}")
    public ResponseEntity<Boolean> checkEmailExists(@PathVariable String email) {
        boolean exists = clientService.existsByEmail(email);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<Client> getClientByPhone(@PathVariable String phone) {
        return clientService.getClientByPhone(phone)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Client> getClientByEmail(@PathVariable String email) {
        return clientService.getClientByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/add-visit")
    public ResponseEntity<Client> addClientVisit(@PathVariable Long id) {
        try {
            Client updatedClient = clientService.addClientVisit(id);
            return ResponseEntity.ok(updatedClient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activateClient(@PathVariable Long id) {
        Optional<Client> clientOpt = clientService.getClientById(id);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.setActive(true);
            clientService.updateClient(client);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateClient(@PathVariable Long id) {
        Optional<Client> clientOpt = clientService.getClientById(id);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.setActive(false);
            clientService.updateClient(client);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/with-membership")
    public ResponseEntity<List<Client>> getClientsWithMembership() {
        List<Client> clients = clientService.getClientsWithMembership();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/expiring-membership")
    public ResponseEntity<List<Client>> getClientsWithExpiringMembership() {
        List<Client> clients = clientService.getClientsWithExpiringMembership();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/expired-membership")
    public ResponseEntity<List<Client>> getClientsWithExpiredMembership() {
        List<Client> clients = clientService.getClientsWithExpiredMembership();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/birthdays")
    public ResponseEntity<List<Client>> getBirthdayClients() {
        List<Client> clients = clientService.getBirthdayClients();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/with-locker")
    public ResponseEntity<List<Client>> getClientsWithLocker() {
        List<Client> clients = clientService.getClientsWithLocker();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/without-locker")
    public ResponseEntity<List<Client>> getClientsWithoutLocker() {
        List<Client> clients = clientService.getClientsWithoutLocker();
        return ResponseEntity.ok(clients);
    }
}