package ru.skillfitbox.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillfitbox.entity.AdditionalService;
import ru.skillfitbox.repository.AdditionalServiceRepository;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdditionalServiceService {

    private final AdditionalServiceRepository additionalServiceRepository;

    @Transactional
    public AdditionalService createService(AdditionalService service) {
        log.info("Creating new service: {}", service.getName());
        return additionalServiceRepository.save(service);
    }

    public Optional<AdditionalService> getServiceById(Long id) {
        return additionalServiceRepository.findById(id);
    }

    public List<AdditionalService> getAllServices() {
        return additionalServiceRepository.findAll();
    }

    @Transactional
    public AdditionalService updateService(AdditionalService service) {
        log.info("Updating service with id: {}", service.getId());
        return additionalServiceRepository.save(service);
    }

    @Transactional
    public void deleteService(Long id) {
        log.info("Deleting service with id: {}", id);
        additionalServiceRepository.deleteById(id);
    }


    public List<AdditionalService> getActiveServices() {
        return additionalServiceRepository.findByActive(true);
    }


    public List<AdditionalService> getServicesByType(AdditionalService.ServiceType serviceType) {
        return additionalServiceRepository.findByServiceType(serviceType);
    }


    public long countAllServices() {
        return additionalServiceRepository.count();
    }

    public long countActiveServices() {
        return additionalServiceRepository.countByActive(true);
    }

    public Double getTotalRevenue() {
        List<AdditionalService> services = getAllServices();
        return services.stream()
                .mapToDouble(AdditionalService::getPrice)
                .sum();
    }


    public List<AdditionalService> searchServices(String query) {
        return additionalServiceRepository.searchServices(query);
    }

    public Optional<AdditionalService> getServiceByName(String name) {
        return additionalServiceRepository.findByName(name);
    }

    public List<AdditionalService> getAvailableServices() {
        return additionalServiceRepository.findAvailableServices();
    }


    public boolean existsByName(String name) {
        return additionalServiceRepository.existsByName(name);
    }


    @Transactional
    public void activateService(Long id) {
        additionalServiceRepository.findById(id).ifPresent(service -> {
            service.setActive(true);
            additionalServiceRepository.save(service);
            log.info("Service activated: {}", service.getName());
        });
    }

    @Transactional
    public void deactivateService(Long id) {
        additionalServiceRepository.findById(id).ifPresent(service -> {
            service.setActive(false);
            additionalServiceRepository.save(service);
            log.info("Service deactivated: {}", service.getName());
        });
    }


    public List<AdditionalService> getServicesByClientId(Long clientId) {
        return additionalServiceRepository.findByClientId(clientId);
    }

    public long countServicesByClientId(Long clientId) {
        return additionalServiceRepository.countByClientId(clientId);
    }


    public List<AdditionalService> getServicesByPriceRange(Double minPrice, Double maxPrice) {
        return additionalServiceRepository.findByPriceBetween(minPrice, maxPrice);
    }


    public List<AdditionalService> getPopularServices() {
        return additionalServiceRepository.findPopularServices();
    }


    public boolean isServiceAvailable(Long serviceId) {
        return additionalServiceRepository.canAddClientToService(serviceId);
    }

    public boolean isServiceActive(Long serviceId) {
        return additionalServiceRepository.findById(serviceId)
                .map(AdditionalService::isActive)
                .orElse(false);
    }

    public Double calculateServiceRevenue(Long serviceId) {
        return additionalServiceRepository.findById(serviceId)
                .map(service -> service.getPrice() * service.getNumberOfClients())
                .orElse(0.0);
    }

    public List<AdditionalService> getServicesByServiceTypeAndActive(AdditionalService.ServiceType serviceType, Boolean active) {
        return additionalServiceRepository.findByServiceTypeAndActive(serviceType, active);
    }

    public List<AdditionalService> getMostFilledServices() {
        return additionalServiceRepository.findMostFilledServices();
    }

    public List<AdditionalService> getLeastFilledServices() {
        return additionalServiceRepository.findLeastFilledServices();
    }

    public List<AdditionalService> getServicesByDurationRange(Integer minDuration, Integer maxDuration) {
        return additionalServiceRepository.findByDurationRange(minDuration, maxDuration);
    }


    public List<AdditionalService> getServicesByDurationType(AdditionalService.DurationType durationType) {
        return additionalServiceRepository.findByDurationType(durationType);
    }

    public Double getAverageServicePrice() {
        Double result = additionalServiceRepository.getAveragePrice();
        return result != null ? result : 0.0;
    }

    public Double getTotalServicesRevenue() {
        Double result = additionalServiceRepository.getTotalRevenue();
        return result != null ? result : 0.0;
    }

    public List<Object[]> getServicesWithClientCount() {
        return additionalServiceRepository.findServicesWithClientCount();
    }

    public List<AdditionalService> getServicesByCreatedAtBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) {
        return additionalServiceRepository.findByCreatedAtBetween(startDate, endDate);
    }

    public List<AdditionalService> getServicesSortedByName() {
        return additionalServiceRepository.findAllByOrderByNameAsc();
    }

    public List<AdditionalService> getRecentlyAddedServices(boolean activeOnly) {
        try {
            if (activeOnly) {
                return additionalServiceRepository.findByActiveOrderByCreatedAtDesc(true);
            } else {
                return additionalServiceRepository.findAllByOrderByCreatedAtDesc();
            }
        } catch (Exception e) {
            log.warn("Error in getRecentlyAddedServices, filtering manually: {}", e.getMessage());
            List<AdditionalService> allServices = additionalServiceRepository.findAll();
            return allServices.stream()
                    .filter(service -> !activeOnly || service.isActive())
                    .sorted((s1, s2) -> s2.getCreatedAt().compareTo(s1.getCreatedAt()))
                    .toList();
        }
    }
}