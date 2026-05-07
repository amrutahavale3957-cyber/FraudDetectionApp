package com.frauddetection.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * JPA Auditing configuration to enable automatic CreatedDate and LastModifiedDate tracking.
 * Also enables async processing for event listeners.
 */
@Configuration
@EnableJpaAuditing
@EnableAsync
public class AuditingConfig {
    
}
