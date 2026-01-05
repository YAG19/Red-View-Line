package com.productreview.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication(scanBasePackages = {"com.productreview.product", "com.productreview.common"})
@EnableJpaAuditing
public class ProductRegistryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductRegistryServiceApplication.class, args);
    }
}