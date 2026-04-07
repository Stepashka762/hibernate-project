package ru.skillfitbox.controller;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.skillfitbox.service.ClientService;
import ru.skillfitbox.service.TrainerService;
import ru.skillfitbox.service.LockerService;
import ru.skillfitbox.service.AdditionalServiceService;
import ru.skillfitbox.entity.Client;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    private final ClientService clientService;
    private final TrainerService trainerService;
    private final AdditionalServiceService additionalServiceService;
    private final LockerService lockerService;

    @GetMapping("/")
    public String home(Model model) {
        log.info("=== ВЫЗВАН home() для главной страницы ===");

        try {

            long totalClients = clientService.countAllClients();
            long activeClients = clientService.countActiveClients();
            long totalTrainers = trainerService.countAllTrainers();
            long totalLockers = lockerService.countAllLockers();
            long availableLockers = lockerService.countAvailableLockers();
            long totalServices = additionalServiceService.countAllServices();

            model.addAttribute("totalClients", totalClients);
            model.addAttribute("activeClients", activeClients);
            model.addAttribute("inactiveClients", totalClients - activeClients);
            model.addAttribute("totalTrainers", totalTrainers);
            model.addAttribute("totalLockers", totalLockers);
            model.addAttribute("availableLockers", availableLockers);
            model.addAttribute("occupiedLockers", totalLockers - availableLockers);
            model.addAttribute("totalServices", totalServices);


            try {
                long clientsWithTrainer = clientService.countClientsWithTrainer();
                long clientsWithoutTrainer = clientService.countClientsWithoutTrainer();

                model.addAttribute("clientsWithTrainer", clientsWithTrainer);
                model.addAttribute("clientsWithoutTrainer", clientsWithoutTrainer);


                long workingTrainers = trainerService.getAllTrainers().stream()
                        .filter(t -> t.isActive() && t.getStatus() != null &&
                                "WORKING".equals(t.getStatus().name()))
                        .count();
                model.addAttribute("workingTrainers", workingTrainers);


                List<Client> birthdayClients = clientService.getClientsWithBirthdayToday();
                model.addAttribute("birthdaysToday", birthdayClients != null ? birthdayClients.size() : 0);


                List<Client> expiringClients = clientService.getClientsWithExpiringMembership();
                model.addAttribute("expiringSoon", expiringClients != null ? expiringClients.size() : 0);


                List<Client> expiredClients = clientService.getClientsWithExpiredMembership();
                model.addAttribute("expiredMemberships", expiredClients != null ? expiredClients.size() : 0);


                Long totalVisits = clientService.getTotalVisits();
                Long totalLoyaltyPoints = clientService.getTotalLoyaltyPoints();

                model.addAttribute("totalVisits", totalVisits != null ? totalVisits : 0);
                model.addAttribute("totalLoyaltyPoints", totalLoyaltyPoints != null ? totalLoyaltyPoints : 0);


                Double averageAge = clientService.getAverageAge();
                model.addAttribute("averageAge", averageAge != null ? averageAge : 0.0);


                long activeServices = additionalServiceService.countActiveServices();
                model.addAttribute("activeServices", activeServices);

            } catch (Exception e) {
                log.warn("Ошибка при получении дополнительной статистики: {}", e.getMessage());

                model.addAttribute("clientsWithTrainer", 0);
                model.addAttribute("clientsWithoutTrainer", 0);
                model.addAttribute("workingTrainers", 0);
                model.addAttribute("birthdaysToday", 0);
                model.addAttribute("expiringSoon", 0);
                model.addAttribute("expiredMemberships", 0);
                model.addAttribute("totalVisits", 0);
                model.addAttribute("totalLoyaltyPoints", 0);
                model.addAttribute("averageAge", 0.0);
                model.addAttribute("activeServices", 0);
            }

            addCommonAttributes(model);
            log.info("Главная страница загружена успешно");
            return "index";

        } catch (Exception e) {
            log.error("Ошибка при загрузке главной страницы: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при загрузке данных: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        log.info("=== ВЫЗВАН dashboard() ===");

        try {

            long totalClients = clientService.countAllClients();
            long activeClients = clientService.countActiveClients();
            long totalTrainers = trainerService.countAllTrainers();
            long totalLockers = lockerService.countAllLockers();
            long availableLockers = lockerService.countAvailableLockers();
            long totalServices = additionalServiceService.countAllServices();

            model.addAttribute("totalClients", totalClients);
            model.addAttribute("activeClients", activeClients);
            model.addAttribute("inactiveClients", totalClients - activeClients);
            model.addAttribute("totalTrainers", totalTrainers);
            model.addAttribute("totalLockers", totalLockers);
            model.addAttribute("availableLockers", availableLockers);
            model.addAttribute("occupiedLockers", totalLockers - availableLockers);
            model.addAttribute("totalServices", totalServices);


            try {
                long clientsWithTrainer = clientService.countClientsWithTrainer();
                long clientsWithoutTrainer = clientService.countClientsWithoutTrainer();

                model.addAttribute("clientsWithTrainer", clientsWithTrainer);
                model.addAttribute("clientsWithoutTrainer", clientsWithoutTrainer);

                Long totalVisits = clientService.getTotalVisits();
                Long totalLoyaltyPoints = clientService.getTotalLoyaltyPoints();

                model.addAttribute("totalVisits", totalVisits != null ? totalVisits : 0);
                model.addAttribute("totalLoyaltyPoints", totalLoyaltyPoints != null ? totalLoyaltyPoints : 0);

                Double averageAge = clientService.getAverageAge();
                model.addAttribute("averageAge", averageAge != null ? averageAge : 0.0);


                List<Client> expiringClients = clientService.getClientsWithExpiringMembership();
                List<Client> expiredClients = clientService.getClientsWithExpiredMembership();
                List<Client> birthdayClients = clientService.getClientsWithBirthdayToday();

                model.addAttribute("expiringSoon", expiringClients != null ? expiringClients.size() : 0);
                model.addAttribute("expiredMemberships", expiredClients != null ? expiredClients.size() : 0);
                model.addAttribute("birthdaysToday", birthdayClients != null ? birthdayClients.size() : 0);


                long workingTrainers = trainerService.getAllTrainers().stream()
                        .filter(t -> t.isActive() && t.getStatus() != null &&
                                "WORKING".equals(t.getStatus().name()))
                        .count();
                model.addAttribute("workingTrainers", workingTrainers);


                long activeServices = additionalServiceService.countActiveServices();
                model.addAttribute("activeServices", activeServices);

            } catch (Exception e) {
                log.warn("Ошибка при получении дополнительной статистики: {}", e.getMessage());

                model.addAttribute("clientsWithTrainer", 0);
                model.addAttribute("clientsWithoutTrainer", 0);
                model.addAttribute("totalVisits", 0);
                model.addAttribute("totalLoyaltyPoints", 0);
                model.addAttribute("averageAge", 0.0);
                model.addAttribute("expiringSoon", 0);
                model.addAttribute("expiredMemberships", 0);
                model.addAttribute("birthdaysToday", 0);
                model.addAttribute("workingTrainers", 0);
                model.addAttribute("activeServices", 0);
            }

            addCommonAttributes(model);
            log.info("Панель управления загружена успешно");
            return "dashboard";

        } catch (Exception e) {
            log.error("Ошибка при загрузке панели управления: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при загрузке данных: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/admin")
    public String adminPanel(Model model) {
        log.info("=== ВЫЗВАН adminPanel() ===");

        return dashboard(model);
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        log.info("=== ВЫЗВАН statistics() ===");

        try {
            long totalClients = clientService.countAllClients();
            long activeClients = clientService.countActiveClients();

            model.addAttribute("totalClients", totalClients);
            model.addAttribute("activeClients", activeClients);
            model.addAttribute("inactiveClients", totalClients - activeClients);
            model.addAttribute("totalTrainers", trainerService.countAllTrainers());

            try {
                long clientsWithTrainer = clientService.countClientsWithTrainer();
                long clientsWithoutTrainer = clientService.countClientsWithoutTrainer();

                model.addAttribute("clientsWithTrainer", clientsWithTrainer);
                model.addAttribute("clientsWithoutTrainer", clientsWithoutTrainer);

                Long totalVisits = clientService.getTotalVisits();
                model.addAttribute("totalVisits", totalVisits != null ? totalVisits : 0);

                Double averageAge = clientService.getAverageAge();
                model.addAttribute("averageAge", averageAge != null ? averageAge : 0.0);

                Long totalLoyaltyPoints = clientService.getTotalLoyaltyPoints();
                model.addAttribute("totalLoyaltyPoints", totalLoyaltyPoints != null ? totalLoyaltyPoints : 0);
            } catch (Exception e) {
                log.warn("Ошибка при получении статистики: {}", e.getMessage());
                model.addAttribute("clientsWithTrainer", 0);
                model.addAttribute("clientsWithoutTrainer", 0);
                model.addAttribute("totalVisits", 0);
                model.addAttribute("averageAge", 0.0);
                model.addAttribute("totalLoyaltyPoints", 0);
            }

            addCommonAttributes(model);
            log.info("Страница статистики загружена успешно");
            return "statistics";

        } catch (Exception e) {
            log.error("Ошибка при загрузке статистики: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при загрузке статистики: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        log.info("=== ВЫЗВАН reports() ===");

        try {
            List<Client> allClients = clientService.getAllClients();
            model.addAttribute("clients", allClients);
            model.addAttribute("trainers", trainerService.getAllTrainers());

            try {
                List<Client> recentClients = allClients.isEmpty() ?
                        Collections.emptyList() :
                        allClients.subList(0, Math.min(10, allClients.size()));
                model.addAttribute("recentClients", recentClients);

                List<Client> activeClientsList = allClients.stream()
                        .filter(client -> client.isActive())
                        .collect(Collectors.toList());
                model.addAttribute("activeClientsList", activeClientsList);

            } catch (Exception e) {
                log.warn("Ошибка при подготовке данных для отчетов: {}", e.getMessage());
                model.addAttribute("recentClients", Collections.emptyList());
                model.addAttribute("activeClientsList", Collections.emptyList());
            }

            addCommonAttributes(model);
            log.info("Страница отчетов загружена успешно");
            return "reports";

        } catch (Exception e) {
            log.error("Ошибка при загрузке отчетов: {}", e.getMessage(), e);
            model.addAttribute("errorMessage", "Ошибка при загрузке отчетов: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/about")
    public String about(Model model) {
        addCommonAttributes(model);
        log.info("Страница 'О нас' загружена");
        return "about";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        addCommonAttributes(model);
        log.info("Страница 'Контакты' загружена");
        return "contact";
    }

    @GetMapping("/help")
    public String help(Model model) {
        addCommonAttributes(model);
        log.info("Страница 'Помощь' загружена");
        return "help";
    }

    @GetMapping("/test-simple")
    public String testSimple(Model model) {
        log.info("=== ТЕСТ: ВЫЗВАН testSimple() ===");
        model.addAttribute("message", "Тестовая страница работает!");
        addCommonAttributes(model);
        return "test-simple";
    }


    private void addCommonAttributes(Model model) {
        model.addAttribute("pageTitle", "Фитнес-центр SkillFitBox");
        model.addAttribute("currentYear", LocalDate.now().getYear());
        model.addAttribute("currentDate", LocalDate.now());
        model.addAttribute("currentDateTime", LocalDateTime.now());
        model.addAttribute("formattedDateTime",
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").format(LocalDateTime.now()));
    }
}