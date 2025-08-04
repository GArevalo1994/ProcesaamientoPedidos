package com.rest.pedidos.ProcesamientoPedidos.publisher;

import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.rest.pedidos.ProcesamientoPedidos.entities.Order;

// Asegúrate de que esta importación sea correcta

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OrderProducer {

    private final RabbitTemplate rabbitTemplate;
    
    @Value("${app.rabbitmq.orders-exchange-name}")
    private String ordersExchangeName;

    // Spring inyecta el RabbitTemplate ya configurado por RabbitMQConfig
    public OrderProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    
    public void sendOrder(Order order, String routingKey) {
    	log.info("📢 Enviando pedido: {} con routing key: {}", order, routingKey);
        // Cada mensaje necesita un CorrelationData único para las confirmaciones
        CorrelationData correlationData = new CorrelationData(order.orderId() + "-" + System.currentTimeMillis());
        // El mensaje es persistente por defecto cuando se envía con RabbitTemplate si la cola es durable
        rabbitTemplate.convertAndSend(ordersExchangeName, routingKey, order, correlationData);
    }
}
