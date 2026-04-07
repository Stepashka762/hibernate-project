package ru.skillfitbox.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "lockers")
@Getter
@Setter
public class Locker {

    public enum LockerStatus {
        AVAILABLE("Свободен"),
        OCCUPIED("Занят"),
        RESERVED("Забронирован"),
        MAINTENANCE("На обслуживании"),
        OUT_OF_SERVICE("Неисправен");

        private final String displayName;

        LockerStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static LockerStatus fromDisplayName(String displayName) {
            for (LockerStatus status : values()) {
                if (status.getDisplayName().equals(displayName)) {
                    return status;
                }
            }
            return AVAILABLE;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Номер шкафчика обязателен")
    @Size(min = 1, max = 20, message = "Номер шкафчика должен быть от 1 до 20 символов")
    @Column(name = "locker_number", nullable = false, unique = true)
    private String lockerNumber;

    @NotBlank(message = "Расположение обязательно")
    @Size(max = 100, message = "Расположение не должно превышать 100 символов")
    @Column(nullable = false)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LockerStatus status = LockerStatus.AVAILABLE;

    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    private String description;

    @Column(name = "size")
    private String size;

    @Column(name = "has_key")
    private Boolean hasKey = true;

    @Column(name = "daily_rate")
    private Double dailyRate;

    @Column(name = "monthly_rate")
    private Double monthlyRate;


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(name = "rent_start_date")
    private LocalDateTime rentStartDate;

    @Column(name = "rent_end_date")
    private LocalDateTime rentEndDate;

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

    public String getNumber() {
        return lockerNumber;
    }


    public void setNumber(String number) {
        this.lockerNumber = number;
    }


    public String getStatusDisplay() {
        if (status == null) return "Неизвестно";
        return status.getDisplayName();
    }


    public String getStatusClass() {
        if (status == null) return "secondary";
        return switch (status) {
            case AVAILABLE -> "success";
            case OCCUPIED -> "danger";
            case RESERVED -> "warning";
            case MAINTENANCE -> "info";
            case OUT_OF_SERVICE -> "dark";
        };
    }


    public String getClientName() {
        return client != null ? client.getFullName() : "Не назначен";
    }


    public Long getClientId() {
        return client != null ? client.getId() : null;
    }


    public String getClientPhone() {
        return client != null ? client.getFormattedPhone() : "";
    }


    public String getClientEmail() {
        return client != null ? client.getEmail() : "";
    }


    public boolean isOccupied() {
        return status == LockerStatus.OCCUPIED && client != null;
    }


    public boolean isAvailable() {
        return status == LockerStatus.AVAILABLE && client == null;
    }


    public boolean isReserved() {
        return status == LockerStatus.RESERVED;
    }


    public String getRentStartDateDisplay() {
        if (rentStartDate == null) return "не указана";
        return rentStartDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }


    public String getRentEndDateDisplay() {
        if (rentEndDate == null) return "не указана";
        return rentEndDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }


    public String getCreatedAtDisplay() {
        if (createdAt == null) return "";
        return createdAt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }


    public String getUpdatedAtDisplay() {
        if (updatedAt == null) return "";
        return updatedAt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }


    public Long getRentalDurationDays() {
        if (rentStartDate == null || rentEndDate == null) return null;
        return ChronoUnit.DAYS.between(rentStartDate, rentEndDate);
    }


    public Long getRemainingRentalDays() {
        if (rentEndDate == null) return null;
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(rentEndDate)) return 0L;
        return ChronoUnit.DAYS.between(now, rentEndDate);
    }


    public boolean isRentalEndingSoon() {
        Long remainingDays = getRemainingRentalDays();
        return remainingDays != null && remainingDays > 0 && remainingDays <= 7;
    }


    public boolean isRentalOverdue() {
        Long remainingDays = getRemainingRentalDays();
        return remainingDays != null && remainingDays <= 0;
    }


