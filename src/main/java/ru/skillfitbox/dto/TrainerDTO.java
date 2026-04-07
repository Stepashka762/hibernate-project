package ru.skillfitbox.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.skillfitbox.entity.Trainer;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainerDTO {
    private Long id;
    private String surname;
    private String name;
    private String patronymic;
    private String phone;
    private Trainer.TrainerStatus status;
    private LocalDateTime createdAt;
    private int clientsCount;

    public String getFullName() {
        return surname + " " + name + (patronymic != null && !patronymic.isEmpty() ? " " + patronymic : "");
    }
}