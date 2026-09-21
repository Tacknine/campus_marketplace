package com.campus.marketplace.product.mapper;

import com.campus.marketplace.product.dto.response.ProductResponse;
import com.campus.marketplace.product.entity.Product;

public class ProductMapper {

    public static ProductResponse toProductResponse(Product product) {
        if (product == null) {
            return null;
        }
        return new ProductResponse(

                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getSellerId(),
                product.getImageUrl()
        );
    }
}
