package com.bookstore.service;

import com.bookstore.dto.BookDto;
import com.bookstore.entity.Book;
import com.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    
    @Mock
    private BookRepository bookRepository;
    
    @InjectMocks
    private BookService bookService;
    
    private Book testBook;
    private BookDto testBookDto;
    
    @BeforeEach
    void setUp() {
        testBook = Book.builder()
                .id(1L)
                .title("Test Book")
                .author("Test Author")
                .isbn("1234567890")
                .description("Test description")
                .price(new BigDecimal("29.99"))
                .stockQuantity(10)
                .category("Fiction")
                .publisher("Test Publisher")
                .available(true)
                .build();
        
        testBookDto = BookDto.builder()
                .id(1L)
                .title("Test Book")
                .author("Test Author")
                .isbn("1234567890")
                .description("Test description")
                .price(new BigDecimal("29.99"))
                .stockQuantity(10)
                .category("Fiction")
                .publisher("Test Publisher")
                .available(true)
                .build();
    }
    
    @Test
    void testGetAllBooks_Success() {
        // Arrange
        when(bookRepository.findAll()).thenReturn(Arrays.asList(testBook));
        
        // Act
        List<BookDto> books = bookService.getAllBooks();
        
        // Assert
        assertNotNull(books);
        assertEquals(1, books.size());
        assertEquals("Test Book", books.get(0).getTitle());
        verify(bookRepository).findAll();
    }
    
    @Test
    void testGetBookById_Success() {
        // Arrange
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        
        // Act
        BookDto book = bookService.getBookById(1L);
        
        // Assert
        assertNotNull(book);
        assertEquals("Test Book", book.getTitle());
        assertEquals("Test Author", book.getAuthor());
        verify(bookRepository).findById(1L);
    }
    
    @Test
    void testGetBookById_NotFound() {
        // Arrange
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookService.getBookById(999L);
        });
        assertTrue(exception.getMessage().contains("Book not found"));
        verify(bookRepository).findById(999L);
    }
    
    @Test
    void testSearchBooks_Success() {
        // Arrange
        when(bookRepository.searchBooks("Test")).thenReturn(Arrays.asList(testBook));
        
        // Act
        List<BookDto> books = bookService.searchBooks("Test");
        
        // Assert
        assertNotNull(books);
        assertEquals(1, books.size());
        verify(bookRepository).searchBooks("Test");
    }
    
    @Test
    void testGetBooksByCategory_Success() {
        // Arrange
        when(bookRepository.findByCategory("Fiction")).thenReturn(Arrays.asList(testBook));
        
        // Act
        List<BookDto> books = bookService.getBooksByCategory("Fiction");
        
        // Assert
        assertNotNull(books);
        assertEquals(1, books.size());
        assertEquals("Fiction", books.get(0).getCategory());
        verify(bookRepository).findByCategory("Fiction");
    }
    
    @Test
    void testCreateBook_Success() {
        // Arrange
        when(bookRepository.findByIsbn("1234567890")).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);
        
        // Act
        BookDto created = bookService.createBook(testBookDto);
        
        // Assert
        assertNotNull(created);
        assertEquals("Test Book", created.getTitle());
        verify(bookRepository).findByIsbn("1234567890");
        verify(bookRepository).save(any(Book.class));
    }
    
    @Test
    void testCreateBook_DuplicateISBN() {
        // Arrange
        when(bookRepository.findByIsbn("1234567890")).thenReturn(Optional.of(testBook));
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookService.createBook(testBookDto);
        });
        assertTrue(exception.getMessage().contains("already exists"));
        verify(bookRepository).findByIsbn("1234567890");
        verify(bookRepository, never()).save(any(Book.class));
    }
    
    @Test
    void testUpdateBook_Success() {
        // Arrange
        BookDto updateDto = BookDto.builder()
                .title("Updated Book")
                .author("Updated Author")
                .isbn("1234567890")
                .description("Updated description")
                .price(new BigDecimal("39.99"))
                .stockQuantity(20)
                .category("Non-Fiction")
                .publisher("Updated Publisher")
                .available(true)
                .build();
        
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);
        
        // Act
        BookDto updated = bookService.updateBook(1L, updateDto);
        
        // Assert
        assertNotNull(updated);
        verify(bookRepository).findById(1L);
        verify(bookRepository).save(any(Book.class));
    }
    
    @Test
    void testUpdateBook_NotFound() {
        // Arrange
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookService.updateBook(999L, testBookDto);
        });
        assertTrue(exception.getMessage().contains("Book not found"));
        verify(bookRepository).findById(999L);
        verify(bookRepository, never()).save(any(Book.class));
    }
    
    @Test
    void testDeleteBook_Success() {
        // Arrange
        when(bookRepository.existsById(1L)).thenReturn(true);
        doNothing().when(bookRepository).deleteById(1L);
        
        // Act
        bookService.deleteBook(1L);
        
        // Assert
        verify(bookRepository).existsById(1L);
        verify(bookRepository).deleteById(1L);
    }
    
    @Test
    void testDeleteBook_NotFound() {
        // Arrange
        when(bookRepository.existsById(999L)).thenReturn(false);
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookService.deleteBook(999L);
        });
        assertTrue(exception.getMessage().contains("Book not found"));
        verify(bookRepository).existsById(999L);
        verify(bookRepository, never()).deleteById(999L);
    }
}
