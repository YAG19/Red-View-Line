package com.productreview.review;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication(scanBasePackages = {"com.productreview.review", "com.productreview.common"})
@EnableJpaAuditing
@EnableKafka
public class ReviewManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReviewManagementServiceApplication.class, args);
    }
}