package com.example.bam.buildingmanager.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class LocationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LocationEventPublisher.class);

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private final String locationsChangedTopic;

    public LocationEventPublisher(
            JmsTemplate jmsTemplate,
            ObjectMapper objectMapper,
            @Value("${messaging.topics.locations-changed}") String locationsChangedTopic
    ) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
        this.locationsChangedTopic = locationsChangedTopic;
    }

    public void publish(String entityType, Long entityId, Long buildingId, Long locationId) {
        try {
            LocationDataChangedEvent event = new LocationDataChangedEvent(
                    "LOCATION_DATA_CHANGED",
                    entityType,
                    entityId,
                    buildingId,
                    locationId,
                    Instant.now()
            );
            String payload = objectMapper.writeValueAsString(event);
            jmsTemplate.convertAndSend(locationsChangedTopic, payload);
            log.info("Published location data changed event: {}", payload);
        } catch (JsonProcessingException ex) {
            log.warn("Could not serialize location data changed event for {} id {}", entityType, entityId, ex);
        } catch (RuntimeException ex) {
            log.warn("Could not publish location data changed event for {} id {}", entityType, entityId, ex);
        }
    }
}
