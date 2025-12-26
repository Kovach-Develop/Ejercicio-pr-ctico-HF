package com.example.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.store.dto.ProductRequest;
import com.example.store.dto.ProductResponse;
import com.example.store.exception.NotFoundException;
import com.example.store.model.entity.Categorys;
import com.example.store.model.entity.Products;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private AuditService auditService;

    @InjectMocks private ProductService productService;

    @Captor private ArgumentCaptor<Products> productCaptor;
    @Captor private ArgumentCaptor<Map<String, Object>> auditPayloadCaptor;

    private Products existing;
    private Categorys cat1;
    private Categorys cat2;

    @BeforeEach
    void setup() {
        cat1 = new Categorys();
        cat1.setId(10L);
        cat1.setName("Cat 1");

        cat2 = new Categorys();
        cat2.setId(20L);
        cat2.setName("Cat 2");

        existing = new Products();
        existing.setId(1L);
        existing.setTitle("Old title");
        existing.setDescription("Old desc");
        existing.setPrice(new BigDecimal("100.00"));
        existing.setStock(5);
        existing.setCategory(cat1);
        existing.setDeleted(false);
    }

    @Test
    void update_whenOnlyPriceProvided_updatesOnlyPrice_andKeepsOtherFields() {
        when(productRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Products.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductRequest req = new ProductRequest();
        req.setPrice(new BigDecimal("999.99"));
        // no title/desc/stock/categoryId => should not be modified

        ProductResponse resp = productService.update(1L, req);

        verify(productRepository).save(productCaptor.capture());
        Products saved = productCaptor.getValue();

        assertEquals("Old title", saved.getTitle());
        assertEquals("Old desc", saved.getDescription());
        assertEquals(new BigDecimal("999.99"), saved.getPrice());
        assertEquals(5, saved.getStock());
        assertEquals(10L, saved.getCategory().getId());

        // category repo should NOT be called
        verify(categoryRepository, never()).findById(anyLong());

        // audit called
        verify(auditService).record(eq("PRODUCT"), eq(1L), eq("UPDATE"), anyMap());

        // response reflects updated price
        assertEquals(1L, resp.getId());
        assertEquals(new BigDecimal("999.99"), resp.getPrice());
    }

    @Test
    void update_whenTitleBlank_doesNotOverrideExistingTitle() {
        when(productRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Products.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductRequest req = new ProductRequest();
        req.setTitle("   "); // blank => ignore
        req.setPrice(new BigDecimal("150.00"));

        productService.update(1L, req);

        verify(productRepository).save(productCaptor.capture());
        Products saved = productCaptor.getValue();

        assertEquals("Old title", saved.getTitle(), "Blank title must not overwrite existing title");
        assertEquals(new BigDecimal("150.00"), saved.getPrice());
    }

    @Test
    void update_whenCategoryIdProvided_changesCategory() {
        when(productRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(20L)).thenReturn(Optional.of(cat2));
        when(productRepository.save(any(Products.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductRequest req = new ProductRequest();
        req.setCategoryId(20L);

        productService.update(1L, req);

        verify(categoryRepository).findById(20L);
        verify(productRepository).save(productCaptor.capture());

        Products saved = productCaptor.getValue();
        assertEquals(20L, saved.getCategory().getId());
    }

    @Test
    void update_whenProductNotFound_throwsNotFound() {
        when(productRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.empty());

        ProductRequest req = new ProductRequest();
        req.setPrice(new BigDecimal("200.00"));

        NotFoundException ex = assertThrows(NotFoundException.class, () -> productService.update(1L, req));
        assertTrue(ex.getMessage().contains("Product not found"));

        verify(productRepository, never()).save(any());
        verify(auditService, never()).record(any(), any(), any(), anyMap());
    }

    @Test
    void update_whenCategoryNotFound_throwsNotFound_andDoesNotSave() {
        when(productRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        ProductRequest req = new ProductRequest();
        req.setCategoryId(99L);

        NotFoundException ex = assertThrows(NotFoundException.class, () -> productService.update(1L, req));
        assertTrue(ex.getMessage().contains("Category not found"));

        verify(productRepository, never()).save(any());
        verify(auditService, never()).record(any(), any(), any(), anyMap());
    }

    @Test
    void update_auditsBeforeAndAfter() {
        when(productRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Products.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductRequest req = new ProductRequest();
        req.setPrice(new BigDecimal("123.45"));
        req.setStock(99);

        productService.update(1L, req);

        verify(auditService).record(eq("PRODUCT"), eq(1L), eq("UPDATE"), auditPayloadCaptor.capture());
        Map<String, Object> payload = auditPayloadCaptor.getValue();

        assertNotNull(payload.get("before"));
        assertNotNull(payload.get("after"));

        @SuppressWarnings("unchecked")
        Map<String, Object> before = (Map<String, Object>) payload.get("before");
        @SuppressWarnings("unchecked")
        Map<String, Object> after = (Map<String, Object>) payload.get("after");

        assertEquals("Old title", before.get("title"));
        assertEquals("Old title", after.get("title"));

        // price/stock should reflect the change in "after"
        assertEquals("100.00", String.valueOf(before.get("price"))); // depende cómo serialices price en auditMap
        assertEquals("123.45", String.valueOf(after.get("price")));

        assertEquals(5, before.get("stock"));
        assertEquals(99, after.get("stock"));
    }
}
