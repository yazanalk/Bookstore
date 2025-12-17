package com.bookstore.service;

import com.bookstore.dto.CheckoutRequest;
import com.bookstore.dto.OrderDto;
import com.bookstore.entity.*;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private CartRepository cartRepository;
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private UserService userService;
    
    @InjectMocks
    private OrderService orderService;
    
    private User testUser;
    private Cart testCart;
    private Book testBook;
    private CartItem testCartItem;
    private Order testOrder;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();
        
        testBook = Book.builder()
                .id(1L)
                .title("Test Book")
                .author("Test Author")
                .price(new BigDecimal("29.99"))
                .stockQuantity(10)
                .available(true)
                .build();
        
        testCart = Cart.builder()
                .id(1L)
                .user(testUser)
                .items(new ArrayList<>())
                .build();
        
        testCartItem = CartItem.builder()
                .id(1L)
                .cart(testCart)
                .book(testBook)
                .quantity(2)
                .build();
        
        testCart.getItems().add(testCartItem);
        
        testOrder = Order.builder()
                .id(1L)
                .user(testUser)
                .orderNumber("ORD-12345678")
                .totalAmount(new BigDecimal("59.98"))
                .status(Order.OrderStatus.PENDING)
                .items(new ArrayList<>())
                .build();
    }
    
    @Test
    void testCheckout_Success() {
        // Arrange
        CheckoutRequest request = new CheckoutRequest();
        request.setShippingAddress("123 Test St");
        request.setPaymentMethod("Credit Card");
        
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);
        when(cartRepository.save(any(Cart.class))).thenReturn(testCart);
        
        // Act
        OrderDto order = orderService.checkout(request);
        
        // Assert
        assertNotNull(order);
        verify(orderRepository).save(any(Order.class));
        verify(bookRepository).save(any(Book.class));
        verify(cartRepository).save(any(Cart.class));
    }
    
    @Test
    void testCheckout_EmptyCart() {
        // Arrange
        testCart.getItems().clear();
        CheckoutRequest request = new CheckoutRequest();
        request.setShippingAddress("123 Test St");
        request.setPaymentMethod("Credit Card");
        
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(cartRepository.findByUser(testUser)).thenReturn(Optional.of(testCart));
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.checkout(request);
        });
        assertEquals("Cart is empty!", exception.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testGetUserOrders_Success() {
        // Arrange
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(orderRepository.findByUserOrderByCreatedAtDesc(testUser))
                .thenReturn(List.of(testOrder));
        
        // Act
        List<OrderDto> orders = orderService.getUserOrders();
        
        // Assert
        assertNotNull(orders);
        assertEquals(1, orders.size());
        verify(orderRepository).findByUserOrderByCreatedAtDesc(testUser);
    }
    
    @Test
    void testUpdateOrderStatus_Success() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        OrderDto updated = orderService.updateOrderStatus(1L, Order.OrderStatus.SHIPPED);
        
        // Assert
        assertNotNull(updated);
        verify(orderRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
    }
}
