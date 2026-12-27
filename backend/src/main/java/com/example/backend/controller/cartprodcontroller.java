package com.example.backend.controller;

import com.example.backend.model.cart;
import com.example.backend.model.product;
import com.example.backend.service.cartservice;
import com.example.backend.service.productservice;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://16.4.24.51:8081")
@RequestMapping("/api")
@RestController
public class cartprodcontroller {
    private final cartservice cs;
    private final productservice ps;

    public cartprodcontroller(cartservice cs, productservice ps) {
        this.cs = cs;
        this.ps = ps;
    }

    @GetMapping("/prod/all")
    public List<product> gettingallprod(){
        return ps.getallprod();
    }

    @PostMapping("/prod/add")
    public product addingprod(@RequestBody product p){
        return ps.addproduct(p);
    }

    @DeleteMapping("/prod/{id}")
    public void deletingprod(@PathVariable String id){
        ps.deleteproduct(id);
        return;
    }

    @GetMapping("/cart/all")
    public List<cart> gettingallcart(){
        return cs.getallcart();
    }

    @PostMapping("/cart/add")
    public cart addingcart(@RequestBody cart c){
        return cs.addcart(c);
    }

    @DeleteMapping("/cart/{id}")
    public void deletingcart(@PathVariable String id){
        cs.deletecart(id);
        return;
    }
}
