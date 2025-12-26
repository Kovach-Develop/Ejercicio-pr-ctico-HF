package com.example.store.config;

import com.example.store.model.entity.Categorys;
import com.example.store.model.entity.Products;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Carga inicial desde el JSON proporcionado (data/data.json).
 *
 * Opción A:
 * - Persistimos SOLO lo necesario: title, description, price, stock (default), category.
 * - Ignoramos image y rating.
 */
@Component
public class SeedDataLoader implements CommandLineRunner {

  private final CategoryRepository categoryRepository;
  private final ProductRepository productRepository;
  private final ObjectMapper objectMapper;

  public SeedDataLoader(CategoryRepository categoryRepository, ProductRepository productRepository, ObjectMapper objectMapper) {
    this.categoryRepository = categoryRepository;
    this.productRepository = productRepository;
    this.objectMapper = objectMapper;
  }

  @Override
  @Transactional
  public void run(String... args) throws Exception {
    // Seed only when empty to avoid duplicates on restart
    if (categoryRepository.count() > 0 || productRepository.count() > 0) return;

    ClassPathResource res = new ClassPathResource("data/data.json");
    if (!res.exists()) return;

    try (InputStream is = res.getInputStream()) {
      List<SeedItem> items = objectMapper.readValue(is, new TypeReference<List<SeedItem>>() {});
      if (items == null || items.isEmpty()) return;

      // Map category_id -> Category
      Map<Long, Categorys> categoryMap = new HashMap<>();

      for (SeedItem it : items) {
        if (it.categoryId == null || it.category == null) continue;
        categoryMap.computeIfAbsent(it.categoryId, cid -> categoryRepository.save(new Categorys(it.category.trim())));
      }

      // Products
      for (SeedItem it : items) {
        if (it.title == null || it.price == null || it.categoryId == null) continue;

        Categorys c = categoryMap.get(it.categoryId);
        if (c == null) continue;

        Products p = new Products();
        p.setTitle(it.title.trim());
        p.setDescription(it.description);
        p.setPrice(it.price);
        // El JSON no trae stock. Seteamos un stock inicial razonable (puedes cambiarlo).
        p.setStock(it.stock != null ? it.stock : 10);
        p.setCategory(c);
        p.setDeleted(false);

        productRepository.save(p);
      }
    }
  }

  /**
   * Estructura esperada por el JSON proporcionado.
   * Campos no usados (image, rating) se omiten intencionalmente.
   */
  public static class SeedItem {
    public Long id;
    public String title;
    public BigDecimal price;
    public String description;
    public String category;
    public Long categoryId; // maps from "category_id"
    public Integer stock;   // optional (not present in given JSON)

    @com.fasterxml.jackson.annotation.JsonProperty("category_id")
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
  }
}
