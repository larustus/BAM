package com.example.bam.buildingmanager.messaging;

import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;

@Configuration
@EnableJms
public class MessagingConfig {

    public MessagingConfig(JmsTemplate jmsTemplate) {
        jmsTemplate.setPubSubDomain(true);
    }
}
