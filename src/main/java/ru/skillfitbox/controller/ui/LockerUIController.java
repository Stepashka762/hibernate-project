package ru.skillfitbox.controller.ui;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.skillfitbox.entity.Locker;
import ru.skillfitbox.entity.Client;
import ru.skillfitbox.service.ClientService;
import ru.skillfitbox.service.LockerService;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/ui/lockers")
@RequiredArgsConstructor
public class LockerUIController {

    private static final Logger logger = LoggerFactory.getLogger(LockerUIController.class);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final LockerService lockerService;
    private final ClientService clientService;

    @GetMapping
    public String getAllLockers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            Model model) {

        List<Locker> lockers;

        if (search != null && !search.trim().isEmpty()) {
            lockers = lockerService.searchLockers(search);
        } else if (status != null && !status.isEmpty()) {
            try {
                Locker.LockerStatus lockerStatus = Locker.LockerStatus.valueOf(status);
                lockers = lockerService.getLockersByStatus(lockerStatus);
            } catch (IllegalArgumentException e) {
                lockers = lockerService.getAllLockers();
            }
        } else {
            lockers = lockerService.getAllLockers();
        }

        long totalCount = lockerService.countAllLockers();
        long availableCount = lockerService.countAvailableLockers();
        long occupiedCount = lockerService.countOccupiedLockers();
        long reservedCount = lockerService.countReservedLockers();
        long maintenanceCount = lockerService.countByStatus(Locker.LockerStatus.MAINTENANCE);
        long outOfServiceCount = lockerService.countByStatus(Locker.LockerStatus.OUT_OF_SERVICE);

        model.addAttribute("lockers", lockers);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("availableCount", availableCount);
        model.addAttribute("occupiedCount", occupiedCount);
        model.addAttribute("reservedCount", reservedCount);
        model.addAttribute("maintenanceCount", maintenanceCount);
        model.addAttribute("outOfServiceCount", outOfServiceCount);
        model.addAttribute("search", search);
        model.addAttribute("statusFilter", status);
        model.addAttribute("lockerStatuses", Locker.LockerStatus.values());

        return "lockers/list";
    }

    @GetMapping("/available")
    public String getAvailableLockers(Model model) {
        List<Locker> lockers = lockerService.getAvailableLockers();
        model.addAttribute("lockers", lockers);
        model.addAttribute("title", "Свободные шкафчики");
        model.addAttribute("availableCount", lockers.size());
        model.addAttribute("totalCount", lockerService.countAllLockers());
        model.addAttribute("lockerStatuses", Locker.LockerStatus.values());
        return "lockers/list";
    }

    @GetMapping("/occupied")
    public String getOccupiedLockers(Model model) {
        List<Locker> lockers = lockerService.getOccupiedLockers();
        model.addAttribute("lockers", lockers);
        model.addAttribute("title", "Занятые шкафчики");
        model.addAttribute("occupiedCount", lockers.size());
        model.addAttribute("totalCount", lockerService.countAllLockers());
        model.addAttribute("lockerStatuses", Locker.LockerStatus.values());
        return "lockers/list";
    }

    @GetMapping("/reserved")
    public String getReservedLockers(Model model) {
        List<Locker> lockers = lockerService.getLockersByStatus(Locker.LockerStatus.RESERVED);
        model.addAttribute("lockers", lockers);
        model.addAttribute("title", "Забронированные шкафчики");
        model.addAttribute("reservedCount", lockers.size());
        model.addAttribute("totalCount", lockerService.countAllLockers());
        model.addAttribute("lockerStatuses", Locker.LockerStatus.values());
        return "lockers/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Locker locker = new Locker();
        locker.setStatus(Locker.LockerStatus.AVAILABLE);
        locker.setHasKey(true);
        model.addAttribute("locker", locker);
        model.addAttribute("statuses", Locker.LockerStatus.values());
        return "lockers/form";
    }

    @GetMapping("/{id}")
    public String getLockerById(@PathVariable Long id, Model model) {
        Optional<Locker> locker = lockerService.getLockerById(id);
        if (locker.isPresent()) {
            Locker lockerObj = locker.get();

            model.addAttribute("locker", lockerObj);
            model.addAttribute("statusDisplay", getStatusDisplay(lockerObj.getStatus()));
            model.addAttribute("statusClass", getStatusClass(lockerObj.getStatus()));
            model.addAttribute("keyDisplay", lockerObj.getHasKey() ? "Есть" : "Нет");
            model.addAttribute("keyClass", lockerObj.getHasKey() ? "text-success" : "text-danger");
            model.addAttribute("createdAtDisplay", formatDateTime(lockerObj.getCreatedAt()));
            model.addAttribute("updatedAtDisplay", formatDateTime(lockerObj.getUpdatedAt()));

            if (lockerObj.getRentStartDate() != null) {
                model.addAttribute("rentStartDateDisplay", formatDate(lockerObj.getRentStartDate()));
            }
            if (lockerObj.getRentEndDate() != null) {
                model.addAttribute("rentEndDateDisplay", formatDate(lockerObj.getRentEndDate()));

                LocalDateTime now = LocalDateTime.now();
                long remainingDays = ChronoUnit.DAYS.between(now, lockerObj.getRentEndDate());
                model.addAttribute("remainingRentalDays", Math.max(0, remainingDays));

                if (remainingDays <= 0) {
                    model.addAttribute("rentalStatusText", "Просрочена");
                    model.addAttribute("rentalStatusClass", "text-danger");
                } else if (remainingDays <= 3) {
                    model.addAttribute("rentalStatusText", "Заканчивается");
                    model.addAttribute("rentalStatusClass", "text-warning");
                } else {
                    model.addAttribute("rentalStatusText", "Активна");
                    model.addAttribute("rentalStatusClass", "text-success");
                }
            }

            if (lockerObj.getDailyRate() != null) {
                model.addAttribute("dailyRateDisplay", String.format("%.2f ₽", lockerObj.getDailyRate()));
            }
            if (lockerObj.getMonthlyRate() != null) {
                model.addAttribute("monthlyRateDisplay", String.format("%.2f ₽", lockerObj.getMonthlyRate()));
            }

            return "lockers/view";
        }
        model.addAttribute("errorMessage", "Шкафчик с ID " + id + " не найден");
        return "redirect:/ui/lockers";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Optional<Locker> locker = lockerService.getLockerById(id);
        if (locker.isPresent()) {
            model.addAttribute("locker", locker.get());
            model.addAttribute("statuses", Locker.LockerStatus.values());
            return "lockers/form";
        }
        model.addAttribute("errorMessage", "Шкафчик с ID " + id + " не найден");
        return "redirect:/ui/lockers";
    }

    @PostMapping
    public String createLocker(@Valid @ModelAttribute("locker") Locker locker,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {

        logger.info("=== Создание нового шкафчика ===");
        logger.info("Номер: {}, Расположение: {}", locker.getLockerNumber(), locker.getLocation());

        if (result.hasErrors()) {
            logger.error("Ошибки валидации при создании шкафчика: {}", result.getAllErrors());
            model.addAttribute("statuses", Locker.LockerStatus.values());
            return "lockers/form";
        }

        if (lockerService.existsByLockerNumber(locker.getLockerNumber())) {
            result.rejectValue("lockerNumber", "error.lockerNumber", "Шкафчик с таким номером уже существует");
            logger.error("Шкафчик с номером {} уже существует", locker.getLockerNumber());
            model.addAttribute("statuses", Locker.LockerStatus.values());
            return "lockers/form";
        }

        try {
            Locker savedLocker = lockerService.createLocker(locker);
            logger.info("Шкафчик успешно создан с ID: {}", savedLocker.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Шкафчик " + locker.getLockerNumber() + " успешно создан!");
            return "redirect:/ui/lockers";
        } catch (Exception e) {
            logger.error("Ошибка при создании шкафчика: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при создании шкафчика: " + e.getMessage());
            model.addAttribute("statuses", Locker.LockerStatus.values());
            return "lockers/form";
        }
    }

    @PostMapping("/{id}/update")
    public String updateLocker(@PathVariable Long id,
                               @Valid @ModelAttribute("locker") Locker locker,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {

        logger.info("=== Обновление шкафчика ===");
        logger.info("ID: {}, Номер: {}", id, locker.getLockerNumber());

        if (result.hasErrors()) {
            logger.error("Ошибки валидации при обновлении шкафчика: {}", result.getAllErrors());
            model.addAttribute("statuses", Locker.LockerStatus.values());
            return "lockers/form";
        }

        locker.setId(id);

        Optional<Locker> existingLocker = lockerService.getLockerByNumber(locker.getLockerNumber());
        if (existingLocker.isPresent() && !existingLocker.get().getId().equals(id)) {
            result.rejectValue("lockerNumber", "error.lockerNumber", "Шкафчик с таким номером уже существует");
            logger.error("Шкафчик с номером {} уже используется (ID: {})",
                    locker.getLockerNumber(), existingLocker.get().getId());
            model.addAttribute("statuses", Locker.LockerStatus.values());
            return "lockers/form";
        }

        try {
            Locker updatedLocker = lockerService.updateLocker(locker);
            logger.info("Шкафчик успешно обновлен с ID: {}", updatedLocker.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Шкафчик " + locker.getLockerNumber() + " успешно обновлен!");
            return "redirect:/ui/lockers/" + id;
        } catch (Exception e) {
            logger.error("Ошибка при обновлении шкафчика: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при обновлении шкафчика: " + e.getMessage());
            model.addAttribute("statuses", Locker.LockerStatus.values());
            return "lockers/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteLocker(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Locker> locker = lockerService.getLockerById(id);
        if (locker.isPresent()) {
            try {
                lockerService.deleteLocker(id);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Шкафчик " + locker.get().getLockerNumber() + " успешно удален!");
                logger.info("Шкафчик с ID {} успешно удален", id);
            } catch (Exception e) {
                logger.error("Ошибка при удалении шкафчика: {}", e.getMessage(), e);
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Ошибка при удалении шкафчика: " + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Шкафчик с ID " + id + " не найден");
            logger.error("Шкафчик с ID {} не найден", id);
        }
        return "redirect:/ui/lockers";
    }


    @GetMapping("/{id}/assign")
    public String showAssignForm(@PathVariable Long id, Model model) {
        Optional<Locker> lockerOpt = lockerService.getLockerById(id);
        if (lockerOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Шкафчик не найден");
            return "redirect:/ui/lockers";
        }

        Locker locker = lockerOpt.get();

        if (!locker.getStatus().equals(Locker.LockerStatus.AVAILABLE)) {
            model.addAttribute("errorMessage",
                    "Шкафчик " + locker.getLockerNumber() + " недоступен для назначения. Текущий статус: " +
                            getStatusDisplay(locker.getStatus()));
            return "redirect:/ui/lockers/" + id;
        }


        List<Client> availableClients = clientService.getClientsWithoutLocker().stream()
                .filter(Client::isActive)
                .collect(Collectors.toList());

        model.addAttribute("locker", locker);
        model.addAttribute("clients", availableClients);
        model.addAttribute("currentDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));

        return "lockers/assign";
    }


    @PostMapping("/{id}/assign")
    public String assignLockerToClient(@PathVariable Long id,
                                       @RequestParam(required = false) Long clientId,
                                       @RequestParam(required = false) String endDate,
                                       RedirectAttributes redirectAttributes) {

        Optional<Locker> lockerOpt = lockerService.getLockerById(id);
        if (lockerOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Шкафчик не найден");
            return "redirect:/ui/lockers";
        }

        Locker locker = lockerOpt.get();

        if (!locker.getStatus().equals(Locker.LockerStatus.AVAILABLE)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Шкафчик " + locker.getLockerNumber() + " недоступен для назначения. Текущий статус: " +
                            getStatusDisplay(locker.getStatus()));
            return "redirect:/ui/lockers/" + id + "/assign";
        }

        if (clientId == null || clientId <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Клиент не выбран");
            return "redirect:/ui/lockers/" + id + "/assign";
        }

        try {
            Optional<Client> clientOpt = clientService.getClientById(clientId);
            if (clientOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Клиент не найден");
                return "redirect:/ui/lockers/" + id + "/assign";
            }

            Client client = clientOpt.get();


            if (client.getLocker() != null) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "У клиента " + client.getFullName() + " уже есть шкафчик");
                return "redirect:/ui/lockers/" + id + "/assign";
            }


            LocalDateTime endDateTime = null;
            if (endDate != null && !endDate.trim().isEmpty()) {
                try {
                    endDateTime = LocalDateTime.parse(endDate);
                } catch (Exception e) {
                    logger.warn("Не удалось распарсить дату окончания: {}", endDate);
                }
            }


            if (endDateTime != null) {
                lockerService.assignLockerToClient(id, clientId, endDateTime);
            } else {
                lockerService.assignLockerToClient(id, clientId);
            }

            redirectAttributes.addFlashAttribute("successMessage",
                    "Шкафчик " + locker.getLockerNumber() + " успешно назначен клиенту " + client.getFullName() +
                            (endDateTime != null ? " до " + formatDate(endDateTime) : ""));
            logger.info("Шкафчик ID {} назначен клиенту ID {} до {}", id, clientId, endDateTime);

            return "redirect:/ui/lockers/" + id;

        } catch (IllegalStateException e) {
            logger.error("Ошибка при назначении шкафчика: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/ui/lockers/" + id + "/assign";
        } catch (Exception e) {
            logger.error("Ошибка при назначении шкафчика: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при назначении шкафчика: " + e.getMessage());
            return "redirect:/ui/lockers/" + id + "/assign";
        }
    }

    @PostMapping("/{id}/release")
    public String releaseLocker(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Locker> lockerOpt = lockerService.getLockerById(id);
        if (lockerOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Шкафчик не найден");
            return "redirect:/ui/lockers";
        }

        Locker locker = lockerOpt.get();

        if (!locker.getStatus().equals(Locker.LockerStatus.OCCUPIED)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Шкафчик " + locker.getLockerNumber() + " не занят. Текущий статус: " +
                            getStatusDisplay(locker.getStatus()));
            return "redirect:/ui/lockers/" + id;
        }

        try {
            Client client = locker.getClient();
            lockerService.releaseLocker(id);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Шкафчик " + locker.getLockerNumber() + " успешно освобожден от клиента " +
                            (client != null ? client.getFullName() : ""));
            logger.info("Шкафчик ID {} освобожден", id);

        } catch (Exception e) {
            logger.error("Ошибка при освобождении шкафчика: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при освобождении шкафчика: " + e.getMessage());
        }

        return "redirect:/ui/lockers/" + id;
    }

    @PostMapping("/{id}/reserve")
    public String reserveLocker(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Locker> lockerOpt = lockerService.getLockerById(id);
        if (lockerOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Шкафчик не найден");
            return "redirect:/ui/lockers";
        }

        Locker locker = lockerOpt.get();

        if (!locker.getStatus().equals(Locker.LockerStatus.AVAILABLE)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Шкафчик " + locker.getLockerNumber() + " недоступен для бронирования. Текущий статус: " +
                            getStatusDisplay(locker.getStatus()));
            return "redirect:/ui/lockers/" + id;
        }

        try {
            lockerService.reserveLocker(id);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Шкафчик " + locker.getLockerNumber() + " успешно забронирован");
            logger.info("Шкафчик ID {} забронирован", id);

        } catch (Exception e) {
            logger.error("Ошибка при бронировании шкафчика: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при бронировании шкафчика: " + e.getMessage());
        }

        return "redirect:/ui/lockers/" + id;
    }

    @PostMapping("/{id}/maintenance")
    public String setLockerToMaintenance(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Locker> lockerOpt = lockerService.getLockerById(id);
        if (lockerOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Шкафчик не найден");
            return "redirect:/ui/lockers";
        }

        Locker locker = lockerOpt.get();

        if (locker.getStatus().equals(Locker.LockerStatus.OCCUPIED)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Шкафчик " + locker.getLockerNumber() + " занят клиентом. Сначала освободите шкафчик.");
            return "redirect:/ui/lockers/" + id;
        }

        try {
            lockerService.setLockerToMaintenance(id);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Шкафчик " + locker.getLockerNumber() + " переведен на обслуживание");
            logger.info("Шкафчик ID {} переведен на обслуживание", id);

        } catch (Exception e) {
            logger.error("Ошибка при переводе шкафчика на обслуживание: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при переводе шкафчика на обслуживание: " + e.getMessage());
        }

        return "redirect:/ui/lockers/" + id;
    }

    @PostMapping("/{id}/repair")
    public String repairLocker(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Locker> lockerOpt = lockerService.getLockerById(id);
        if (lockerOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Шкафчик не найден");
            return "redirect:/ui/lockers";
        }

        Locker locker = lockerOpt.get();

        if (!locker.getStatus().equals(Locker.LockerStatus.MAINTENANCE) &&
                !locker.getStatus().equals(Locker.LockerStatus.OUT_OF_SERVICE)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Шкафчик " + locker.getLockerNumber() + " не на обслуживании или не неисправен. Текущий статус: " +
                            getStatusDisplay(locker.getStatus()));
            return "redirect:/ui/lockers/" + id;
        }

        try {
            lockerService.repairLocker(id);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Шкафчик " + locker.getLockerNumber() + " восстановлен и доступен для использования");
            logger.info("Шкафчик ID {} восстановлен", id);

        } catch (Exception e) {
            logger.error("Ошибка при восстановлении шкафчика: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при восстановлении шкафчика: " + e.getMessage());
        }

        return "redirect:/ui/lockers/" + id;
    }

    @PostMapping("/{id}/cancel-reservation")
    public String cancelReservation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Locker> lockerOpt = lockerService.getLockerById(id);
        if (lockerOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Шкафчик не найден");
            return "redirect:/ui/lockers";
        }

        Locker locker = lockerOpt.get();

        if (!locker.getStatus().equals(Locker.LockerStatus.RESERVED)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Шкафчик " + locker.getLockerNumber() + " не забронирован. Текущий статус: " +
                            getStatusDisplay(locker.getStatus()));
            return "redirect:/ui/lockers/" + id;
        }

        try {
            lockerService.cancelReservation(id);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Бронирование шкафчика " + locker.getLockerNumber() + " отменено");
            logger.info("Бронирование шкафчика ID {} отменено", id);

        } catch (Exception e) {
            logger.error("Ошибка при отмене бронирования шкафчика: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка при отмене бронирования шкафчика: " + e.getMessage());
        }

        return "redirect:/ui/lockers/" + id;
    }



    private String getStatusDisplay(Locker.LockerStatus status) {
        if (status == null) return "Неизвестно";

        return switch (status) {
            case AVAILABLE -> "Свободен";
            case OCCUPIED -> "Занят";
            case RESERVED -> "Забронирован";
            case MAINTENANCE -> "На обслуживании";
            case OUT_OF_SERVICE -> "Неисправен";
            default -> status.name();
        };
    }

    private String getStatusClass(Locker.LockerStatus status) {
        if (status == null) return "bg-secondary";

        return switch (status) {
            case AVAILABLE -> "bg-success";
            case OCCUPIED -> "bg-danger";
            case RESERVED -> "bg-warning";
            case MAINTENANCE -> "bg-info";
            case OUT_OF_SERVICE -> "bg-secondary";
            default -> "bg-secondary";
        };
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "Не указана";
        try {
            return dateTime.format(DATE_TIME_FORMATTER);
        } catch (Exception e) {
            return dateTime.toString().replace("T", " ");
        }
    }

    private String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "Не указана";
        try {
            return dateTime.format(DATE_FORMATTER);
        } catch (Exception e) {
            return dateTime.toLocalDate().toString();
        }
    }
}