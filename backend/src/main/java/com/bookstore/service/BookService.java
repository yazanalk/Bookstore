package com.bookstore.service;

import com.bookstore.dto.BookDto;
import com.bookstore.entity.Book;
import com.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {
    
    private final BookRepository bookRepository;
    
    public List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> getAvailableBooks() {
        // Show all books including out of stock ones
        // Users can see them but cannot order if stock is 0
        return bookRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public BookDto getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
        return mapToDto(book);
    }
    
    public List<BookDto> searchBooks(String keyword) {
        return bookRepository.searchBooks(keyword).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public List<BookDto> getBooksByCategory(String category) {
        return bookRepository.findByCategory(category).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    public List<String> getAllCategories() {
        return bookRepository.findAllCategories();
    }
    
    @Transactional
    public BookDto createBook(BookDto bookDto) {
        if (bookRepository.findByIsbn(bookDto.getIsbn()).isPresent()) {
            throw new RuntimeException("Book with ISBN " + bookDto.getIsbn() + " already exists!");
        }
        
        Book book = mapToEntity(bookDto);
        
        // Set availability based on stock
        if (bookDto.getStockQuantity() > 0) {
            book.setAvailable(true);
        } else {
            book.setAvailable(false);
        }
        
        Book savedBook = bookRepository.save(book);
        return mapToDto(savedBook);
    }
    
    @Transactional
    public BookDto updateBook(Long id, BookDto bookDto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
        
        // Check if ISBN is being changed and if it conflicts with another book
        if (!book.getIsbn().equals(bookDto.getIsbn())) {
            if (bookRepository.findByIsbn(bookDto.getIsbn()).isPresent()) {
                throw new RuntimeException("Book with ISBN " + bookDto.getIsbn() + " already exists!");
            }
        }
        
        book.setTitle(bookDto.getTitle());
        book.setAuthor(bookDto.getAuthor());
        book.setIsbn(bookDto.getIsbn());
        book.setDescription(bookDto.getDescription());
        book.setPrice(bookDto.getPrice());
        book.setStockQuantity(bookDto.getStockQuantity());
        book.setImageUrl(bookDto.getImageUrl());
        book.setCategory(bookDto.getCategory());
        book.setPublisher(bookDto.getPublisher());
        book.setPublicationYear(bookDto.getPublicationYear());
        book.setPageCount(bookDto.getPageCount());
        
        // Automatically set availability based on stock
        if (bookDto.getStockQuantity() > 0) {
            book.setAvailable(true);
        } else {
            book.setAvailable(false);
        }
        
        Book updatedBook = bookRepository.save(book);
        return mapToDto(updatedBook);
    }
    
    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }
    
    private BookDto mapToDto(Book book) {
        return BookDto.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .description(book.getDescription())
                .price(book.getPrice())
                .stockQuantity(book.getStockQuantity())
                .imageUrl(book.getImageUrl())
                .category(book.getCategory())
                .publisher(book.getPublisher())
                .publicationYear(book.getPublicationYear())
                .pageCount(book.getPageCount())
                .available(book.getAvailable())
                .build();
    }
    
    private Book mapToEntity(BookDto bookDto) {
        return Book.builder()
                .title(bookDto.getTitle())
                .author(bookDto.getAuthor())
                .isbn(bookDto.getIsbn())
                .description(bookDto.getDescription())
                .price(bookDto.getPrice())
                .stockQuantity(bookDto.getStockQuantity())
                .imageUrl(bookDto.getImageUrl())
                .category(bookDto.getCategory())
                .publisher(bookDto.getPublisher())
                .publicationYear(bookDto.getPublicationYear())
                .pageCount(bookDto.getPageCount())
                .available(bookDto.getAvailable() != null ? bookDto.getAvailable() : true)
                .build();
    }
}
