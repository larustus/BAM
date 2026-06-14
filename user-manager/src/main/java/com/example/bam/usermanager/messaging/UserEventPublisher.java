package com.example.bam.usermanager.messaging;

import com.example.bam.usermanager.entity.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    private final String userCreatedTopic;

    public UserEventPublisher(
            JmsTemplate jmsTemplate,
            ObjectMapper objectMapper,
            @Value("${messaging.topics.user-created}") String userCreatedTopic
    ) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
        this.userCreatedTopic = userCreatedTopic;
    }

    public void publish(String eventType, User user) {
        try {
            UserEvent event = new UserEvent(
                    eventType,
                    user.getId(),
                    user.getEmail(),
                    user.getEmployeeNumber(),
                    Instant.now()
            );
            String payload = objectMapper.writeValueAsString(event);
            jmsTemplate.convertAndSend(userCreatedTopic, payload);
            log.info("Published user event: {}", payload);
        } catch (JsonProcessingException ex) {
            log.warn("Could not serialize user event for user id {}", user.getId(), ex);
        } catch (RuntimeException ex) {
            log.warn("Could not publish user event for user id {}", user.getId(), ex);
        }
    }
}
