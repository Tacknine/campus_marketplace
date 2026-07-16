package com.campus.marketplace.product.service;

import com.campus.marketplace.product.dto.request.CategoryRequest;
import com.campus.marketplace.product.dto.response.CategoryResponse;
import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest request);
    List<CategoryResponse> getAllCategories();
    CategoryResponse getCategoryById(Long id);

    // ✅ Ongeza hizi
    void deleteCategory(Long id);
    CategoryResponse updateCategory(Long id, CategoryRequest request);
}