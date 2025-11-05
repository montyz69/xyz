package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.ServiceCategoryRequest;
import com.hashedin.huspark.dto.ServiceCategoryResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.ServiceCategory;
import com.hashedin.huspark.repository.ServiceCategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceCategoryServiceTest {

    @Mock
    private ServiceCategoryRepository serviceCategoryRepository;

    @InjectMocks
    private ServiceCategoryService serviceCategoryService;

    private ServiceCategory category;
    private ServiceCategoryRequest request;

    @BeforeEach
    void setUp() {
        category = new ServiceCategory();
        category.setId(1L);
        category.setName("Plumbing");
        category.setDescription("All plumbing services");
        category.setActive(true);

        request = new ServiceCategoryRequest();
        request.setName("Plumbing");
        request.setDescription("All plumbing services");
        request.setActive(true);
    }

    @Test
    void testCreateCategory_Success() {
        when(serviceCategoryRepository.existsByName(anyString())).thenReturn(false);
        when(serviceCategoryRepository.save(any(ServiceCategory.class))).thenReturn(category);

        ServiceCategoryResponse response = serviceCategoryService.createCategory(request);

        assertNotNull(response);
        assertEquals("Plumbing", response.getName());
        assertEquals("All plumbing services", response.getDescription());
        assertTrue(response.getActive());
        verify(serviceCategoryRepository).save(any(ServiceCategory.class));
    }

    @Test
    void testCreateCategory_AlreadyExists() {
        when(serviceCategoryRepository.existsByName(anyString())).thenReturn(true);

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            serviceCategoryService.createCategory(request);
        });

        assertEquals("Service category with this name already exists", exception.getMessage());
        verify(serviceCategoryRepository, never()).save(any(ServiceCategory.class));
    }

    @Test
    void testUpdateCategory_Success() {
        // Set up the existing category
        category.setName("Plumbing");

        // Set up the request with the SAME name (no name change)
        request.setName("Plumbing");
        request.setDescription("Updated description");
        request.setActive(true);

        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(serviceCategoryRepository.save(any(ServiceCategory.class))).thenReturn(category);

        ServiceCategoryResponse response = serviceCategoryService.updateCategory(1L, request);

        assertNotNull(response);
        assertEquals("Plumbing", response.getName());
        verify(serviceCategoryRepository).save(any(ServiceCategory.class));
        // existsByName should NOT be called when name doesn't change
        verify(serviceCategoryRepository, never()).existsByName(anyString());
    }

    @Test
    void testUpdateCategory_WithNameChange_Success() {
        // Set up the existing category
        category.setName("Plumbing");

        // Set up the request with a DIFFERENT name
        request.setName("Electrical");
        request.setDescription("Updated description");
        request.setActive(true);

        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(serviceCategoryRepository.existsByName("Electrical")).thenReturn(false);
        when(serviceCategoryRepository.save(any(ServiceCategory.class))).thenAnswer(invocation -> {
            ServiceCategory savedCategory = invocation.getArgument(0);
            savedCategory.setName("Electrical");
            return savedCategory;
        });

        ServiceCategoryResponse response = serviceCategoryService.updateCategory(1L, request);

        assertNotNull(response);
        assertEquals("Electrical", response.getName());
        verify(serviceCategoryRepository).save(any(ServiceCategory.class));
        verify(serviceCategoryRepository).existsByName("Electrical");
    }

    @Test
    void testUpdateCategory_WithNameChange_AlreadyExists() {
        // Set up the existing category
        category.setName("Plumbing");

        // Set up the request with a DIFFERENT name that already exists
        request.setName("Electrical");

        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.of(category));
        when(serviceCategoryRepository.existsByName("Electrical")).thenReturn(true);

        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            serviceCategoryService.updateCategory(1L, request);
        });

        assertEquals("Service category with this name already exists", exception.getMessage());
        verify(serviceCategoryRepository, never()).save(any(ServiceCategory.class));
    }

    @Test
    void testUpdateCategory_NotFound() {
        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            serviceCategoryService.updateCategory(1L, request);
        });
    }

    @Test
    void testDeleteCategory_Success() {
        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.of(category));
        doNothing().when(serviceCategoryRepository).delete(any(ServiceCategory.class));

        serviceCategoryService.deleteCategory(1L);

        verify(serviceCategoryRepository).delete(any(ServiceCategory.class));
    }

    @Test
    void testGetCategoryById_Success() {
        when(serviceCategoryRepository.findById(any())).thenReturn(Optional.of(category));

        ServiceCategoryResponse response = serviceCategoryService.getCategoryById(1L);

        assertNotNull(response);
        assertEquals("Plumbing", response.getName());
    }

    @Test
    void testGetAllCategories_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ServiceCategory> page = new PageImpl<>(Arrays.asList(category));

        when(serviceCategoryRepository.findAll(pageable)).thenReturn(page);

        Page<ServiceCategoryResponse> response = serviceCategoryService.getAllCategories(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("Plumbing", response.getContent().get(0).getName());
    }

    @Test
    void testGetActiveCategories_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<ServiceCategory> page = new PageImpl<>(Arrays.asList(category));

        when(serviceCategoryRepository.findByActive(true, pageable)).thenReturn(page);

        Page<ServiceCategoryResponse> response = serviceCategoryService.getActiveCategories(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertTrue(response.getContent().get(0).getActive());
    }
}