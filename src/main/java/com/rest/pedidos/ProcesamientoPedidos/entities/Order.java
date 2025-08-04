package com.rest.pedidos.ProcesamientoPedidos.entities;

import java.io.Serializable;

public record Order (
		
    String orderId,
    String itemName,
    int quantity,
    String status,
    String priority, // e.g., "normal", "urgent", "failed_payment"
    String description,
    long timestamp
		
) implements Serializable {

}