package com.bookstore.controller;

import com.bookstore.dto.CartDto;
import com.bookstore.dto.MessageResponse;
import com.bookstore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class CartController {
    
    private final CartService cartService;
    
    @GetMapping
    public ResponseEntity<CartDto> getCart() {
        return ResponseEntity.ok(cartService.getCart());
    }
    
    @PostMapping("/add")
    public ResponseEntity<CartDto> addToCart(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") Integer quantity) {
        return ResponseEntity.ok(cartService.addToCart(bookId, quantity));
    }
    
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartDto> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateCartItem(cartItemId, quantity));
    }
    
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<CartDto> removeFromCart(@PathVariable Long cartItemId) {
        return ResponseEntity.ok(cartService.removeFromCart(cartItemId));
    }
    
    @DeleteMapping("/clear")
    public ResponseEntity<MessageResponse> clearCart() {
        cartService.clearCart();
        return ResponseEntity.ok(new MessageResponse("Cart cleared successfully!"));
    }
}
