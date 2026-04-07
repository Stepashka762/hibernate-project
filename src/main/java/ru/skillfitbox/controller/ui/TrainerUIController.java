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
import ru.skillfitbox.service.ClientService;
import ru.skillfitbox.service.TrainerService;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ui/trainers")
@RequiredArgsConstructor
public class TrainerUIController {

    private static final Logger logger = LoggerFactory.getLogger(TrainerUIController.class);

    private final TrainerService trainerService;
    private final ClientService clientService;

    @GetMapping
    public String getAllTrainers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            Model model) {

        List<Trainer> trainers;


        if (search != null && !search.trim().isEmpty()) {
            trainers = trainerService.searchTrainers(search);
        } else if (active != null) {
            trainers = trainerService.getTrainersByActivityStatus(active);
        } else {
            trainers = trainerService.getAllTrainers();
        }


        long totalCount = trainerService.countAllTrainers();
        long activeCount = trainers.stream().filter(Trainer::isActive).count();
        long withClients = trainers.stream()
                .filter(t -> t.getClients() != null && !t.getClients().isEmpty())
                .count();

        model.addAttribute("trainers", trainers);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("withClientsCount", withClients);
        model.addAttribute("totalTrainers", totalCount);
        model.addAttribute("activeTrainers", activeCount);
        model.addAttribute("inactiveTrainers", totalCount - activeCount);
        model.addAttribute("search", search);
        model.addAttribute("activeFilter", active);

        return "trainers/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Trainer trainer = new Trainer();
        trainer.setActive(true);
        model.addAttribute("trainer", trainer);
        addCommonAttributes(model);
        return "trainers/form";
    }

    @GetMapping("/{id}")
    public String getTrainerById(@PathVariable Long id, Model model) {
        Optional<Trainer> trainer = trainerService.getTrainerById(id);
        if (trainer.isPresent()) {
            Trainer trainerObj = trainer.get();


            List<Client> clients = clientService.getClientsByTrainerId(id);

            model.addAttribute("trainer", trainerObj);
            model.addAttribute("clients", clients);
            model.addAttribute("clientCount", clients.size());


            double avgVisits = clients.stream()
                    .filter(c -> c.getTotalVisits() != null)
                    .mapToInt(Client::getTotalVisits)
                    .average()
                    .orElse(0.0);
            model.addAttribute("avgClientVisits", String.format("%.1f", avgVisits));

            return "trainers/details";
        }
        model.addAttribute("errorMessage", "Тренер с ID " + id + " не найден");
        return "redirect:/ui/trainers";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Trainer> trainer = trainerService.getTrainerById(id);
        if (trainer.isPresent()) {
            model.addAttribute("trainer", trainer.get());
            addCommonAttributes(model);
            return "trainers/form";
        }
        model.addAttribute("errorMessage", "Тренер с ID " + id + " не найден");
        return "redirect:/ui/trainers";
    }

    @PostMapping
    public String createTrainer(@Valid @ModelAttribute("trainer") Trainer trainer,
                                BindingResult result,
                                @RequestParam(required = false) Boolean active,
                                RedirectAttributes redirectAttributes,
                                Model model) {

        logger.info("=== Создание нового тренера ===");
        logger.info("Получен тренер: {}", trainer);
        logger.info("ID тренера: {}", trainer.getId());
        logger.info("ФИО: {} {} {}", trainer.getSurname(), trainer.getName(), trainer.getPatronymic());
        logger.info("Телефон: {}", trainer.getPhone());

        if (result.hasErrors()) {
            logger.error("Ошибки валидации при создании тренера: {}", result.getAllErrors());
            addCommonAttributes(model);
            return "trainers/form";
        }

        if (active != null) {
            trainer.setActive(active);
        } else {
            trainer.setActive(true);
        }

        if (trainer.getHireDate() == null) {
            trainer.setHireDate(LocalDate.now());
        }


        String originalPhone = trainer.getPhone();
        trainer.normalizePhone();
        logger.info("Нормализованный телефон: {}", trainer.getPhone());


        if (trainerService.existsByPhone(trainer.getPhone())) {
            result.rejectValue("phone", "error.phone", "Тренер с таким телефоном уже существует");
            logger.error("Телефон {} уже существует", trainer.getPhone());
            addCommonAttributes(model);
            return "trainers/form";
        }


        if (trainer.getEmail() != null && !trainer.getEmail().trim().isEmpty()
                && trainerService.existsByEmail(trainer.getEmail())) {
            result.rejectValue("email", "error.email", "Тренер с таким email уже существует");
            logger.error("Email {} уже существует", trainer.getEmail());
            addCommonAttributes(model);
            return "trainers/form";
        }

        try {
            Trainer savedTrainer = trainerService.createTrainer(trainer);
            logger.info("Тренер успешно создан с ID: {}", savedTrainer.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Тренер " + trainer.getFullName() + " успешно создан!");
            return "redirect:/ui/trainers";
        } catch (Exception e) {
            logger.error("Ошибка при создании тренера: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при создании тренера: " + e.getMessage());
            addCommonAttributes(model);
            return "trainers/form";
        }
    }

    @PostMapping("/update/{id}")
    public String updateTrainer(@PathVariable Long id,
                                @Valid @ModelAttribute("trainer") Trainer trainer,
                                BindingResult result,
                                @RequestParam(required = false) Boolean active,
                                RedirectAttributes redirectAttributes,
                                Model model) {

        logger.info("=== Обновление тренера ===");
        logger.info("ID из пути: {}", id);
        logger.info("Тренер из формы: {}", trainer);
        logger.info("ID тренера в объекте: {}", trainer.getId());
        logger.info("ФИО: {} {} {}", trainer.getSurname(), trainer.getName(), trainer.getPatronymic());
        logger.info("Телефон: {}", trainer.getPhone());

        if (result.hasErrors()) {
            logger.error("Ошибки валидации при обновлении тренера: {}", result.getAllErrors());
            addCommonAttributes(model);
            return "trainers/form";
        }


        trainer.setId(id);


        if (active != null) {
            trainer.setActive(active);
        } else if (trainer.getActive() == null) {
            trainer.setActive(true);
        }

        String originalPhone = trainer.getPhone();
        trainer.normalizePhone();
        logger.info("Нормализованный телефон: {}", trainer.getPhone());


        Optional<Trainer> existingTrainer = trainerService.getTrainerByPhone(trainer.getPhone());
        if (existingTrainer.isPresent() && !existingTrainer.get().getId().equals(id)) {
            result.rejectValue("phone", "error.phone", "Тренер с таким телефоном уже существует");
            logger.error("Телефон {} уже используется другим тренером (ID: {})",
                    trainer.getPhone(), existingTrainer.get().getId());
            addCommonAttributes(model);
            return "trainers/form";
        }

        if (trainer.getEmail() != null && !trainer.getEmail().trim().isEmpty()) {
            Optional<Trainer> trainerByEmail = trainerService.getTrainerByEmail(trainer.getEmail());
            if (trainerByEmail.isPresent() && !trainerByEmail.get().getId().equals(id)) {
                result.rejectValue("email", "error.email", "Тренер с таким email уже существует");
                logger.error("Email {} уже используется другим тренером (ID: {})",
                        trainer.getEmail(), trainerByEmail.get().getId());
                addCommonAttributes(model);
                return "trainers/form";
            }
        }

        try {
            Trainer updatedTrainer = trainerService.updateTrainer(trainer);
            logger.info("Тренер успешно обновлен с ID: {}", updatedTrainer.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Тренер " + trainer.getFullName() + " успешно обновлен!");
            return "redirect:/ui/trainers/" + id;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении тренера: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при обновлении тренера: " + e.getMessage());
            addCommonAttributes(model);
            return "trainers/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteTrainer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Trainer> trainer = trainerService.getTrainerById(id);
        if (trainer.isPresent()) {
            try {

                List<Client> clients = clientService.getClientsByTrainerId(id);
                if (!clients.isEmpty()) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Невозможно удалить тренера, у которого есть клиенты. Сначала отвяжите клиентов от тренера.");
                    return "redirect:/ui/trainers/" + id;
                }

                trainerService.deleteTrainer(id);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Тренер " + trainer.get().getFullName() + " успешно удален!");
                logger.info("Тренер с ID {} успешно удален", id);
            } catch (Exception e) {
                logger.error("Ошибка при удалении тренера: {}", e.getMessage(), e);
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Ошибка при удалении тренера: " + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Тренер с ID " + id + " не найден");
            logger.error("Тренер с ID {} не найден", id);
        }
        return "redirect:/ui/trainers";
    }

    @GetMapping("/{id}/clients")
    public String getTrainerClients(@PathVariable Long id, Model model) {
        Optional<Trainer> trainer = trainerService.getTrainerById(id);
        if (trainer.isPresent()) {
            List<Client> clients = clientService.getClientsByTrainerId(id);
            model.addAttribute("trainer", trainer.get());
            model.addAttribute("clients", clients);
            model.addAttribute("clientCount", clients.size());
            return "trainers/clients";
        }
        model.addAttribute("errorMessage", "Тренер с ID " + id + " не найден");
        return "redirect:/ui/trainers";
    }

    @GetMapping("/{id}/assign-client")
    public String showAssignClientForm(@PathVariable Long id, Model model) {
        Optional<Trainer> trainer = trainerService.getTrainerById(id);
        if (trainer.isPresent()) {

            List<Client> clientsWithoutTrainer = clientService.getClientsWithoutTrainer();

            model.addAttribute("trainer", trainer.get());
            model.addAttribute("availableClients", clientsWithoutTrainer);
            return "trainers/assign-client";
        }
        model.addAttribute("errorMessage", "Тренер с ID " + id + " не найден");
        return "redirect:/ui/trainers";
    }

    @PostMapping("/{trainerId}/assign-client/{clientId}")
    public String assignClientToTrainer(@PathVariable Long trainerId,
                                        @PathVariable Long clientId,
                                        RedirectAttributes redirectAttributes) {
        try {
            Optional<Trainer> trainerOpt = trainerService.getTrainerById(trainerId);
            Optional<Client> clientOpt = clientService.getClientById(clientId);

            if (trainerOpt.isPresent() && clientOpt.isPresent()) {
                Client client = clientOpt.get();
                Trainer trainer = trainerOpt.get();

                client.setTrainer(trainer);
                clientService.updateClient(client);

                redirectAttributes.addFlashAttribute("successMessage",
                        "Клиент " + client.getFullName() + " успешно назначен тренеру " + trainer.getFullName());
                logger.info("Клиент ID {} назначен тренеру ID {}", clientId, trainerId);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Тренер или клиент не найден");
            }
        } catch (Exception e) {
            logger.error("Ошибка при назначении клиента тренеру: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при назначении клиента: " + e.getMessage());
        }
        return "redirect:/ui/trainers/" + trainerId;
    }

    @PostMapping("/{trainerId}/remove-client/{clientId}")
    public String removeClientFromTrainer(@PathVariable Long trainerId,
                                          @PathVariable Long clientId,
                                          RedirectAttributes redirectAttributes) {
        try {
            Optional<Client> clientOpt = clientService.getClientById(clientId);

            if (clientOpt.isPresent()) {
                Client client = clientOpt.get();

                if (client.getTrainer() != null && client.getTrainer().getId().equals(trainerId)) {

                    client.setTrainer(null);
                    clientService.updateClient(client);

                    redirectAttributes.addFlashAttribute("successMessage",
                            "Клиент " + client.getFullName() + " успешно отвязан от тренера");
                    logger.info("Клиент ID {} отвязан от тренера ID {}", clientId, trainerId);
                } else {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Клиент не привязан к этому тренеру");
                }
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден");
            }
        } catch (Exception e) {
            logger.error("Ошибка при отвязке клиента от тренера: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при отвязке клиента: " + e.getMessage());
        }
        return "redirect:/ui/trainers/" + trainerId;
    }


    @PostMapping("/{id}/activate")
    public String activateTrainer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Trainer> trainerOpt = trainerService.getTrainerById(id);
        if (trainerOpt.isPresent()) {
            Trainer trainer = trainerOpt.get();
            trainer.setActive(true);
            trainerService.updateTrainer(trainer);
            redirectAttributes.addFlashAttribute("successMessage", "Тренер активирован!");
            logger.info("Тренер с ID {} активирован", id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Тренер не найден!");
            logger.error("Тренер с ID {} не найден при активации", id);
        }
        return "redirect:/ui/trainers/" + id;
    }

    @PostMapping("/{id}/deactivate")
    public String deactivateTrainer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Trainer> trainerOpt = trainerService.getTrainerById(id);
        if (trainerOpt.isPresent()) {
            Trainer trainer = trainerOpt.get();
            trainer.setActive(false);
            trainerService.updateTrainer(trainer);
            redirectAttributes.addFlashAttribute("successMessage", "Тренер деактивирован!");
            logger.info("Тренер с ID {} деактивирован", id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Тренер не найден!");
            logger.error("Тренер с ID {} не найден при деактивации", id);
        }
        return "redirect:/ui/trainers/" + id;
    }

    @PostMapping("/batch-deactivate")
    public String batchDeactivateTrainers(@RequestParam List<Long> trainerIds,
                                          RedirectAttributes redirectAttributes) {
        int deactivatedCount = 0;
        for (Long id : trainerIds) {
            try {
                Optional<Trainer> trainerOpt = trainerService.getTrainerById(id);
                if (trainerOpt.isPresent()) {
                    Trainer trainer = trainerOpt.get();
                    trainer.setActive(false);
                    trainerService.updateTrainer(trainer);
                    deactivatedCount++;
                }
            } catch (Exception e) {
                logger.error("Ошибка при деактивации тренера ID {}: {}", id, e.getMessage());
            }
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Деактивировано " + deactivatedCount + " тренеров");
        logger.info("Массовая деактивация: деактивировано {} тренеров", deactivatedCount);
        return "redirect:/ui/trainers";
    }

    @PostMapping("/batch-activate")
    public String batchActivateTrainers(@RequestParam List<Long> trainerIds,
                                        RedirectAttributes redirectAttributes) {
        int activatedCount = 0;
        for (Long id : trainerIds) {
            try {
                Optional<Trainer> trainerOpt = trainerService.getTrainerById(id);
                if (trainerOpt.isPresent()) {
                    Trainer trainer = trainerOpt.get();
                    trainer.setActive(true);
                    trainerService.updateTrainer(trainer);
                    activatedCount++;
                }
            } catch (Exception e) {
                logger.error("Ошибка при активации тренера ID {}: {}", id, e.getMessage());
            }
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Активировано " + activatedCount + " тренеров");
        logger.info("Массовая активация: активировано {} тренеров", activatedCount);
        return "redirect:/ui/trainers";
    }

    private void addCommonAttributes(Model model) {
        model.addAttribute("statuses", Trainer.TrainerStatus.values());
        logger.debug("Добавлены общие атрибуты в модель для формы тренера");
    }
}