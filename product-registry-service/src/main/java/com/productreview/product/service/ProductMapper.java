package com.productreview.product.service;

import com.productreview.product.dto.ProductDto;
import com.productreview.product.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    /**
     * Convert Product entity to ProductDto
     */
    public ProductDto toDto(Product product) {
        if (product == null) {
            return null;
        }

        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setCategory(product.getCategory());
        dto.setBrand(product.getBrand());
        dto.setExternalId(product.getExternalId());
        dto.setExternalSource(product.getExternalSource());
        dto.setMetadata(product.getMetadata());
        dto.setImageUrl(product.getImageUrl());
        dto.setIsActive(product.getIsActive());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());

        return dto;
    }

    /**
     * Convert ProductDto to Product entity
     */
    public Product toEntity(ProductDto dto) {
        if (dto == null) {
            return null;
        }

        Product product = new Product();
        product.setId(dto.getId());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setCategory(dto.getCategory());
        product.setBrand(dto.getBrand());
        product.setExternalId(dto.getExternalId());
        product.setExternalSource(dto.getExternalSource());
        product.setMetadata(dto.getMetadata());
        product.setImageUrl(dto.getImageUrl());
        
        if (dto.getIsActive() != null) {
            product.setIsActive(dto.getIsActive());
        }

        return product;
    }

    /**
     * Update existing Product entity with data from ProductDto
     */
    public void updateEntity(Product product, ProductDto dto) {
        if (product == null || dto == null) {
            return;
        }

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setCategory(dto.getCategory());
        product.setBrand(dto.getBrand());
        product.setExternalId(dto.getExternalId());
        product.setExternalSource(dto.getExternalSource());
        product.setMetadata(dto.getMetadata());
        product.setImageUrl(dto.getImageUrl());
        
        if (dto.getIsActive() != null) {
            product.setIsActive(dto.getIsActive());
        }
    }
}