package ru.skillfitbox.controller.ui;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.skillfitbox.entity.Client;
import ru.skillfitbox.entity.Trainer;
import ru.skillfitbox.entity.MembershipType;
import ru.skillfitbox.service.ClientService;
import ru.skillfitbox.service.LockerService;
import ru.skillfitbox.service.TrainerService;
import ru.skillfitbox.service.AdditionalServiceService;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ui/clients")
@RequiredArgsConstructor
public class ClientUIController {

    private static final Logger logger = LoggerFactory.getLogger(ClientUIController.class);

    private final ClientService clientService;
    private final TrainerService trainerService;
    private final AdditionalServiceService additionalServiceService;
    private final LockerService lockerService;



    @GetMapping
    public String getAllClients(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String membershipType,
            Model model) {

        List<Client> clients;


        if (search != null && !search.trim().isEmpty()) {
            clients = clientService.searchClients(search);
        } else if (active != null) {
            clients = clientService.getClientsByActivityStatus(active);
        } else if (membershipType != null && !membershipType.isEmpty()) {
            try {
                MembershipType type = MembershipType.valueOf(membershipType);
                clients = clientService.getClientsByMembershipType(type);
            } catch (IllegalArgumentException e) {
                clients = clientService.getAllClients();
            }
        } else {
            clients = clientService.getAllClients();
        }


        long totalCount = clientService.countAllClients();
        long activeCount = clientService.countActiveClients();
        long withMembershipCount = 0;
        long expiringSoonCount = 0;
        long expiredCount = 0;


        for (Client client : clients) {
            if (client.getMembershipType() != null) {
                withMembershipCount++;

                if (client.getMembershipEndDate() != null) {
                    LocalDate endDate = client.getMembershipEndDate();
                    LocalDate today = LocalDate.now();

                    if (endDate.isBefore(today)) {
                        expiredCount++;
                    } else if (endDate.isBefore(today.plusDays(7))) {
                        expiringSoonCount++;
                    }
                }
            }
        }

        model.addAttribute("clients", clients);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("withMembershipCount", withMembershipCount);
        model.addAttribute("expiringSoonCount", expiringSoonCount);
        model.addAttribute("expiredCount", expiredCount);
        model.addAttribute("totalClients", totalCount);
        model.addAttribute("activeClients", activeCount);
        model.addAttribute("inactiveClients", totalCount - activeCount);
        model.addAttribute("search", search);
        model.addAttribute("activeFilter", active);
        model.addAttribute("membershipTypeFilter", membershipType);
        model.addAttribute("membershipTypes", MembershipType.values());

        return "clients/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Client client = new Client();
        client.setActive(true);
        client.setSendNotifications(true);
        client.setSendMarketing(true);
        client.setRegistrationDate(LocalDate.now());
        model.addAttribute("client", client);
        addCommonAttributes(model);
        return "clients/form";
    }

    @GetMapping("/{id}")
    public String getClientById(@PathVariable Long id, Model model) {
        Optional<Client> client = clientService.getClientById(id);
        if (client.isPresent()) {
            Client clientObj = client.get();
            model.addAttribute("client", clientObj);
            model.addAttribute("trainer", clientObj.getTrainer());
            model.addAttribute("services", clientObj.getServices());
            model.addAttribute("locker", clientObj.getLocker());
            model.addAttribute("membershipExpired", clientObj.isMembershipExpired());
            model.addAttribute("membershipExpiringSoon", clientObj.isMembershipExpiringSoon());


            if (clientObj.getMembershipEndDate() != null) {
                long daysUntil = ChronoUnit.DAYS.between(
                        LocalDate.now(),
                        clientObj.getMembershipEndDate()
                );
                model.addAttribute("daysUntilEnd", Math.max(0, daysUntil));

                model.addAttribute("daysText", getDayText(daysUntil));
            } else {
                model.addAttribute("daysUntilEnd", 0);
                model.addAttribute("daysText", "дней");
            }

            return "clients/details";
        }
        model.addAttribute("errorMessage", "Клиент с ID " + id + " не найден");
        return "redirect:/ui/clients";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Client> client = clientService.getClientById(id);
        if (client.isPresent()) {
            model.addAttribute("client", client.get());
            addCommonAttributes(model);
            return "clients/form";
        }
        model.addAttribute("errorMessage", "Клиент с ID " + id + " не найден");
        return "redirect:/ui/clients";
    }

