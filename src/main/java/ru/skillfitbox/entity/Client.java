package ru.skillfitbox.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
@Getter
@Setter
public class Client {



    public enum ClientSource {
        RECOMMENDATION("По рекомендации"),
        ADVERTISING("Реклама"),
        WEBSITE("Сайт"),
        SOCIAL_MEDIA("Социальные сети"),
        WALK_IN("Зашел сам"),
        OTHER("Другое");

        private final String displayName;

        ClientSource(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum ContactMethod {
        PHONE("Телефон"),
        EMAIL("Email"),
        TELEGRAM("Telegram"),
        WHATSAPP("WhatsApp"),
        VIBER("Viber");

        private final String displayName;

        ContactMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Фамилия обязательна")
    @Size(min = 2, max = 50, message = "Фамилия должна быть от 2 до 50 символов")
    @Column(nullable = false)
    private String surname;

    @NotBlank(message = "Имя обязательно")
    @Size(min = 2, max = 50, message = "Имя должно быть от 2 до 50 символов")
    @Column(nullable = false)
    private String name;

    @Size(max = 50, message = "Отчество не должно превышать 50 символов")
    private String patronymic;

    @Pattern(regexp = "^[+]?[\\s\\-\\d\\(\\)]{7,20}$",
            message = "Неверный формат телефона. Допустимые форматы: +79991234567, 89991234567, +7 999 123 45 67")
    @Column(unique = true)
    private String phone;

    @Email(message = "Неверный формат email")
    @Size(max = 100, message = "Email не должен превышать 100 символов")
    @Column(unique = true)
    private String email;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "description", length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "membership_type")
    private MembershipType membershipType;

    @Column(name = "membership_start_date")
    private LocalDate membershipStartDate;

    @Column(name = "membership_end_date")
    private LocalDate membershipEndDate;

    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "source")
    private ClientSource source;

    @Enumerated(EnumType.STRING)
    @Column(name = "contact_method")
    private ContactMethod contactMethod;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;


    @Column(name = "archived", nullable = false)
    private Boolean archived = false;


    @Column(name = "archive_date")
    private LocalDateTime archiveDate;

    @Column(name = "total_visits")
    private Integer totalVisits = 0;

    @Column(name = "loyalty_points")
    private Integer loyaltyPoints = 0;

    @Column(name = "last_visit_date")
    private LocalDate lastVisitDate;

    @Column(name = "send_notifications")
    private Boolean sendNotifications = true;

    @Column(name = "send_marketing")
    private Boolean sendMarketing = false;

    @Size(max = 1000, message = "Заметки не должны превышать 1000 символов")
    @Column(length = 1000)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trainer_id")
    private Trainer trainer;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "client_services",
            joinColumns = @JoinColumn(name = "client_id"),
            inverseJoinColumns = @JoinColumn(name = "service_id")
    )
    private List<AdditionalService> services = new ArrayList<>();


    @OneToOne(mappedBy = "client", fetch = FetchType.LAZY)
    private Locker locker;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (registrationDate == null) {
            registrationDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
        if (archived) {
            this.archiveDate = LocalDateTime.now();
            this.active = false;
        } else {
            this.archiveDate = null;
        }
    }


    public void setArchiveDate(LocalDateTime archiveDate) {
        this.archiveDate = archiveDate;
        if (archiveDate != null) {
            this.archived = true;
            this.active = false;
        }
    }


    public void archive() {
        setArchived(true);
    }


    public void unarchive() {
        setArchived(false);
    }


    public Integer getAge() {
        if (birthday == null) {
            return null;
        }
        return LocalDate.now().getYear() - birthday.getYear();
    }


    public String getAgeText() {
        Integer age = getAge();
        if (age == null) {
            return "возраст неизвестен";
        }

        int lastDigit = age % 10;
        int lastTwoDigits = age % 100;


        if (lastTwoDigits >= 11 && lastTwoDigits <= 14) {
            return age + " лет";
        }


        if (lastDigit == 1) {
            return age + " год";
        } else if (lastDigit >= 2 && lastDigit <= 4) {
            return age + " года";
        } else {
            return age + " лет";
        }
    }


