package com.bookstore.service;

import com.bookstore.dto.CartDto;
import com.bookstore.entity.Book;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.User;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartItemRepository;
import com.bookstore.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {
    
    @Mock
    private CartRepository cartRepository;
    
    @Mock
    private CartItemRepository cartItemRepository;
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private UserService userService;
    
    @InjectMocks
    private CartService cartService;
    
    private User testUser;
    private Cart testCart;
    private Book testBook;
    private CartItem testCartItem;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();
        
        testCart = Cart.builder()
                .id(1L)
                .user(testUser)
                .items(new ArrayList<>())
                .build();
        
        testBook = Book.builder()
                .id(1L)
                .title("Test Book")
                .author("Test Author")
                .isbn("1234567890")
                .price(new BigDecimal("29.99"))
                .stockQuantity(10)
                .available(true)
                .build();
        
        testCartItem = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .book(testBook)
                .quantity(2)
                .build();
    }
    
    @Test
    void testGetCart_ExistingCart() {
        // Arrange
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        
        // Act
        CartDto cart = cartService.getCart();
        
        // Assert
        assertNotNull(cart);
        assertEquals(1L, cart.getId());
        verify(userService).getCurrentUser();
        verify(cartRepository).findByUser(testUser);
    }
    
    @Test
    void testGetCart_CreateNewCart() {
        // Arrange
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);
        
        // Act
        CartDto cart = cartService.getCart();
        
        // Assert
        assertNotNull(cart);
        verify(userService).getCurrentUser();
        verify(cartRepository).findByUser(testUser);
        verify(cartRepository).save(any(Cart.class));
    }
    
    @Test
    void testAddToCart_NewItem() {
        // Arrange
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(cartItemRepository.findByCartIdAndBookId(1L, 1L)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(testCartItem);
        
        // Act
        CartDto cart = cartService.addToCart(1L, 2);
        
        // Assert
        assertNotNull(cart);
        verify(bookRepository).findById(1L);
        verify(cartItemRepository).findByCartIdAndBookId(1L, 1L);
        verify(cartItemRepository).save(any(CartItem.class));
    }
    
    @Test
    void testAddToCart_ExistingItem() {
        // Arrange
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(cartItemRepository.findByCartIdAndBookId(1L, 1L)).thenReturn(Optional.of(testCartItem));
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(testCartItem);
        
        // Act
        CartDto cart = cartService.addToCart(1L, 1);
        
        // Assert
        assertNotNull(cart);
        verify(cartItemRepository).save(any(CartItem.class));
    }
    
    @Test
    void testAddToCart_InsufficientStock() {
        // Arrange
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            cartService.addToCart(1L, 100);
        });
        assertTrue(exception.getMessage().contains("Insufficient stock"));
        verify(cartItemRepository, never()).save(any(CartItem.class));
    }
    
    @Test
    void testUpdateCartItem_Success() {
        // Arrange
        testCart.getItems().add(testCartItem);
        
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(testCartItem));
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(testCartItem);
        
        // Act
        CartDto cart = cartService.updateCartItem(1L, 3);
        
        // Assert
        assertNotNull(cart);
        verify(cartItemRepository).findById(1L);
        verify(cartItemRepository).save(any(CartItem.class));
    }
    
    @Test
    void testRemoveFromCart_Success() {
        // Arrange
        testCart.getItems().add(testCartItem);
        
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(testCartItem));
        doNothing().when(cartItemRepository).delete(testCartItem);
        
        // Act
        CartDto cart = cartService.removeFromCart(1L);
        
        // Assert
        assertNotNull(cart);
        verify(cartItemRepository).findById(1L);
        verify(cartItemRepository).delete(testCartItem);
    }
    
    @Test
    void testClearCart_Success() {
        // Arrange
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        doNothing().when(cartItemRepository).deleteAll(any());
        
        // Act
        cartService.clearCart();
        
        // Assert
        verify(cartItemRepository).deleteAll(any());
    }
}
