package com.example.rikkeistore.service;

import com.example.rikkeistore.entity.CartItem;
import com.example.rikkeistore.exception.ResourceNotFoundException;
import com.example.rikkeistore.repository.CartItemRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CartService {

    private final CartItemRepository cartItemRepository;

    public CartService(CartItemRepository cartItemRepository) {
        this.cartItemRepository = cartItemRepository;
    }

    public CartItem addToCart(String userId, String productId, Integer quantity) {
        log.info("Nhận yêu cầu thêm sản phẩm vào giỏ. userId={}, productId={}, quantity={}",
                userId, productId, quantity);

        CartItem cartItem = cartItemRepository
                .findByUserIdAndProductId(userId, productId)
                .map(existingItem -> {
                    Integer oldQuantity = existingItem.getQuantity();
                    Integer newQuantity = oldQuantity + quantity;

                    existingItem.setQuantity(newQuantity);

                    log.info("Sản phẩm đã tồn tại trong giỏ. userId={}, productId={}, oldQuantity={}, addedQuantity={}, newQuantity={}",
                            userId, productId, oldQuantity, quantity, newQuantity);

                    return existingItem;
                })
                .orElseGet(() -> {
                    log.info("Sản phẩm chưa có trong giỏ. Tạo mới CartItem. userId={}, productId={}, quantity={}",
                            userId, productId, quantity);

                    CartItem newItem = new CartItem();
                    newItem.setUserId(userId);
                    newItem.setProductId(productId);
                    newItem.setQuantity(quantity);

                    return newItem;
                });

        CartItem savedItem = cartItemRepository.save(cartItem);

        log.info("Thêm sản phẩm vào giỏ thành công. cartItemId={}, userId={}, productId={}, quantity={}",
                savedItem.getId(), savedItem.getUserId(), savedItem.getProductId(), savedItem.getQuantity());

        return savedItem;
    }

    public List<CartItem> getCartByUserId(String userId) {
        log.info("Lấy danh sách giỏ hàng theo userId={}", userId);
        return cartItemRepository.findByUserId(userId);
    }

    public List<CartItem> getAllCartItems() {
        log.info("Lấy toàn bộ CartItem trong hệ thống");
        return cartItemRepository.findAll();
    }

    public CartItem getCartItemById(Long id) {
        log.info("Tìm CartItem theo id={}", id);

        return cartItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy CartItem có id = " + id
                ));
    }

    public CartItem updateCartItemQuantity(Long id, Integer quantity) {
        log.info("Cập nhật số lượng CartItem. id={}, quantity={}", id, quantity);

        CartItem cartItem = getCartItemById(id);
        cartItem.setQuantity(quantity);

        CartItem updatedItem = cartItemRepository.save(cartItem);

        log.info("Cập nhật CartItem thành công. id={}, newQuantity={}",
                updatedItem.getId(), updatedItem.getQuantity());

        return updatedItem;
    }

    public void deleteCartItem(Long id) {
        log.info("Yêu cầu xóa CartItem. id={}", id);

        CartItem cartItem = getCartItemById(id);
        cartItemRepository.delete(cartItem);

        log.info("Xóa CartItem thành công. id={}", id);
    }
}