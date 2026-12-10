package com.example.backend.repository;

import com.example.backend.model.product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface productrepo extends MongoRepository<product, String> {
}
