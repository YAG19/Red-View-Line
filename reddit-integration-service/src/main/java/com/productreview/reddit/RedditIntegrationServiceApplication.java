package com.productreview.reddit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.productreview.reddit", "com.productreview.common"})
@EnableJpaAuditing
@EnableKafka
@EnableScheduling
public class RedditIntegrationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedditIntegrationServiceApplication.class, args);
    }
}