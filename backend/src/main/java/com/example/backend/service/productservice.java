package com.example.backend.service;

import com.example.backend.model.product;
import com.example.backend.repository.productrepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class productservice{
    private final productrepo pr;

    public productservice(productrepo pr) {
        this.pr = pr;
    }

    public List<product> getallprod(){
        return pr.findAll();
    }

    public product addproduct(product p){
        return pr.save(p);
    }

    public void deleteproduct(String id){
        pr.deleteById(id);
        return;
    }
}
