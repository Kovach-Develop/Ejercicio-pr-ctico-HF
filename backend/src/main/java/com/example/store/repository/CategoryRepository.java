package com.example.store.repository;

import com.example.store.model.entity.Categorys;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Categorys, Long> {
  boolean existsByNameIgnoreCase(String name);
}
