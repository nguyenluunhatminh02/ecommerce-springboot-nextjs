package com.ecommerce.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "rabbitmq.enabled", havingValue = "true", matchIfMissing = false)
public class RabbitMQConfig {

    // Exchange
    public static final String SCRAPER_EXCHANGE = "scraper.exchange";

    // Queues
    public static final String QUEUE_SCRAPED_PRODUCTS = "scraper.products";
    public static final String QUEUE_SCRAPED_REVIEWS = "scraper.reviews";
    public static final String QUEUE_SCRAPE_JOBS = "scraper.jobs";

    // Dead letter
    public static final String DLX_EXCHANGE = "scraper.dlx";
    public static final String DLQ_PRODUCTS = "scraper.products.dlq";

    @Bean
    public TopicExchange scraperExchange() {
        return new TopicExchange(SCRAPER_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange dlxExchange() {
        return new TopicExchange(DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue scrapedProductsQueue() {
        return QueueBuilder.durable(QUEUE_SCRAPED_PRODUCTS)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "scraper.products.dlq")
                .build();
    }

    @Bean
    public Queue scrapedReviewsQueue() {
        return QueueBuilder.durable(QUEUE_SCRAPED_REVIEWS).build();
    }

    @Bean
    public Queue scrapeJobsQueue() {
        return QueueBuilder.durable(QUEUE_SCRAPE_JOBS).build();
    }

    @Bean
    public Queue dlqProducts() {
        return QueueBuilder.durable(DLQ_PRODUCTS).build();
    }

    @Bean
    public Binding productBinding(Queue scrapedProductsQueue, TopicExchange scraperExchange) {
        return BindingBuilder.bind(scrapedProductsQueue).to(scraperExchange).with("scraper.products");
    }

    @Bean
    public Binding reviewBinding(Queue scrapedReviewsQueue, TopicExchange scraperExchange) {
        return BindingBuilder.bind(scrapedReviewsQueue).to(scraperExchange).with("scraper.reviews");
    }

    @Bean
    public Binding jobBinding(Queue scrapeJobsQueue, TopicExchange scraperExchange) {
        return BindingBuilder.bind(scrapeJobsQueue).to(scraperExchange).with("scraper.jobs");
    }

    @Bean
    public Binding dlqBinding(Queue dlqProducts, TopicExchange dlxExchange) {
        return BindingBuilder.bind(dlqProducts).to(dlxExchange).with("scraper.products.dlq");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}
