package com.example.store.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductRequest {

  @NotBlank
  @Size(min = 2, max = 200)
  private String title;

  @Size(max = 2000)
  private String description;

  @NotNull
  @DecimalMin(value = "0.00", inclusive = true)
  private BigDecimal price;

  @NotNull
  @Min(0)
  private Integer stock;

  @NotNull
  @Positive
  private Long categoryId;

  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }

  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }

  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }

  public Integer getStock() { return stock; }
  public void setStock(Integer stock) { this.stock = stock; }

  public Long getCategoryId() { return categoryId; }
  public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
