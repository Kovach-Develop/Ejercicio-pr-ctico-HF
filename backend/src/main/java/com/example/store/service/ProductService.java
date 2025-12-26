package com.example.store.service;

import com.example.store.dto.CategoryResponse;
import com.example.store.dto.ProductRequest;
import com.example.store.dto.ProductResponse;
import com.example.store.dto.StockPatchRequest;
import com.example.store.exception.BadRequestException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.entity.Categorys;
import com.example.store.model.entity.Products;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static helper.PatchHelper.setIfHasText;
import static helper.PatchHelper.setIfNotNull;

@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final AuditService auditService;

  public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, AuditService auditService) {
    this.productRepository = productRepository;
    this.categoryRepository = categoryRepository;
    this.auditService = auditService;
  }

  public ProductResponse create(ProductRequest req) {
    Categorys categorys = categoryRepository.findById(req.getCategoryId())
        .orElseThrow(() -> new NotFoundException("Category not found: " + req.getCategoryId()));

    Products p = new Products();
    p.setTitle(req.getTitle().trim());
    p.setDescription(req.getDescription());
    p.setPrice(req.getPrice());
    p.setStock(req.getStock());
    p.setCategory(categorys);
    p.setDeleted(false);

    Products saved = productRepository.save(p);

    auditService.record("PRODUCT", saved.getId(), "CREATE", Map.of(
        "title", saved.getTitle(),
        "price", String.valueOf(saved.getPrice()),
        "stock", saved.getStock(),
        "categoryId", categorys.getId()
    ));

    return toDto(saved);
  }

  public ProductResponse get(Long id) {
    Products p = productRepository.findByIdAndDeletedFalse(id)
        .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    return toDto(p);
  }

  public Page<ProductResponse> list(Optional<Integer> page, Optional<Integer> size,
                                   Optional<String> sort, Optional<String> dir) {
    Pageable pageable = pageable(page, size, sort, dir);
    return productRepository.findAllByDeletedFalse(pageable).map(this::toDto);
  }

  public Page<ProductResponse> listWithFilters(Optional<Integer> page, Optional<Integer> size,
                                              Optional<String> sort, Optional<String> dir,
                                              Optional<String> q,
                                              Optional<Long> categoryId,
                                              Optional<BigDecimal> min,
                                              Optional<BigDecimal> max) {



    Page<ProductResponse> base = list(page, size, sort, dir);

    List<ProductResponse> filtered = base.getContent().stream()
        .filter(p -> q.map(s -> p.getTitle()
                != null && p.getTitle().toLowerCase().contains(s.toLowerCase())).orElse(true))
        .filter(p -> categoryId.map(cid -> p.getCategory()
                != null && cid.equals(p.getCategory().getId())).orElse(true))
        .filter(p -> min.map(m -> p.getPrice()
                != null && p.getPrice().compareTo(m) >= 0).orElse(true))
        .filter(p -> max.map(m -> p.getPrice()
                != null && p.getPrice().compareTo(m) <= 0).orElse(true))
        .collect(Collectors.toList());

    return new PageImpl<>(filtered, base.getPageable(), base.getTotalElements());
  }

    public ProductResponse update(Long id, ProductRequest req) {
        Products p = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));

        Map<String, Object> before = auditMap(p);

        setIfHasText(req.getTitle(), t -> p.setTitle(t.trim()));
        setIfHasText(req.getDescription(), p::setDescription);

        setIfNotNull(req.getPrice(), p::setPrice);
        setIfNotNull(req.getStock(), p::setStock);

        setIfNotNull(req.getCategoryId(), categoryId -> {
            Categorys categorys = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new NotFoundException("Category not found: " + categoryId));
            p.setCategory(categorys);
        });

        Products saved = productRepository.save(p);

        auditService.record("PRODUCT", saved.getId(), "UPDATE",
                Map.of("before", before, "after", auditMap(saved)));

        return toDto(saved);
    }

    private Map<String, Object> auditMap(Products p) {
        return Map.of(
                "title", p.getTitle(),
                "description", p.getDescription(),
                "price", String.valueOf(p.getPrice()),
                "stock", p.getStock(),
                "categoryId", p.getCategory() != null ? p.getCategory().getId() : null
        );
    }

  public void softDelete(Long id) {
    Products p = productRepository.findByIdAndDeletedFalse(id)
        .orElseThrow(() -> new NotFoundException("Product not found: " + id));

    p.setDeleted(true);
    productRepository.save(p);

    auditService.record("PRODUCT", id, "DELETE", Map.of("title", p.getTitle()));
  }

  public ProductResponse updateStock(Long id, StockPatchRequest req) {
    Products p = productRepository.findByIdAndDeletedFalse(id)
        .orElseThrow(() -> new NotFoundException("Product not found: " + id));

    int oldStock = p.getStock() == null ? 0 : p.getStock();
    int newStock = req.getStock();

    if (newStock < 0) throw new BadRequestException("Stock cannot be negative");

    p.setStock(newStock);
    Products saved = productRepository.save(p);

    auditService.record("PRODUCT", id, "STOCK_UPDATE", Map.of("oldStock", oldStock, "newStock", newStock));
    return toDto(saved);
  }

  public List<ProductResponse> byCategory(Long categoryId) {
    return productRepository.findByCategory_IdAndDeletedFalse(categoryId)
            .stream().map(this::toDto).collect(Collectors.toList());
  }

  public List<ProductResponse> search(String q) {
    return productRepository.findByTitleContainingIgnoreCaseAndDeletedFalse(q)
            .stream().map(this::toDto).collect(Collectors.toList());
  }

  public List<ProductResponse> priceRange(BigDecimal min, BigDecimal max) {
    BigDecimal a = min == null ? BigDecimal.ZERO : min;
    BigDecimal b = max == null ? new BigDecimal("999999999") : max;
    return productRepository.findByPriceBetweenAndDeletedFalse(a, b)
            .stream().map(this::toDto).collect(Collectors.toList());
  }

  private Pageable pageable(Optional<Integer> page, Optional<Integer> size, Optional<String> sort, Optional<String> dir) {
    int p = Math.max(0, page.orElse(0));
    int s = Math.min(200, Math.max(1, size.orElse(20)));
    String sortField = sort.orElse("id");
    Sort.Direction direction = dir.map(d -> "desc".equalsIgnoreCase(d)
            ? Sort.Direction.DESC : Sort.Direction.ASC).orElse(Sort.Direction.ASC);
    return PageRequest.of(p, s, Sort.by(direction, sortField));
  }

  private ProductResponse toDto(Products p) {
    ProductResponse dto = new ProductResponse();
    dto.setId(p.getId());
    dto.setTitle(p.getTitle());
    dto.setDescription(p.getDescription());
    dto.setPrice(p.getPrice());
    dto.setStock(p.getStock());
    dto.setDeleted(p.isDeleted());

    Categorys c = p.getCategory();
    if (c != null) {
      dto.setCategory(new CategoryResponse(c.getId(), c.getName()));
    }
    return dto;
  }
}
