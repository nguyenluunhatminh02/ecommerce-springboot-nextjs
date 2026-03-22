package com.ecommerce.service.rabbitmq;

import com.ecommerce.config.RabbitMQConfig;
import com.ecommerce.dto.request.ScrapedProductDTO;
import com.ecommerce.dto.request.ScrapedReviewDTO;
import com.ecommerce.service.DataSeedingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * RabbitMQ consumer that processes scraped product/review data
 * from the data-scraper-service and seeds them into the database.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnBean(RabbitTemplate.class)
public class ScrapedDataConsumer {

    private final DataSeedingService dataSeedingService;
    private final ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_SCRAPED_PRODUCTS, concurrency = "3-5")
    public void handleScrapedProduct(Message message) {
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            ScrapedProductDTO dto = objectMapper.readValue(body, ScrapedProductDTO.class);
            log.debug("🛒 [RabbitMQ] Received scraped product: source={}, name={}",
                    dto.getSource(), dto.getName());

            var product = dataSeedingService.seedScrapedProduct(dto);
            if (product != null) {
                log.info("✅ Seeded product: {} ({})", product.getName(), product.getSku());
            }
        } catch (Exception e) {
            log.error("❌ Failed to process scraped product: {}", e.getMessage(), e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_SCRAPED_REVIEWS, concurrency = "2-3")
    public void handleScrapedReview(Message message) {
        try {
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            ScrapedReviewDTO dto = objectMapper.readValue(body, ScrapedReviewDTO.class);
            log.debug("⭐ [RabbitMQ] Received scraped review: source={}, product={}",
                    dto.getSource(), dto.getSourceProductId());

            var review = dataSeedingService.seedScrapedReview(dto);
            if (review != null) {
                log.info("✅ Seeded review: rating={} for product {}",
                        review.getRating(), review.getProduct().getName());
            }
        } catch (Exception e) {
            log.error("❌ Failed to process scraped review: {}", e.getMessage(), e);
        }
    }
}
