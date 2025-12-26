package com.example.store.dto;

import java.math.BigDecimal;

public class ProductResponse {
  private Long id;
  private String title;
  private String description;
  private BigDecimal price;
  private Integer stock;
  private boolean deleted;

  private CategoryResponse category;

  public ProductResponse() {}

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }

  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }

  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }

  public Integer getStock() { return stock; }
  public void setStock(Integer stock) { this.stock = stock; }

  public boolean isDeleted() { return deleted; }
  public void setDeleted(boolean deleted) { this.deleted = deleted; }

  public CategoryResponse getCategory() { return category; }
  public void setCategory(CategoryResponse category) { this.category = category; }
}
