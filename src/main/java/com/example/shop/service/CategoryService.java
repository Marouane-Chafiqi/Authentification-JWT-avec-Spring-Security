package com.example.shop.service;

import com.example.shop.dto.CategoryDto;
import com.example.shop.entity.Category;
import com.example.shop.repository.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepo;

    @Transactional
    public CategoryDto create(CategoryDto dto) {
        Category c = new Category();
        c.setName(dto.name());
        return toDto(categoryRepo.save(c));
    }

    public CategoryDto getById(Long id) {
        return categoryRepo.findById(id).map(this::toDto)
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
    }

    public List<CategoryDto> findAll() {
        return categoryRepo.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public CategoryDto update(Long id, CategoryDto dto) {
        Category c = find(id);
        c.setName(dto.name());
        return toDto(c);
    }

    @Transactional
    public void delete(Long id) {
        categoryRepo.delete(find(id));
    }

    private Category find(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
    }

    private CategoryDto toDto(Category c) {
        return new CategoryDto(c.getId(), c.getName());
    }
}
