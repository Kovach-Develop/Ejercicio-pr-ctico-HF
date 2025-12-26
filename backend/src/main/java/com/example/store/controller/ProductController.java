package com.example.store.controller;

import com.example.store.dto.ProductRequest;
import com.example.store.dto.ProductResponse;
import com.example.store.dto.StockPatchRequest;
import com.example.store.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {

  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @PostMapping
  public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest req) {
    return ResponseEntity.ok(productService.create(req));
  }

  @GetMapping
  public Page<ProductResponse> list(
      @RequestParam Optional<Integer> page,
      @RequestParam Optional<Integer> size,
      @RequestParam Optional<String> sort,
      @RequestParam Optional<String> dir,
      @RequestParam Optional<String> q,
      @RequestParam Optional<Long> categoryId,
      @RequestParam Optional<BigDecimal> min,
      @RequestParam Optional<BigDecimal> max
  ) {
    // Supports pagination and optional filters in a single endpoint
    return productService.listWithFilters(page, size, sort, dir, q, categoryId, min, max);
  }

  @GetMapping("/{id}")
  public ProductResponse get(@PathVariable Long id) {
    return productService.get(id);
  }

  @PutMapping("/{id}")
  public ResponseEntity<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
    return ResponseEntity.ok(productService.update(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    productService.softDelete(id);
    return ResponseEntity.noContent().build();
  }

  @PatchMapping("/{id}/stock")
  public ResponseEntity<ProductResponse> patchStock(@PathVariable Long id, @Valid @RequestBody StockPatchRequest req) {
    return ResponseEntity.ok(productService.updateStock(id, req));
  }

  @GetMapping("/category/{categoryId}")
  public List<ProductResponse> byCategory(@PathVariable Long categoryId) {
    return productService.byCategory(categoryId);
  }

  @GetMapping("/search")
  public List<ProductResponse> search(@RequestParam("q") String q) {
    return productService.search(q);
  }

  @GetMapping("/price-range")
  public List<ProductResponse> priceRange(@RequestParam("min") BigDecimal min, @RequestParam("max") BigDecimal max) {
    return productService.priceRange(min, max);
  }
}
