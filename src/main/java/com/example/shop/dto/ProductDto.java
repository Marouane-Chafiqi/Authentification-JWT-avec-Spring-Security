package com.example.shop.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public record ProductDto(Long id,
        @NotBlank(message = "Le nom est obligatoire") String name,
        @NotNull(message = "Le prix est obligatoire") @Positive(message = "Le prix doit être positif") Double price,
        @NotNull(message = "La catégorie est obligatoire") Long categoryId) {
}