    public String getInitials() {
        StringBuilder initials = new StringBuilder();

        if (name != null && !name.isEmpty()) {
            initials.append(name.charAt(0)).append(".");
        }

        if (surname != null && !surname.isEmpty()) {
            initials.append(surname.charAt(0)).append(".");
        }

        if (patronymic != null && !patronymic.isEmpty()) {
            initials.append(patronymic.charAt(0)).append(".");
        }

        return initials.length() > 0 ? initials.toString() : "Н/Д";
    }


    public String getFullInitials() {
        StringBuilder fullInitials = new StringBuilder();

        if (surname != null && !surname.isEmpty()) {
            fullInitials.append(surname).append(" ");
        }

        if (name != null && !name.isEmpty()) {
            fullInitials.append(name.charAt(0)).append(".");
        }

        if (patronymic != null && !patronymic.isEmpty()) {
            fullInitials.append(patronymic.charAt(0)).append(".");
        }

        return fullInitials.length() > 0 ? fullInitials.toString().trim() : "Неизвестно";
    }


    public boolean isBirthdayToday() {
        if (birthday == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return birthday.getMonth() == today.getMonth() &&
                birthday.getDayOfMonth() == today.getDayOfMonth();
    }


    public boolean isBirthdaySoon() {
        if (birthday == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate weekFromNow = today.plusDays(7);


        LocalDate nextBirthday = birthday.withYear(today.getYear());
        if (nextBirthday.isBefore(today)) {
            nextBirthday = nextBirthday.plusYears(1);
        }

        return !nextBirthday.isBefore(today) &&
                !nextBirthday.isAfter(weekFromNow);
    }


    public String getMembershipTypeDisplay() {
        return membershipType != null ? membershipType.getDisplayName() : "Нет абонемента";
    }


    public String getMembershipEndDateDisplay() {
        return membershipEndDate != null ?
                membershipEndDate.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) :
                "не указана";
    }


    public String getLastVisitDateDisplay() {
        return lastVisitDate != null ?
                lastVisitDate.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) :
                "не было";
    }


    public String getLastVisitDateTimeDisplay() {
        return getLastVisitDateDisplay();
    }


