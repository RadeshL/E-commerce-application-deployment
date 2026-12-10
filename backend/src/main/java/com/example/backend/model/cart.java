package com.example.backend.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "cart")
@Data
public class cart {
    @Id
    private String id;
    private String name;
    private Integer qty;
}
