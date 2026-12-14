package com.gathadi.ajay.ecommerce.service;

import com.gathadi.ajay.ecommerce.dataTransferObjects.CategoryRequest;
import com.gathadi.ajay.ecommerce.dataTransferObjects.CategoryResponse;

public interface CategoryService {
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    CategoryRequest createCategory(CategoryRequest category);

    CategoryRequest deleteCategory(Long categoryId);

    CategoryRequest updateCategory(CategoryRequest categoryRequest, Long categoryId);
}
