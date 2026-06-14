package com.example.bam.accesscontrol.client;

import com.example.bam.accesscontrol.config.ServiceProperties;
import com.example.bam.accesscontrol.dto.BadgeResponse;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UserManagerClient {

    private final RestClient restClient;

    public UserManagerClient(RestClient.Builder builder, ServiceProperties properties) {
        this.restClient = builder.baseUrl(properties.userManagerUrl()).build();
    }

    public Optional<BadgeResponse> findBadge(String badgeNumber) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/badges/{badgeNumber}", badgeNumber)
                    .retrieve()
                    .body(BadgeResponse.class));
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }
}
