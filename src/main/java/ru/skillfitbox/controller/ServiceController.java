package ru.skillfitbox.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillfitbox.entity.AdditionalService;
import ru.skillfitbox.service.AdditionalServiceService;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {

    private final AdditionalServiceService additionalServiceService;

    @GetMapping
    public ResponseEntity<List<AdditionalService>> getAllServices() {
        List<AdditionalService> services = additionalServiceService.getAllServices();
        return ResponseEntity.ok(services);
    }
}