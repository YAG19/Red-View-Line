package com.productreview.product.repository;

import com.productreview.product.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {

    /**
     * Find products by name containing the search term (case-insensitive)
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND p.isActive = true")
    Page<Product> findByNameContainingIgnoreCase(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find products by category
     */
    Page<Product> findByCategoryIgnoreCaseAndIsActiveTrue(String category, Pageable pageable);

    /**
     * Find products by brand
     */
    Page<Product> findByBrandIgnoreCaseAndIsActiveTrue(String brand, Pageable pageable);

    /**
     * Find products by category and brand
     */
    Page<Product> findByCategoryIgnoreCaseAndBrandIgnoreCaseAndIsActiveTrue(
            String category, String brand, Pageable pageable);

    /**
     * Search products by name, description, category, or brand
     */
    @Query("SELECT p FROM Product p WHERE " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.category) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.brand) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "p.isActive = true")
    Page<Product> searchProducts(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find product by external ID and source
     */
    Optional<Product> findByExternalIdAndExternalSourceAndIsActiveTrue(String externalId, String externalSource);

    /**
     * Find all active products
     */
    Page<Product> findByIsActiveTrue(Pageable pageable);

    /**
     * Find products by multiple categories
     */
    @Query("SELECT p FROM Product p WHERE p.category IN :categories AND p.isActive = true")
    Page<Product> findByCategoriesIn(@Param("categories") List<String> categories, Pageable pageable);

    /**
     * Find products by multiple brands
     */
    @Query("SELECT p FROM Product p WHERE p.brand IN :brands AND p.isActive = true")
    Page<Product> findByBrandsIn(@Param("brands") List<String> brands, Pageable pageable);

    /**
     * Get distinct categories
     */
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.category IS NOT NULL AND p.isActive = true ORDER BY p.category")
    List<String> findDistinctCategories();

    /**
     * Get distinct brands
     */
    @Query("SELECT DISTINCT p.brand FROM Product p WHERE p.brand IS NOT NULL AND p.isActive = true ORDER BY p.brand")
    List<String> findDistinctBrands();

    /**
     * Count products by category
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.category = :category AND p.isActive = true")
    Long countByCategory(@Param("category") String category);

    /**
     * Count products by brand
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.brand = :brand AND p.isActive = true")
    Long countByBrand(@Param("brand") String brand);
}