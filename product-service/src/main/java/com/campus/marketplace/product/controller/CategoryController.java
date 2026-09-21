package com.campus.marketplace.product.controller;

import com.campus.marketplace.product.dto.request.CategoryRequest;
import com.campus.marketplace.product.dto.response.CategoryResponse;
import com.campus.marketplace.product.service.CategoryService;
import com.campus.marketplace.product.wrapper.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Helper methods for role checking
    private boolean isAdmin(String role) {
        if (role == null) return false;
        // Remove quotes if present
        String cleanRole = role.replace("\"", "");
        return "ROLE_ADMIN".equals(cleanRole);
    }

    // ✅ CREATE CATEGORY - Admin only
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
            @Valid @RequestBody CategoryRequest request,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        System.out.println("=== Create Category - User Role: '" + userRole + "' ===");

        if (!isAdmin(userRole)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can create categories"));
        }

        CategoryResponse response = categoryService.createCategory(request);
        return ResponseEntity.ok(ApiResponse.success("Category created successfully", response));
    }

    // ✅ GET ALL CATEGORIES - Everyone can view
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    // ✅ GET CATEGORY BY ID - Everyone can view
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(@PathVariable Long id) {
        CategoryResponse category = categoryService.getCategoryById(id);
        return ResponseEntity.ok(ApiResponse.success(category));
    }

    // ✅ DELETE CATEGORY - Admin only
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        System.out.println("=== Delete Category - User Role: '" + userRole + "' ===");

        if (!isAdmin(userRole)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can delete categories"));
        }

        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully", null));
    }

    // ✅ UPDATE CATEGORY - Admin only
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        System.out.println("=== Update Category - User Role: '" + userRole + "' ===");

        if (!isAdmin(userRole)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("Only admins can update categories"));
        }

        CategoryResponse response = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(ApiResponse.success("Category updated successfully", response));
    }
}