    public boolean isMembershipActive() {
        if (membershipEndDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        return !membershipEndDate.isBefore(today);
    }


    public boolean isMembershipExpired() {
        if (membershipEndDate == null) {
            return false;
        }
        return membershipEndDate.isBefore(LocalDate.now());
    }


    public boolean isMembershipExpiringSoon() {
        if (membershipEndDate == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate weekFromNow = today.plusDays(7);
        return !membershipEndDate.isBefore(today) &&
                !membershipEndDate.isAfter(weekFromNow);
    }


    public void assignLocker(Locker locker) {
        if (this.locker != null) {
            Locker oldLocker = this.locker;
            this.locker = null;
            oldLocker.setClient(null);
        }


        this.locker = locker;
        if (locker != null) {
            locker.setClient(this);
        }
    }


    public void removeLocker() {
        if (this.locker != null) {
            Locker currentLocker = this.locker;
            this.locker = null;
            currentLocker.setClient(null);
        }
    }


    public boolean hasLocker() {
        return locker != null;
    }


    public String getLockerInfo() {
        if (locker == null) {
            return "Шкафчик не назначен";
        }
        String sizeInfo = locker.getSize() != null && !locker.getSize().isEmpty() ?
                locker.getSize() : "размер не указан";
        String costInfo = locker.getMonthlyRate() != null ?
                String.format("%.2f ₽/мес", locker.getMonthlyRate()) : "стоимость не указана";

        return String.format("Шкафчик №%s (%s, %s)",
                locker.getNumber(), sizeInfo, costInfo);
    }

    public String getFullName() {
        return surname + " " + name + (patronymic != null && !patronymic.isEmpty() ? " " + patronymic : "");
    }

    public long getDaysUntilMembershipEnds() {
        if (membershipEndDate == null) {
            return -1;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), membershipEndDate);
    }


    public void normalizePhone() {
        if (phone != null) {
            String normalized = phone.replaceAll("[^+\\d]", "");

            if (normalized.startsWith("8") && normalized.length() == 11) {
                normalized = "+7" + normalized.substring(1);
            }

            this.phone = normalized;
        }
    }

    public String getFormattedPhone() {
        if (phone == null || phone.trim().isEmpty()) {
            return "";
        }

        String digits = phone.replaceAll("[^+\\d]", "");

        if (digits.startsWith("+7") && digits.length() == 12) {
            return "+7 " + digits.substring(2, 5) + " " +
                    digits.substring(5, 8) + "-" +
                    digits.substring(8, 10) + "-" +
                    digits.substring(10);
        } else if (digits.startsWith("8") && digits.length() == 11) {
            return "8 (" + digits.substring(1, 4) + ") " +
                    digits.substring(4, 7) + "-" +
                    digits.substring(7, 9) + "-" +
                    digits.substring(9);
        }
        return phone;
    }


    public boolean hasService(AdditionalService service) {
        return services != null && services.contains(service);
    }

    public void addService(AdditionalService service) {
        if (services == null) {
            services = new ArrayList<>();
        }
        if (!hasService(service)) {
            services.add(service);
        }
    }

    public void removeService(AdditionalService service) {
        if (services != null) {
            services.remove(service);
        }
    }


    public Double getTotalServicesCost() {
        if (services == null || services.isEmpty()) {
            return 0.0;
        }
        return services.stream()
                .mapToDouble(AdditionalService::getPrice)
                .sum();
    }

    public Double getTotalServicesCostWithDiscount() {
        double total = getTotalServicesCost();

        if (services != null && services.size() > 3) {
            total = total * 0.9;
        }
        return total;
    }

    public void setMembership(MembershipType type) {
        this.membershipType = type;
        this.membershipStartDate = LocalDate.now();
        if (type != null && type.getMonths() != null) {
            this.membershipEndDate = LocalDate.now().plusMonths(type.getMonths());
        } else {
            this.membershipEndDate = LocalDate.now().plusMonths(1);
        }
    }

    public void extendMembership(int days) {
        if (membershipEndDate == null) {
            membershipEndDate = LocalDate.now().plusDays(days);
        } else {
            membershipEndDate = membershipEndDate.plusDays(days);
        }
    }

    public void assignTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public void removeTrainer() {
        this.trainer = null;
    }

    public boolean hasTrainer() {
        return trainer != null;
    }


    public String getTrainerInfo() {
        if (trainer == null) {
            return "Тренер не назначен";
        }
        return trainer.getFullName() +
                (trainer.getSpecialization() != null ?
                        " (" + trainer.getSpecialization() + ")" : "");
    }

    public void addVisit() {
        if (totalVisits == null) {
            totalVisits = 0;
        }
        totalVisits++;
        lastVisitDate = LocalDate.now();

        addLoyaltyPoints(1);
    }

    public void addLoyaltyPoints(int points) {
        if (loyaltyPoints == null) {
            loyaltyPoints = 0;
        }
        loyaltyPoints += points;
    }


    public Double getAverageVisitsPerWeek() {
        if (registrationDate == null || totalVisits == null || totalVisits == 0) {
            return 0.0;
        }

        long weeks = ChronoUnit.WEEKS.between(registrationDate, LocalDate.now());
        if (weeks == 0) {
            weeks = 1;
        }

        return (double) totalVisits / weeks;
    }

    public void restore() {
        this.active = true;
        this.archived = false;
        this.archiveDate = null;
    }


    public boolean isActive() {
        return active != null ? active : true;
    }


    public void setActive(boolean active) {
        this.active = active;
        if (!active) {
            this.archived = true;
            this.archiveDate = LocalDateTime.now();
        } else {
            this.archived = false;
            this.archiveDate = null;
        }
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", surname='" + surname + '\'' +
                ", name='" + name + '\'' +
                ", active=" + active +
                ", archived=" + archived +
                ", membershipType=" + membershipType +
                '}';
    }
}