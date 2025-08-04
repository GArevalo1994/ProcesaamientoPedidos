package com.rest.pedidos.ProcesamientoPedidos.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rest.pedidos.ProcesamientoPedidos.entities.Order;
import com.rest.pedidos.ProcesamientoPedidos.publisher.OrderProducer;
import com.rest.pedidos.ProcesamientoPedidos.request.OrderRequest;


@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderProducer orderProducer;

    public OrderController(OrderProducer orderProducer) {
        this.orderProducer = orderProducer;
    }
    
    @PostMapping("/send")
    public ResponseEntity<String> sendOrder(@RequestBody OrderRequest request) {
        String orderId = UUID.randomUUID().toString();
        String priority = request.priority();
        
        Order order = new Order(orderId, 
        		request.itemName(), 
        		request.quantity(), 
        		request.status(), 
        		priority, 
        		request.description(), 
        		System.currentTimeMillis());

        String routingKey;
        switch (priority.toLowerCase()) {
            case "normal" -> routingKey = "pedido.normal.web";
            case "urgent" -> routingKey = "pedido.urgente.app";
            case "failed_payment" -> routingKey = "pago.fallido.checkout";
            default -> {
                return ResponseEntity.badRequest().body("Tipo de pedido no válido. Use 'normal', 'urgent' o 'failed_payment'.");
            }
        }

        orderProducer.sendOrder(order, routingKey);
        return ResponseEntity.ok("Pedido enviado: " + orderId + " con tipo: " + priority);
    }

}