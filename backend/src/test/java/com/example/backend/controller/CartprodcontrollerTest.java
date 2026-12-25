package com.example.backend.controller;

import com.example.backend.model.cart;
import com.example.backend.model.product;
import com.example.backend.service.cartservice;
import com.example.backend.service.productservice;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(cartprodcontroller.class)
class CartprodcontrollerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private cartservice cartService;

    @MockitoBean
    private productservice productService;

    @Test
    void getAllProductsReturnsProductList() throws Exception {
        product savedProduct = product("product-1", "Stoneware Mug", 12.5, 4);
        when(productService.getallprod()).thenReturn(List.of(savedProduct));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/prod/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("product-1"))
                .andExpect(jsonPath("$[0].name").value("Stoneware Mug"))
                .andExpect(jsonPath("$[0].price").value(12.5))
                .andExpect(jsonPath("$[0].stock").value(4));

        verify(productService).getallprod();
    }

    @Test
    void addProductDeserializesRequestAndReturnsSavedProduct() throws Exception {
        when(productService.addproduct(any(product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/prod/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Stoneware Mug",
                                  "price": 12.5,
                                  "stock": 4
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Stoneware Mug"))
                .andExpect(jsonPath("$.price").value(12.5))
                .andExpect(jsonPath("$.stock").value(4));

        ArgumentCaptor<product> productCaptor = ArgumentCaptor.forClass(product.class);
        verify(productService).addproduct(productCaptor.capture());
        assertEquals("Stoneware Mug", productCaptor.getValue().getName());
        assertEquals(12.5, productCaptor.getValue().getPrice());
        assertEquals(4, productCaptor.getValue().getStock());
    }

    @Test
    void deleteProductPassesIdToService() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/prod/{id}", "product-1"))
                .andExpect(status().isOk());

        verify(productService).deleteproduct("product-1");
    }

    @Test
    void getAllCartRowsReturnsCartList() throws Exception {
        cart savedCart = cart("cart-1", "Stoneware Mug", 2);
        when(cartService.getallcart()).thenReturn(List.of(savedCart));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/cart/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("cart-1"))
                .andExpect(jsonPath("$[0].name").value("Stoneware Mug"))
                .andExpect(jsonPath("$[0].qty").value(2));

        verify(cartService).getallcart();
    }

    @Test
    void addCartRowDeserializesRequestAndReturnsSavedRow() throws Exception {
        when(cartService.addcart(any(cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Stoneware Mug",
                                  "qty": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Stoneware Mug"))
                .andExpect(jsonPath("$.qty").value(2));

        ArgumentCaptor<cart> cartCaptor = ArgumentCaptor.forClass(cart.class);
        verify(cartService).addcart(cartCaptor.capture());
        assertEquals("Stoneware Mug", cartCaptor.getValue().getName());
        assertEquals(2, cartCaptor.getValue().getQty());
    }

    @Test
    void deleteCartRowPassesIdToService() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/cart/{id}", "cart-1"))
                .andExpect(status().isOk());

        verify(cartService).deletecart("cart-1");
    }

    private product product(String id, String name, double price, int stock) {
        product value = new product();
        value.setId(id);
        value.setName(name);
        value.setPrice(price);
        value.setStock(stock);
        return value;
    }

    private cart cart(String id, String name, int qty) {
        cart value = new cart();
        value.setId(id);
        value.setName(name);
        value.setQty(qty);
        return value;
    }
}