    @PostMapping
    public String createClient(@Valid @ModelAttribute("client") Client client,
                               BindingResult result,
                               @RequestParam(value = "trainerId", required = false) Long trainerId,
                               @RequestParam(value = "contactMethod", required = false) String contactMethodStr,
                               @RequestParam(value = "source", required = false) String sourceStr,
                               @RequestParam(value = "membershipType", required = false) String membershipTypeStr,
                               @RequestParam(required = false) Boolean active,
                               RedirectAttributes redirectAttributes,
                               Model model) {

        logger.info("=== Создание нового клиента ===");
        logger.info("Получен клиент: {}", client);
        logger.info("ID клиента: {}", client.getId());
        logger.info("ФИО: {} {} {}", client.getSurname(), client.getName(), client.getPatronymic());
        logger.info("Телефон: {}", client.getPhone());

        if (result.hasErrors()) {
            logger.error("Ошибки валидации при создании клиента: {}", result.getAllErrors());
            addCommonAttributes(model);
            return "clients/form";
        }


        if (contactMethodStr != null && !contactMethodStr.isEmpty()) {
            try {
                client.setContactMethod(Client.ContactMethod.valueOf(contactMethodStr));
            } catch (IllegalArgumentException e) {
                logger.warn("Некорректное значение contactMethod: {}", contactMethodStr);
            }
        }

        if (sourceStr != null && !sourceStr.isEmpty()) {
            try {
                client.setSource(Client.ClientSource.valueOf(sourceStr));
            } catch (IllegalArgumentException e) {
                logger.warn("Некорректное значение source: {}", sourceStr);
            }
        }

        if (membershipTypeStr != null && !membershipTypeStr.isEmpty()) {
            try {
                MembershipType type = MembershipType.valueOf(membershipTypeStr);
                client.setMembershipType(type);
            } catch (IllegalArgumentException e) {
                logger.warn("Некорректное значение membershipType: {}", membershipTypeStr);
            }
        }


        if (active != null) {
            client.setActive(active);
        } else {
            client.setActive(true);
        }

        if (client.getRegistrationDate() == null) {
            client.setRegistrationDate(LocalDate.now());
        }


        String originalPhone = client.getPhone();
        client.normalizePhone();
        logger.info("Нормализованный телефон: {}", client.getPhone());


        if (clientService.existsByPhone(client.getPhone())) {
            result.rejectValue("phone", "error.phone", "Клиент с таким телефоном уже существует");
            logger.error("Телефон {} уже существует", client.getPhone());
            addCommonAttributes(model);
            return "clients/form";
        }


        if (client.getEmail() != null && !client.getEmail().trim().isEmpty()
                && clientService.existsByEmail(client.getEmail())) {
            result.rejectValue("email", "error.email", "Клиент с таким email уже существует");
            logger.error("Email {} уже существует", client.getEmail());
            addCommonAttributes(model);
            return "clients/form";
        }


        if (trainerId != null && trainerId > 0) {
            Optional<Trainer> trainer = trainerService.getTrainerById(trainerId);
            trainer.ifPresent(t -> {
                client.setTrainer(t);
                logger.info("Назначен тренер: {} (ID: {})", t.getFullName(), t.getId());
            });
        } else {
            client.setTrainer(null);
        }

        try {
            Client savedClient = clientService.createClient(client);
            logger.info("Клиент успешно создан с ID: {}", savedClient.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Клиент " + client.getFullName() + " успешно создан!");
            return "redirect:/ui/clients";
        } catch (Exception e) {
            logger.error("Ошибка при создании клиента: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при создании клиента: " + e.getMessage());
            addCommonAttributes(model);
            return "clients/form";
        }
    }

    @PostMapping("/update/{id}")
    public String updateClient(@PathVariable Long id,
                               @Valid @ModelAttribute("client") Client client,
                               BindingResult result,
                               @RequestParam(value = "trainerId", required = false) Long trainerId,
                               @RequestParam(value = "contactMethod", required = false) String contactMethodStr,
                               @RequestParam(value = "source", required = false) String sourceStr,
                               @RequestParam(value = "membershipType", required = false) String membershipTypeStr,
                               @RequestParam(value = "active", required = false) Boolean active,
                               RedirectAttributes redirectAttributes,
                               Model model) {

        logger.info("=== Обновление клиента ===");
        logger.info("ID из пути: {}", id);
        logger.info("Клиент из формы: {}", client);
        logger.info("ID клиента в объекте: {}", client.getId());
        logger.info("ФИО: {} {} {}", client.getSurname(), client.getName(), client.getPatronymic());
        logger.info("Телефон: {}", client.getPhone());

        if (result.hasErrors()) {
            logger.error("Ошибки валидации при обновлении клиента: {}", result.getAllErrors());
            addCommonAttributes(model);
            return "clients/form";
        }


        client.setId(id);


        if (contactMethodStr != null && !contactMethodStr.isEmpty()) {
            try {
                client.setContactMethod(Client.ContactMethod.valueOf(contactMethodStr));
            } catch (IllegalArgumentException e) {
                logger.warn("Некорректное значение contactMethod: {}", contactMethodStr);
            }
        }

        if (sourceStr != null && !sourceStr.isEmpty()) {
            try {
                client.setSource(Client.ClientSource.valueOf(sourceStr));
            } catch (IllegalArgumentException e) {
                logger.warn("Некорректное значение source: {}", sourceStr);
            }
        }

        if (membershipTypeStr != null && !membershipTypeStr.isEmpty()) {
            try {
                MembershipType type = MembershipType.valueOf(membershipTypeStr);
            } catch (IllegalArgumentException e) {
                logger.warn("Некорректное значение membershipType: {}", membershipTypeStr);
            }
        }


        if (active != null) {
            client.setActive(active);
        } else if (client.getActive() == null) {
            client.setActive(true);
        }


        String originalPhone = client.getPhone();
        client.normalizePhone();
        logger.info("Нормализованный телефон: {}", client.getPhone());


        Optional<Client> existingClient = clientService.getClientByPhone(client.getPhone());
        if (existingClient.isPresent() && !existingClient.get().getId().equals(id)) {
            result.rejectValue("phone", "error.phone", "Клиент с таким телефоном уже существует");
            logger.error("Телефон {} уже используется другим клиентом (ID: {})",
                    client.getPhone(), existingClient.get().getId());
            addCommonAttributes(model);
            return "clients/form";
        }


        if (client.getEmail() != null && !client.getEmail().trim().isEmpty()) {
            Optional<Client> clientByEmail = clientService.getClientByEmail(client.getEmail());
            if (clientByEmail.isPresent() && !clientByEmail.get().getId().equals(id)) {
                result.rejectValue("email", "error.email", "Клиент с таким email уже существует");
                logger.error("Email {} уже используется другим клиентом (ID: {})",
                        client.getEmail(), clientByEmail.get().getId());
                addCommonAttributes(model);
                return "clients/form";
            }
        }


        if (trainerId != null && trainerId > 0) {
            Optional<Trainer> trainer = trainerService.getTrainerById(trainerId);
            if (trainer.isPresent()) {
                client.setTrainer(trainer.get());
                logger.info("Назначен тренер: {} (ID: {})", trainer.get().getFullName(), trainer.get().getId());
            } else {
                logger.warn("Тренер с ID {} не найден", trainerId);
                client.setTrainer(null);
            }
        } else {
            client.setTrainer(null);
            logger.info("Тренер отвязан от клиента");
        }

        try {
            Client updatedClient = clientService.updateClient(client);
            logger.info("Клиент успешно обновлен с ID: {}", updatedClient.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Клиент " + client.getFullName() + " успешно обновлен!");
            return "redirect:/ui/clients/" + id;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении клиента: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при обновлении клиента: " + e.getMessage());
            addCommonAttributes(model);
            return "clients/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Client> client = clientService.getClientById(id);
        if (client.isPresent()) {
            try {
                clientService.deleteClient(id);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Клиент " + client.get().getFullName() + " успешно удален!");
                logger.info("Клиент с ID {} успешно удален", id);
            } catch (Exception e) {
                logger.error("Ошибка при удалении клиента: {}", e.getMessage(), e);
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Ошибка при удалении клиента: " + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Клиент с ID " + id + " не найден");
            logger.error("Клиент с ID {} не найден", id);
        }
        return "redirect:/ui/clients";
    }



    @GetMapping("/{clientId}/assign-trainer")
    public String showAssignTrainerForm(@PathVariable Long clientId, Model model) {
        Optional<Client> clientOpt = clientService.getClientById(clientId);

        if (clientOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Клиент не найден");
            return "redirect:/ui/clients";
        }

        Client client = clientOpt.get();

        List<Trainer> availableTrainers = trainerService.getAvailableTrainers();

        model.addAttribute("client", client);
        model.addAttribute("trainers", availableTrainers);
        model.addAttribute("currentTrainer", client.getTrainer());

        return "clients/assign-trainer";
    }

    @PostMapping("/{clientId}/assign-trainer")
    public String assignTrainer(@PathVariable Long clientId,
                                @RequestParam(required = false) Long trainerId,
                                RedirectAttributes redirectAttributes) {

        Optional<Client> clientOpt = clientService.getClientById(clientId);

        if (clientOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден");
            return "redirect:/ui/clients";
        }

        Client client = clientOpt.get();

        try {
            if (trainerId == null || trainerId <= 0) {

                clientService.removeTrainerFromClient(clientId);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Тренер успешно отвязан от клиента");
            } else {

                clientService.assignTrainerToClient(clientId, trainerId);


                Optional<Trainer> trainerOpt = trainerService.getTrainerById(trainerId);
                String trainerName = trainerOpt.map(Trainer::getFullName).orElse("Неизвестный тренер");

                redirectAttributes.addFlashAttribute("successMessage",
                        "Тренер " + trainerName + " успешно назначен клиенту");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при назначении тренера: " + e.getMessage());
        }

        return "redirect:/ui/clients/" + clientId;
    }

    @PostMapping("/{clientId}/remove-trainer")
    public String removeTrainer(@PathVariable Long clientId,
                                RedirectAttributes redirectAttributes) {

        Optional<Client> clientOpt = clientService.getClientById(clientId);

        if (clientOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден");
            return "redirect:/ui/clients";
        }

        try {
            clientService.removeTrainerFromClient(clientId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Тренер успешно отвязан от клиента");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при отвязке тренера: " + e.getMessage());
        }

        return "redirect:/ui/clients/" + clientId;
    }

    @GetMapping("/without-trainer")
    public String getClientsWithoutTrainer(Model model) {
        List<Client> clients = clientService.getClientsWithoutTrainer();
        model.addAttribute("clients", clients);
        model.addAttribute("title", "Клиенты без тренера");
        return "clients/list";
    }

    @GetMapping("/by-trainer/{trainerId}")
    public String getClientsByTrainer(@PathVariable Long trainerId, Model model) {
        Optional<Trainer> trainer = trainerService.getTrainerById(trainerId);
        if (trainer.isEmpty()) {
            model.addAttribute("errorMessage", "Тренер не найден");
            return "redirect:/ui/clients";
        }

        List<Client> clients = clientService.getClientsByTrainerId(trainerId);
        model.addAttribute("clients", clients);
        model.addAttribute("trainer", trainer.get());
        model.addAttribute("title", "Клиенты тренера " + trainer.get().getFullName());
        return "clients/list";
    }



    @PostMapping("/{id}/add-visit")
    public String addClientVisit(@PathVariable Long id,
                                 @RequestParam(required = false) String notes,
                                 RedirectAttributes redirectAttributes) {
        Optional<Client> clientOpt = clientService.getClientById(id);
        if (clientOpt.isPresent()) {
            try {

                clientService.addClientVisit(id);


                if (notes != null && !notes.trim().isEmpty()) {
                    Client client = clientOpt.get();
                    String currentNotes = client.getNotes() != null ? client.getNotes() + "\n" : "";
                    String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
                    client.setNotes(currentNotes + "[" + timestamp + "] Посещение: " + notes.trim());
                    clientService.updateClient(client);
                }

                redirectAttributes.addFlashAttribute("successMessage", "Посещение успешно добавлено!");
                logger.info("Добавлено посещение для клиента ID: {}", id);
            } catch (Exception e) {
                logger.error("Ошибка при добавлении посещения: {}", e.getMessage(), e);
                redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при добавлении посещения: " + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден!");
            logger.error("Клиент с ID {} не найден при добавлении посещения", id);
        }
        return "redirect:/ui/clients/" + id;
    }


    @PostMapping("/{id}/activate")
    public String activateClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Client> clientOpt = clientService.getClientById(id);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.setActive(true);
            clientService.updateClient(client);
            redirectAttributes.addFlashAttribute("successMessage", "Клиент активирован!");
            logger.info("Клиент с ID {} активирован", id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден!");
            logger.error("Клиент с ID {} не найден при активации", id);
        }
        return "redirect:/ui/clients/" + id;
    }

    @PostMapping("/{id}/deactivate")
    public String deactivateClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Client> clientOpt = clientService.getClientById(id);
        if (clientOpt.isPresent()) {
            Client client = clientOpt.get();
            client.setActive(false);
            clientService.updateClient(client);
            redirectAttributes.addFlashAttribute("successMessage", "Клиент деактивирован!");
            logger.info("Клиент с ID {} деактивирован", id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден!");
            logger.error("Клиент с ID {} не найден при деактивации", id);
        }
        return "redirect:/ui/clients/" + id;
    }



    @PostMapping("/batch-deactivate")
    public String batchDeactivateClients(@RequestParam List<Long> clientIds,
                                         RedirectAttributes redirectAttributes) {
        int deactivatedCount = 0;
        for (Long id : clientIds) {
            try {
                Optional<Client> clientOpt = clientService.getClientById(id);
                if (clientOpt.isPresent()) {
                    Client client = clientOpt.get();
                    client.setActive(false);
                    clientService.updateClient(client);
                    deactivatedCount++;
                }
            } catch (Exception e) {
                logger.error("Ошибка при деактивации клиента ID {}: {}", id, e.getMessage());
            }
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Деактивировано " + deactivatedCount + " клиентов");
        logger.info("Массовая деактивация: деактивировано {} клиентов", deactivatedCount);
        return "redirect:/ui/clients";
    }

    @PostMapping("/batch-activate")
    public String batchActivateClients(@RequestParam List<Long> clientIds,
                                       RedirectAttributes redirectAttributes) {
        int activatedCount = 0;
        for (Long id : clientIds) {
            try {
                Optional<Client> clientOpt = clientService.getClientById(id);
                if (clientOpt.isPresent()) {
                    Client client = clientOpt.get();
                    client.setActive(true);
                    clientService.updateClient(client);
                    activatedCount++;
                }
            } catch (Exception e) {
                logger.error("Ошибка при активации клиента ID {}: {}", id, e.getMessage());
            }
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Активировано " + activatedCount + " клиентов");
        logger.info("Массовая активация: активировано {} клиентов", activatedCount);
        return "redirect:/ui/clients";
    }



    private void addCommonAttributes(Model model) {
        model.addAttribute("trainers", trainerService.getAllTrainers());
        model.addAttribute("membershipTypes", MembershipType.values());
        model.addAttribute("clientSources", Client.ClientSource.values());
        model.addAttribute("contactMethods", Client.ContactMethod.values());
        model.addAttribute("services", additionalServiceService.getActiveServices());
        model.addAttribute("availableLockers", lockerService.getAvailableLockers());
        logger.debug("Добавлены общие атрибуты в модель");
    }


    public String getDayText(long days) {
        int lastDigit = (int)(days % 10);
        int lastTwoDigits = (int)(days % 100);

        if (lastDigit == 1 && lastTwoDigits != 11) {
            return "день";
        } else if ((lastDigit == 2 || lastDigit == 3 || lastDigit == 4) &&
                !(lastTwoDigits >= 12 && lastTwoDigits <= 14)) {
            return "дня";
        } else {
            return "дней";
        }
    }


    public String getYearText(int years) {
        int lastDigit = years % 10;
        int lastTwoDigits = years % 100;

        if (lastDigit == 1 && lastTwoDigits != 11) {
            return "год";
        } else if ((lastDigit == 2 || lastDigit == 3 || lastDigit == 4) &&
                !(lastTwoDigits >= 12 && lastTwoDigits <= 14)) {
            return "года";
        } else {
            return "лет";
        }
    }
}