package com.example.shop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public record CategoryDto(Long id, @NotBlank(message = "Le nom est obligatoire") String name) {
}
