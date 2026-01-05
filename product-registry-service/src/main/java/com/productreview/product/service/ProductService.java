package com.productreview.product.service;

import com.productreview.product.dto.ProductDto;
import com.productreview.product.dto.ProductSearchRequest;
import com.productreview.product.dto.ProductSearchResponse;
import com.productreview.product.model.Product;
import com.productreview.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ExternalProductService externalProductService;

    @Autowired
    public ProductService(ProductRepository productRepository, 
                         ProductMapper productMapper,
                         ExternalProductService externalProductService) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.externalProductService = externalProductService;
    }

    /**
     * Create a new product
     */
    @CacheEvict(value = {"products", "product-search"}, allEntries = true)
    public ProductDto createProduct(ProductDto productDto) {
        logger.info("Creating new product: {}", productDto.getName());
        
        Product product = productMapper.toEntity(productDto);
        
        // Enrich product with external metadata if external ID is provided
        if (StringUtils.hasText(product.getExternalId()) && StringUtils.hasText(product.getExternalSource())) {
            try {
                externalProductService.enrichProductMetadata(product);
            } catch (Exception e) {
                logger.warn("Failed to enrich product metadata for external ID: {}", product.getExternalId(), e);
            }
        }
        
        Product savedProduct = productRepository.save(product);
        logger.info("Product created successfully with ID: {}", savedProduct.getId());
        
        return productMapper.toDto(savedProduct);
    }

    /**
     * Get product by ID
     */
    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public Optional<ProductDto> getProductById(String id) {
        logger.debug("Fetching product by ID: {}", id);
        return productRepository.findById(id)
                .map(productMapper::toDto);
    }

    /**
     * Update an existing product
     */
    @CacheEvict(value = {"products", "product-search"}, allEntries = true)
    public Optional<ProductDto> updateProduct(String id, ProductDto productDto) {
        logger.info("Updating product with ID: {}", id);
        
        return productRepository.findById(id)
                .map(existingProduct -> {
                    // Update fields
                    existingProduct.setName(productDto.getName());
                    existingProduct.setDescription(productDto.getDescription());
                    existingProduct.setCategory(productDto.getCategory());
                    existingProduct.setBrand(productDto.getBrand());
                    existingProduct.setImageUrl(productDto.getImageUrl());
                    
                    if (productDto.getMetadata() != null) {
                        existingProduct.setMetadata(productDto.getMetadata());
                    }
                    
                    Product updatedProduct = productRepository.save(existingProduct);
                    logger.info("Product updated successfully: {}", updatedProduct.getId());
                    
                    return productMapper.toDto(updatedProduct);
                });
    }

    /**
     * Search products with filtering and pagination
     */
    @Cacheable(value = "product-search", key = "#request.toString()")
    @Transactional(readOnly = true)
    public ProductSearchResponse searchProducts(ProductSearchRequest request) {
        logger.debug("Searching products with request: {}", request);
        
        Pageable pageable = createPageable(request);
        Page<Product> productPage = performSearch(request, pageable);
        
        List<ProductDto> productDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        ProductSearchResponse response = new ProductSearchResponse(
                productDtos,
                productPage.getNumber(),
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages()
        );
        
        // Add filter options
        response.setAvailableCategories(productRepository.findDistinctCategories());
        response.setAvailableBrands(productRepository.findDistinctBrands());
        
        logger.debug("Search completed. Found {} products", productPage.getTotalElements());
        return response;
    }

    /**
     * Get product by external ID and source
     */
    @Transactional(readOnly = true)
    public Optional<ProductDto> getProductByExternalId(String externalId, String externalSource) {
        logger.debug("Fetching product by external ID: {} from source: {}", externalId, externalSource);
        return productRepository.findByExternalIdAndExternalSourceAndIsActiveTrue(externalId, externalSource)
                .map(productMapper::toDto);
    }

    /**
     * Deactivate a product (soft delete)
     */
    @CacheEvict(value = {"products", "product-search"}, allEntries = true)
    public boolean deactivateProduct(String id) {
        logger.info("Deactivating product with ID: {}", id);
        
        return productRepository.findById(id)
                .map(product -> {
                    product.setIsActive(false);
                    productRepository.save(product);
                    logger.info("Product deactivated successfully: {}", id);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Get distinct categories
     */
    @Cacheable(value = "product-categories")
    @Transactional(readOnly = true)
    public List<String> getCategories() {
        return productRepository.findDistinctCategories();
    }

    /**
     * Get distinct brands
     */
    @Cacheable(value = "product-brands")
    @Transactional(readOnly = true)
    public List<String> getBrands() {
        return productRepository.findDistinctBrands();
    }

    private Pageable createPageable(ProductSearchRequest request) {
        Sort.Direction direction = "desc".equalsIgnoreCase(request.getSortDirection()) 
                ? Sort.Direction.DESC 
                : Sort.Direction.ASC;
        
        Sort sort = Sort.by(direction, request.getSortBy());
        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }

    private Page<Product> performSearch(ProductSearchRequest request, Pageable pageable) {
        // If no search criteria provided, return all active products
        if (!hasSearchCriteria(request)) {
            return productRepository.findByIsActiveTrue(pageable);
        }
        
        // Search by query text
        if (StringUtils.hasText(request.getQuery())) {
            return productRepository.searchProducts(request.getQuery(), pageable);
        }
        
        // Filter by category and brand
        if (StringUtils.hasText(request.getCategory()) && StringUtils.hasText(request.getBrand())) {
            return productRepository.findByCategoryIgnoreCaseAndBrandIgnoreCaseAndIsActiveTrue(
                    request.getCategory(), request.getBrand(), pageable);
        }
        
        // Filter by category only
        if (StringUtils.hasText(request.getCategory())) {
            return productRepository.findByCategoryIgnoreCaseAndIsActiveTrue(request.getCategory(), pageable);
        }
        
        // Filter by brand only
        if (StringUtils.hasText(request.getBrand())) {
            return productRepository.findByBrandIgnoreCaseAndIsActiveTrue(request.getBrand(), pageable);
        }
        
        // Filter by multiple categories
        if (request.getCategories() != null && !request.getCategories().isEmpty()) {
            return productRepository.findByCategoriesIn(request.getCategories(), pageable);
        }
        
        // Filter by multiple brands
        if (request.getBrands() != null && !request.getBrands().isEmpty()) {
            return productRepository.findByBrandsIn(request.getBrands(), pageable);
        }
        
        return productRepository.findByIsActiveTrue(pageable);
    }

    private boolean hasSearchCriteria(ProductSearchRequest request) {
        return StringUtils.hasText(request.getQuery()) ||
               StringUtils.hasText(request.getCategory()) ||
               StringUtils.hasText(request.getBrand()) ||
               (request.getCategories() != null && !request.getCategories().isEmpty()) ||
               (request.getBrands() != null && !request.getBrands().isEmpty());
    }
}