    public String getRentalStatusClass() {
        if (isRentalOverdue()) return "text-danger";
        if (isRentalEndingSoon()) return "text-warning";
        if (isOccupied()) return "text-success";
        return "text-muted";
    }


    public String getRentalStatusText() {
        if (isRentalOverdue()) return "Просрочена";
        if (isRentalEndingSoon()) return "Скоро истекает";
        if (isOccupied()) return "Активна";
        if (isAvailable()) return "Свободна";
        return getStatusDisplay();
    }


    public String getKeyDisplay() {
        return hasKey != null && hasKey ? "Есть ключ" : "Без ключа";
    }


    public String getKeyClass() {
        return hasKey != null && hasKey ? "text-success" : "text-warning";
    }


    public String getDailyRateDisplay() {
        return dailyRate != null ? String.format("%.2f ₽/день", dailyRate) : "не установлена";
    }


    public String getMonthlyRateDisplay() {
        return monthlyRate != null ? String.format("%.2f ₽/месяц", monthlyRate) : "не установлена";
    }

    public Double getDailyCost() {
        return dailyRate;
    }


    public Double getMonthlyCost() {
        return monthlyRate;
    }


    public String getDailyCostDisplay() {
        return getDailyRateDisplay();
    }


    public String getMonthlyCostDisplay() {
        return getMonthlyRateDisplay();
    }


    public String getSizeDisplay() {
        return size != null && !size.isEmpty() ? size : "не указан";
    }


    public boolean hasClient() {
        return client != null;
    }


    public String getShortInfo() {
        return String.format("Шкафчик №%s (%s) - %s",
                lockerNumber,
                location,
                getStatusDisplay());
    }


    public void assignToClient(Client client) {

        if (this.client != null) {
            Client currentClient = this.client;
            currentClient.setLocker(null);
        }


        this.client = client;
        this.status = LockerStatus.OCCUPIED;
        this.rentStartDate = LocalDateTime.now();


        if (client != null) {
            client.setLocker(this);
        }

        this.updatedAt = LocalDateTime.now();
    }

    public void assignToClient(Client client, LocalDateTime endDate) {
        assignToClient(client);
        this.rentEndDate = endDate;
    }

    public void releaseFromClient() {
        if (this.client != null) {

            Client previousClient = this.client;
            previousClient.setLocker(null);
        }

        this.client = null;
        this.status = LockerStatus.AVAILABLE;
        this.rentStartDate = null;
        this.rentEndDate = null;
        this.updatedAt = LocalDateTime.now();
    }


    public void reserve() {
        if (isAvailable()) {
            this.status = LockerStatus.RESERVED;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void cancelReservation() {
        if (isReserved()) {
            this.status = LockerStatus.AVAILABLE;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void setMaintenance() {
        this.status = LockerStatus.MAINTENANCE;
        this.updatedAt = LocalDateTime.now();
    }

    public void setOutOfService() {
        this.status = LockerStatus.OUT_OF_SERVICE;
        this.updatedAt = LocalDateTime.now();
    }

    public void repair() {
        if (status == LockerStatus.MAINTENANCE || status == LockerStatus.OUT_OF_SERVICE) {
            this.status = LockerStatus.AVAILABLE;
            this.updatedAt = LocalDateTime.now();
        }
    }


    public void extendRental(int days) {
        if (rentEndDate == null) {
            rentEndDate = LocalDateTime.now().plusDays(days);
        } else {
            rentEndDate = rentEndDate.plusDays(days);
        }
        this.updatedAt = LocalDateTime.now();
    }


    public boolean canBeRented() {
        return isAvailable() && status != LockerStatus.MAINTENANCE && status != LockerStatus.OUT_OF_SERVICE;
    }


    public boolean canBeReleased() {
        return isOccupied();
    }

    @Override
    public String toString() {
        return "Locker{" +
                "id=" + id +
                ", lockerNumber='" + lockerNumber + '\'' +
                ", location='" + location + '\'' +
                ", status=" + status +
                ", client=" + (client != null ? client.getId() : "null") +
                '}';
    }
}