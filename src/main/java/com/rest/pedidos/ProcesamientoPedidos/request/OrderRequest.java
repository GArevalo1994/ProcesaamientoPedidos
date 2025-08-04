package com.rest.pedidos.ProcesamientoPedidos.request;

import java.io.Serializable;

public record OrderRequest(
    String itemName,
    int quantity,
    String priority,
    String description,
    String status
)implements Serializable {
} 
