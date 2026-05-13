package com.quizmindai.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.quizmindai.repository")
@EntityScan(basePackages = "com.quizmindai.entity")
@EnableJpaAuditing
public class JpaConfig {
}
