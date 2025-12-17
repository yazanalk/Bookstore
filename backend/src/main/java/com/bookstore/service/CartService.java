package com.bookstore.service;

import com.bookstore.dto.CartDto;
import com.bookstore.dto.CartItemDto;
import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.User;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserService userService;
    
    public CartDto getCart() {
        User user = userService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        return mapToDto(cart);
    }
    
    @Transactional
    public CartDto addToCart(Long bookId, Integer quantity) {
        User user = userService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        
        // Check if book is available and has stock
        if (!book.getAvailable() || book.getStockQuantity() <= 0) {
            throw new RuntimeException("Book '" + book.getTitle() + "' is currently out of stock!");
        }
        
        // Find existing cart item
        CartItem cartItem = cartItemRepository.findByCartIdAndBookId(cart.getId(), bookId)
                .orElse(null);
        
        // Calculate total quantity (existing + new)
        int currentQuantityInCart = (cartItem != null) ? cartItem.getQuantity() : 0;
        int totalQuantity = currentQuantityInCart + quantity;
        
        // CRITICAL: Check total quantity against stock
        if (totalQuantity > book.getStockQuantity()) {
            throw new RuntimeException("Cannot add " + quantity + " more. You have " + currentQuantityInCart + 
                    " in cart. Only " + book.getStockQuantity() + " total available for: " + book.getTitle());
        }
        
        // Update or create cart item
        if (cartItem != null) {
            cartItem.setQuantity(totalQuantity);
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .book(book)
                    .quantity(quantity)
                    .build();
            cart.getItems().add(cartItem);
        }
        
        cartItemRepository.save(cartItem);
        return mapToDto(cart);
    }
    
    @Transactional
    public CartDto updateCartItem(Long cartItemId, Integer quantity) {
        User user = userService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found!"));
        
        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to the current user!");
        }
        
        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }
        
        Book book = cartItem.getBook();
        
        // Check availability
        if (!book.getAvailable() || book.getStockQuantity() <= 0) {
            throw new RuntimeException("Book '" + book.getTitle() + "' is no longer available!");
        }
        
        // Direct quantity check (not adding, just setting)
        if (quantity > book.getStockQuantity()) {
            throw new RuntimeException("Cannot set quantity to " + quantity + ". Only " + 
                    book.getStockQuantity() + " copies available for: " + book.getTitle());
        }
        
        cartItem.setQuantity(quantity);
        cartItemRepository.save(cartItem);
        
        return mapToDto(cart);
    }
    
    @Transactional
    public CartDto removeFromCart(Long cartItemId) {
        User user = userService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found!"));
        
        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new RuntimeException("Cart item does not belong to the current user!");
        }
        
        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);
        
        return mapToDto(cart);
    }
    
    @Transactional
    public void clearCart() {
        User user = userService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        
        cart.getItems().clear();
        cartItemRepository.deleteAll(cart.getItems());
    }
    
    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .user(user)
                            .build();
                    return cartRepository.save(newCart);
                });
    }
    
    private CartDto mapToDto(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream()
                .map(this::mapItemToDto)
                .collect(Collectors.toList());
        
        BigDecimal totalAmount = itemDtos.stream()
                .map(CartItemDto::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Integer totalItems = itemDtos.stream()
                .mapToInt(CartItemDto::getQuantity)
                .sum();
        
        return CartDto.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(itemDtos)
                .totalAmount(totalAmount)
                .totalItems(totalItems)
                .build();
    }
    
    private CartItemDto mapItemToDto(CartItem item) {
        BigDecimal subtotal = item.getBook().getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));
        
        return CartItemDto.builder()
                .id(item.getId())
                .bookId(item.getBook().getId())
                .bookTitle(item.getBook().getTitle())
                .bookAuthor(item.getBook().getAuthor())
                .bookPrice(item.getBook().getPrice())
                .bookImageUrl(item.getBook().getImageUrl())
                .quantity(item.getQuantity())
                .subtotal(subtotal)
                .build();
    }
}
