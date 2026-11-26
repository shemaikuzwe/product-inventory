package com.example.product_service.product;

import java.util.UUID;

record ProductDto(
String name,
float price,
int qtyInStock
) { }
record  UpdateQuantityDto(
        UUID prodId,
        int quantity
){}