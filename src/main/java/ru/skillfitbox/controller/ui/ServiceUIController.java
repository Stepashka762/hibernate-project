package ru.skillfitbox.controller.ui;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.skillfitbox.entity.AdditionalService;
import ru.skillfitbox.service.AdditionalServiceService;

import jakarta.validation.Valid;
import java.util.Arrays;

@Controller
@RequestMapping("/ui/services")
@RequiredArgsConstructor
public class ServiceUIController {

    private final AdditionalServiceService additionalServiceService;

    @GetMapping
    public String listServices(Model model) {
        model.addAttribute("services", additionalServiceService.getAllServices());
        return "services/list";
    }

    @GetMapping("/{id}")
    public String viewService(@PathVariable Long id, Model model) {
        return additionalServiceService.getServiceById(id)
                .map(service -> {
                    model.addAttribute("service", service);
                    return "services/view";
                })
                .orElse("redirect:/ui/services");
    }

    @GetMapping("/new")
    public String newServiceForm(Model model) {
        model.addAttribute("service", new AdditionalService());
        model.addAttribute("serviceTypes", AdditionalService.ServiceType.values());
        model.addAttribute("durationTypes", AdditionalService.DurationType.values());
        return "services/form";
    }

    @PostMapping
    public String createService(@Valid @ModelAttribute("service") AdditionalService service,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "services/form";
        }

        additionalServiceService.createService(service);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно создана!");
        return "redirect:/ui/services";
    }

    @GetMapping("/{id}/edit")
    public String editServiceForm(@PathVariable Long id, Model model) {
        return additionalServiceService.getServiceById(id)
                .map(service -> {
                    model.addAttribute("service", service);
                    model.addAttribute("serviceTypes", AdditionalService.ServiceType.values());
                    model.addAttribute("durationTypes", AdditionalService.DurationType.values());
                    return "services/form";
                })
                .orElse("redirect:/ui/services");
    }

    @PostMapping("/{id}")
    public String updateService(@PathVariable Long id,
                                @Valid @ModelAttribute("service") AdditionalService service,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "services/form";
        }

        service.setId(id);
        additionalServiceService.updateService(service);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно обновлена!");
        return "redirect:/ui/services";
    }

    @PostMapping("/{id}/delete")
    public String deleteService(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        additionalServiceService.deleteService(id);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга успешно удалена!");
        return "redirect:/ui/services";
    }

    @GetMapping("/active")
    public String activeServices(Model model) {
        model.addAttribute("services", additionalServiceService.getActiveServices());
        return "services/active";
    }

    @GetMapping("/available")
    public String availableServices(Model model) {
        model.addAttribute("services", additionalServiceService.getAvailableServices());
        return "services/available";
    }

    @PostMapping("/{id}/activate")
    public String activateService(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        additionalServiceService.activateService(id);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга активирована!");
        return "redirect:/ui/services";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivateService(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        additionalServiceService.deactivateService(id);
        redirectAttributes.addFlashAttribute("successMessage", "Услуга деактивирована!");
        return "redirect:/ui/services";
    }

    @GetMapping("/search")
    public String searchServices(@RequestParam String query, Model model) {
        model.addAttribute("services", additionalServiceService.searchServices(query));
        model.addAttribute("query", query);
        return "services/search";
    }

    @GetMapping("/by-type/{type}")
    public String servicesByType(@PathVariable AdditionalService.ServiceType type, Model model) {
        model.addAttribute("services", additionalServiceService.getServicesByType(type));
        model.addAttribute("type", type);
        return "services/by-type";
    }

    @GetMapping("/popular")
    public String popularServices(Model model) {

        model.addAttribute("services", additionalServiceService.getPopularServices());
        return "services/popular";
    }

    @GetMapping("/price-range")
    public String servicesByPriceRange(@RequestParam(defaultValue = "0") Double min,
                                       @RequestParam(defaultValue = "10000") Double max,
                                       Model model) {
        model.addAttribute("services", additionalServiceService.getServicesByPriceRange(min, max));
        model.addAttribute("minPrice", min);
        model.addAttribute("maxPrice", max);
        return "services/price-range";
    }


    @GetMapping("/statistics")
    public String showStatistics(Model model) {
        model.addAttribute("totalServices", additionalServiceService.countAllServices());
        model.addAttribute("activeServices", additionalServiceService.countActiveServices());
        model.addAttribute("averagePrice", additionalServiceService.getAverageServicePrice());
        model.addAttribute("totalRevenue", additionalServiceService.getTotalServicesRevenue());
        return "services/statistics";
    }

    @GetMapping("/most-filled")
    public String mostFilledServices(Model model) {
        model.addAttribute("services", additionalServiceService.getMostFilledServices());
        return "services/most-filled";
    }

    @GetMapping("/least-filled")
    public String leastFilledServices(Model model) {
        model.addAttribute("services", additionalServiceService.getLeastFilledServices());
        return "services/least-filled";
    }

    @GetMapping("/sorted-by-name")
    public String servicesSortedByName(Model model) {
        model.addAttribute("services", additionalServiceService.getServicesSortedByName());
        return "services/sorted-by-name";
    }

    @GetMapping("/recent")
    public String recentlyAddedServices(@RequestParam(defaultValue = "true") boolean activeOnly,
                                        Model model) {
        model.addAttribute("services", additionalServiceService.getRecentlyAddedServices(activeOnly));
        model.addAttribute("activeOnly", activeOnly);
        return "services/recent";
    }

    @GetMapping("/by-duration/{durationType}")
    public String servicesByDurationType(@PathVariable AdditionalService.DurationType durationType, Model model) {
        model.addAttribute("services", additionalServiceService.getServicesByDurationType(durationType));
        model.addAttribute("durationType", durationType);
        return "services/by-duration";
    }

    @GetMapping("/clients/{serviceId}")
    public String serviceClients(@PathVariable Long serviceId, Model model) {
        return additionalServiceService.getServiceById(serviceId)
                .map(service -> {
                    model.addAttribute("service", service);
                    model.addAttribute("clients", service.getClients());
                    return "services/clients";
                })
                .orElse("redirect:/ui/services");
    }

    @GetMapping("/check-name")
    @ResponseBody
    public boolean checkServiceNameExists(@RequestParam String name,
                                          @RequestParam(required = false) Long excludeId) {
        boolean exists = additionalServiceService.existsByName(name);
        if (exists && excludeId != null) {

            return additionalServiceService.getServiceByName(name)
                    .map(service -> !service.getId().equals(excludeId))
                    .orElse(false);
        }
        return exists;
    }
}