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
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trainers")
@Getter
@Setter
public class Trainer {

    public enum TrainerStatus {
        WORKING("Работает"),
        VACATION("В отпуске"),
        SICK_LEAVE("На больничном"),
        FIRED("Уволен"),
        TRIAL("Испытательный срок");

        private final String displayName;

        TrainerStatus(String displayName) {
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

    @Column(name = "specialization")
    private String specialization;

    @Column(name = "experience_years")
    private Integer experienceYears = 0;

    @Column(name = "hourly_rate")
    private Double hourlyRate = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TrainerStatus status = TrainerStatus.WORKING;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "termination_date")
    private LocalDate terminationDate;

    @Size(max = 500, message = "Заметки не должны превышать 500 символов")
    @Column(length = 500)
    private String notes;

    @Column(name = "rating")
    private Double rating;

    @Column(name = "certifications", length = 1000)
    private String certifications;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "work_schedule", length = 500)
    private String workSchedule;

    @Column(name = "telegram")
    private String telegram;

    @Column(name = "whatsapp")
    private String whatsapp;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "education", length = 500)
    private String education;

    @Column(name = "languages", length = 200)
    private String languages;

    @Column(name = "achievements", length = 1000)
    private String achievements;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @OneToMany(mappedBy = "trainer", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Client> clients = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (hireDate == null) {
            hireDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public String getExperienceYearsText() {
        if (experienceYears == null) {
            return "0 лет";
        }

        int years = experienceYears;
        int lastDigit = years % 10;
        int lastTwoDigits = years % 100;


        if (lastTwoDigits >= 11 && lastTwoDigits <= 14) {
            return years + " лет";
        }


        if (lastDigit == 1) {
            return years + " год";
        } else if (lastDigit >= 2 && lastDigit <= 4) {
            return years + " года";
        } else {
            return years + " лет";
        }
    }


    public String getTotalExperienceText() {
        int years = getTotalExperience();
        int lastDigit = years % 10;
        int lastTwoDigits = years % 100;

        if (lastTwoDigits >= 11 && lastTwoDigits <= 14) {
            return years + " лет";
        }

        if (lastDigit == 1) {
            return years + " год";
        } else if (lastDigit >= 2 && lastDigit <= 4) {
            return years + " года";
        } else {
            return years + " лет";
        }
    }

    public Integer getTotalExperience() {
        if (hireDate == null) {
            return experienceYears != null ? experienceYears : 0;
        }

        int years = LocalDate.now().getYear() - hireDate.getYear();
        int months = LocalDate.now().getMonthValue() - hireDate.getMonthValue();

        if (months < 0) {
            years--;
            months += 12;
        }

        if (experienceYears != null) {
            years += experienceYears;
        }

        return years;
    }

    public boolean isAvailable() {
        return isActive() && status == TrainerStatus.WORKING;
    }

    public boolean isOnVacation() {
        return status == TrainerStatus.VACATION;
    }

    public boolean isOnSickLeave() {
        return status == TrainerStatus.SICK_LEAVE;
    }

    public Integer getAge() {
        if (birthday == null) {
            return null;
        }
        return LocalDate.now().getYear() - birthday.getYear();
    }

    public String getRatingStars() {
        if (rating == null || rating == 0) {
            return "★★★★★";
        }

        int fullStars = (int) Math.floor(rating);
        boolean hasHalfStar = (rating - fullStars) >= 0.5;

        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i < fullStars) {
                stars.append("★");
            } else if (i == fullStars && hasHalfStar) {
                stars.append("☆");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }

    public String getStatusColor() {
        switch (status) {
            case WORKING:
                return "success";
            case VACATION:
                return "warning";
            case SICK_LEAVE:
                return "info";
            case FIRED:
                return "danger";
            case TRIAL:
                return "secondary";
            default:
                return "secondary";
        }
    }

    public List<String> getSpecializationsList() {
        if (specialization == null || specialization.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(specialization.split(",\\s*"));
    }

    public void addSpecialization(String newSpecialization) {
        if (specialization == null || specialization.trim().isEmpty()) {
            specialization = newSpecialization;
        } else {
            specialization += ", " + newSpecialization;
        }
    }

    public boolean hasCertification(String certification) {
        return certifications != null && certifications.toLowerCase().contains(certification.toLowerCase());
    }

    public List<String> getLanguagesList() {
        if (languages == null || languages.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(languages.split(",\\s*"));
    }

    public Double getEstimatedMonthlyIncome() {
        if (hourlyRate == null || hourlyRate == 0) {
            return 0.0;
        }
        return hourlyRate * 20 * 8;
    }

    public String getFullName() {
        return surname + " " + name + (patronymic != null ? " " + patronymic : "");
    }

    public Integer getClientCount() {
        return clients != null ? clients.size() : 0;
    }

    public Double getMonthlyIncome() {
        if (hourlyRate == null || clients == null) {
            return 0.0;
        }
        return hourlyRate * 8 * clients.size();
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

    public boolean isActive() {
        return active != null ? active : true;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Trainer{" +
                "id=" + id +
                ", surname='" + surname + '\'' +
                ", name='" + name + '\'' +
                ", status=" + status +
                ", active=" + active +
                ", rating=" + rating +
                ", specialization='" + specialization + '\'' +
                '}';
    }
}