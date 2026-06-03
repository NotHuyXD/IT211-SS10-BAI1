package com.example.rikkeistore.controller;

import com.example.rikkeistore.dto.AddCartItemRequest;
import com.example.rikkeistore.dto.UpdateCartItemRequest;
import com.example.rikkeistore.entity.CartItem;
import com.example.rikkeistore.service.CartService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /*
     * POST /api/cart/add
     * Thêm sản phẩm vào giỏ hàng.
     */
    @PostMapping("/add")
    public ResponseEntity<CartItem> addToCart(
            @Valid @RequestBody AddCartItemRequest request
    ) {
        log.info("API POST /api/cart/add được gọi. userId={}, productId={}, quantity={}",
                request.getUserId(), request.getProductId(), request.getQuantity());

        CartItem result = cartService.addToCart(
                request.getUserId(),
                request.getProductId(),
                request.getQuantity()
        );

        return ResponseEntity.ok(result);
    }

    /*
     * GET /api/cart/{userId}
     * Lấy danh sách sản phẩm trong giỏ của user.
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCartByUserId(
            @PathVariable String userId
    ) {
        log.info("API GET /api/cart/{} được gọi", userId);

        List<CartItem> cartItems = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cartItems);
    }

    /*
     * GET /api/cart
     * CRUD: Lấy toàn bộ CartItem.
     */
    @GetMapping
    public ResponseEntity<List<CartItem>> getAllCartItems() {
        log.info("API GET /api/cart được gọi");

        return ResponseEntity.ok(cartService.getAllCartItems());
    }

    /*
     * GET /api/cart/item/{id}
     * CRUD: Lấy CartItem theo id.
     */
    @GetMapping("/item/{id}")
    public ResponseEntity<CartItem> getCartItemById(
            @PathVariable Long id
    ) {
        log.info("API GET /api/cart/item/{} được gọi", id);

        return ResponseEntity.ok(cartService.getCartItemById(id));
    }

    /*
     * PUT /api/cart/item/{id}
     * CRUD: Cập nhật số lượng CartItem.
     */
    @PutMapping("/item/{id}")
    public ResponseEntity<CartItem> updateCartItemQuantity(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        log.info("API PUT /api/cart/item/{} được gọi. quantity={}",
                id, request.getQuantity());

        CartItem updatedItem = cartService.updateCartItemQuantity(
                id,
                request.getQuantity()
        );

        return ResponseEntity.ok(updatedItem);
    }

    /*
     * DELETE /api/cart/item/{id}
     * CRUD: Xóa CartItem.
     */
    @DeleteMapping("/item/{id}")
    public ResponseEntity<Void> deleteCartItem(
            @PathVariable Long id
    ) {
        log.info("API DELETE /api/cart/item/{} được gọi", id);

        cartService.deleteCartItem(id);

        return ResponseEntity.noContent().build();
    }
}