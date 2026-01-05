package com.productreview.review.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableCaching
@EnableKafka
@EnableTransactionManagement
public class ReviewServiceConfig {
    // Configuration class for Review Management Service
}