package com.aiusage.tracking;

import com.aiusage.tracking.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class AiUsageTrackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiUsageTrackingApplication.class, args);
    }
}
