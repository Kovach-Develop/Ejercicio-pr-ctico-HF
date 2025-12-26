package com.example.store.service;

import com.example.store.dto.CategoryRequest;
import com.example.store.dto.CategoryResponse;
import com.example.store.exception.BadRequestException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.entity.Categorys;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

  private final CategoryRepository categoryRepository;
  private final ProductRepository productRepository;
  private final AuditService auditService;

  public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository, AuditService auditService) {
    this.categoryRepository = categoryRepository;
    this.productRepository = productRepository;
    this.auditService = auditService;
  }

  public List<CategoryResponse> list() {
    return categoryRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
  }

  public CategoryResponse get(Long id) {
    Categorys c = categoryRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Category not found: " + id));
    return toDto(c);
  }

  public CategoryResponse create(CategoryRequest req) {
    if (categoryRepository.existsByNameIgnoreCase(req.getName())) {
      throw new BadRequestException("Category name already exists");
    }
    Categorys c = new Categorys(req.getName().trim());
    Categorys saved = categoryRepository.save(c);

    auditService.record("CATEGORY", saved.getId(), "CREATE", Map.of("name", saved.getName()));
    return toDto(saved);
  }

  public CategoryResponse update(Long id, CategoryRequest req) {
    Categorys c = categoryRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Category not found: " + id));

    String oldName = c.getName();
    String newName = req.getName().trim();

    if (!oldName.equalsIgnoreCase(newName) && categoryRepository.existsByNameIgnoreCase(newName)) {
      throw new BadRequestException("Category name already exists");
    }

    c.setName(newName);
    Categorys saved = categoryRepository.save(c);

    auditService.record("CATEGORY", saved.getId(), "UPDATE", Map.of("oldName", oldName, "newName", newName));
    return toDto(saved);
  }

  public void delete(Long id) {
    Categorys c = categoryRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Category not found: " + id));

    if (productRepository.existsByCategory_IdAndDeletedFalse(id)) {
      throw new BadRequestException("Cannot delete category with products");
    }

    categoryRepository.delete(c);
    auditService.record("CATEGORY", id, "DELETE", Map.of("name", c.getName()));
  }

  private CategoryResponse toDto(Categorys c) {
    return new CategoryResponse(c.getId(), c.getName());
  }
}
