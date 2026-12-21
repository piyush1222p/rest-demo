package com.engineering.digest.rest_demo.configuration;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfiguration {
    public static final String EXCHANGE = "user.exchange";
    public static final String NOTIFICATION_QUEUE = "user.notification.queue";
    public static final String ANALYTICS_QUEUE = "user.analysis.queue";

    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue userNotificationQueue() {
        return new Queue(NOTIFICATION_QUEUE,true);
    }

    @Bean
    public Queue userAnalysisQueue() {
        return new Queue(ANALYTICS_QUEUE,true);
    }

    @Bean
    public Binding notificationsBinding(){
        return BindingBuilder.bind(userNotificationQueue())
                .to(userExchange()).with("user.created");
    }

    @Bean
    public Binding analyticsBinding(){
        return BindingBuilder.bind(userAnalysisQueue())
                .to(userExchange()).with("user.#");
    }
}
