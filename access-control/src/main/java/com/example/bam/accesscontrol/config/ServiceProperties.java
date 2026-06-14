package com.example.bam.accesscontrol.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "services")
public record ServiceProperties(String userManagerUrl, String buildingManagerUrl) {
}
