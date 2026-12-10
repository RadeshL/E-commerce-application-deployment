package com.example.backend.repository;

import com.example.backend.model.cart;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface cartrepo extends MongoRepository<cart, String> {
}
