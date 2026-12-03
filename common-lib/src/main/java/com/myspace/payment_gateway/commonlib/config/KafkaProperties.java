package com.myspace.payment_gateway.commonlib.config;

import com.myspace.payment_gateway.commonlib.enums.EventAggregateType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "app.kafka")
@Getter
@Setter
public class KafkaProperties  {

    private Map<String, String> topics = new HashMap<>();

    public String topicFor(EventAggregateType eventAggregateType) {
        String topic = topics.get(eventAggregateType.name().toLowerCase());
        if (topic == null) {
            throw new IllegalStateException("No Kafka topic is configured for " + eventAggregateType.name().toLowerCase());
        }
        return topic;
    }
}
