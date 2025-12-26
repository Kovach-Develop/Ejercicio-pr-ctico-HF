package com.example.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.store.dto.CategoryRequest;
import com.example.store.dto.CategoryResponse;
import com.example.store.exception.BadRequestException;
import com.example.store.exception.NotFoundException;
import com.example.store.model.entity.Categorys;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;

import java.util.List;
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
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;
    @Mock private ProductRepository productRepository;
    @Mock private AuditService auditService;

    @InjectMocks private CategoryService categoryService;

    @Captor private ArgumentCaptor<Categorys> categoryCaptor;
    @Captor private ArgumentCaptor<Map<String, Object>> auditMapCaptor;

    private Categorys cat1;
    private Categorys cat2;

    @BeforeEach
    void setup() {
        cat1 = new Categorys("Electronics");
        cat1.setId(1L);

        cat2 = new Categorys("Books");
        cat2.setId(2L);
    }

    @Test
    void list_returnsAllMappedDtos() {
        when(categoryRepository.findAll()).thenReturn(List.of(cat1, cat2));

        List<CategoryResponse> result = categoryService.list();

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Electronics", result.get(0).getName());
        assertEquals(2L, result.get(1).getId());
        assertEquals("Books", result.get(1).getName());

        verify(categoryRepository).findAll();
        verifyNoInteractions(productRepository);
        verifyNoInteractions(auditService);
    }

    @Test
    void get_whenFound_returnsDto() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat1));

        CategoryResponse result = categoryService.get(1L);

        assertEquals(1L, result.getId());
        assertEquals("Electronics", result.getName());
        verify(categoryRepository).findById(1L);
    }

    @Test
    void get_whenNotFound_throwsNotFound() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> categoryService.get(99L));
        assertTrue(ex.getMessage().contains("Category not found: 99"));

        verify(categoryRepository).findById(99L);
        verifyNoInteractions(auditService);
    }

    @Test
    void create_whenNameExists_throwsBadRequest() {
        CategoryRequest req = new CategoryRequest();
        req.setName("Electronics");

        when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> categoryService.create(req));
        assertTrue(ex.getMessage().toLowerCase().contains("already exists"));

        verify(categoryRepository).existsByNameIgnoreCase("Electronics");
        verify(categoryRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void create_whenOk_trimsName_saves_audits_andReturnsDto() {
        CategoryRequest req = new CategoryRequest();
        req.setName("  New Cat  ");

        when(categoryRepository.existsByNameIgnoreCase("  New Cat  ")).thenReturn(false);

        // capture and simulate repository assigning ID
        when(categoryRepository.save(any(Categorys.class))).thenAnswer(inv -> {
            Categorys c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CategoryResponse result = categoryService.create(req);

        verify(categoryRepository).save(categoryCaptor.capture());
        Categorys saved = categoryCaptor.getValue();
        assertEquals("New Cat", saved.getName(), "Name should be trimmed before save");

        verify(auditService).record(eq("CATEGORY"), eq(10L), eq("CREATE"), auditMapCaptor.capture());
        Map<String, Object> payload = auditMapCaptor.getValue();
        assertEquals("New Cat", payload.get("name"));

        assertEquals(10L, result.getId());
        assertEquals("New Cat", result.getName());
    }

    @Test
    void update_whenCategoryNotFound_throwsNotFound() {
        CategoryRequest req = new CategoryRequest();
        req.setName("Updated");

        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> categoryService.update(99L, req));
        assertTrue(ex.getMessage().contains("Category not found: 99"));

        verify(categoryRepository).findById(99L);
        verify(categoryRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void update_whenNameChangesAndNewNameAlreadyExists_throwsBadRequest() {
        CategoryRequest req = new CategoryRequest();
        req.setName("  Books  "); // newName = "Books"

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat1)); // oldName = Electronics
        when(categoryRepository.existsByNameIgnoreCase("Books")).thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> categoryService.update(1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("already exists"));

        verify(categoryRepository).findById(1L);
        verify(categoryRepository).existsByNameIgnoreCase("Books");
        verify(categoryRepository, never()).save(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void update_whenSameNameDifferentCase_doesNotCheckDuplicate_saves_audits() {
        // oldName = Electronics
        CategoryRequest req = new CategoryRequest();
        req.setName("  ELECTRONICS  "); // equalsIgnoreCase -> true (no duplicate check)

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat1));
        when(categoryRepository.save(any(Categorys.class))).thenAnswer(inv -> inv.getArgument(0));

        CategoryResponse result = categoryService.update(1L, req);

        verify(categoryRepository, never()).existsByNameIgnoreCase(anyString());
        verify(categoryRepository).save(categoryCaptor.capture());

        Categorys saved = categoryCaptor.getValue();
        assertEquals("ELECTRONICS", saved.getName(), "Service sets trimmed newName");

        verify(auditService).record(eq("CATEGORY"), eq(1L), eq("UPDATE"), auditMapCaptor.capture());
        Map<String, Object> payload = auditMapCaptor.getValue();
        assertEquals("Electronics", payload.get("oldName"));
        assertEquals("ELECTRONICS", payload.get("newName"));

        assertEquals(1L, result.getId());
        assertEquals("ELECTRONICS", result.getName());
    }

    @Test
    void delete_whenCategoryNotFound_throwsNotFound() {
        when(categoryRepository.findById(77L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> categoryService.delete(77L));
        assertTrue(ex.getMessage().contains("Category not found: 77"));

        verify(categoryRepository).findById(77L);
        verifyNoInteractions(productRepository);
        verify(categoryRepository, never()).delete(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void delete_whenHasProducts_throwsBadRequest_andDoesNotDelete() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat1));
        when(productRepository.existsByCategory_IdAndDeletedFalse(1L)).thenReturn(true);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> categoryService.delete(1L));
        assertTrue(ex.getMessage().toLowerCase().contains("cannot delete"));

        verify(productRepository).existsByCategory_IdAndDeletedFalse(1L);
        verify(categoryRepository, never()).delete(any());
        verifyNoInteractions(auditService);
    }

    @Test
    void delete_whenOk_deletes_andAudits() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat1));
        when(productRepository.existsByCategory_IdAndDeletedFalse(1L)).thenReturn(false);

        categoryService.delete(1L);

        verify(categoryRepository).delete(cat1);
        verify(auditService).record(eq("CATEGORY"), eq(1L), eq("DELETE"), auditMapCaptor.capture());

        Map<String, Object> payload = auditMapCaptor.getValue();
        assertEquals("Electronics", payload.get("name"));
    }
}
