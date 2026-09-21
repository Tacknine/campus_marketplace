package com.campus.marketplace.product.service.impl;

import com.campus.marketplace.product.dto.request.ProductRequest;
import com.campus.marketplace.product.dto.response.ProductResponse;
import com.campus.marketplace.product.entity.Category;
import com.campus.marketplace.product.entity.Product;
import com.campus.marketplace.product.entity.StockMovement;
import com.campus.marketplace.product.entity.StockMovementType;
import com.campus.marketplace.product.event.OrderAcceptedEvent;
import com.campus.marketplace.product.mapper.ProductMapper;
import com.campus.marketplace.product.repository.CategoryRepository;
import com.campus.marketplace.product.repository.ProductRepository;
import com.campus.marketplace.product.repository.StockMovementRepository;
import com.campus.marketplace.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public ProductServiceImpl(ProductRepository productRepository,
                              CategoryRepository categoryRepository,
                              StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request, Long sellerId) {
        // Check if sellerId is valid
        if (sellerId == null) {
            throw new RuntimeException("Seller ID is required. Please login first.");
        }

        if (sellerId <= 0) {
            throw new RuntimeException("Invalid seller ID: " + sellerId);
        }

        // Optional: Check if seller exists in database
        // User seller = userRepository.findById(sellerId)
        //         .orElseThrow(() -> new RuntimeException("Seller with ID " + sellerId + " not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category with ID " + request.getCategoryId() + " not found"));

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setCategory(category);
        product.setSellerId(sellerId);
        product.setImageUrl(request.getImageUrl());

        Product saved = productRepository.save(product);

        // Record initial stock movement if quantity > 0
        if (request.getStockQuantity() > 0) {
            StockMovement movement = new StockMovement();
            movement.setProduct(saved);
            movement.setQuantity(request.getStockQuantity());
            movement.setType(StockMovementType.IN);
            movement.setReason("Initial Stock creation");
            stockMovementRepository.save(movement);
        }

        return ProductMapper.toProductResponse(saved);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductMapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ProductMapper.toProductResponse(product);
    }

    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId).stream()
                .map(ProductMapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> getProductsBySeller(Long sellerId) {
        return productRepository.findBySellerId(sellerId).stream()
                .map(ProductMapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductResponse> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCase(query).stream()
                .map(ProductMapper::toProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponse adjustStock(Long id, Integer quantity, String type, String reason) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        StockMovementType movementType = StockMovementType.valueOf(type.toUpperCase());
        if (movementType == StockMovementType.OUT && product.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for manual deduction");
        }

        if (movementType == StockMovementType.IN) {
            product.setStockQuantity(product.getStockQuantity() + quantity);
        } else {
            product.setStockQuantity(product.getStockQuantity() - quantity);
        }

        Product saved = productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(saved);
        movement.setQuantity(quantity);
        movement.setType(movementType);
        movement.setReason(reason);
        stockMovementRepository.save(movement);

        return ProductMapper.toProductResponse(saved);
    }


    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        // ✅ Futa stock movements kwanza
        stockMovementRepository.deleteByProductId(id);

        // ✅ Kisha futa product
        productRepository.delete(product);
    }
    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        Product updated = productRepository.save(product);
        return ProductMapper.toProductResponse(updated);
    }
    @Transactional
    @Override
    public void decreaseStockForOrder(Long orderId, List<OrderAcceptedEvent.OrderItemDto> items) {
        for (OrderAcceptedEvent.OrderItemDto item : items) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product ID " + item.getProductId() + " not found"));

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for Product ID " + product.getId() + " (" + product.getName() + "). Available: " + product.getStockQuantity() + ", Required: " + item.getQuantity());
            }

            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);

            StockMovement movement = new StockMovement();
            movement.setProduct(product);
            movement.setQuantity(item.getQuantity());
            movement.setType(StockMovementType.OUT);
            movement.setReason("Order Accepted deduction. Order ID: " + orderId);
            stockMovementRepository.save(movement);
        }
    }
}
