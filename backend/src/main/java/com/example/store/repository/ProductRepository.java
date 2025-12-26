package com.example.store.repository;

import com.example.store.model.entity.Products;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Products, Long> {

  Optional<Products> findByIdAndDeletedFalse(Long id);

  Page<Products> findAllByDeletedFalse(Pageable pageable);

  List<Products> findByCategory_IdAndDeletedFalse(Long categoryId);

  List<Products> findByTitleContainingIgnoreCaseAndDeletedFalse(String title);

  List<Products> findByPriceBetweenAndDeletedFalse(BigDecimal min, BigDecimal max);

  boolean existsByCategory_IdAndDeletedFalse(Long categoryId);
}
