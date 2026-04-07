package ru.skillfitbox.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "additional_services")
@Getter
@Setter
public class AdditionalService {

    public enum ServiceType {
        MASSAGE("Массаж"),
        PERSONAL_TRAINING("Персональная тренировка"),
        NUTRITION_CONSULTATION("Консультация по питанию"),
        SAUNA("Сауна"),
        SWIMMING_POOL("Бассейн"),
        GROUP_CLASS("Групповое занятие"),
        YOGA("Йога"),
        PILATES("Пилатес"),
        CROSSFIT("Кроссфит"),
        DANCE_CLASS("Танцевальный класс"),
        PHYSIOTHERAPY("Физиотерапия"),
        OTHER("Другое");

        private final String displayName;

        ServiceType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum DurationType {
        MINUTES_30("30 минут"),
        MINUTES_45("45 минут"),
        MINUTES_60("60 минут"),
        MINUTES_90("90 минут"),
        HOURS_2("2 часа"),
        SESSION("Сеанс"),
        DAY("День"),
        WEEK("Неделя"),
        MONTH("Месяц");

        private final String displayName;

        DurationType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название услуги обязательно")
    @Size(min = 3, max = 100, message = "Название услуги должно быть от 3 до 100 символов")
    @Column(nullable = false)
    private String name;

    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    private String description;

    @NotNull(message = "Цена обязательна")
    @Column(nullable = false)
    private Double price;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type")
    private ServiceType serviceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "duration_type")
    private DurationType durationType;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;


    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @Column(name = "current_capacity")
    private Integer currentCapacity = 0;


    @ManyToMany(mappedBy = "services", fetch = FetchType.LAZY)
    private List<Client> clients = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


    public boolean isActive() {
        return active != null ? active : true;
    }


    public void setActive(boolean active) {
        this.active = active;
    }


    public void addClient(Client client) {
        if (client != null && !clients.contains(client)) {
            clients.add(client);
            if (!client.getServices().contains(this)) {
                client.getServices().add(this);
            }
        }
    }

    public void removeClient(Client client) {
        if (client != null && clients.contains(client)) {
            clients.remove(client);
            if (client.getServices().contains(this)) {
                client.getServices().remove(this);
            }
        }
    }

    public boolean hasClient(Client client) {
        return clients.contains(client);
    }

    public int getNumberOfClients() {
        return clients.size();
    }

    public boolean isAvailable() {
        if (maxCapacity == null) {
            return true;
        }
        return currentCapacity < maxCapacity;
    }

    public boolean canAddClient() {
        return isActive() && isAvailable();
    }

    public boolean addClientToService(Client client) {
        if (canAddClient()) {
            addClient(client);
            if (currentCapacity != null) {
                currentCapacity++;
            }
            return true;
        }
        return false;
    }

    public boolean removeClientFromService(Client client) {
        if (hasClient(client)) {
            removeClient(client);
            if (currentCapacity != null && currentCapacity > 0) {
                currentCapacity--;
            }
            return true;
        }
        return false;
    }

    public Double calculateTotalRevenue() {
        return price * getNumberOfClients();
    }

    @Override
    public String toString() {
        return "AdditionalService{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", serviceType=" + serviceType +
                ", active=" + active +
                '}';
    }
}