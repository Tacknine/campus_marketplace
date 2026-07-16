package com.campus.marketplace.product.service;

import com.campus.marketplace.product.dto.request.ProductRequest;
import com.campus.marketplace.product.dto.response.ProductResponse;
import com.campus.marketplace.product.event.OrderAcceptedEvent;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductRequest request, Long sellerId);
    List<ProductResponse> getAllProducts();
    ProductResponse getProductById(Long id);
    List<ProductResponse> getProductsByCategory(Long categoryId);
    List<ProductResponse> getProductsBySeller(Long sellerId);
    List<ProductResponse> searchProducts(String query);
    ProductResponse adjustStock(Long id, Integer quantity, String type, String reason);

    // ✅ Ongeza hizi
    void deleteProduct(Long id);
    ProductResponse updateProduct(Long id, ProductRequest request);

    @Transactional
    void decreaseStockForOrder(Long orderId, List<OrderAcceptedEvent.OrderItemDto> items);
}