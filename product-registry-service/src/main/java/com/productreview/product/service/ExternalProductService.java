package com.productreview.product.service;

import com.productreview.product.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class ExternalProductService {

    private static final Logger logger = LoggerFactory.getLogger(ExternalProductService.class);

    private final RestTemplate restTemplate;
    private final boolean externalApiEnabled;
    private final long timeoutMs;

    public ExternalProductService(RestTemplate restTemplate,
                                @Value("${external-apis.product-enrichment.enabled:true}") boolean externalApiEnabled,
                                @Value("${external-apis.product-enrichment.timeout:5000}") long timeoutMs) {
        this.restTemplate = restTemplate;
        this.externalApiEnabled = externalApiEnabled;
        this.timeoutMs = timeoutMs;
    }

    /**
     * Enrich product with metadata from external APIs
     */
    public void enrichProductMetadata(Product product) {
        if (!externalApiEnabled) {
            logger.debug("External API enrichment is disabled");
            return;
        }

        if (product.getExternalId() == null || product.getExternalSource() == null) {
            logger.debug("No external ID or source provided for product: {}", product.getName());
            return;
        }

        try {
            logger.info("Enriching product metadata for external ID: {} from source: {}", 
                       product.getExternalId(), product.getExternalSource());

            Map<String, Object> enrichedMetadata = fetchExternalMetadata(product);
            
            if (enrichedMetadata != null && !enrichedMetadata.isEmpty()) {
                // Merge with existing metadata
                Map<String, Object> currentMetadata = product.getMetadata();
                if (currentMetadata == null) {
                    currentMetadata = new HashMap<>();
                }
                
                currentMetadata.putAll(enrichedMetadata);
                product.setMetadata(currentMetadata);
                
                // Update product fields if they're empty and available in metadata
                updateProductFieldsFromMetadata(product, enrichedMetadata);
                
                logger.info("Successfully enriched product metadata for: {}", product.getName());
            }
            
        } catch (Exception e) {
            logger.error("Failed to enrich product metadata for external ID: {}", product.getExternalId(), e);
            // Don't throw exception - enrichment is optional
        }
    }

    private Map<String, Object> fetchExternalMetadata(Product product) {
        // This is a placeholder implementation
        // In a real implementation, you would call actual external APIs based on the source
        
        Map<String, Object> metadata = new HashMap<>();
        
        switch (product.getExternalSource().toLowerCase()) {
            case "amazon":
                metadata = fetchAmazonMetadata(product.getExternalId());
                break;
            case "ebay":
                metadata = fetchEbayMetadata(product.getExternalId());
                break;
            case "bestbuy":
                metadata = fetchBestBuyMetadata(product.getExternalId());
                break;
            default:
                logger.warn("Unknown external source: {}", product.getExternalSource());
                break;
        }
        
        return metadata;
    }

    private Map<String, Object> fetchAmazonMetadata(String externalId) {
        // Placeholder for Amazon Product Advertising API integration
        logger.debug("Fetching Amazon metadata for product ID: {}", externalId);
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "amazon");
        metadata.put("externalId", externalId);
        metadata.put("enrichmentTimestamp", System.currentTimeMillis());
        
        // In real implementation, you would:
        // 1. Call Amazon Product Advertising API
        // 2. Parse response and extract relevant metadata
        // 3. Handle rate limiting and errors
        
        return metadata;
    }

    private Map<String, Object> fetchEbayMetadata(String externalId) {
        // Placeholder for eBay API integration
        logger.debug("Fetching eBay metadata for product ID: {}", externalId);
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "ebay");
        metadata.put("externalId", externalId);
        metadata.put("enrichmentTimestamp", System.currentTimeMillis());
        
        return metadata;
    }

    private Map<String, Object> fetchBestBuyMetadata(String externalId) {
        // Placeholder for Best Buy API integration
        logger.debug("Fetching Best Buy metadata for product ID: {}", externalId);
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", "bestbuy");
        metadata.put("externalId", externalId);
        metadata.put("enrichmentTimestamp", System.currentTimeMillis());
        
        return metadata;
    }

    private void updateProductFieldsFromMetadata(Product product, Map<String, Object> metadata) {
        // Update description if empty and available in metadata
        if ((product.getDescription() == null || product.getDescription().trim().isEmpty()) 
            && metadata.containsKey("description")) {
            product.setDescription((String) metadata.get("description"));
        }
        
        // Update image URL if empty and available in metadata
        if ((product.getImageUrl() == null || product.getImageUrl().trim().isEmpty()) 
            && metadata.containsKey("imageUrl")) {
            product.setImageUrl((String) metadata.get("imageUrl"));
        }
        
        // Update category if empty and available in metadata
        if ((product.getCategory() == null || product.getCategory().trim().isEmpty()) 
            && metadata.containsKey("category")) {
            product.setCategory((String) metadata.get("category"));
        }
        
        // Update brand if empty and available in metadata
        if ((product.getBrand() == null || product.getBrand().trim().isEmpty()) 
            && metadata.containsKey("brand")) {
            product.setBrand((String) metadata.get("brand"));
        }
    }
}