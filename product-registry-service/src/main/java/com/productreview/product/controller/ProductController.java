package com.productreview.product.controller;

import com.productreview.product.dto.ProductDto;
import com.productreview.product.dto.ProductSearchRequest;
import com.productreview.product.dto.ProductSearchResponse;
import com.productreview.product.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Create a new product
     */
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductDto productDto) {
        logger.info("Creating new product: {}", productDto.getName());
        
        try {
            ProductDto createdProduct = productService.createProduct(productDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProduct);
        } catch (Exception e) {
            logger.error("Error creating product: {}", productDto.getName(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get product by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable String id) {
        logger.debug("Fetching product with ID: {}", id);
        
        return productService.getProductById(id)
                .map(product -> ResponseEntity.ok().body(product))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update an existing product
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable String id, 
                                                   @Valid @RequestBody ProductDto productDto) {
        logger.info("Updating product with ID: {}", id);
        
        return productService.updateProduct(id, productDto)
                .map(product -> ResponseEntity.ok().body(product))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Search products with filtering and pagination
     */
    @GetMapping("/search")
    public ResponseEntity<ProductSearchResponse> searchProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) List<String> categories,
            @RequestParam(required = false) List<String> brands,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        logger.debug("Searching products with query: {}, category: {}, brand: {}", query, category, brand);
        
        ProductSearchRequest request = new ProductSearchRequest();
        request.setQuery(query);
        request.setCategory(category);
        request.setBrand(brand);
        request.setCategories(categories);
        request.setBrands(brands);
        request.setPage(page);
        request.setSize(size);
        request.setSortBy(sortBy);
        request.setSortDirection(sortDirection);
        
        try {
            ProductSearchResponse response = productService.searchProducts(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error searching products", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get product by external ID and source
     */
    @GetMapping("/external/{externalSource}/{externalId}")
    public ResponseEntity<ProductDto> getProductByExternalId(@PathVariable String externalSource,
                                                            @PathVariable String externalId) {
        logger.debug("Fetching product by external ID: {} from source: {}", externalId, externalSource);
        
        return productService.getProductByExternalId(externalId, externalSource)
                .map(product -> ResponseEntity.ok().body(product))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Deactivate a product (soft delete)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateProduct(@PathVariable String id) {
        logger.info("Deactivating product with ID: {}", id);
        
        boolean deactivated = productService.deactivateProduct(id);
        return deactivated ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /**
     * Get all available categories
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        logger.debug("Fetching all product categories");
        
        try {
            List<String> categories = productService.getCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            logger.error("Error fetching categories", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get all available brands
     */
    @GetMapping("/brands")
    public ResponseEntity<List<String>> getBrands() {
        logger.debug("Fetching all product brands");
        
        try {
            List<String> brands = productService.getBrands();
            return ResponseEntity.ok(brands);
        } catch (Exception e) {
            logger.error("Error fetching brands", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Product Registry Service is healthy");
    }
}