package com.example.bam.accesscontrol.client;

import com.example.bam.accesscontrol.config.ServiceProperties;
import com.example.bam.accesscontrol.dto.TurnstileResponse;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class BuildingManagerClient {

    private final RestClient restClient;

    public BuildingManagerClient(RestClient.Builder builder, ServiceProperties properties) {
        this.restClient = builder.baseUrl(properties.buildingManagerUrl()).build();
    }

    public Optional<TurnstileResponse> findTurnstile(Long turnstileId) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/turnstiles/{id}", turnstileId)
                    .retrieve()
                    .body(TurnstileResponse.class));
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }
}
