package com.example.backend.service;

import com.example.backend.model.cart;
import com.example.backend.model.product;
import com.example.backend.repository.cartrepo;
import com.example.backend.repository.productrepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class cartservice {

    private final cartrepo cr;

    public cartservice(cartrepo cr) {
        this.cr = cr;
    }

    public List<cart> getallcart(){
        return cr.findAll();
    }

    public cart addcart(cart c){
        return cr.save(c);
    }

    public void deletecart(String id){
        cr.deleteById(id);
        return;
    }
}
