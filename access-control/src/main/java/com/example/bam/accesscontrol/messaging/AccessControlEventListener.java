package com.example.bam.accesscontrol.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class AccessControlEventListener {

    private static final Logger log = LoggerFactory.getLogger(AccessControlEventListener.class);

    @JmsListener(
            destination = "${messaging.topics.user-created}",
            containerFactory = "topicJmsListenerContainerFactory"
    )
    public void receiveUserEvent(String message) {
        log.info("Received user event in access-control: {}", message);
    }

    @JmsListener(
            destination = "${messaging.topics.locations-changed}",
            containerFactory = "topicJmsListenerContainerFactory"
    )
    public void receiveLocationDataChangedEvent(String message) {
        log.info("Received location data changed event in access-control: {}", message);
    }
}
