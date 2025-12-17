import React, { useState, useEffect, useRef } from 'react';
import { Link } from 'react-router-dom';
import { bookAPI } from '../services/api';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { toast } from 'react-toastify';
import './Home.css';
import './Home.css';

const Home = () => {
  const [books, setBooks] = useState([]);
  const [filteredBooks, setFilteredBooks] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);
  const [addingToCart, setAddingToCart] = useState({}); // Track which books are being added
  const addingToCartRef = useRef({}); // Use ref for immediate updates
  const { addToCart, cart } = useCart();
  const { isAdmin } = useAuth();

  useEffect(() => {
    fetchBooks();
    fetchCategories();
  }, []);

  // Re-render when cart changes to update button states
  useEffect(() => {
    // Force re-render by updating a local state when cart changes
    if (cart) {
      setBooks(prevBooks => [...prevBooks]);
    }
  }, [cart]);

  useEffect(() => {
    filterBooks();
  }, [selectedCategory, searchTerm, books]);

  const fetchBooks = async () => {
    try {
      setLoading(true);
      const response = await bookAPI.getAvailableBooks();
      setBooks(response.data);
      setFilteredBooks(response.data);
    } catch (error) {
      toast.error('Failed to fetch books');
    } finally {
      setLoading(false);
    }
  };

  const fetchCategories = async () => {
    try {
      const response = await bookAPI.getCategories();
      setCategories(['All', ...response.data]);
    } catch (error) {
      console.error('Failed to fetch categories');
    }
  };

  const filterBooks = () => {
    let filtered = books;

    if (selectedCategory !== 'All') {
      filtered = filtered.filter(book => book.category === selectedCategory);
    }

    if (searchTerm) {
      filtered = filtered.filter(book =>
        book.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
        book.author.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    setFilteredBooks(filtered);
  };

  const handleAddToCart = async (bookId) => {
    console.log('=== handleAddToCart called for book', bookId, '===');
    
    // Use ref for immediate synchronous check
    if (addingToCartRef.current[bookId]) {
      console.log('BLOCKED: Already adding (ref check), ignoring click');
      toast.info('Please wait, adding to cart...');
      return;
    }

    const book = books.find(b => b.id === bookId);
    if (!book) {
      console.error('Book not found:', bookId);
      return;
    }
    
    // Check if item already in cart
    const cartItem = cart?.items?.find(item => item.bookId === bookId);
    const currentQuantityInCart = cartItem?.quantity || 0;
    
    console.log(`Book ${bookId}: Stock=${book.stockQuantity}, InCart=${currentQuantityInCart}`);
    
    // Check if we can add more
    if (currentQuantityInCart >= book.stockQuantity) {
      console.log('BLOCKED: Maximum stock reached');
      toast.warning(`Maximum available: ${book.stockQuantity}. You already have ${currentQuantityInCart} in cart.`);
      return;
    }
    
    // Mark this book as being added (both ref and state)
    console.log('Setting protection flags...');
    addingToCartRef.current[bookId] = true;
    setAddingToCart(prev => ({ ...prev, [bookId]: true }));
    
    try {
      // Add to cart and wait for completion
      console.log('Calling addToCart API...');
      const success = await addToCart(bookId, 1);
      console.log('Add to cart completed, success:', success);
    } catch (error) {
      console.error('Error adding to cart:', error);
    } finally {
      // Always remove the adding flag
      console.log('Removing protection flags...');
      delete addingToCartRef.current[bookId];
      setAddingToCart(prev => {
        const newState = { ...prev };
        delete newState[bookId];
        return newState;
      });
    }
  };

  if (loading) {
    return <div className="loading">Loading books...</div>;
  }

  return (
    <div className="home-container">
      <div className="home-header">
        <h1 className="home-title">Discover Your Next Great Read</h1>
        <p className="home-subtitle">Explore our collection of amazing books</p>
      </div>

      <div className="search-filter-section">
        <div className="search-box">
          <input
            type="text"
            placeholder="Search books by title or author..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="search-input"
          />
          <span className="search-icon">🔍</span>
        </div>

        <div className="category-filter">
          {categories.map(category => (
            <button
              key={category}
              className={`category-btn ${selectedCategory === category ? 'active' : ''}`}
              onClick={() => setSelectedCategory(category)}
            >
              {category}
            </button>
          ))}
        </div>
      </div>

      <div className="books-grid">
        {filteredBooks.length === 0 ? (
          <div className="no-books">
            <p>No books found matching your criteria</p>
          </div>
        ) : (
          filteredBooks.map(book => (
            <div key={book.id} className="book-card">
              <div className="book-image">
                {book.imageUrl ? (
                  <img src={book.imageUrl} alt={book.title} />
                ) : (
                  <div className="book-placeholder">📖</div>
                )}
                <div className="book-overlay">
                  <Link to={`/books/${book.id}`} className="view-details-btn">
                    View Details
                  </Link>
                </div>
              </div>
              
              <div className="book-content">
                <h3 className="book-title">{book.title}</h3>
                <p className="book-author">by {book.author}</p>
                <p className="book-category">{book.category}</p>
                
                <div className="book-footer">
                  <span className="book-price">${book.price}</span>
                  {!isAdmin() && (() => {
                    const cartItem = cart?.items?.find(item => item.bookId === book.id);
                    const currentInCart = cartItem?.quantity || 0;
                    const isMaxReached = currentInCart >= book.stockQuantity;
                    const isOutOfStock = book.stockQuantity === 0 || !book.available;
                    const isAdding = addingToCart[book.id];
                    
                    return (
                      <button
                        className={`add-to-cart-btn ${isMaxReached ? 'max-reached' : ''}`}
                        disabled={isAdding || isOutOfStock}
                        onClick={(e) => {
                          e.preventDefault();
                          e.stopPropagation();

                          if (isAdding) return;

                          if (isOutOfStock) {
                            toast.error('This book is out of stock');
                            return;
                          }

                          if (isMaxReached) {
                            toast.warning(
                              `You already have all ${book.stockQuantity} available copies in your cart!`
                            );
                            return;
                          }

                          handleAddToCart(book.id);
                        }}
                      >
                        {isAdding
                          ? 'Adding...'
                          : isOutOfStock
                          ? 'Out of Stock'
                          : isMaxReached
                          ? `All ${book.stockQuantity} in Cart`
                          : 'Add to Cart'}
                      </button>
                    );
                  })()}
                </div>
                
                <p className={`book-stock ${book.stockQuantity === 0 ? 'out-of-stock' : book.stockQuantity <= 3 ? 'low-stock' : ''}`}>
                  {book.stockQuantity === 0 ? (
                    <span className="stock-badge out">Out of stock</span>
                  ) : book.stockQuantity <= 3 ? (
                    <span className="stock-badge low">Only {book.stockQuantity} left!</span>
                  ) : (
                    <span className="stock-badge available">{book.stockQuantity} in stock</span>
                  )}
                </p>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default Home;
