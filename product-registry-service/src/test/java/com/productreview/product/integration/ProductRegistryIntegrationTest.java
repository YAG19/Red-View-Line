package com.productreview.product.integration;

import com.productreview.product.dto.ProductDto;
import com.productreview.product.dto.ProductSearchRequest;
import com.productreview.product.dto.ProductSearchResponse;
import com.productreview.product.model.Product;
import com.productreview.product.repository.ProductRepository;
import com.productreview.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductRegistryIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void testProductCreation() {
        // Create a new product
        ProductDto productDto = new ProductDto();
        productDto.setName("Test Smartphone");
        productDto.setDescription("A high-quality smartphone for testing");
        productDto.setCategory("Electronics");
        productDto.setBrand("TestBrand");

        ProductDto createdProduct = productService.createProduct(productDto);

        assertNotNull(createdProduct);
        assertNotNull(createdProduct.getId());
        assertEquals("Test Smartphone", createdProduct.getName());
        assertEquals("Electronics", createdProduct.getCategory());
        assertEquals("TestBrand", createdProduct.getBrand());

        // Verify it was saved to database
        var savedProduct = productRepository.findById(createdProduct.getId());
        assertTrue(savedProduct.isPresent());
        assertEquals("A high-quality smartphone for testing", savedProduct.get().getDescription());
    }

    @Test
    void testProductRetrieval() {
        // Create and save a product
        ProductDto productDto = new ProductDto();
        productDto.setName("Test Laptop");
        productDto.setDescription("A powerful laptop for development");
        productDto.setCategory("Computers");
        productDto.setBrand("DevBrand");

        ProductDto createdProduct = productService.createProduct(productDto);

        // Retrieve the product
        Optional<ProductDto> retrievedProduct = productService.getProductById(createdProduct.getId());

        assertTrue(retrievedProduct.isPresent());
        assertEquals("Test Laptop", retrievedProduct.get().getName());
        assertEquals("Computers", retrievedProduct.get().getCategory());
    }

    @Test
    void testProductSearch() {
        // Create multiple products
        ProductDto product1 = createTestProduct("Gaming Mouse", "High-precision gaming mouse", "Gaming", "GameBrand");
        ProductDto product2 = createTestProduct("Office Mouse", "Ergonomic office mouse", "Office", "OfficeBrand");
        ProductDto product3 = createTestProduct("Gaming Keyboard", "Mechanical gaming keyboard", "Gaming", "GameBrand");

        productService.createProduct(product1);
        productService.createProduct(product2);
        productService.createProduct(product3);

        // Search for gaming products
        ProductSearchRequest searchRequest = new ProductSearchRequest();
        searchRequest.setQuery("gaming");

        ProductSearchResponse searchResponse = productService.searchProducts(searchRequest);

        assertNotNull(searchResponse);
        assertNotNull(searchResponse.getProducts());
        assertTrue(searchResponse.getProducts().size() >= 2); // Should find gaming mouse and keyboard
        
        // Verify search results contain gaming products
        boolean foundGamingMouse = searchResponse.getProducts().stream()
                .anyMatch(p -> p.getName().equals("Gaming Mouse"));
        boolean foundGamingKeyboard = searchResponse.getProducts().stream()
                .anyMatch(p -> p.getName().equals("Gaming Keyboard"));
        
        assertTrue(foundGamingMouse);
        assertTrue(foundGamingKeyboard);
    }

    @Test
    void testProductSearchByCategory() {
        // Create products in different categories
        ProductDto product1 = createTestProduct("Smartphone", "Latest smartphone", "Electronics", "TechBrand");
        ProductDto product2 = createTestProduct("Tablet", "Portable tablet", "Electronics", "TechBrand");
        ProductDto product3 = createTestProduct("Office Chair", "Comfortable office chair", "Furniture", "FurnBrand");

        productService.createProduct(product1);
        productService.createProduct(product2);
        productService.createProduct(product3);

        // Search by category
        ProductSearchRequest searchRequest = new ProductSearchRequest();
        searchRequest.setCategory("Electronics");

        ProductSearchResponse searchResponse = productService.searchProducts(searchRequest);

        assertNotNull(searchResponse);
        assertEquals(2, searchResponse.getProducts().size());
        
        // Verify all results are in Electronics category
        searchResponse.getProducts().forEach(product -> 
            assertEquals("Electronics", product.getCategory()));
    }

    @Test
    void testDatabaseConnectivity() {
        // Test basic database operations
        Product product = new Product();
        product.setName("DB Test Product");
        product.setDescription("Testing database connectivity");
        product.setCategory("Test");
        product.setBrand("TestBrand");

        Product savedProduct = productRepository.save(product);
        assertNotNull(savedProduct.getId());

        var foundProduct = productRepository.findById(savedProduct.getId());
        assertTrue(foundProduct.isPresent());
        assertEquals("DB Test Product", foundProduct.get().getName());

        productRepository.delete(savedProduct);
        var deletedProduct = productRepository.findById(savedProduct.getId());
        assertFalse(deletedProduct.isPresent());
    }

    private ProductDto createTestProduct(String name, String description, String category, String brand) {
        ProductDto productDto = new ProductDto();
        productDto.setName(name);
        productDto.setDescription(description);
        productDto.setCategory(category);
        productDto.setBrand(brand);
        return productDto;
    }
}