package com.hashedin.huspark.service;

import com.hashedin.huspark.dto.ServiceCategoryRequest;
import com.hashedin.huspark.dto.ServiceCategoryResponse;
import com.hashedin.huspark.exception.BadRequestException;
import com.hashedin.huspark.exception.ResourceNotFoundException;
import com.hashedin.huspark.model.ServiceCategory;
import com.hashedin.huspark.repository.ServiceCategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServiceCategoryService {

    private static final Logger logger = LoggerFactory.getLogger(ServiceCategoryService.class);

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Transactional
    public ServiceCategoryResponse createCategory(ServiceCategoryRequest request) {
        logger.info("Creating service category: {}", request.getName());

        if (serviceCategoryRepository.existsByName(request.getName())) {
            logger.error("Category already exists: {}", request.getName());
            throw new BadRequestException("Service category with this name already exists");
        }

        ServiceCategory category = new ServiceCategory();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setActive(request.getActive() != null ? request.getActive() : true);

        ServiceCategory savedCategory = serviceCategoryRepository.save(category);
        logger.info("Service category created successfully: {}", savedCategory.getName());

        return mapToResponse(savedCategory);
    }

    @Transactional
    public ServiceCategoryResponse updateCategory(Long id, ServiceCategoryRequest request) {
        logger.info("Updating service category: {}", id);

        ServiceCategory category = serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCategory", "id", id));

        if (!category.getName().equals(request.getName()) &&
                serviceCategoryRepository.existsByName(request.getName())) {
            throw new BadRequestException("Service category with this name already exists");
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }

        ServiceCategory updatedCategory = serviceCategoryRepository.save(category);
        logger.info("Service category updated successfully: {}", updatedCategory.getName());

        return mapToResponse(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        logger.info("Deleting service category: {}", id);

        ServiceCategory category = serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCategory", "id", id));

        serviceCategoryRepository.delete(category);
        logger.info("Service category deleted successfully: {}", id);
    }

    public ServiceCategoryResponse getCategoryById(Long id) {
        logger.info("Fetching service category: {}", id);

        ServiceCategory category = serviceCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceCategory", "id", id));

        return mapToResponse(category);
    }

    public Page<ServiceCategoryResponse> getAllCategories(Pageable pageable) {
        logger.info("Fetching all service categories");
        return serviceCategoryRepository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<ServiceCategoryResponse> getActiveCategories(Pageable pageable) {
        logger.info("Fetching active service categories");
        return serviceCategoryRepository.findByActive(true, pageable).map(this::mapToResponse);
    }

    private ServiceCategoryResponse mapToResponse(ServiceCategory category) {
        ServiceCategoryResponse response = new ServiceCategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setActive(category.getActive());
        response.setCreatedAt(category.getCreatedAt());
        return response;
    }
}