package com.campus.marketplace.product.mapper;

import com.campus.marketplace.product.dto.response.CategoryResponse;
import com.campus.marketplace.product.entity.Category;

public class CategoryMapper {

    public static CategoryResponse toCategoryResponse(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
