package com.example.backend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "prods")
@Data
public class product {
    @Id
    private String id;
    private String name;
    private Double price;
    private Integer stock;
}
