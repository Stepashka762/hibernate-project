package ru.skillfitbox.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ClientDTO {
    private String surname;
    private String name;
    private String patronymic;
    private LocalDate birthday;
    private String phone;
    private String email;
    private Boolean isActive;
    private Long trainerId;
    private Long lockerId;
}