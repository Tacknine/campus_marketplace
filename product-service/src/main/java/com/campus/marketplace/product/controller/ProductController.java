package com.campus.marketplace.product.controller;

import com.campus.marketplace.product.dto.request.ProductRequest;
import com.campus.marketplace.product.dto.request.StockAdjustmentRequest;
import com.campus.marketplace.product.dto.response.ProductResponse;
import com.campus.marketplace.product.service.ProductService;
import com.campus.marketplace.product.wrapper.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Helper methods for role checking
    private boolean isAdmin(String role) {
        if (role == null) return false;
        String cleanRole = role.replace("\"", "");
        return "ROLE_ADMIN".equals(cleanRole);
    }

    private boolean isSeller(String role) {
        if (role == null) return false;
        String cleanRole = role.replace("\"", "");
        return "ROLE_SELLER".equals(cleanRole);
    }

    // ✅ CREATE PRODUCT - Seller and Admin can create
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        System.out.println("=== Create Product - User Role: '" + userRole + "', UserId: " + userId + " ===");

        if (!isSeller(userRole) && !isAdmin(userRole)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only sellers and admins can create products"));
        }

        Long sellerId = userId != null ? userId : 1L;
        ProductResponse response = productService.createProduct(request, sellerId);
        return ResponseEntity.ok(ApiResponse.success("Product created successfully", response));
    }

    // ✅ GET ALL PRODUCTS - Everyone can view
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
        List<ProductResponse> products = productService.getAllProducts();
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    // ✅ GET PRODUCT BY ID - Everyone can view
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(product));
    }

    // ✅ GET PRODUCTS BY CATEGORY - Everyone can view
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(@PathVariable Long categoryId) {
        List<ProductResponse> products = productService.getProductsByCategory(categoryId);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    // ✅ GET PRODUCTS BY SELLER - Everyone can view
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsBySeller(@PathVariable Long sellerId) {
        List<ProductResponse> products = productService.getProductsBySeller(sellerId);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    // ✅ SEARCH PRODUCTS - Everyone can view
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> searchProducts(@RequestParam String query) {
        List<ProductResponse> products = productService.searchProducts(query);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    // ✅ ADJUST STOCK - Seller (own product) or Admin - MOJA TU
    @PostMapping("/{id}/stock")
    public ResponseEntity<ApiResponse<ProductResponse>> adjustStock(
            @PathVariable Long id,
            @Valid @RequestBody StockAdjustmentRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        System.out.println("=== Adjust Stock - User Role: '" + userRole + "', UserId: " + userId + " ===");

        if (!isSeller(userRole) && !isAdmin(userRole)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only sellers and admins can adjust stock"));
        }

        // Check if seller owns this product (unless admin)
        if (!isAdmin(userRole)) {
            ProductResponse product = productService.getProductById(id);
            if (!product.getSellerId().equals(userId)) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("You can only adjust stock for your own products"));
            }
        }

        ProductResponse response = productService.adjustStock(
                id,
                request.getQuantity(),
                request.getType(),
                request.getReason()
        );
        return ResponseEntity.ok(ApiResponse.success("Stock adjusted successfully", response));
    }

    // ✅ DELETE PRODUCT - Seller (own product) or Admin
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        System.out.println("=== Delete Product - User Role: '" + userRole + "', UserId: " + userId + " ===");
        System.out.println("Is Seller: " + isSeller(userRole));
        System.out.println("Is Admin: " + isAdmin(userRole));

        if (!isSeller(userRole) && !isAdmin(userRole)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only sellers and admins can delete products"));
        }

        // Check if seller owns this product (unless admin)
        if (!isAdmin(userRole)) {
            ProductResponse product = productService.getProductById(id);
            if (!product.getSellerId().equals(userId)) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("You can only delete your own products"));
            }
        }

        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }

    // ✅ UPDATE PRODUCT - Seller (own product) or Admin
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        System.out.println("=== Update Product - User Role: '" + userRole + "', UserId: " + userId + " ===");

        if (!isSeller(userRole) && !isAdmin(userRole)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only sellers and admins can update products"));
        }

        // Check if seller owns this product (unless admin)
        if (!isAdmin(userRole)) {
            ProductResponse product = productService.getProductById(id);
            if (!product.getSellerId().equals(userId)) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("You can only update your own products"));
            }
        }

        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", response));
    }
}