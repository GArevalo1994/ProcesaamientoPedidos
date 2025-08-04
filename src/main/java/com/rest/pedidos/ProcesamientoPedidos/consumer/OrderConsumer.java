package com.rest.pedidos.ProcesamientoPedidos.consumer;

import java.io.IOException;
import java.util.Random;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import com.rabbitmq.client.Channel;
import com.rest.pedidos.ProcesamientoPedidos.entities.Order;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OrderConsumer {

    private final Random random = new Random();
    // Consumidor para pedidos normales
    @RabbitListener(queues = "${app.rabbitmq.normal-orders-queue}")
    public void receiveNormalOrder(Order order, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        log.info("[Normal] Recibido: {}", order);
        try {
            // Simular procesamiento con fallo aleatorio
            if (random.nextInt(10) < 3) { // 30% de probabilidad de fallo
                throw new RuntimeException("Simulando fallo en procesamiento de pedido normal: " + order.orderId());
            }
            log.info("[Normal] Procesado exitosamente: {}", order.orderId());
            log.info("ORDEN: " + order.toString());
            channel.basicAck(tag, false); // Reconocer el mensaje
        } catch (Exception e) {
            log.error("[Normal] Error procesando pedido: {}. Enviando a DLQ.", order.orderId(), e);
            // NACK y no reencolar (requeue=false) para que el mensaje vaya a la DLQ
            channel.basicNack(tag, false, false);
        }
    }
    
    // Consumidor para pedidos urgentes
    @RabbitListener(queues = "${app.rabbitmq.urgent-orders-queue}")
    public void receiveUrgentOrder(Order order, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        log.info("[Urgente] Recibido: {}", order);
        try {
            // Simular procesamiento con fallo aleatorio
            if (random.nextInt(10) < 2) { // 20% de probabilidad de fallo
                throw new RuntimeException("Simulando fallo en procesamiento de pedido urgente: " + order.orderId());
            }
            log.info("[Urgente] Procesado exitosamente: {}", order.orderId());
            log.info("ORDEN: " + order.toString());
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("[Urgente] Error procesando pedido: {}. Enviando a DLQ.", order.orderId(), e);
            channel.basicNack(tag, false, false);
        }
    }
    
    // Consumidor para pagos fallidos
    @RabbitListener(queues = "${app.rabbitmq.failed-payments-queue}")
    public void receiveFailedPayment(Order order, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        log.warn("[Pago Fallido] Recibido: {}", order);
        try {
            // Simular reintento o logging especial para pagos fallidos
            if (random.nextInt(10) < 5) { // 50% de probabilidad de fallo en el manejo de pagos
                throw new RuntimeException("Simulando fallo en manejo de pago fallido: " + order.orderId());
            }
            log.warn("[Pago Fallido] Registrado y posiblemente reintentado: {}", order.orderId());
            log.info("ORDEN: " + order.toString());
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("[Pago Fallido] Error procesando pago fallido: {}. Enviando a DLQ.", order.orderId(), e);
            channel.basicNack(tag, false, false);
        }
    }

    // Consumidor para la Dead Letter Queue (DLQ)
    @RabbitListener(queues = "${app.rabbitmq.dlq-queue-name}")
    public void receiveDeadLetterMessage(Order order, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        log.error("[DLQ] MENSAJE NO PROCESADO: {}. Se debe revisar manualmente.", order);
        log.info("ORDEN: " + order.toString());
        // Aquí podrías guardar el mensaje en una base de datos de errores, enviar una alerta, etc.
        channel.basicAck(tag, false); // Reconocer para remover de la DLQ una vez manejado
    }
}
