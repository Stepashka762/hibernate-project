package ru.skillfitbox.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TrainerResponse {
    private Long id;
    private String surname;
    private String name;
    private String patronymic;
    private String phone;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getFullName() {
        return surname + " " + name + (patronymic != null ? " " + patronymic : "");
    }
}