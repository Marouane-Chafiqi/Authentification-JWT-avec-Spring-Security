package com.example.shop.service;

import com.example.shop.dto.ProductDto;
import com.example.shop.entity.Category;
import com.example.shop.entity.Product;
import com.example.shop.repository.CategoryRepository;
import com.example.shop.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    @Transactional
    public ProductDto create(ProductDto dto) {
        Category cat = findCategory(dto.categoryId());
        return toDto(productRepo.save(new Product(null, dto.name(), dto.price(), cat)));
    }

    public ProductDto getById(Long id) {
        return toDto(findProduct(id));
    }

    public Page<ProductDto> findAll(Pageable pageable) {
        return productRepo.findAll(pageable).map(this::toDto);
    }

    public List<ProductDto> search(String keyword) {
        return productRepo.findByNameContainingIgnoreCase(keyword).stream().map(this::toDto).toList();
    }

    public List<ProductDto> findByCategory(Long categoryId) {
        findCategory(categoryId);
        return productRepo.findByCategoryId(categoryId).stream().map(this::toDto).toList();
    }

    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product p = findProduct(id);
        p.setName(dto.name());
        p.setPrice(dto.price());
        p.setCategory(findCategory(dto.categoryId()));
        return toDto(p);
    }

    @Transactional
    public void delete(Long id) {
        productRepo.delete(findProduct(id));
    }

    private Product findProduct(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found: " + id));
    }

    private ProductDto toDto(Product p) {
        Long categoryId = p.getCategory() == null ? null : p.getCategory().getId();
        return new ProductDto(p.getId(), p.getName(), p.getPrice(), categoryId);
    }
}
